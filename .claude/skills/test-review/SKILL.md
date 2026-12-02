
---
name: test-review
description: Independent review checklist for Java Selenium/TestNG automated tests. Use when evaluating test coverage, assertions, Page Objects, locators, waits, test data, and implementation quality.
---

# Test Review Workflow

Perform an independent review of an automated test implementation.

Your goal is to determine whether the implementation correctly covers the original test steps and follows the existing project conventions.

Do not modify the implementation.

## 1. Review the test case coverage

Compare the original Jira test steps with the implementation.

For each step, determine:

- Is the required action implemented?
- Is the action performed in the correct sequence?
- Is the relevant application behavior verified?
- Is an assertion present where verification is required?
- Are any steps omitted or only partially implemented?

Do not invent expected results that are not specified in the source test case.

Identify any behavior that cannot be verified from the supplied requirements.

## 2. Review test logic and assertions

Check whether:

- Assertions verify meaningful application behavior.
- Assertions are placed at appropriate points.
- Assertions are not missing from important verification steps.
- Assertions do not merely confirm that an action was attempted.
- Test logic does not contain unnecessary conditions or workarounds.
- Failures are not hidden by broad exception handling.
- Assertions have not been weakened to make the test pass.

A passing test execution does not automatically prove that the test is logically correct.

## 3. Review Page Objects and architecture

Check whether:

- Existing Page Objects and reusable methods are used appropriately.
- New methods belong in the correct Page Object.
- Page Objects encapsulate page interaction logic.
- Test classes focus on scenario flow and verification.
- Existing project conventions are followed.
- Unnecessary classes, abstractions, or duplicate methods were introduced.
- Unrelated files were modified.

Do not request architectural changes solely because another design is possible.

## 4. Review locators

Evaluate:

- Locator uniqueness.
- Locator stability.
- Use of meaningful attributes.
- Dependence on generated classes or DOM position.
- Unnecessary XPath complexity.
- Duplicate locators.
- Whether the locator identifies the intended element.

Use the locator-strategy skill when a more detailed locator assessment is needed.

Do not classify a locator as incorrect without sufficient evidence.

## 5. Review synchronization

Check whether:

- Existing explicit-wait utilities are reused.
- Wait conditions match the required application behavior.
- Thread.sleep() is avoided.
- Synchronization problems are not hidden with arbitrary delays.
- Interactions are performed only when the element is in an appropriate state.

## 6. Review test data and repeatability

Check whether:

- Test data follows project conventions.
- Hardcoded values are justified.
- The test can be executed repeatedly where appropriate.
- Existing application state or previously created data could cause failures.
- The test introduces dependencies on unrelated tests.

Distinguish confirmed repeatability issues from risks that require execution evidence.

## 7. Review the scope of changes

Inspect the supplied Git diff.

Check whether:

- Only relevant files were modified.
- Existing functionality was not unnecessarily rewritten.
- No unrelated refactoring was introduced.
- No accidental configuration or dependency changes were made.
- No secrets or environment-specific values were added.

## 8. Classify findings

Use the following severity levels:

### BLOCKER
The implementation cannot be accepted because of a fundamental issue, such as:
- The test does not implement the requested scenario.
- Critical behavior is not verified.
- The implementation cannot be meaningfully reviewed due to missing essential information.

### MAJOR
A significant correctness or reliability issue, such as:
- An important test step is missing.
- An assertion does not verify the intended result.
- A locator is demonstrably incorrect or highly unstable.
- The test is likely to fail because of its implementation.

### MINOR
A maintainability or quality issue that does not invalidate the main scenario, such as:
- Unnecessary duplication.
- Poor naming.
- Avoidable complexity.
- A small deviation from project conventions.

### INFO
An observation or improvement suggestion that does not require a change.

Do not inflate severity. Explain the actual impact of every finding.

## 9. Final verdict

Return exactly one verdict:

### APPROVE
No unresolved BLOCKER or MAJOR findings.

### REQUEST_CHANGES
One or more BLOCKER or MAJOR findings require correction.

### BLOCKED
The review cannot be completed because essential information or source files are unavailable.

## 10. Final report format

# Test Review Report

**Jira issue:** [Issue key]

**Verdict:** APPROVE / REQUEST_CHANGES / BLOCKED

## Findings

For each finding include:

- Severity.
- File and code location.
- Description.
- Impact.
- Recommended correction.

## Coverage

Summarize whether the original test steps are covered.

## Areas reviewed

List the main areas inspected.

## Conclusion

Provide a short explanation supporting the verdict.

If no significant issues were identified, state this explicitly.
