# Challenge 02: Dynamic Synchronization, IFrames & Open Shadow DOM

## Your Mission
1. Automate `dynamic.html`, `iframes.html`, and `shadowRootPage.html` using **zero** hard thread pauses and **zero** implicit waits.
2. Combine `WebDriverWait` (`ExpectedConditions`) with a custom `FluentWait<WebDriver>` polling interval.
3. Pierce `<custom-checkbox-element>` via `getShadowRoot()` and assert checkbox selection state.
4. Compare your implementation against tag `challenge-02-solution`.
