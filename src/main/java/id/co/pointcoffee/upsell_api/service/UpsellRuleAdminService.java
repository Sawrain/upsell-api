package id.co.pointcoffee.upsell_api.service;


import id.co.pointcoffee.upsell_api.dto.*;
import id.co.pointcoffee.upsell_api.entity.UpsellRule;
import id.co.pointcoffee.upsell_api.entity.UpsellRule.TimeBucket;
import id.co.pointcoffee.upsell_api.repository.*;
import jakarta.persistence.EntityExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UpsellRuleAdminService {

    private final UpsellRuleRepository ruleRepo;
    private final ProductRepository productRepo;

    public Page<UpsellRuleDTO> list(String antecedentSku, String consequentSku, TimeBucket timeBucket,
                                    Double minConfidence, Pageable pageable) {
        Specification<UpsellRule> spec = Specification.where(null);

        if (StringUtils.hasText(antecedentSku)) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("antecedentSku"), antecedentSku));
        }
        if (StringUtils.hasText(consequentSku)) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("consequentSku"), consequentSku));
        }
        if (timeBucket != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("timeBucket"), timeBucket));
        }
        if (minConfidence != null) {
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("confidence"), minConfidence));
        }

        return ruleRepo.findAll(spec, pageable).map(this::toDTO);
    }

    public UpsellRuleDTO get(UUID id) {
        return ruleRepo.findById(id).map(this::toDTO)
                .orElseThrow(() -> new NoSuchElementException("Rule not found"));
    }

    public UpsellRuleDTO create(UpsellRuleCreateRequest req) {
        validateSkus(req.getAntecedentSku(), req.getConsequentSku());
        ruleRepo.findByAntecedentSkuAndConsequentSkuAndTimeBucket(req.getAntecedentSku(), req.getConsequentSku(), req.getTimeBucket())
                .ifPresent(r -> { throw new EntityExistsException("Rule already exists for the same antecedent, consequent, timeBucket"); });

        UpsellRule e = UpsellRule.builder()
                .antecedentSku(req.getAntecedentSku())
                .consequentSku(req.getConsequentSku())
                .timeBucket(req.getTimeBucket())
                .confidence(req.getConfidence())
                .supportCount(req.getSupportCount())
                .build();

        return toDTO(ruleRepo.save(e));
    }

    public UpsellRuleDTO update(UUID id, UpsellRuleUpdateRequest req) {
        UpsellRule e = ruleRepo.findById(id).orElseThrow(() -> new NoSuchElementException("Rule not found"));

        String a = req.getAntecedentSku() != null ? req.getAntecedentSku() : e.getAntecedentSku();
        String c = req.getConsequentSku() != null ? req.getConsequentSku() : e.getConsequentSku();
        TimeBucket t = req.getTimeBucket() != null ? req.getTimeBucket() : e.getTimeBucket();

        if (req.getAntecedentSku() != null || req.getConsequentSku() != null) {
            validateSkus(a, c);
        }

        // Cek duplikat jika kunci berubah
        if (!a.equals(e.getAntecedentSku()) || !c.equals(e.getConsequentSku()) || t != e.getTimeBucket()) {
            ruleRepo.findByAntecedentSkuAndConsequentSkuAndTimeBucket(a, c, t)
                    .ifPresent(r -> { throw new EntityExistsException("Rule already exists for the same antecedent, consequent, timeBucket"); });
        }

        e.setAntecedentSku(a);
        e.setConsequentSku(c);
        e.setTimeBucket(t);
        if (req.getConfidence() != null) e.setConfidence(req.getConfidence());
        if (req.getSupportCount() != null) e.setSupportCount(req.getSupportCount());

        return toDTO(ruleRepo.save(e));
    }

    public void delete(UUID id) {
        if (!ruleRepo.existsById(id)) throw new NoSuchElementException("Rule not found");
        ruleRepo.deleteById(id);
    }

    private void validateSkus(String antecedentSku, String consequentSku) {
        if (!productRepo.existsById(antecedentSku)) {
            throw new NoSuchElementException("Antecedent SKU not found: " + antecedentSku);
        }
        if (!productRepo.existsById(consequentSku)) {
            throw new NoSuchElementException("Consequent SKU not found: " + consequentSku);
        }
    }

    private UpsellRuleDTO toDTO(UpsellRule r) {
        return UpsellRuleDTO.builder()
                .id(r.getId())
                .antecedentSku(r.getAntecedentSku())
                .consequentSku(r.getConsequentSku())
                .timeBucket(r.getTimeBucket())
                .confidence(r.getConfidence())
                .supportCount(r.getSupportCount())
                .build();
    }
}
