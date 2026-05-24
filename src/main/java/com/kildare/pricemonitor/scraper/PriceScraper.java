package com.kildare.pricemonitor.scraper;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;

@Service
public class PriceScraper {

    private static final Logger log = LoggerFactory.getLogger(PriceScraper.class);

    public Optional<BigDecimal> scrapePrice(String url, String cssSelector) {
        WebDriver driver = null;

        try {
            driver = createDriver();
            driver.get(url);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            String selector = (cssSelector != null && !cssSelector.isBlank())
                    ? cssSelector
                    : detectSelector(url);

            log.info("Coletando preço de: {} | Seletor: {}", url, selector);

            WebElement priceElement = wait.until(
                    ExpectedConditions.presenceOfElementLocated(By.cssSelector(selector))
            );

            String priceText = priceElement.getText();
            BigDecimal price = parsePrice(priceText);

            log.info("Preço coletado: R$ {}", price);
            return Optional.of(price);

        } catch (Exception e) {
            log.error("Erro ao coletar preço de {}: {}", url, e.getMessage());
            return Optional.empty();

        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    private WebDriver createDriver() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");

        return new ChromeDriver(options);
    }

    private String detectSelector(String url) {
        if (url.contains("mercadolivre.com") || url.contains("mercadolibre.com")) {
            return "span.andes-money-amount__fraction";
        }
        if (url.contains("amazon.com")) {
            return "span.a-price-whole";
        }
        if (url.contains("magazineluiza.com") || url.contains("magalu.com")) {
            return "[data-testid='price-value']";
        }
        if (url.contains("americanas.com")) {
            return "span[class*='price__Bold']";
        }
        if (url.contains("kabum.com")) {
            return "h4.finalPrice";
        }
        return "[class*='price']";
    }

    private BigDecimal parsePrice(String priceText) {
        String cleaned = priceText.replaceAll("[^\\d.,]", "").trim();
        if (cleaned.contains(",")) {
            cleaned = cleaned.replace(".", "");
            cleaned = cleaned.replace(",", ".");
        }
        else if(cleaned.contains(",")) {
        	String afterDot = cleaned.substring(cleaned.lastIndexOf(".") + 1);
        	if (afterDot.length() == 3) {
        		cleaned = cleaned.replace(".", "");
        	}
        }
        return new BigDecimal(cleaned);
    }
}
