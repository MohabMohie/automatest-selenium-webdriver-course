package org.automatest.course.challenges;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.automatest.course.config.ConfigManager;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * CHALLENGE 03 STARTER — INTENTIONAL LEGACY ANTI-PATTERN SHOWCASE.
 * Refactor all 7 anti-patterns documented below into POM + Fluent + Selenium Bot architecture,
 * delete this legacy class (or replace it with clean fluent page calls), and verify parallel execution!
 */
@Disabled("Challenge 03 Starter: Rescue all 7 anti-patterns below, then enable to verify your refactoring!")
class LegacyBrokenCheckoutChallenge {

    // ANTI-PATTERN 1: Mutable static WebDriver field shared across parallel threads!
    private static WebDriver sharedStaticDriver;

    @Test
    @DisplayName("Challenge 03 Starter: Refactor this brittle 7-anti-pattern checkout script")
    void legacySpaghettiCheckoutToRescue() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1920,1080");
        sharedStaticDriver = new ChromeDriver(options);

        // ANTI-PATTERN 2: Mixing global implicit wait with explicit WebDriverWait causes unpredictable compound timeouts!
        sharedStaticDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(8));

        sharedStaticDriver.get(ConfigManager.getBaseUrl());

        // ANTI-PATTERN 3 & 4: Raw driver.findElement spaghetti + brittle structural XPaths directly inside the test!
        sharedStaticDriver.findElement(By.xpath("/html/body/main/div/form/div[1]/input"))
                .sendKeys("student@automatest.org");
        sharedStaticDriver.findElement(By.xpath("/html/body/main/div/form/div[2]/input"))
                .sendKeys("Selenium2026!");
        sharedStaticDriver.findElement(By.xpath("/html/body/main/div/form/button")).click();

        // ANTI-PATTERN 5: Ad-hoc inline WebDriverWait & raw JS scrolling duplicated outside any Bot or Page Object!
        WebDriverWait adHocWait = new WebDriverWait(sharedStaticDriver, Duration.ofSeconds(5));
        adHocWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("products-section")));
        ((JavascriptExecutor) sharedStaticDriver).executeScript("window.scrollTo(0, document.body.scrollHeight);");

        sharedStaticDriver.findElement(By.id("add-mechanical-keyboard")).click();
        sharedStaticDriver.findElement(By.id("add-ergonomic-footrest")).click();
        sharedStaticDriver.findElement(By.id("nav-cart")).click();

        // ANTI-PATTERN 6: Abrupt fail-fast single assertions interleaved with UI mutations instead of fluent POM + assertAll!
        assertEquals("2", sharedStaticDriver.findElement(By.id("cart-badge")).getText());
        sharedStaticDriver.findElement(By.id("place-order-btn")).click();
        assertTrue(sharedStaticDriver.findElement(By.id("order-id")).getText().startsWith("ORD-"));

        // ANTI-PATTERN 7: No try/finally or @AfterEach teardown — any assertion failure above leaks zombie browser processes!
        sharedStaticDriver.quit();
    }
}
