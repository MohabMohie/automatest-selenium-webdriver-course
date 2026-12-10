package org.automatest.course.capstone;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.util.stream.Stream;
import org.automatest.course.base.BaseTest;
import org.automatest.course.pages.CartPage;
import org.automatest.course.pages.LoginPage;
import org.automatest.course.pages.OrderConfirmationPage;
import org.automatest.course.pages.OrdersHistoryPage;
import org.automatest.course.pages.ProductsPage;
import org.automatest.course.testdata.CheckoutTestCase;
import org.automatest.course.testdata.JsonDataReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@Epic("Section 2 & 4: Clean Architecture & Flagship Capstone")
@Feature("Negative Authentication, Dynamic Cart Mutations, localStorage Persistence & JSON Data-Driven Tests")
@Tag("smoke")
@Tag("regression")
class CapstoneNegativeAndPersistenceTest extends BaseTest {

    static Stream<CheckoutTestCase> checkoutCasesFromJson() {
        return JsonDataReader.loadCheckoutCases("testdata/checkout-cases.json").stream();
    }

    @Test
    @DisplayName("Negative Login: Display exact error banner on invalid password")
    void shouldRejectInvalidCredentialsWithDeterministicErrorBanner() {
        LoginPage loginPage = new LoginPage(driver())
                .open()
                .loginExpectingError("student@automatest.org", "WrongPassword999!");

        assertAll(
                () -> assertTrue(loginPage.isLoginViewDisplayed()),
                () -> assertEquals("Invalid email or password. Please try again.", loginPage.getErrorMessage())
        );
    }

    @Test
    @DisplayName("Cart Quantity & Removal: Increment quantity (+), remove item, and verify empty cart state")
    void shouldUpdateCartTotalsOnQuantityIncrementAndRemoval() {
        CartPage cartPage = new LoginPage(driver())
                .open()
                .loginAs("student@automatest.org", "Selenium2026!")
                .addProductToCart("laptop-stand")
                .addProductToCart("mechanical-keyboard")
                .goToCart()
                .incrementQuantity("laptop-stand");

        int laptopStandQty = cartPage.getItemQuantity("laptop-stand");
        String updatedTotal = cartPage.getCartTotalText();

        cartPage.removeItem("mechanical-keyboard");
        boolean keyboardStillPresent = cartPage.isItemPresent("mechanical-keyboard");
        String singleLineTotal = cartPage.getCartTotalText();

        cartPage.removeItem("laptop-stand");
        String emptyMsg = cartPage.getEmptyCartMessage();

        assertAll(
                () -> assertEquals(2, laptopStandQty),
                () -> assertTrue(updatedTotal.contains("$267.00"),
                        "Expected 2x $59 + 1x $149 = $267.00, got: " + updatedTotal),
                () -> assertFalse(keyboardStillPresent, "Removed mechanical-keyboard should not remain in cart"),
                () -> assertTrue(singleLineTotal.contains("$118.00"),
                        "Expected 2x $59 = $118.00, got: " + singleLineTotal),
                () -> assertEquals("Your cart is empty.", emptyMsg)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("checkoutCasesFromJson")
    @DisplayName("JSON Data-Driven Checkout + localStorage automatest_orders Persistence Across Browser Refresh")
    void shouldExecuteDataDrivenCheckoutAndPersistAcrossRefresh(CheckoutTestCase testCase) {
        ProductsPage productsPage = new LoginPage(driver())
                .open()
                .loginAs(testCase.account().email(), testCase.account().password());

        String actualDisplayName = productsPage.getLoggedInUserBadge();
        for (String slug : testCase.productSlugs()) {
            productsPage.addProductToCart(slug);
        }

        CartPage cartPage = productsPage.goToCart();
        int badgeBeforeOrder = cartPage.getCartBadgeCount();
        String cartTotal = cartPage.getCartTotalText();

        OrderConfirmationPage confirmation = cartPage
                .fillShippingAddress(testCase.shipping())
                .confirmOrder();

        String orderId = confirmation.getOrderId();
        OrdersHistoryPage historyPage = confirmation
                .openOrdersHistory()
                .refreshAndReloadOrders();

        String rawStorageJson = historyPage.getRawOrdersLocalStorage();

        assertAll(
                () -> assertEquals(testCase.account().displayName(), actualDisplayName),
                () -> assertEquals(testCase.expectedItemCount(), badgeBeforeOrder),
                () -> assertTrue(cartTotal.contains(testCase.expectedTotalFormatted()),
                        "Expected total " + testCase.expectedTotalFormatted() + " but got " + cartTotal),
                () -> assertTrue(orderId.startsWith("ORD-")),
                () -> assertNotNull(rawStorageJson, "localStorage 'automatest_orders' must not be null"),
                () -> assertTrue(rawStorageJson.contains(orderId),
                        "localStorage 'automatest_orders' must contain persisted orderId " + orderId),
                () -> assertTrue(historyPage.containsOrderWithId(orderId),
                        "Order row must remain rendered after browser.navigate().refresh()"),
                () -> assertEquals("Confirmed", historyPage.getStatusForOrder(orderId))
        );
    }
}
