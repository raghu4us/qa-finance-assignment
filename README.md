# QA Take-Home Assignment: Test Design & Automation

## App under test
**Spliit** — https://spliit.app (open-source group expense-splitting web application, similar to Splitwise).

I chose Spliit because it models a real finance workflow where expenses are divided across participants and directly affect who owes whom. I focused on the **Create expense** module — specifically the **Paid for** split section — because an error in share calculation corrupts group balances.

Reference group used for manual testing: https://spliit.app/groups/BAejcFMJgTgp-0jt8owxl/expenses/

For Task 3 (API automation), **JSONPlaceholder** (https://jsonplaceholder.typicode.com) is used because Spliit does not expose a documented public REST API (it uses internal tRPC calls).

## Repository layout
```
test-cases/manual-test-cases.md   Task 1 - 8 manual test cases (3 positive, 3 negative, 2 boundary)
ui-tests/                         Task 2 - Selenium (Java) + TestNG + Maven hybrid POM framework
api-tests/                        Task 3 - RestAssured (Java) + TestNG + Maven
```

## Frameworks & language
| Area | Stack |
|------|-------|
| UI   | Java 11+, Selenium 4 (Selenium Manager handles drivers), TestNG, Maven, ExtentReports 5, Log4j 2 |
| API  | Java 11+, RestAssured 5, TestNG, json-schema-validator, Maven |

## How to run
Prerequisites: JDK 11+, Maven 3.8+, Google Chrome installed.

```bash
# UI tests
cd ui-tests
mvn clean test                          # runs in Chrome
mvn clean test -Dheadless=true          # runs in headless Chrome
mvn clean test -DspliitGroupId=BAejcFMJgTgp-0jt8owxl   # run against an existing INR group

# API tests
cd api-tests
mvn clean test
```

Settings live in `src/test/resources/config.properties` in each module and can be overridden with `-Dkey=value` (e.g. `-Dbrowser=edge`, `-DbaseUrl=...`).

Generated UI outputs after a run:
- **HTML Report:** `ui-tests/target/extent-reports/ExtentReport.html`
- **Log File:** `ui-tests/target/logs/automation.log`
- **Failure Screenshots:** `ui-tests/target/screenshots/` (also embedded in ExtentReport on failure)

## What is automated
**UI (`ui-tests` — TC-01, TC-02, TC-04 from `test-cases/manual-test-cases.md`)**
- **TC-01 (Positive, DataProvider):** Equal split of ₹900 among John, Jane, and Jack displays ₹300.00 each and sums to exactly ₹900.00 (compared in paise to avoid floating-point rounding issues).
- **TC-02 (Positive):** Unticking Jack under Paid for updates Jack's checkbox to unchecked with no share displayed, and recalculates John and Jane to ₹450.00 each (sum ₹900.00).
- **TC-04 (Negative):** Clicking "Select none" under Paid for highlights participants in red (`text-destructive`), displays `"The expense must be paid for at least one participant."`, and keeps the user on `/expenses/create`.

**API (`api-tests` — JSONPlaceholder)**
- `GET /posts/1`: verifies status `200`, JSON content type, and non-empty response fields
- `GET /posts/1`: validates response against `schemas/post-schema.json`
- `POST /posts`: verifies status `201`, echoed payload fields, and generated `id`
- `GET /posts/99999`: failure case verifying status `404` and empty body
- `GET /posts?userId=1`: verifies filtering returns 10 posts belonging to `userId = 1`

## Framework & design notes
- **Page Object Model (POM):** Page classes (`pages/CreateGroupPage.java`, `pages/ExpenseFormPage.java`) hold locators and page actions; `testcases/ExpenseTest.java` holds only test steps and assertions.
- **Explicit synchronization:** `utilities/WaitUtils.java` centralizes `WebDriverWait` and `FluentWait` with zero `Thread.sleep()`.
- **Hybrid utilities & listeners:** `base/BaseTest.java` uses `ThreadLocal<WebDriver>` and captures failure screenshots via `utilities/ScreenshotUtils.java` before closing the browser; `listeners/TestListener.java`, `reports/ExtentManager.java`, `listeners/RetryAnalyzer.java`, `listeners/RetryAnnotationTransformer.java`, `testdata/TestDataProviders.java`, and Log4j 2 (`log4j2.xml`) provide reporting, logging, data-driven runs, and retry support.
- **Test isolation:** Leaving `spliitGroupId=` empty creates a fresh INR group per test so runs never interfere with one another.

## Assumptions and limitations
- **No public REST API / authentication on Spliit:** Spliit has no login (anyone with a group link can edit it), so unauthorized-access testing is not applicable. JSONPlaceholder is a static mock API (POST accepts incomplete payloads and returns `201`), so `GET /posts/99999` (`404`) is used as the API failure case.
- **Public demo site:** Each fresh UI test run creates a temporary group on `spliit.app` (there is no delete group endpoint without auth), and network slowness can occasionally occur.
- **Browser support:** Chrome (default), Edge, and Firefox are configured via `-Dbrowser=...`; primary verification was run on Chrome.
- **Skipped for time:** CI pipeline, editing/deleting expenses, non-INR currency tests, and recurring expenses.
