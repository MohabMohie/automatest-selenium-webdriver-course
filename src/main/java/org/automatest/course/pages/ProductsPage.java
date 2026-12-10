package org.automatest.course.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Fluent Page Object for Automatest Shop Demo Product Catalog (#products-section).
 */
public class ProductsPage extends BasePage {

    private static final By PRODUCTS_SECTION = By.id("products-section");
    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By CATEGORY_FILTER = By.id("category-filter");
    private static final By PRODUCT_CARDS = By.cssSelector("#product-grid [data-testid^='product-card-']");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public ProductsPage waitUntilLoaded() {
        elementBot.waitForVisible(PRODUCTS_SECTION);
        return this;
    }

    @Step("Scroll vertically to product card [{slug}]")
    public ProductsPage scrollToProduct(String slug) {
        elementBot.scrollToElement(productCardLocator(slug));
        return this;
    }

    @Step("Add product [{slug}] to cart")
    public ProductsPage addProductToCart(String slug) {
        By addButton = addButtonLocator(slug);
        int before = getCartBadgeCount();
        elementBot.scrollToElement(addButton);
        elementBot.click(addButton);
        if (getCartBadgeCount() == before) {
            elementBot.jsClick(addButton);
        }
        return this;
    }

    @Step("Filter catalog by category [{categoryValue}]")
    public ProductsPage filterByCategory(String categoryValue) {
        elementBot.selectByValue(CATEGORY_FILTER, categoryValue);
        return this;
    }

    @Step("Search catalog for [{query}]")
    public ProductsPage searchFor(String query) {
        elementBot.clearAndType(SEARCH_INPUT, query);
        return this;
    }

    public boolean isProductCardDisplayed(String slug) {
        return elementBot.isDisplayed(productCardLocator(slug));
    }

    public int getVisibleProductCount() {
        return (int) driver.findElements(PRODUCT_CARDS).stream()
                .filter(el -> el.isDisplayed())
                .count();
    }

    public long getScrollOffsetY() {
        return browserBot.getVerticalScrollOffset();
    }

    private static By productCardLocator(String slug) {
        return By.cssSelector("[data-testid='product-card-" + slug + "']");
    }

    private static By addButtonLocator(String slug) {
        return By.id("add-" + slug);
    }
}
