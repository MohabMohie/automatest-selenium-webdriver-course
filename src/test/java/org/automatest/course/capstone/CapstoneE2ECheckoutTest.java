package org.automatest.course.capstone;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.automatest.course.base.BaseTest;
import org.automatest.course.pages.CartPage;
import org.automatest.course.pages.LoginPage;
import org.automatest.course.pages.OrderConfirmationPage;
import org.automatest.course.pages.OrdersHistoryPage;
import org.automatest.course.pages.ProductsPage;
import org.automatest.course.testdata.ShippingInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Section 2 & 4: Clean Architecture & Flagship Capstone")
@Feature("End-to-End Authenticated Catalog Scroll, Cart & Order History Flow")
@Tag("smoke")
@Tag("regression")
class CapstoneE2ECheckoutTest extends BaseTest {

    @Test
    @DisplayName("Capstone E2E: Login, scroll to item #12 ergonomic-footrest, checkout 2 items ($218.00), and verify Orders History")
    void shouldCompleteEndToEndCheckoutAndPersistOrderInHistory() {
        ProductsPage productsPage = new LoginPage(driver())
                .open()
                .loginAs("student@automatest.org", "Selenium2026!")
                .scrollToProduct("ergonomic-footrest");

        boolean footrestVisible = productsPage.isProductCardDisplayed("ergonomic-footrest");
        String userBadge = productsPage.getLoggedInUserBadge();

        CartPage cartPage = productsPage
                .addProductToCart("mechanical-keyboard")
                .addProductToCart("ergonomic-footrest")
                .goToCart();

        int badgeCount = cartPage.getCartBadgeCount();
        String cartTotalText = cartPage.getCartTotalText();
        ShippingInfo prefilledShipping = cartPage.getPrefilledShippingInfo();

        OrderConfirmationPage confirmationPage = cartPage.confirmOrder();
        String orderId = confirmationPage.getOrderId();
        String orderStatus = confirmationPage.getOrderStatus();
        String confirmationTotal = confirmationPage.getOrderTotal();

        OrdersHistoryPage historyPage = confirmationPage.openOrdersHistory();

        assertAll(
                () -> assertEquals("Automatest Student", userBadge),
                () -> assertTrue(footrestVisible, "Item #12 ergonomic-footrest should be scrolled into view"),
                () -> assertEquals(2, badgeCount, "Cart badge should display 2 items"),
                () -> assertTrue(cartTotalText.contains("$218.00"),
                        "Expected cart total to contain $218.00 but was: " + cartTotalText),
                () -> assertEquals("Automatest Student", prefilledShipping.fullName()),
                () -> assertEquals("Sheikh Zayed Tech Park, Building 4", prefilledShipping.streetAddress()),
                () -> assertEquals("Giza", prefilledShipping.city()),
                () -> assertEquals("Egypt", prefilledShipping.country()),
                () -> assertTrue(orderId.startsWith("ORD-"),
                        "Expected order ID starting with ORD- but was: " + orderId),
                () -> assertEquals("Confirmed", orderStatus),
                () -> assertTrue(confirmationTotal.contains("$218.00"),
                        "Expected confirmation total to contain $218.00 but was: " + confirmationTotal),
                () -> assertTrue(historyPage.containsOrderWithId(orderId),
                        "Orders history should contain persisted order row for " + orderId),
                () -> assertEquals("Confirmed", historyPage.getStatusForOrder(orderId))
        );
    }
}
