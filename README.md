# Automatest Flagship Course: Pure Selenium WebDriver 4 + Java 25 LTS + JUnit 6

Production-grade reference architecture for the **Automatest Flagship Pure Selenium WebDriver Course** — engineered from first principles using **100% pure W3C Selenium WebDriver 4.54**, **Java 25 LTS**, **JUnit 6.1**, **Allure 3 (`--single-file`)**, **Docker Selenium Grid 4**, and a **3-OS GitHub Actions Matrix** (Linux Grid, Windows Native Edge, and macOS Native Safari).

## Key Architectural Pillars

- **100% Pure Selenium WebDriver 4 (`4.54.0`)**: Native `Selenium Manager`, W3C `Actions`, `RelativeLocator`, `ShadowRoot` (`getShadowRoot()`), `EventFiringDecorator` (`WebDriverListener`), and `RemoteWebDriver` (`LocalFileDetector`).
- **Zero `main()` Entrypoints (`NoMainMethodHygieneTest`)**: Every technical demo and capstone scenario runs through JUnit Jupiter (`@Test` / `@ParameterizedTest`), enforced automatically in CI by static source hygiene tests.
- **Page Object Model + Fluent Design + Selenium Bot Pattern**:
  - `ElementBot` & `BrowserBot` encapsulate deterministic `WebDriverWait` synchronization and Allure `@Step` reporting with zero `Thread.sleep()` and zero implicit waits.
  - Fluent Page Objects (`LoginPage`, `ProductsPage`, `CartPage`, `OrderConfirmationPage`, `OrdersHistoryPage`) model user journeys cleanly while keeping **100% of assertions inside Test classes**.
- **Parallel `ThreadLocal<WebDriver>` Isolation**: Concurrent method and class execution via `junit-platform.properties` with guaranteed `DRIVER.remove()` cleanup and `AllureFailureExtension` (`AfterTestExecutionCallback`) capturing PNG screenshots, DOM HTML, and browser console logs prior to driver teardown.
- **Java 25 Records + Jackson 3 Data-Driven Testing**: External JSON checkout datasets (`checkout-cases.json`) deserialized into immutable Java `record` models (`UserAccount`, `ShippingInfo`, `CheckoutTestCase`).

## Quick Start

### Prerequisites
- **Java 25 LTS** (Temurin 25 recommended)
- **Apache Maven 3.9+**
- **Automatest Shop Demo (`v1.0.0`)** running locally on `http://localhost:8080` for Capstone tests:

```bash
curl -fsSL -L -o automatest-shop-demo.jar \
  https://github.com/MohabMohie/automatest-shop-demo/releases/download/v1.0.0/automatest-shop-demo.jar
java -jar automatest-shop-demo.jar
```

### Run Test Suites Locally

```bash
# 1. Capstone Smoke Suite (3 parallel Headless Chrome threads)
mvn test -Psmoke -Dbrowser=chrome -Dheadless=true -DthreadCount=3

# 2. Section 1 Official Selenium Demo Suite (selenium.dev/selenium/web)
mvn test -Pofficial-demos -Dbrowser=chrome -Dheadless=true -DthreadCount=2

# 3. Full Regression Suite (Official Demos + Capstone)
mvn test -Pregression -Dbrowser=chrome -Dheadless=true -DthreadCount=3
```

### Generate Single-File Allure 3 HTML Report

```bash
npm install -g allure
allure awesome target/allure-results --single-file -o target/allure-report
```

Open `target/allure-report/index.html` directly in any browser (no local web server required).

### Run Against Docker Compose Selenium Grid 4

```bash
docker compose -f docker-compose.grid.yml up -d
mvn test -Psmoke \
  -Dbrowser=chrome \
  -DexecutionMode=remote \
  -DgridUrl=http://localhost:4444/wd/hub \
  -DbaseUrl=http://demo-app:8080 \
  -Dheadless=true \
  -DthreadCount=3
docker compose -f docker-compose.grid.yml down -v
```

## Course Milestone Tags & Progressive Challenges

- **Lesson Tags**: `lesson-03-maven-junit-setup`, `lesson-04-first-test`, `lesson-14-bidi-storage`, `lesson-20-pom`, `lesson-21-fluent-design`, `lesson-22-bot-pattern`, `lesson-38-threadlocal`, `lesson-49-linux-grid-ci`, `lesson-54-allure-setup`, `lesson-60-final-capstone`
- **Challenge Starter Branches**: `challenge-01-starter` through `challenge-05-starter` (including `challenge-03-starter`'s 7-anti-pattern legacy rescue exercise)
- **Challenge Solution Tags**: `challenge-01-solution` through `challenge-05-solution`
- **Export Lecture ZIPs**: `./scripts/export-lesson-zips.sh`
