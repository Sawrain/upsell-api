package id.co.pointcoffee.upsell_api.repository;

import id.co.pointcoffee.upsell_api.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductRepository extends JpaRepository<Product, String> {



}

