package id.co.pointcoffee.upsell_api.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CartItem {
    @NotBlank private String sku;
    @Min(1) private int qty;
}

