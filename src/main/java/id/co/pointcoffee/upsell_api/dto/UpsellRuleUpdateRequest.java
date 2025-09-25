package id.co.pointcoffee.upsell_api.dto;


import id.co.pointcoffee.upsell_api.entity.UpsellRule.TimeBucket;
import jakarta.validation.constraints.*;

import lombok.Data;

@Data
public class UpsellRuleUpdateRequest {
    private String antecedentSku;      // optional
    private String consequentSku;      // optional
    private TimeBucket timeBucket;     // optional
    @DecimalMin(value="0.0") @DecimalMax(value="1.0")
    private Double confidence;         // optional
    @Min(0) private Integer supportCount; // optional
}
