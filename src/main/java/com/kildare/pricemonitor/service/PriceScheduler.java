package com.kildare.pricemonitor.service;

import com.kildare.pricemonitor.entity.Product;
import com.kildare.pricemonitor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PriceScheduler {

    private static final Logger log = LoggerFactory.getLogger(PriceScheduler.class);

    private final ProductRepository productRepository;
    private final ProductService productService;

    public PriceScheduler(ProductRepository productRepository, ProductService productService) {
        this.productRepository = productRepository;
        this.productService = productService;
    }

    @Scheduled(cron = "${scraper.cron:0 0 */6 * * *}")
    public void scheduledScrape() {
        List<Product> activeProducts = productRepository.findByActiveTrue();

        log.info("========================================");
        log.info("Iniciando scraping agendado - {} produto(s) ativo(s)", activeProducts.size());
        log.info("========================================");

        int success = 0;
        int failed = 0;

        for (Product product : activeProducts) {
            try {
                productService.scrapeNow(product.getId());
                success++;
                Thread.sleep(3000);
            } catch (Exception e) {
                failed++;
                log.error("Falha ao coletar preço de {}: {}", product.getName(), e.getMessage());
            }
        }

        log.info("Scraping finalizado: {} sucesso(s) | {} falha(s)", success, failed);
    }
}
