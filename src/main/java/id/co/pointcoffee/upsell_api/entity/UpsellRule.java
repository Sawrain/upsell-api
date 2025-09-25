package id.co.pointcoffee.upsell_api.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import java.util.UUID;

@Entity @Table(name="upsell_rules")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UpsellRule {
    @Id
    @UuidGenerator
    private UUID id;

    @Column(name="antecedent_sku", nullable=false) private String antecedentSku;
    @Column(name="consequent_sku", nullable=false) private String consequentSku;

    @Enumerated(EnumType.STRING)
    @Column(name="time_bucket", nullable=false)
    private TimeBucket timeBucket = TimeBucket.ANY;

    @Column(nullable=false) private double confidence;
    @Column(name="support_count", nullable=false) private int supportCount;

    public enum TimeBucket { MORNING, AFTERNOON, EVENING, ANY }
}

