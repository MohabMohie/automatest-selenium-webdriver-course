package org.automatest.course.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Fluent Page Object for Order Confirmation screen (#order-confirmation).
 */
public class OrderConfirmationPage extends BasePage {

    private static final By CONFIRMATION_SECTION = By.id("order-confirmation");
    private static final By ORDER_ID = By.id("order-id");
    private static final By ORDER_STATUS = By.id("order-status");
    private static final By ORDER_TOTAL = By.id("order-total");
    private static final By VIEW_ORDERS_BTN = By.id("view-orders-btn");

    public OrderConfirmationPage(WebDriver driver) {
        super(driver);
        elementBot.waitForVisible(CONFIRMATION_SECTION);
    }

    public String getOrderId() {
        return elementBot.getText(ORDER_ID);
    }

    public String getOrderStatus() {
        return elementBot.getText(ORDER_STATUS);
    }

    public String getOrderTotal() {
        return elementBot.getText(ORDER_TOTAL);
    }

    @Step("Open Orders History from confirmation screen")
    public OrdersHistoryPage openOrdersHistory() {
        elementBot.scrollToElement(VIEW_ORDERS_BTN);
        elementBot.click(VIEW_ORDERS_BTN);
        if (!elementBot.isDisplayedNow(By.id("orders-section"))) {
            elementBot.jsClick(VIEW_ORDERS_BTN);
        }
        return new OrdersHistoryPage(driver);
    }
}
