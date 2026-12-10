package org.automatest.course.pages;

import io.qameta.allure.Step;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Fluent Page Object for Orders History (#orders-section, backed by localStorage "automatest_orders").
 */
public class OrdersHistoryPage extends BasePage {

    private static final By ORDERS_SECTION = By.id("orders-section");
    private static final By ORDER_ROWS = By.cssSelector("#orders-section .order-row");
    private static final By ROW_ID = By.cssSelector(".order-row-id");
    private static final By ROW_STATUS = By.cssSelector(".order-row-status");
    private static final By ROW_TOTAL = By.cssSelector(".order-row-total");

    public OrdersHistoryPage(WebDriver driver) {
        super(driver);
        elementBot.waitForVisible(ORDERS_SECTION);
    }

    public int getOrderRowCount() {
        return elementBot.countElements(ORDER_ROWS);
    }

    public boolean containsOrderWithId(String expectedOrderId) {
        List<WebElement> rows = driver.findElements(ORDER_ROWS);
        return rows.stream()
                .map(row -> row.findElement(ROW_ID).getText().trim())
                .anyMatch(expectedOrderId::equals);
    }

    public String getStatusForOrder(String orderId) {
        return findRow(orderId).findElement(ROW_STATUS).getText().trim();
    }

    public String getTotalForOrder(String orderId) {
        return findRow(orderId).findElement(ROW_TOTAL).getText().trim();
    }

    public String getRawOrdersLocalStorage() {
        return browserBot.getLocalStorageItem("automatest_orders");
    }

    @Step("Refresh browser on Orders History page to verify persistence")
    public OrdersHistoryPage refreshAndReloadOrders() {
        browserBot.refresh();
        if (!elementBot.isDisplayedNow(ORDERS_SECTION)) {
            elementBot.click(NAV_ORDERS);
            elementBot.waitForVisible(ORDERS_SECTION);
        }
        return this;
    }

    private WebElement findRow(String orderId) {
        return driver.findElements(ORDER_ROWS).stream()
                .filter(r -> orderId.equals(r.findElement(ROW_ID).getText().trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Order row not found for ID: " + orderId));
    }
}
