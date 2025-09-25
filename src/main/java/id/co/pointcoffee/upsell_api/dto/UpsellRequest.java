package id.co.pointcoffee.upsell_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class UpsellRequest {
    @NotBlank private String storeId;
    @NotBlank private String timeOfDay; // "morning|afternoon|evening"
    @NotEmpty private List<CartItem> cart;
}
