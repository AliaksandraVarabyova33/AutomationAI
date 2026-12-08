# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Selenium + TestNG UI test automation framework (Java 21, Maven) targeting https://automationexercise.com. All code lives under `src/test/` (there is no `src/main`); `pom.xml` has no surefire configuration or `testng.xml` suite, so Maven's default surefire discovery runs classes matching `*Test`.

## Commands

```bash
mvn test
mvn test -Dtest=LoginTest
mvn test -Dtest=SignUpTest#registerNewUser
mvn test -Dtest='com.example.framework.tests.api.*Test'   # API tests only (no browser)
```

**Running Maven from the Claude shell:** `mvn` is not on PATH in this environment (and there is no Maven wrapper). Use the Maven bundled with IntelliJ instead:

```bash
MVN="/c/Program Files/JetBrains/IntelliJ IDEA 2026.2.4/plugins/maven-plugin/lib/maven3/bin/mvn.cmd"
"$MVN" test -Dtest=LoginTest -Dheadless=true
```

If the path no longer exists (IDE updated), find it with `find "/c/Program Files/JetBrains" -name mvn.cmd`. `JAVA_HOME` is already set. Pass `-Dheadless=true` (read by `DriverFactory`) to run the browser without a window; without it a normal window opens. CI always uses `-Dheadless=true`. `-Dbrowser=chrome|firefox|edge` overrides `browser` from `config.properties` (`ConfigReader.getBrowser()`).

**CI (`.github/workflows/tests.yml`):** on PR/push to `main` it runs only the test classes added or modified in the change. A `paths` filter on the triggers means the workflow does not start at all when no `*Test.java` changed (so a required status check on `main` would stay pending for such PRs); the `Select tests` step is only a safety net, e.g. for deleted tests. Manual run (Actions -> Tests -> Run workflow) has the inputs `suite` (all/web/api) and `browser`.

UI tests launch a real local browser (browser binaries are resolved by Selenium 4 / WebDriverManager); API tests do not. Both `tests.web.ProductsTest` and `tests.api.ProductsTest` exist, so use the fully qualified name with `-Dtest` when selecting `ProductsTest`. There is no lint or separate build step.

## Architecture

Package root: `com.example.framework`, split into two independent layers: `web` (Selenium UI) and `api` (REST Assured). Tests live in `tests/web` and `tests/api`. The layers must not depend on each other.

### Web layer (`web/*`)

- `web/factory/DriverFactory` creates a `WebDriver` from a browser name (`chrome`, `firefox`, `edge`). `web/factory/DriverManager` holds the driver in a `ThreadLocal`, so parallel execution is safe. Page objects and tests must get the driver via `DriverManager.getDriver()`, never store their own.
- `web/base/BaseTest` creates the driver in `@BeforeMethod` (maximized window) and quits it in `@AfterMethod(alwaysRun = true)`. Every test class extends it, so each test method gets a fresh browser.
- `web/base/BasePage` captures the thread's driver in its constructor and offers `waitUntilElementIsDisplayed(By)` (10s explicit wait). **Page objects must be instantiated after the driver is set up** (i.e. inside a test method, or from another page's navigation method), otherwise `getDriver()` throws.
- `web/pages/*` are page objects using fluent chaining: each action returns `this` or the next page object (`HomePage.navigateToLoginPage()` -> `LoginPage` -> `AccountInformationPage`). Locators are `private final By` fields (XPath). Tests read as one chained flow, e.g. `SignUpTest`.
- `web/utils/ConfigReader` loads `src/test/resources/config.properties` once in a static initializer and exposes one typed getter per key via `getRequiredProperty`, which throws if the key is missing or blank. Adding a new config value means adding the key to the properties file and a getter here.

### API layer (`api/*`)

REST Assured against https://automationexercise.com/api (base URL in `src/test/resources/api.properties`, read by `api/utils/ApiConfigReader`, same fail-fast pattern as the web `ConfigReader`).

- `api/client/ApiClient` builds the shared `RequestSpecification` (base URI, JSON content type/accept). Services extend it.
- `api/services/*Service` (`ProductService`, `BrandService`) have one method per endpoint and **return the raw `Response`**. No assertions in services.
- `api/models/**` are POJOs for deserialization (`response.as(X.class)`). Responses go in `models/response`; `ApiResponse` (`responseCode`, `message`) is the generic message/error response.
- `src/test/resources/schemas/*.json` hold JSON Schemas, checked with `matchesJsonSchemaInClasspath`.
- API test classes do not extend `BaseTest` (no browser). Create the service in `@BeforeClass`.
- **Site quirk:** the API returns `Content-Type: text/html` with a JSON body, and the HTTP status is always 200. The real status is the `responseCode` field in the body (e.g. an unsupported method returns HTTP 200 with `responseCode: 405`). Tests must assert `responseCode`, not only the HTTP status. `ApiClient`'s static initializer calls `RestAssured.registerParser("text/html", Parser.JSON)` (`defaultParser` is NOT enough: `text/html` is a known type, so JSON-path assertions would silently return empty) and enables request/response logging on validation failure; do not register parsers in test classes.
- Tag API tests with `groups = "api"` and a `description`.
- Adding an endpoint: add a service method, a response model and/or schema, then a test in `tests/api`.

### Site overload handling (`retry/*`)

automationexercise.com is intermittently overloaded: UI shows a page with "This website is under heavy load (queue full)", the API answers 502/503/504. Retries are limited to this case so real failures are never hidden.

- **Web:** `SiteOverloadRetryAnalyzer.retry()` reads the live page (`DriverManager.getDriver().getPageSource()`) and re-runs the test only if it contains `SiteOverload.MARKER` (max 2 times). Verified experimentally: TestNG calls `retry()` **before** `@AfterMethod`, so the browser is still open and `BaseTest.tearDown` needs no overload logic (a result attribute set in `tearDown` is never seen by `retry()`). `RetryTransformer` (an `IAnnotationTransformer`) applies the analyzer to every `@Test`, so do not add `retryAnalyzer` to tests.
- **Why `META-INF/services/org.testng.ITestNGListener`:** it is a Java ServiceLoader file (one listener class name per line) that makes TestNG load `RetryTransformer` automatically. An annotation transformer must be registered before TestNG reads the `@Test` annotations, so `@Listeners` on a class is too late. A `testng.xml` would also work, but then it must be wired via surefire `suiteXmlFiles`, and `-Dtest=...` bypasses that suite file, so the retry would silently stop working for single-test runs.
- **API:** services wrap each call in `sendWithRetry(() -> given()...)` from `ApiClient` (up to 3 retries on 502/503/504, growing delay). Every new service method must use it. A REST Assured `Filter` cannot do this, because `ctx.next()` cannot be called twice.
- Retries are logged to stdout as `RETRY (site overloaded)` / `API RETRY`.

## Allure reporting

- `allure-testng` (test scope) writes results to `target/allure-results` (set via `allure.results.directory` in the surefire `systemPropertyVariables`; no `allure.properties`). Surefire's `argLine` attaches the AspectJ weaver (`-javaagent`), which is required for `@Step` to work. Do not remove it.
- Public methods of page objects carry `@Step("...")`; add it to new page-object methods. Keep assertions out of steps.
- `listeners/AllureFailureListener` (registered in `META-INF/services/org.testng.ITestNGListener` next to `RetryTransformer`) attaches the URL, page source and a screenshot to a failed UI test. API tests have no driver and are skipped.
- Allure Java 3.x API: attachments use `Allure.attachment(...)` (not `addAttachment`).
- View a report: `npx allure serve target/allure-results` (needs Node; `npx allure generate target/allure-results --output <dir>` was verified, `serve` was not). In CI the results are the `allure-results` artifact (Actions -> run -> Artifacts): unzip it and run the same command on that folder.

## Configuration and test data

`config.properties` holds both the environment settings (`browser`, `base.url`) and all sign-up test data (name, email, address, etc.). Page objects pull form values from `ConfigReader` rather than taking parameters. The sign-up flow registers a real account on the live site, so `ConfigReader.getSignUpEmail()` returns `signup.email` unchanged if it is set. If the key is absent or blank, a random `user_<uuid>@test.com` is generated once per JVM (stable within a run). Remove `signup.email` from the config to get a repeatable test; a fixed email can only register once on the live site.

## Notes

- When two mechanisms are possible and it is unclear which one works, verify with a throwaway experiment, keep only the one that works, and delete the other. Do not leave both "just in case". Delete throwaway tests afterwards.
- Ask before creating new project-level config files (`testng.xml`, surefire config, etc.).
- `src/test/java/com/example/framework/sandbox/` (`Main`, `TestCase`, `TestResult`) is scratch code for Java practice, not part of the test framework. `Main` imports a Gson internal class (`ISO8601Utils`) that is only available transitively through Selenium.

## Additional rules
- Locators: prefer stable attributes (id, name, data-*) and use XPath relative to a stable anchor when appropriate. Avoid generated classes, absolute XPath and DOM indexes.
- Use explicit waits. Avoid Thread.sleep().
- Keep assertions in test classes. Page Objects expose UI state and verification results rather than store mutable verification flags.
- Inspect and reuse existing framework components before creating new ones.
- Avoid unnecessary dependencies, duplicate code, and unrelated refactoring.
- API tests: assert on the body `responseCode` and on content, not just the HTTP status. Do not hard-code live data (e.g. "first brand is Polo") unless the test is explicitly about that data; prefer structural checks (non-empty list, required fields, schema).
- Keep test method names and Javadoc/comments consistent with what the test does (e.g. a brands test must not be named `getProducts`).
- Remove unused imports. Keep dependency versions in `<properties>` in `pom.xml`, and keep test-only libraries in `test` scope.
- Never claim that tests passed unless they were actually executed.

## Atlassian

Jira `cloudId`: `dc518d59-cace-4240-9396-072a4f1c83b9` (https://aliaksandra-varabyova.atlassian.net). Pass it directly; do not call `getAccessibleAtlassianResources`.

## QA Automation Workflow

- "Implement <JIRA-KEY>" -> use the `qa-automation-workflow` skill. Delegate implementation to `automation-developer` and review to `test-reviewer`; do not write tests directly.
- "End task: <id>" -> use the `close-task` skill.
