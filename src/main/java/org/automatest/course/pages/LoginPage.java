package org.automatest.course.pages;

import io.qameta.allure.Step;
import org.automatest.course.config.ConfigManager;
import org.openqa.selenium.By;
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

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Automatest Shop Demo login page")
    public LoginPage open() {
        browserBot.navigateTo(ConfigManager.getBaseUrl());
        elementBot.waitForVisible(LOGIN_VIEW);
        return this;
    }

    @Step("Sign in with valid credentials as [{email}]")
    public ProductsPage loginAs(String email, String password) {
        elementBot.clearAndType(USERNAME_INPUT, email);
        elementBot.clearAndType(PASSWORD_INPUT, password);
        elementBot.click(LOGIN_BUTTON);
        return new ProductsPage(driver).waitUntilLoaded();
    }

    @Step("Attempt sign in expecting error as [{email}]")
    public LoginPage loginExpectingError(String email, String password) {
        elementBot.clearAndType(USERNAME_INPUT, email);
        elementBot.clearAndType(PASSWORD_INPUT, password);
        elementBot.click(LOGIN_BUTTON);
        elementBot.waitForVisible(LOGIN_ERROR_BANNER);
        return this;
    }

    public String getErrorMessage() {
        return elementBot.getText(LOGIN_ERROR_BANNER);
    }

    public boolean isLoginViewDisplayed() {
        return elementBot.isDisplayed(LOGIN_VIEW);
    }
}
