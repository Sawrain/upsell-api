package id.co.pointcoffee.upsell_api.dto;



import id.co.pointcoffee.upsell_api.entity.UpsellRule.TimeBucket;
import lombok.Builder; import lombok.Data;

@Data @Builder
public class UpsellRuleDTO {
    private java.util.UUID id;
    private String antecedentSku;
    private String consequentSku;
    private TimeBucket timeBucket;
    private double confidence;
    private int supportCount;
}
