package org.automatest.course.bot;

import io.qameta.allure.Step;
import org.automatest.course.config.ConfigManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Selenium Bot Pattern for browser-level navigation, page synchronization,
 * and HTML5 Web Storage (localStorage) operations.
 */
public class BrowserBot {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public BrowserBot(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, ConfigManager.getExplicitWaitDuration());
    }

    @Step("Navigate to [{url}]")
    public void navigateTo(String url) {
        driver.get(url);
        waitForDocumentReady();
    }

    @Step("Refresh current page")
    public void refresh() {
        driver.navigate().refresh();
        waitForDocumentReady();
    }

    @Step("Read current browser URL")
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    @Step("Read page title")
    public String getTitle() {
        return driver.getTitle();
    }

    @Step("Wait for URL to contain [{fragment}]")
    public boolean waitForUrlContains(String fragment) {
        return wait.until(ExpectedConditions.urlContains(fragment));
    }

    @Step("Read localStorage key [{key}]")
    public String getLocalStorageItem(String key) {
        Object val = ((JavascriptExecutor) driver).executeScript(
                "return window.localStorage.getItem(arguments[0]);", key);
        return val == null ? null : val.toString();
    }

    @Step("Set localStorage key [{key}]")
    public void setLocalStorageItem(String key, String value) {
        ((JavascriptExecutor) driver).executeScript(
                "window.localStorage.setItem(arguments[0], arguments[1]);", key, value);
    }

    @Step("Clear browser localStorage")
    public void clearLocalStorage() {
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear();");
    }

    @Step("Read current vertical scroll offset (window.scrollY)")
    public long getVerticalScrollOffset() {
        Object res = ((JavascriptExecutor) driver).executeScript("return Math.round(window.scrollY || window.pageYOffset || 0);");
        return res instanceof Number num ? num.longValue() : 0L;
    }

    private void waitForDocumentReady() {
        wait.until(d -> "complete".equals(
                ((JavascriptExecutor) d).executeScript("return document.readyState")));
    }
}
