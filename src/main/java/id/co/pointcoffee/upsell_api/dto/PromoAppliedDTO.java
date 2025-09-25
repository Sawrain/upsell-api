package id.co.pointcoffee.upsell_api.dto;


import lombok.Builder; import lombok.Data;
import java.math.BigDecimal;

@Data @Builder
public class PromoAppliedDTO {
    private String code;
    private BigDecimal newPrice;
}

