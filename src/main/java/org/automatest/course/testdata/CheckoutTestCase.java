package org.automatest.course.testdata;

import java.util.List;

public record CheckoutTestCase(
        String caseId,
        String description,
        UserAccount account,
        List<String> productSlugs,
        ShippingInfo shipping,
        int expectedItemCount,
        String expectedTotalFormatted
) {
    @Override
    public String toString() {
        return caseId + " - " + description;
    }
}
