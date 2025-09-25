package id.co.pointcoffee.upsell_api.repository;


import id.co.pointcoffee.upsell_api.entity.UpsellRule;
import id.co.pointcoffee.upsell_api.entity.UpsellRule.TimeBucket;
import org.springframework.data.jpa.repository.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UpsellRuleRepository extends JpaRepository<UpsellRule, UUID>, JpaSpecificationExecutor<UpsellRule> {
    List<UpsellRule> findByAntecedentSkuInAndTimeBucketInOrderByConfidenceDesc(
            Iterable<String> antecedents, Iterable<TimeBucket> buckets);

    Optional<UpsellRule> findByAntecedentSkuAndConsequentSkuAndTimeBucket(String a, String c, TimeBucket t);
}


