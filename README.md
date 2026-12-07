# Selenium E2E Suite

A modular, thread-safe UI test automation framework built with **Java 17**, **Selenium 4**, **TestNG**, and **Maven** following the **Page Object Model (POM)** design pattern. Automated end-to-end against **[SauceDemo](https://www.saucedemo.com)**.

---

## Tech Stack
- **Language:** Java 17
- **Browser Automation:** Selenium Java `4.22.0` (with built-in Selenium Manager & optional `RemoteWebDriver` Grid support)
- **Test Runner:** TestNG `7.10.2`
- **Reporting:** Allure Reports (`allure-testng` + `allure-maven` + `@Step` / `@Epic` / `@Feature` / `@Story` + `environment.properties`)
- **Build Tool:** Maven (Surefire `3.2.5`)
- **CI/CD:** GitHub Actions (`.github/workflows/ci.yml`)
- **Logging:** SLF4J Simple

---

## Key Features
- **Thread-Safe Parallel Execution:** Uses `ThreadLocal<WebDriver>` in `DriverFactory` with `try/finally` cleanup and TestNG `parallel="methods"` (`thread-count="2"`).
- **Cross-Browser, Headless & Remote Grid Support:** Supports `chrome`, `edge`, and `firefox`, headless mode (`-Dheadless=true`), and Selenium Grid (`-DremoteUrl=http://host:4444/wd/hub`).
- **Centralized Explicit Waits:** `BasePage` encapsulates `WebDriverWait` (visibility, invisibility, clickability, dropdown selection, URL checks) with `implicitlyWait` set to `0` for deterministic timeouts.
- **Complete Fluent Page Objects:** `LoginPage` → `InventoryPage` ↔ `ProductDetailsPage` → `CartPage` → `CheckoutPage` → `CheckoutOverviewPage` → `CheckoutCompletePage`, annotated with Allure `@Step` descriptions.
- **Automatic Retry Mechanism:** `RetryAnalyzer` + `RetryAnnotationTransformer` automatically retry transient failures (configurable via `-DretryCount=1`).
- **Centralized Test Data & Groups:** `TestData` removes hardcoded magic strings from tests; TestNG groups (`smoke`, `regression`, `negative`) support targeted runs (`-Dgroups=smoke`).
- **Automatic Failure Screenshots & Allure Reporting:** `TestListener` (`ITestListener`, `ISuiteListener`) cleans previous `target/allure-results/` and `target/screenshots/` on suite start, writes `environment.properties`, logs lifecycle events, and attaches failure URLs and PNG screenshots to Allure.

---

## Automated Scenarios
- **Login (`LoginTest`):** Valid login, locked-out/invalid/empty-username/empty-password validation (`@DataProvider`), and sidebar logout.
- **Inventory & Details (`InventoryTest`):** All 4 sort options (`Price low-high`, `Price high-low`, `Name A-Z`, `Name Z-A` via `@DataProvider`), plus `ProductDetailsPage` verification and add-to-cart flow.
- **Cart (`CartTest`):** Adding multiple products, verifying cart badge count, removing an item, and `Continue Shopping` cart persistence.
- **Checkout (`CheckoutTest`):** Full E2E order placement verifying `CheckoutOverviewPage` item list and `subtotal + tax = total`, `CheckoutCompletePage` confirmation + `Back Home`, and missing customer field validation (`@DataProvider` for First Name, Last Name, Postal Code).

---

## Project Structure
```text
├── .github/workflows/ci.yml
├── pom.xml
├── testng.xml
└── src
    ├── main/java/org/example
    │   ├── factory/
    │   │   └── DriverFactory.java          # ThreadLocal WebDriver, local & RemoteWebDriver setup
    │   ├── pages/
    │   │   ├── BasePage.java               # Explicit waits, shared helpers & slug builder
    │   │   ├── LoginPage.java              # Login page locators & fluent actions
    │   │   ├── InventoryPage.java          # Product catalog, SortOption enum, cart badge & menu
    │   │   ├── ProductDetailsPage.java     # Individual product view & cart actions
    │   │   ├── CartPage.java               # Cart verification, removal & checkout navigation
    │   │   ├── CheckoutPage.java           # Checkout step one (customer info & validation)
    │   │   ├── CheckoutOverviewPage.java   # Checkout step two (items, subtotal, tax, total)
    │   │   └── CheckoutCompletePage.java   # Order confirmation & back home
    │   └── utils/
    │       ├── ConfigReader.java           # Properties loader with -D system overrides
    │       └── ScreenshotUtils.java        # Failure screenshot capture to target/screenshots/
    └── test
        ├── java/org/example
        │   ├── base/
        │   │   └── BaseTest.java           # @BeforeMethod / @AfterMethod lifecycle
        │   ├── listeners/
        │   │   ├── RetryAnalyzer.java              # Configurable test retry analyzer
        │   │   ├── RetryAnnotationTransformer.java # Global retry wiring
        │   │   └── TestListener.java               # Logging, Allure environment & failure screenshots
        │   ├── testdata/
        │   │   └── TestData.java           # Centralized test credentials, products & customer data
        │   └── tests/
        │       ├── LoginTest.java          # Auth & logout scenarios
        │       ├── InventoryTest.java      # Sorting & product details scenarios
        │       ├── CartTest.java           # Cart add/remove & continue shopping scenarios
        │       └── CheckoutTest.java       # E2E checkout, price math & validation scenarios
        └── resources/
            ├── allure.properties
            └── config.properties           # Default baseUrl, browser, headless, timeouts, retryCount
```

---

## How to Run

### Run Full Suite (`config.properties` defaults)
```bash
mvn test
```

### Run Headless, Override Browser, or Filter by Group
```bash
# Chrome headless
mvn test -Dbrowser=chrome -Dheadless=true

# Run only smoke tests
mvn test -Dgroups=smoke -Dheadless=true

# Edge headless with 2 retries
mvn test -Dbrowser=edge -Dheadless=true -DretryCount=2

# Selenium Grid remote execution
mvn test -Dbrowser=chrome -Dheadless=true -DremoteUrl=http://localhost:4444/wd/hub
```

### Generate & View Allure Report
```bash
# Generate static HTML report in target/allure-report/
mvn allure:report

# Generate and open interactive report in your browser
mvn allure:serve
```
