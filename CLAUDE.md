# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Selenium + TestNG UI test automation framework (Java 21, Maven) targeting https://automationexercise.com. All code lives under `src/test/` (there is no `src/main`); `pom.xml` has no surefire configuration or `testng.xml` suite, so Maven's default surefire discovery runs classes matching `*Test`.

## Commands

```bash
mvn test                                   # run all tests
mvn test -Dtest=SignUpTest                 # run one test class
mvn test -Dtest=SignUpTest#registerNewUser # run one test method
```

Tests launch a real local browser (browser binaries are resolved by Selenium 4 / WebDriverManager). There is no lint or separate build step.

## Architecture

Package root: `com.example.framework`

- `factory/DriverFactory` creates a `WebDriver` from a browser name (`chrome`, `firefox`, `edge`). `factory/DriverManager` holds the driver in a `ThreadLocal`, so parallel execution is safe. Page objects and tests must get the driver via `DriverManager.getDriver()`, never store their own.
- `base/BaseTest` creates the driver in `@BeforeMethod` (maximized window) and quits it in `@AfterMethod(alwaysRun = true)`. Every test class extends it, so each test method gets a fresh browser.
- `base/BasePage` captures the thread's driver in its constructor and offers `waitUntilElementIsDisplayed(By)` (10s explicit wait). **Page objects must be instantiated after the driver is set up** (i.e. inside a test method, or from another page's navigation method), otherwise `getDriver()` throws.
- `pages/*` are page objects using fluent chaining: each action returns `this` or the next page object (`HomePage.navigateToLoginPage()` -> `LoginPage` -> `AccountInformationPage`). Locators are `private final By` fields (XPath). Tests read as one chained flow, e.g. `SignUpTest`.
- `utils/ConfigReader` loads `src/test/resources/config.properties` once in a static initializer and exposes one typed getter per key via `getRequiredProperty`, which throws if the key is missing or blank. Adding a new config value means adding the key to the properties file and a getter here.

## Configuration and test data

`config.properties` holds both the environment settings (`browser`, `base.url`) and all sign-up test data (name, email, address, etc.). Page objects pull form values from `ConfigReader` rather than taking parameters. The sign-up flow registers a real account on the live site, so `ConfigReader.getSignUpEmail()` returns `signup.email` unchanged if it is set. If the key is absent or blank, a random `user_<uuid>@test.com` is generated once per JVM (stable within a run). Remove `signup.email` from the config to get a repeatable test; a fixed email can only register once on the live site.

## Notes

- `src/test/java/com/example/framework/sandbox/` (`Main`, `TestCase`, `TestResult`) is scratch code for Java practice, not part of the test framework. `Main` imports a Gson internal class (`ISO8601Utils`) that is only available transitively through Selenium.

## Additional rules
Prefer stable locator attributes and use XPath when appropriate.
Use explicit waits. Avoid Thread.sleep().
Keep assertions in test classes. Page Objects should expose UI state and verification results rather than store mutable verification flags.
Inspect and reuse existing framework components before creating new ones.
Avoid unnecessary dependencies, duplicate code, and unrelated refactoring.
Never claim that tests passed unless they were actually executed.

## QA Automation Workflow

When the user requests implementation of a Jira test case
(e.g. "Implement QA-123"), use the `qa-automation-workflow` skill.

The Main Agent is responsible for:
- Retrieving test steps from Jira.
- Coordinating automation-developer and test-reviewer.
- Managing the review and human approval stages.
- Performing GitHub operations only after explicit user approval.

Do not implement automated tests directly when the workflow
can be delegated to automation-developer.
