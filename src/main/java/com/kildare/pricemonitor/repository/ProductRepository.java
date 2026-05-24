package com.kildare.pricemonitor.repository;

import com.kildare.pricemonitor.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    List<Product> findBySource(String source);

    List<Product> findByCurrentPriceLessThanEqualAndActiveTrue(java.math.BigDecimal targetPrice);
}
