package com.kildare.pricemonitor.repository;

import com.kildare.pricemonitor.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    List<PriceHistory> findByProductIdOrderByCollectedAtDesc(Long productId);

    List<PriceHistory> findByProductIdAndCollectedAtBetweenOrderByCollectedAtAsc(
            Long productId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT ph FROM PriceHistory ph WHERE ph.product.id = :productId ORDER BY ph.price ASC LIMIT 1")
    PriceHistory findLowestPriceByProductId(@Param("productId") Long productId);

    @Query("SELECT ph FROM PriceHistory ph WHERE ph.product.id = :productId ORDER BY ph.price DESC LIMIT 1")
    PriceHistory findHighestPriceByProductId(@Param("productId") Long productId);
}
