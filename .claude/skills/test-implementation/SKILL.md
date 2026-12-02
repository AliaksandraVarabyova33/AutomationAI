
---
name: test-implementation
description: Workflow for implementing Java Selenium and TestNG automated tests from existing manual test cases. Use when analyzing, creating, executing, or debugging an automated test.
---

# Test Implementation Workflow

Follow this workflow when implementing an automated test based on a test case provided by the Main Agent.

The goal is to create a reliable, maintainable automated test that verifies the behavior described in the original test case and follows the existing project architecture.

## 1. Understand the test case

Before writing code:

1. Read all provided test steps.
2. Identify the starting application state and prerequisites.
3. Identify the user actions and their sequence.
4. Identify the expected result of each relevant step.
5. Determine which actions require assertions.
6. Identify required test data and dependencies between steps.

Do not invent missing expected results or silently reinterpret the test case.

If the test case is ambiguous or incomplete in a way that affects implementation, ask the Main Agent for clarification.

## 2. Inspect the existing framework

Inspect the code before creating new classes or methods.

Look for:

- Existing test classes covering similar functionality.
- Relevant Page Objects.
- Reusable page methods and components.
- Existing locators.
- Base classes and test setup.
- Wait utilities and common helpers.
- Configuration and test data management.
- Existing assertion and reporting conventions.

Reuse existing implementation whenever it is suitable.

Do not create a new Page Object, utility, or helper method if an appropriate implementation already exists.

Do not perform unrelated refactoring.

If the existing implementation does not support the required behavior, identify the smallest reasonable change.

## 3. Plan the implementation

Before editing files, determine:

- Which test class should contain the test.
- Which existing Page Objects are needed.
- Whether new Page Object methods are required.
- Whether new locators are required.
- Whether test data must be created or reused.
- Which assertions will verify the expected behavior.

Keep the implementation as small as reasonably possible.

If locator selection is required, use the `locator-strategy` skill.

## 4. Implement the test

Follow the project's existing Java, Selenium WebDriver, and TestNG conventions.

### Test structure

- Keep test methods focused on the scenario being verified.
- Make the test flow readable and understandable.
- Use meaningful test and method names.
- Keep business-level test steps in the test class.
- Keep page interactions and element-specific logic in the appropriate Page Objects.
- Reuse existing setup, teardown, and base test functionality.

### Page Objects

- Follow the existing Page Object design.
- Keep locators and page interaction methods encapsulated.
- Return page objects according to the existing navigation and method-chaining conventions.
- Avoid exposing WebElements to test classes unless the existing framework explicitly requires it.
- Do not introduce a new Page Object design or abstraction without a clear need.

### Assertions

- Verify the expected application behavior, not merely that an action was performed.
- Place assertions at the appropriate points in the scenario.
- Use meaningful assertion messages where consistent with project conventions.
- Do not add assertions unrelated to the test case.
- Do not weaken or remove assertions to make the test pass.

### Waits and synchronization

- Prefer the project's existing explicit-wait utilities.
- Use condition-based waits for elements and application state.
- Avoid Thread.sleep().
- Do not use arbitrary timeouts as a substitute for understanding the synchronization problem.

### Test data

- Follow existing test-data and configuration conventions.
- Avoid hardcoding values that belong in configuration or test data.
- Consider whether the test can be executed repeatedly.
- Do not assume that test data is available or unique without checking.
- Do not change shared test data in a way that could affect unrelated tests.

## 5. Execute the test

After implementation:

1. Identify the correct command for running the relevant test.
2. Execute the test.
3. Inspect the actual execution result.
4. Check whether the test completed and whether all assertions passed.
5. Review relevant logs or failure output when necessary.

Do not report a successful execution based only on successful compilation.

If the test cannot be executed, report the exact reason and distinguish it from an implementation failure.

## 6. Analyze failures

When a test fails, determine the likely cause before changing code.

Consider:

- Incorrect test logic.
- Incorrect or unstable locator.
- Missing or incorrect wait.
- Incorrect Page Object behavior.
- Test data or application state.
- Application defect.
- Environment or infrastructure problem.
- Framework configuration or setup issue.

Fix only issues that belong to the test implementation.

Do not change the expected behavior to match the observed application behavior.

Do not modify application code to make the test pass.

Do not hide failures with broad try/catch blocks or conditional assertions.

Follow the debugging cycle and retry limit defined in the automation-developer agent instructions.

## 7. Final implementation checklist

Before reporting completion, verify:

- [ ] The implementation covers the provided test steps.
- [ ] Assertions verify the specified expected results.
- [ ] Existing framework components were reused where appropriate.
- [ ] No unnecessary classes, methods, or dependencies were introduced.
- [ ] The implementation follows existing project conventions.
- [ ] The relevant test was executed, or the execution blocker was documented.
- [ ] Remaining failures and limitations are clearly reported.
- [ ] No unrelated files were modified.
