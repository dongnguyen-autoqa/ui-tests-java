# Sauce Demo UI tests (Java)

[![UI tests](https://github.com/dongnguyen-autoqa/ui-tests-java/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/dongnguyen-autoqa/ui-tests-java/actions/workflows/ui-tests.yml)

UI test automation for [saucedemo.com](https://www.saucedemo.com), a public demo shop made for practicing test automation.
Built with **Java 21, Selenium 4, TestNG and the Page Object Model**, reported with **Allure**, and run on every push by **GitHub Actions**.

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
    LoginPage.java
    ProductsPage.java
  tests/                      test classes: assertions only, no locators
    BaseTest.java             fresh browser per test, screenshot on failure
    LoginTests.java
src/test/resources/
  config.properties           base URL, browser, headless, timeout, demo accounts
  suites/regression.xml       all tests, 3 parallel threads
  suites/smoke.xml            tests in the "smoke" group
```

## Test coverage

| Feature | Test | Technique |
|---|---|---|
| Login | Standard user logs in and sees the 6 products | Happy path (smoke) |
| Login | Empty username, empty password, wrong password, unknown user, locked account each show the right error and stay on the login page | Equivalence partitioning, data-driven (DataProvider) |

More features (product sorting, cart, checkout) are in progress.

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
- **Explicit waits only.** `WebDriverWait` with expected conditions, never `Thread.sleep`.
- **Isolated tests.** Each test opens its own browser, so tests run in parallel and in any order.
- **Fluent page methods.** `loginAs` returns the next page (`ProductsPage`); `attemptLogin` stays on `LoginPage` for negative cases.
- **Tests that can fail.** Each assertion was checked by breaking its input on purpose and confirming the test fails with a clear message.
- **Chrome pop-up handled.** The demo password is on public breach lists, so Chrome's password-leak warning is turned off in the driver options; otherwise it can cover the page.
