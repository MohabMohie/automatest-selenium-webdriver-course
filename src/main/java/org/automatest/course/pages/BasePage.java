package org.automatest.course.pages;

import org.automatest.course.bot.BrowserBot;
import org.automatest.course.bot.ElementBot;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Base Page Object providing shared Bot helpers and top navigation actions.
 * Zero assertions live inside Page Objects; all assertions belong strictly in Test classes.
 */
public abstract class BasePage {

    protected static final By NAV_USER = By.id("nav-user");
    protected static final By NAV_PRODUCTS = By.id("nav-products");
    protected static final By NAV_CART = By.id("nav-cart");
    protected static final By CART_BADGE = By.id("cart-badge");
    protected static final By NAV_ORDERS = By.id("nav-orders");
    protected static final By LOGOUT_BTN = By.id("logout-btn");

    protected final WebDriver driver;
    protected final ElementBot elementBot;
    protected final BrowserBot browserBot;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.elementBot = new ElementBot(driver);
        this.browserBot = new BrowserBot(driver);
    }

    public String getLoggedInUserBadge() {
        return elementBot.getText(NAV_USER);
    }

    public int getCartBadgeCount() {
        String raw = elementBot.getText(CART_BADGE);
        return raw.isBlank() ? 0 : Integer.parseInt(raw.trim());
    }

    public CartPage goToCart() {
        elementBot.scrollToElement(NAV_CART);
        elementBot.click(NAV_CART);
        if (!elementBot.isDisplayedNow(By.id("cart-section"))) {
            elementBot.jsClick(NAV_CART);
        }
        return new CartPage(driver);
    }

    public OrdersHistoryPage goToOrdersHistory() {
        elementBot.scrollToElement(NAV_ORDERS);
        elementBot.click(NAV_ORDERS);
        if (!elementBot.isDisplayedNow(By.id("orders-section"))) {
            elementBot.jsClick(NAV_ORDERS);
        }
        return new OrdersHistoryPage(driver);
    }

    public ProductsPage goToProducts() {
        elementBot.scrollToElement(NAV_PRODUCTS);
        elementBot.click(NAV_PRODUCTS);
        if (!elementBot.isDisplayedNow(By.id("products-section"))) {
            elementBot.jsClick(NAV_PRODUCTS);
        }
        return new ProductsPage(driver);
    }

    public LoginPage logout() {
        elementBot.scrollToElement(LOGOUT_BTN);
        elementBot.click(LOGOUT_BTN);
        if (!elementBot.isDisplayedNow(By.id("login-view"))) {
            elementBot.jsClick(LOGOUT_BTN);
        }
        return new LoginPage(driver);
    }
}
