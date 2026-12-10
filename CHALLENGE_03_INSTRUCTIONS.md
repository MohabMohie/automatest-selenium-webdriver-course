# Challenge 03: Rescue the 7-Anti-Pattern Legacy Checkout Test

## Your Mission
Open `src/test/java/org/automatest/course/challenges/LegacyBrokenCheckoutChallenge.java` and eliminate all **7 classic Selenium anti-patterns**:

1. **Non-Thread-Safe Static `WebDriver` Field**: Replace with `BaseTest` + `DriverFactory` (`ThreadLocal<WebDriver>`).
2. **Mixed Implicit & Explicit Waits**: Remove `implicitlyWait` completely; rely strictly on `ElementBot` / `WebDriverWait`.
3. **Brittle Timing Assumptions**: Replace ad-hoc loops/waits with deterministic `ExpectedConditions` inside `ElementBot`.
4. **Fragile Positional XPaths (`/html/body/...`)**: Refactor to stable `id` and `data-testid` locators encapsulated in Page Objects.
5. **Raw `driver.findElement` Spaghetti in Test Body**: Delegate UI interactions to `LoginPage`, `ProductsPage`, `CartPage`, `OrderConfirmationPage`, and `OrdersHistoryPage`.
6. **Scattered Single-Line Assertions Without Context**: Group business assertions cleanly inside JUnit `assertAll(...)` in the Test class (never inside Page Objects!).
7. **Missing Teardown Leak Protection**: Ensure `@AfterEach` guarantees `driver.quit()` + `ThreadLocal.remove()` even on failure, then remove `@Disabled` and run `mvn test -Psmoke`!

Compare your rescued architecture against tag `challenge-03-solution`.
