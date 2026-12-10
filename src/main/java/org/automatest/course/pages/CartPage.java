package org.automatest.course.pages;

import io.qameta.allure.Step;
import org.automatest.course.testdata.ShippingInfo;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Fluent Page Object for Shopping Cart and Shipping Checkout (#cart-section).
 */
public class CartPage extends BasePage {

    private static final By CART_SECTION = By.id("cart-section");
    private static final By EMPTY_CART_MSG = By.id("empty-cart-msg");
    private static final By CART_ITEMS = By.cssSelector("#cart-section .cart-item");
    private static final By CART_TOTAL = By.id("cart-total");

    private static final By FULL_NAME_INPUT = By.id("full-name");
    private static final By STREET_ADDRESS_INPUT = By.id("street-address");
    private static final By CITY_INPUT = By.id("city");
    private static final By COUNTRY_INPUT = By.id("country");
    private static final By PLACE_ORDER_BTN = By.id("place-order-btn");

    public CartPage(WebDriver driver) {
        super(driver);
        elementBot.waitForVisible(CART_SECTION);
    }

    @Step("Increment quantity for cart item [{slug}]")
    public CartPage incrementQuantity(String slug) {
        By incButton = By.cssSelector("[data-testid='qty-inc-" + slug + "']");
        int before = getItemQuantity(slug);
        elementBot.scrollToElement(incButton);
        elementBot.click(incButton);
        if (getItemQuantity(slug) == before) {
            elementBot.jsClick(incButton);
        }
        return this;
    }

    @Step("Decrement quantity for cart item [{slug}]")
    public CartPage decrementQuantity(String slug) {
        By decButton = By.cssSelector("[data-testid='qty-dec-" + slug + "']");
        int before = getItemQuantity(slug);
        elementBot.scrollToElement(decButton);
        elementBot.click(decButton);
        if (before > 1 && isItemPresent(slug) && getItemQuantity(slug) == before) {
            elementBot.jsClick(decButton);
        }
        return this;
    }

    @Step("Remove item [{slug}] from cart")
    public CartPage removeItem(String slug) {
        By removeButton = By.cssSelector("[data-testid='remove-item-" + slug + "']");
        elementBot.scrollToElement(removeButton);
        elementBot.click(removeButton);
        if (isItemPresent(slug)) {
            elementBot.jsClick(removeButton);
        }
        return this;
    }

    @Step("Fill shipping address for [{shipping.fullName}]")
    public CartPage fillShippingAddress(ShippingInfo shipping) {
        elementBot.clearAndType(FULL_NAME_INPUT, shipping.fullName());
        elementBot.clearAndType(STREET_ADDRESS_INPUT, shipping.streetAddress());
        elementBot.clearAndType(CITY_INPUT, shipping.city());
        if ("select".equalsIgnoreCase(elementBot.waitForVisible(COUNTRY_INPUT).getTagName())) {
            elementBot.selectByVisibleText(COUNTRY_INPUT, shipping.country());
        } else {
            elementBot.clearAndType(COUNTRY_INPUT, shipping.country());
        }
        return this;
    }

    @Step("Confirm and place order")
    public OrderConfirmationPage confirmOrder() {
        elementBot.scrollToElement(PLACE_ORDER_BTN);
        elementBot.click(PLACE_ORDER_BTN);
        if (!elementBot.isDisplayedNow(By.id("order-confirmation"))) {
            elementBot.jsClick(PLACE_ORDER_BTN);
        }
        return new OrderConfirmationPage(driver);
    }

    public int getItemQuantity(String slug) {
        String text = elementBot.getText(By.cssSelector("[data-testid='cart-qty-" + slug + "']"));
        return Integer.parseInt(text.trim());
    }

    public int getCartLineItemCount() {
        return elementBot.countElements(CART_ITEMS);
    }

    public String getCartTotalText() {
        return elementBot.getText(CART_TOTAL);
    }

    public String getEmptyCartMessage() {
        return elementBot.getText(EMPTY_CART_MSG);
    }

    public boolean isItemPresent(String slug) {
        return elementBot.countElements(By.cssSelector("[data-testid='cart-item-" + slug + "']")) > 0;
    }

    public ShippingInfo getPrefilledShippingInfo() {
        return new ShippingInfo(
                elementBot.getAttribute(FULL_NAME_INPUT, "value"),
                elementBot.getAttribute(STREET_ADDRESS_INPUT, "value"),
                elementBot.getAttribute(CITY_INPUT, "value"),
                elementBot.getAttribute(COUNTRY_INPUT, "value")
        );
    }
}
