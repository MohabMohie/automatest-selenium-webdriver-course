# Challenge 04: Parallel `ThreadLocal<WebDriver>` & Jackson 3 Record Data-Driven Suite

## Your Mission
1. Add a third persona/cart permutation to `src/test/resources/testdata/checkout-cases.json`.
2. Drive a `@ParameterizedTest` `@MethodSource` using immutable Java 25 `record` models (`CheckoutTestCase`, `UserAccount`, `ShippingInfo`).
3. Execute with `-DthreadCount=3` and confirm zero cross-thread state contamination and persistent `localStorage` (`automatest_orders`) across `driver.navigate().refresh()`.
4. Compare your implementation against tag `challenge-04-solution`.
