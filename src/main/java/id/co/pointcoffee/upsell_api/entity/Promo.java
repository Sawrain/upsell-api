package id.co.pointcoffee.upsell_api.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity @Table(name="promos")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Promo {
    @Id @Column(name="promo_code") private String promoCode;
    private String sku; // null = global
    @Enumerated(EnumType.STRING) private Type type;
    private BigDecimal value;
    @Column(name="start_at") private java.sql.Timestamp startAt;
    @Column(name="end_at") private java.sql.Timestamp endAt;
    @Column(name="min_qty") private Integer minQty;

    public enum Type { PERCENT, FIXED }
}
