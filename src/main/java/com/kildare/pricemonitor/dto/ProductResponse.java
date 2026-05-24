package com.kildare.pricemonitor.dto;

import com.kildare.pricemonitor.entity.Product;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductResponse {

    private Long id;
    private String name;
    private String url;
    private String source;
    private BigDecimal currentPrice;
    private BigDecimal targetPrice;
    private Boolean active;
    private Boolean belowTarget;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProductResponse() {}

    public static ProductResponse fromEntity(Product product) {
        boolean isBelowTarget = product.getCurrentPrice() != null
                && product.getTargetPrice() != null
                && product.getCurrentPrice().compareTo(product.getTargetPrice()) <= 0;

        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setUrl(product.getUrl());
        response.setSource(product.getSource());
        response.setCurrentPrice(product.getCurrentPrice());
        response.setTargetPrice(product.getTargetPrice());
        response.setActive(product.getActive());
        response.setBelowTarget(isBelowTarget);
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());
        return response;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }

    public BigDecimal getTargetPrice() { return targetPrice; }
    public void setTargetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public Boolean getBelowTarget() { return belowTarget; }
    public void setBelowTarget(Boolean belowTarget) { this.belowTarget = belowTarget; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
