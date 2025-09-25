package id.co.pointcoffee.upsell_api.service;


import id.co.pointcoffee.upsell_api.dto.*;
import id.co.pointcoffee.upsell_api.entity.*;
import id.co.pointcoffee.upsell_api.entity.UpsellRule.TimeBucket;
import id.co.pointcoffee.upsell_api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UpsellService {

    private final UpsellRuleRepository ruleRepo;
    private final ProductRepository productRepo;
    private final InventoryRepository inventoryRepo;
    private final PromoRepository promoRepo;

    public List<SuggestionDTO> suggest(UpsellRequest req) {
        // 1) Map timeOfDay -> buckets
        var buckets = switch (req.getTimeOfDay().toLowerCase()) {
            case "morning" -> List.of(TimeBucket.MORNING, TimeBucket.ANY);
            case "afternoon" -> List.of(TimeBucket.AFTERNOON, TimeBucket.ANY);
            case "evening" -> List.of(TimeBucket.EVENING, TimeBucket.ANY);
            default -> List.of(TimeBucket.ANY);
        };

        // 2) Build antecedents dari cart
        var antecedents = req.getCart().stream().map(CartItem::getSku).collect(Collectors.toSet());

        // 3) Ambil rules
        var rules = ruleRepo.findByAntecedentSkuInAndTimeBucketInOrderByConfidenceDesc(antecedents, buckets);

        // 4) Kandidat consequent (jangan yang sudah ada di cart)
        var candidates = rules.stream()
                .map(UpsellRule::getConsequentSku)
                .filter(sku -> !antecedents.contains(sku))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (candidates.isEmpty()) return List.of();

        // 5) Product info
        var products = productRepo.findAllById(candidates).stream()
                .filter(Product::isActive)
                .collect(Collectors.toMap(Product::getSku, p -> p));

        // 6) Inventory filter by store
        var invList = inventoryRepo.findByStoreIdAndSkuIn(req.getStoreId(), candidates);
        var invMap = invList.stream().collect(Collectors.toMap(Inventory::getSku, Inventory::getQty));

        // 7) Promo aktif
        var now = Timestamp.valueOf(LocalDateTime.now());
        var promos = promoRepo.findActiveForSkus(candidates, now);

        // 8) Rank & build response
        List<SuggestionDTO> result = new ArrayList<>();
        for (var rule : rules) {
            var sku = rule.getConsequentSku();
            if (!products.containsKey(sku)) continue; // non-active/no product
            if (result.stream().anyMatch(s -> s.getSku().equals(sku))) continue; // sudah ada dari rule lain

            var p = products.get(sku);
            var qty = invMap.getOrDefault(sku, 0);
            var invStatus = qty <= 0 ? "OOS" : (qty <= 10 ? "LOW" : "OK");
            if (invStatus.equals("OOS")) continue;

            BigDecimal finalPrice = p.getPrice();
            PromoAppliedDTO promoAppliedDTO = null;

            // cari promo paling “untung”
            for (var promo : promos) {
                if (promo.getSku() != null && !promo.getSku().equals(sku)) continue;
                BigDecimal newPrice = switch (promo.getType()) {
                    case PERCENT -> p.getPrice().subtract(p.getPrice().multiply(promo.getValue()).movePointLeft(2));
                    case FIXED -> p.getPrice().subtract(promo.getValue());
                };
                if (newPrice.compareTo(finalPrice) < 0) {
                    finalPrice = newPrice.max(BigDecimal.ZERO);
                    promoAppliedDTO = PromoAppliedDTO.builder()
                            .code(promo.getPromoCode())
                            .newPrice(finalPrice)
                            .build();
                }
            }

            String reason = switch (rule.getTimeBucket()) {
                case MORNING -> "Sering dibeli bareng di pagi hari";
                case AFTERNOON -> "Pairing populer siang hari";
                case EVENING -> "Pairing populer malam hari";
                default -> "Sering dibeli bareng";
            };

            result.add(SuggestionDTO.builder()
                    .sku(sku)
                    .name(p.getName())
                    .reason(reason)
                    .confidence(rule.getConfidence())
                    .price(finalPrice)
                    .inventory(invStatus)
                    .promoAppliedDTO(promoAppliedDTO)
                    .build());
            if (result.size() >= 5) break; // batasi 5 saran
        }
        return result;
    }
}
