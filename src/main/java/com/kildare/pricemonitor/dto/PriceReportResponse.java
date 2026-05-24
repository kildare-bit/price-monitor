package com.kildare.pricemonitor.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PriceReportResponse {

    private String productName;
    private BigDecimal currentPrice;
    private BigDecimal targetPrice;
    private BigDecimal lowestPrice;
    private LocalDateTime lowestPriceDate;
    private BigDecimal highestPrice;
    private LocalDateTime highestPriceDate;
    private Integer totalRecords;

    public PriceReportResponse() {}

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }

    public BigDecimal getTargetPrice() { return targetPrice; }
    public void setTargetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; }

    public BigDecimal getLowestPrice() { return lowestPrice; }
    public void setLowestPrice(BigDecimal lowestPrice) { this.lowestPrice = lowestPrice; }

    public LocalDateTime getLowestPriceDate() { return lowestPriceDate; }
    public void setLowestPriceDate(LocalDateTime lowestPriceDate) { this.lowestPriceDate = lowestPriceDate; }

    public BigDecimal getHighestPrice() { return highestPrice; }
    public void setHighestPrice(BigDecimal highestPrice) { this.highestPrice = highestPrice; }

    public LocalDateTime getHighestPriceDate() { return highestPriceDate; }
    public void setHighestPriceDate(LocalDateTime highestPriceDate) { this.highestPriceDate = highestPriceDate; }

    public Integer getTotalRecords() { return totalRecords; }
    public void setTotalRecords(Integer totalRecords) { this.totalRecords = totalRecords; }
}
