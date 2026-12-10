package org.automatest.course.demos;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.time.Duration;
import org.automatest.course.base.BaseTest;
import org.automatest.course.config.ConfigManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

@Epic("Section 1: Official Selenium Demo Mastery")
@Feature("Deterministic Synchronization (Explicit & Fluent Waits)")
@Tag("official-demos")
@Tag("regression")
class ExplicitAndFluentWaitsTest extends BaseTest {

    @Test
    @DisplayName("Lesson 12: Synchronize asynchronous DOM injection and delayed reveal on dynamic.html without hard pauses")
    void shouldSynchronizeDynamicElementsDeterministically() {
        browserBot().navigateTo(ConfigManager.getOfficialDemoUrl() + "/dynamic.html");

        elementBot().click(By.id("adder"));
        WebDriverWait explicitWait = new WebDriverWait(driver(), ConfigManager.getExplicitWaitDuration());
        WebElement redBox = explicitWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("box0")));

        elementBot().click(By.id("reveal"));
        Wait<WebDriver> fluentWait = new FluentWait<>(driver())
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(150))
                .ignoring(NoSuchElementException.class)
                .ignoring(ElementNotInteractableException.class);

        WebElement revealedInput = fluentWait.until(d -> {
            WebElement el = d.findElement(By.id("revealed"));
            el.sendKeys("Deterministic FluentWait");
            return el;
        });

        assertAll(
                () -> assertTrue(redBox.isDisplayed()),
                () -> assertEquals("redbox", redBox.getAttribute("class")),
                () -> assertEquals("Deterministic FluentWait", revealedInput.getDomProperty("value"))
        );
    }
}
