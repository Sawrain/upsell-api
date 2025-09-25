package id.co.pointcoffee.upsell_api.repository;

// PromoRepository.java
import id.co.pointcoffee.upsell_api.entity.Promo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.sql.Timestamp;
import java.util.List;

public interface PromoRepository extends JpaRepository<Promo, String> {

    @Query("""
    SELECT p FROM Promo p
    WHERE (p.sku IS NULL OR p.sku IN ?1)
      AND p.startAt <= ?2 AND p.endAt >= ?2
  """)
    List<Promo> findActiveForSkus(Iterable<String> skus, Timestamp now);

}

