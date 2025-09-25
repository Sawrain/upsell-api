package id.co.pointcoffee.upsell_api.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity @Table(name="products")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id private String sku;
    private String name;
    private String category;
    @Column(nullable=false) private BigDecimal price;
    @Column(nullable=false) private boolean active = true;
}
