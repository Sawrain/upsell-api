package id.co.pointcoffee.upsell_api.entity;


import lombok.*;
import java.io.Serializable;

@Data @NoArgsConstructor @AllArgsConstructor
public class InventoryId implements Serializable {
    private String storeId;
    private String sku;
}
