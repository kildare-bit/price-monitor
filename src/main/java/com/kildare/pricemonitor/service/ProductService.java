package com.kildare.pricemonitor.service;

import com.kildare.pricemonitor.dto.*;
import com.kildare.pricemonitor.entity.Product;
import com.kildare.pricemonitor.entity.PriceHistory;
import com.kildare.pricemonitor.repository.ProductRepository;
import com.kildare.pricemonitor.repository.PriceHistoryRepository;
import com.kildare.pricemonitor.scraper.PriceScraper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final PriceScraper priceScraper;

    public ProductService(ProductRepository productRepository,
                          PriceHistoryRepository priceHistoryRepository,
                          PriceScraper priceScraper) {
        this.productRepository = productRepository;
        this.priceHistoryRepository = priceHistoryRepository;
        this.priceScraper = priceScraper;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product(
                request.getName(),
                request.getUrl(),
                request.getCssSelectorPrice(),
                request.getTargetPrice(),
                detectSource(request.getUrl())
        );

        product = productRepository.save(product);
        log.info("Produto cadastrado: {} (ID: {})", product.getName(), product.getId());

        return ProductResponse.fromEntity(product);
    }

    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    public List<ProductResponse> findActive() {
        return productRepository.findByActiveTrue().stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + id));
        return ProductResponse.fromEntity(product);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + id));

        product.setName(request.getName());
        product.setUrl(request.getUrl());
        product.setCssSelectorPrice(request.getCssSelectorPrice());
        product.setTargetPrice(request.getTargetPrice());
        product.setSource(detectSource(request.getUrl()));

        product = productRepository.save(product);
        return ProductResponse.fromEntity(product);
    }

    @Transactional
    public void deactivate(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + id));
        product.setActive(false);
        productRepository.save(product);
        log.info("Produto desativado: {} (ID: {})", product.getName(), id);
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Produto não encontrado com ID: " + id);
        }
        productRepository.deleteById(id);
        log.info("Produto deletado permanentemente (ID: {})", id);
    }

    @Transactional
    public ProductResponse scrapeNow(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + id));

        Optional<BigDecimal> scrapedPrice = priceScraper.scrapePrice(
                product.getUrl(), product.getCssSelectorPrice());

        if (scrapedPrice.isPresent()) {
            BigDecimal price = scrapedPrice.get();
            product.setCurrentPrice(price);
            productRepository.save(product);

            PriceHistory history = new PriceHistory(product, price);
            priceHistoryRepository.save(history);

            log.info("Preço atualizado: {} → R$ {}", product.getName(), price);

            if (product.getTargetPrice() != null && price.compareTo(product.getTargetPrice()) <= 0) {
                log.info("ALERTA! {} está abaixo do preço alvo! Atual: R$ {} | Alvo: R$ {}",
                        product.getName(), price, product.getTargetPrice());
            }
        }

        return ProductResponse.fromEntity(product);
    }

    public List<PriceHistoryResponse> getHistory(Long productId) {
        return priceHistoryRepository.findByProductIdOrderByCollectedAtDesc(productId).stream()
                .map(PriceHistoryResponse::fromEntity)
                .toList();
    }

    public List<PriceHistoryResponse> getHistoryByPeriod(Long productId, LocalDateTime start, LocalDateTime end) {
        return priceHistoryRepository
                .findByProductIdAndCollectedAtBetweenOrderByCollectedAtAsc(productId, start, end)
                .stream()
                .map(PriceHistoryResponse::fromEntity)
                .toList();
    }

    public PriceReportResponse getReport(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + productId));

        PriceHistory lowest = priceHistoryRepository.findLowestPriceByProductId(productId);
        PriceHistory highest = priceHistoryRepository.findHighestPriceByProductId(productId);

        PriceReportResponse report = new PriceReportResponse();
        report.setProductName(product.getName());
        report.setCurrentPrice(product.getCurrentPrice());
        report.setTargetPrice(product.getTargetPrice());
        report.setLowestPrice(lowest != null ? lowest.getPrice() : null);
        report.setLowestPriceDate(lowest != null ? lowest.getCollectedAt() : null);
        report.setHighestPrice(highest != null ? highest.getPrice() : null);
        report.setHighestPriceDate(highest != null ? highest.getCollectedAt() : null);
        report.setTotalRecords(priceHistoryRepository.findByProductIdOrderByCollectedAtDesc(productId).size());

        return report;
    }

    private String detectSource(String url) {
        if (url.contains("mercadolivre.com") || url.contains("mercadolibre.com")) return "mercadolivre";
        if (url.contains("amazon.com")) return "amazon";
        if (url.contains("magazineluiza.com") || url.contains("magalu.com")) return "magalu";
        if (url.contains("americanas.com")) return "americanas";
        if (url.contains("kabum.com")) return "kabum";
        return "outro";
    }
}
