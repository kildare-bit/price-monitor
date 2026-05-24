package com.kildare.pricemonitor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class ProductRequest {

    @NotBlank(message = "Nome do produto é obrigatório")
    private String name;

    @NotBlank(message = "URL do produto é obrigatória")
    private String url;

    private String cssSelectorPrice;

    @NotNull(message = "Preço alvo é obrigatório")
    private BigDecimal targetPrice;

    private String source;

    public ProductRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getCssSelectorPrice() { return cssSelectorPrice; }
    public void setCssSelectorPrice(String cssSelectorPrice) { this.cssSelectorPrice = cssSelectorPrice; }

    public BigDecimal getTargetPrice() { return targetPrice; }
    public void setTargetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
