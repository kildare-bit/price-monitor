package com.kildare.pricemonitor.dto;

import com.kildare.pricemonitor.entity.PriceHistory;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PriceHistoryResponse {

    private Long id;
    private BigDecimal price;
    private LocalDateTime collectedAt;

    public PriceHistoryResponse() {}

    public static PriceHistoryResponse fromEntity(PriceHistory history) {
        PriceHistoryResponse response = new PriceHistoryResponse();
        response.setId(history.getId());
        response.setPrice(history.getPrice());
        response.setCollectedAt(history.getCollectedAt());
        return response;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public LocalDateTime getCollectedAt() { return collectedAt; }
    public void setCollectedAt(LocalDateTime collectedAt) { this.collectedAt = collectedAt; }
}
