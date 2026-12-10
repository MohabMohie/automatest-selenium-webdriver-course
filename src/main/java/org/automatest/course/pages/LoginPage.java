package org.automatest.course.pages;

import io.qameta.allure.Step;
import org.automatest.course.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

/**
 * Fluent Page Object for Automatest Shop Demo Login view (#login-view).
 */
public class LoginPage extends BasePage {

    private static final By LOGIN_VIEW = By.id("login-view");
    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-btn");
    private static final By LOGIN_ERROR_BANNER = By.id("login-error");
    private static final By PRODUCTS_SECTION = By.id("products-section");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Automatest Shop Demo login page")
    public LoginPage open() {
        browserBot.navigateTo(ConfigManager.getBaseUrl());
        if (!driver.findElements(PRODUCTS_SECTION).isEmpty()
                && driver.findElement(PRODUCTS_SECTION).isDisplayed()) {
            browserBot.clearLocalStorage();
            browserBot.refresh();
        }
        elementBot.waitForVisible(LOGIN_VIEW);
        return this;
    }

    @Step("Sign in with valid credentials as [{email}]")
    public ProductsPage loginAs(String email, String password) {
        elementBot.clearAndType(USERNAME_INPUT, email);
        elementBot.clearAndType(PASSWORD_INPUT, password);
        submitLoginForm();
        return new ProductsPage(driver).waitUntilLoaded();
    }

    @Step("Attempt sign in expecting error as [{email}]")
    public LoginPage loginExpectingError(String email, String password) {
        elementBot.clearAndType(USERNAME_INPUT, email);
        elementBot.clearAndType(PASSWORD_INPUT, password);
        submitLoginForm();
        elementBot.waitForVisible(LOGIN_ERROR_BANNER);
        return this;
    }

    private void submitLoginForm() {
        elementBot.scrollToElement(LOGIN_BUTTON);
        elementBot.click(LOGIN_BUTTON);
        // On macOS Safari, native Keychain AutoFill popover can consume the first pointer click;
        // dispatch W3C Keys.ENTER (or second click) so the JS 'submit' listener always fires.
        if (isStillAwaitingSubmission()) {
            driver.findElement(PASSWORD_INPUT).sendKeys(Keys.ENTER);
        }
        if (isStillAwaitingSubmission()) {
            elementBot.click(LOGIN_BUTTON);
        }
    }

    private boolean isStillAwaitingSubmission() {
        boolean stillOnLogin = !driver.findElements(LOGIN_VIEW).isEmpty()
                && driver.findElement(LOGIN_VIEW).isDisplayed();
        boolean errorShown = !driver.findElements(LOGIN_ERROR_BANNER).isEmpty()
                && driver.findElement(LOGIN_ERROR_BANNER).isDisplayed();
        return stillOnLogin && !errorShown;
    }

    public String getErrorMessage() {
        return elementBot.getText(LOGIN_ERROR_BANNER);
    }

    public boolean isLoginViewDisplayed() {
        return elementBot.isDisplayed(LOGIN_VIEW);
    }
}
