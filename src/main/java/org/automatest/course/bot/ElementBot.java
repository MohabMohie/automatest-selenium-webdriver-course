package org.automatest.course.bot;

import io.qameta.allure.Step;
import org.automatest.course.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Selenium Bot Pattern: centralizes deterministic explicit waits (WebDriverWait)
 * and Allure @Step telemetry for all WebElement interactions.
 */
public class ElementBot {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ElementBot(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, ConfigManager.getExplicitWaitDuration());
    }

    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForPresent(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    @Step("Click element [{locator}]")
    public void click(By locator) {
        waitForClickable(locator).click();
    }

    @Step("Type [{text}] into [{locator}]")
    public void type(By locator, String text) {
        waitForVisible(locator).sendKeys(text);
    }

    @Step("Clear and type [{text}] into [{locator}]")
    public void clearAndType(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
        String actual = element.getDomProperty("value");
        if (!text.equals(actual)) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1];"
                    + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                    + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    element,
                    text
            );
        }
    }

    @Step("Select option with visible text [{visibleText}] in [{locator}]")
    public void selectByVisibleText(By locator, String visibleText) {
        WebElement selectEl = waitForVisible(locator);
        new Select(selectEl).selectByVisibleText(visibleText);
    }

    @Step("Select option with value [{value}] in [{locator}]")
    public void selectByValue(By locator, String value) {
        WebElement selectEl = waitForVisible(locator);
        new Select(selectEl).selectByValue(value);
    }

    @Step("Scroll smoothly to element [{locator}]")
    public WebElement scrollToElement(By locator) {
        WebElement element = waitForPresent(locator);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});",
                element
        );
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    @Step("Read visible text from [{locator}]")
    public String getText(By locator) {
        return waitForVisible(locator).getText().trim();
    }

    @Step("Read attribute [{attribute}] from [{locator}]")
    public String getAttribute(By locator, String attribute) {
        WebElement element = waitForPresent(locator);
        if ("value".equalsIgnoreCase(attribute)) {
            String domProp = element.getDomProperty("value");
            if (domProp != null) {
                return domProp;
            }
        }
        return element.getAttribute(attribute);
    }

    @Step("Check whether [{locator}] is displayed")
    public boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    @Step("Wait until [{locator}] disappears")
    public boolean waitForInvisibility(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    @Step("Count elements matching [{locator}]")
    public int countElements(By locator) {
        return driver.findElements(locator).size();
    }

    @Step("Trigger JS click fallback on [{locator}]")
    public void jsClick(By locator) {
        WebElement element = waitForPresent(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public boolean isDisplayedNow(By locator) {
        var matches = driver.findElements(locator);
        return !matches.isEmpty() && matches.get(0).isDisplayed();
    }
}
