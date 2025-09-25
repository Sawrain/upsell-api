package id.co.pointcoffee.upsell_api.repository;

// InventoryRepository.java
import id.co.pointcoffee.upsell_api.entity.Inventory;
import id.co.pointcoffee.upsell_api.entity.InventoryId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, InventoryId> {
    List<Inventory> findByStoreIdAndSkuIn(String storeId, Iterable<String> sku);
}

