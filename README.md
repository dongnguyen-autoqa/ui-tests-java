# Sauce Demo UI tests (Java)

[![UI tests](https://github.com/dongnguyen-autoqa/ui-tests-java/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/dongnguyen-autoqa/ui-tests-java/actions/workflows/ui-tests.yml)

UI test automation for [saucedemo.com](https://www.saucedemo.com), a public demo shop made for practicing test automation.
Built with **Java 21, Selenium 4, TestNG and the Page Object Model**, reported with **Allure**, and run by **GitHub Actions** on pushes to `main`, on pull requests, weekly and on demand.

## Tech stack

| Area | Tool |
|---|---|
| Language | Java 21 |
| Browser automation | Selenium WebDriver 4 (Selenium Manager handles drivers) |
| Test framework | TestNG (groups, DataProvider, parallel runs) |
| Build | Maven, through the Maven Wrapper (no local Maven install needed) |
| Reporting | Allure, with a screenshot attached to every failed test |
| CI | GitHub Actions, headless Chrome |

## Project structure

```
src/test/java/com/dongnguyen/saucedemo/
  config/Config.java          settings from config.properties, overridable with -Dkey=value
  driver/DriverFactory.java   one WebDriver per thread (ThreadLocal); Chrome, Edge or Firefox
  pages/                      Page Objects: locators and actions, no assertions
    BasePage.java             explicit waits and shared helpers
    LoginPage.java, ProductsPage.java, CartPage.java
    CheckoutInfoPage.java, CheckoutOverviewPage.java, CheckoutCompletePage.java
    Money.java                reads "$29.99" style amounts as BigDecimal
  model/                      SortOption (enum), Customer (record)
  tests/                      test classes: assertions only, no locators
    BaseTest.java             fresh browser per test, screenshot on failure
    LoginTests.java, ProductSortTests.java, CartTests.java, CheckoutTests.java
src/test/resources/
  config.properties           base URL, browser, headless, timeout, demo accounts
  suites/regression.xml       all tests, 3 parallel threads
  suites/smoke.xml            tests in the "smoke" group
```

## Test coverage

24 tests across 4 features.

| Feature | Test | Technique |
|---|---|---|
| Login | Standard user logs in and sees the 6 products | Happy path (smoke) |
| Login | Empty username, empty password, wrong password, unknown user, locked account each show the right error and stay on the login page | Equivalence partitioning, data-driven |
| Login | A deliberately slow login (`performance_glitch_user`, about 5 s) completes; this one page load gets a 20 s wait instead of the default 10 s | Explicit waits under delay |
| Login (session) | Opening `/inventory.html` without logging in is refused; after logout it is refused again | Access control |
| Sorting | Default sort is Name (A to Z) | Default state |
| Sorting | Name A-Z / Z-A and price low-high / high-low order the list correctly | Data-driven; the expected order is computed from the page data, not hard-coded |
| Cart | Added products appear on the badge and in the cart | Happy path (smoke) |
| Cart | A product whose name has special characters can be added | Edge case |
| Cart | Remove from the products page, remove the last item in the cart, cart keeps items across pages | State transitions |
| Checkout | Complete an order end to end, cart is empty afterwards | End-to-end (smoke) |
| Checkout | Item total = sum of prices, tax = 8% of the item total, total = item total + tax; overview prices match the products page | Calculation check with `BigDecimal` |
| Checkout | Missing first name, last name or postal code each block checkout with their own error | Equivalence partitioning, data-driven |

### Do the tests catch real bugs?

Sauce Demo ships a `problem_user` account with deliberate defects. Running the whole suite as that user:

```bash
./mvnw test -Duser.standard=problem_user
```

fails **9 of 24 tests**, each on a real defect:

| Defect of `problem_user` | Failing tests |
|---|---|
| Sorting does nothing, the list keeps its order | 3 sorting tests |
| Add / Remove buttons of some products do not work | 2 cart tests |
| The Last Name field cannot be typed in, so checkout always reports a missing last name | 2 missing-info tests, 2 checkout tests |

The same suite passes 24 of 24 with `standard_user`.

## How to run

Requirements: JDK 21 and a browser (Chrome by default). Maven is downloaded by the wrapper.

```bash
./mvnw test                          # regression suite, headless Chrome
./mvnw test -Dsuite=smoke            # smoke suite only
./mvnw test -Dheadless=false         # watch the browser
./mvnw test -Dbrowser=edge           # chrome, edge or firefox
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

### Allure report

```bash
allure serve target/allure-results   # needs the Allure command line tool
```

In CI, the Allure results and Surefire reports are uploaded as build artifacts on every run.

## Design decisions

- **Page Object Model.** Pages hold locators and actions; tests hold only assertions, so a UI change is fixed in one place.
- **Stable locators.** Elements are found by their `data-test` attributes, not by CSS classes or XPath that break with styling changes.
- **Explicit waits only.** `WebDriverWait` with expected conditions, never `Thread.sleep`. Every page object waits in its constructor until its page is really shown, and state checks after a click (cart badge, Add/Remove button, cart list) wait for the expected state, so a test never reads the previous page by mistake.
- **Isolated tests.** Each test opens its own browser, so tests run in parallel and in any order. Test methods and data-driven rows share one pool of 3 threads (TestNG's default is a separate pool of 10 per data provider), so at most about 6 browsers run at once on a small CI runner.
- **Fluent page methods.** `loginAs` returns the next page (`ProductsPage`); `attemptLogin` stays on `LoginPage` for negative cases.
- **Money as `BigDecimal`.** Prices and totals are compared exactly; `double` would make 29.99 + 49.99 a rounding problem.
- **Tests that can fail.** Verified that the suite catches real defects: 9 of 24 fail as `problem_user` (see above), each with a clear message and a screenshot.
- **Chrome pop-up handled.** The demo password is on public breach lists, so Chrome's password-leak warning is turned off in the driver options; otherwise it can cover the page.
