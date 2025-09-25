package id.co.pointcoffee.upsell_api.dto;

import id.co.pointcoffee.upsell_api.entity.UpsellRule.TimeBucket;
import jakarta.validation.constraints.*;

import lombok.Data;

@Data
public class UpsellRuleCreateRequest {
    @NotBlank private String antecedentSku;
    @NotBlank private String consequentSku;
    @NotNull  private TimeBucket timeBucket;
    @DecimalMin(value="0.0") @DecimalMax(value="1.0")
    private double confidence;
    @Min(0) private int supportCount;
}

