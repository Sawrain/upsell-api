package id.co.pointcoffee.upsell_api.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="inventory")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
@IdClass(InventoryId.class)
public class Inventory {
    @Id @Column(name="store_id") private String storeId;
    @Id private String sku;
    @Column(nullable=false) private Integer qty;
}

