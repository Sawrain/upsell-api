package id.co.pointcoffee.upsell_api.dto;

import lombok.Builder; import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class SuggestionDTO {
    private String sku;
    private String name;
    private String reason;
    private double confidence;
    private BigDecimal price;
    private String inventory; // LOW|OK|OOS
    private PromoAppliedDTO promoAppliedDTO;
}

