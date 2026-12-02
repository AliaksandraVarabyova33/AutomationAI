
---
name: locator-strategy
description: Guidelines for selecting, inspecting, verifying, and maintaining stable Selenium locators. Use when creating or changing locators or investigating locator-related test failures.
---

# Locator Strategy

Use this skill when selecting new Selenium locators, reviewing existing locators, or investigating locator-related failures.

The goal is to select locators that are stable, readable, specific, and maintainable.

## 1. Inspect before choosing

Before creating a locator:

1. Check whether the element already has a locator in the project.
2. Inspect the existing Page Object and its usage.
3. If the existing locator is unsuitable or missing, inspect the actual DOM.
4. Identify the element's attributes, accessible name, text, and relationship to surrounding elements.
5. Determine whether the element is unique in the relevant page context.

Do not guess element attributes or assume that the DOM matches a previous implementation.

## 2. Locator preference

Prefer locators based on stable and meaningful element properties.

Recommended general preference:

1. Stable unique IDs.
2. Stable `name`, `data-*`, or other dedicated test attributes.
3. Accessible attributes such as role and accessible name, when available and supported by the project's Selenium approach.
4. Stable and specific attributes such as `type`, `value`, or meaningful text.
5. CSS selectors based on stable attributes and relationships.
6. XPath when it provides a clear advantage, especially for text matching or navigating element relationships.

This is a guideline, not an absolute ranking. Choose the most reliable locator available for the actual element.

Avoid:

- Generated or dynamically changing class names.
- Long absolute XPath expressions.
- Selectors based on arbitrary DOM indexes.
- Unnecessary chains of parent and ancestor elements.
- Broad selectors that match multiple unrelated elements.
- Text that changes frequently or depends on localization.
- Positional selectors when a stable attribute is available.

## 3. CSS and XPath

Use CSS selectors when the element can be identified clearly through attributes, classes, IDs, or straightforward relationships.

Use XPath when it makes the locator more readable or when CSS cannot express the required relationship conveniently.

Examples:

CSS:
- `input[name='email']`
- `button[data-qa='submit-button']`
- `input[type='radio'][value='Mrs']`

XPath:
- `//button[normalize-space()='Continue']`
- `//label[normalize-space()='Email']/following-sibling::input`
- `//div[@class='form-group'][.//label[normalize-space()='Email']]//input`

These are illustrative examples. Verify the actual DOM and attributes before using a locator.

Do not use a complex XPath simply because it can locate the element.

## 4. Verify uniqueness and stability

Before using a new locator:

- Check that it identifies the intended element.
- Check whether it matches more than one element.
- Confirm that it is scoped to the correct component or page section.
- Verify that it does not depend on incidental DOM structure.
- Consider whether small UI changes would invalidate it.

If multiple elements match, make the locator more specific using meaningful attributes or a stable parent context.

Do not rely on selecting the first matching element unless the ordering is part of the actual requirement.

## 5. Use Playwright MCP for DOM inspection

When DOM inspection is needed, use Playwright MCP to:

- Navigate to the relevant page.
- Inspect the target element.
- Read its attributes and surrounding DOM.
- Check candidate selectors.
- Verify whether the selector identifies the intended element.

Use the browser only when the required information cannot be obtained reliably from the existing project code.

Important:

- Playwright is used for exploration and locator verification.
- Do not implement the project's automated tests with Playwright.
- The actual test must use Selenium WebDriver.
- Do not claim a locator was verified unless you actually checked it.

## 6. Add locators to Page Objects

Follow the project's existing locator declaration style.

- Keep locators close to the page or component they belong to.
- Use meaningful locator variable names.
- Avoid duplicating the same locator in multiple classes.
- Reuse existing Page Objects and component objects.
- Do not expose locator implementation details in test methods.
- Do not introduce a different locator framework or annotation approach without a clear reason.

## 7. Investigate locator failures

When a locator fails:

1. Check whether the element exists in the current DOM.
2. Check whether the page or component has loaded.
3. Check whether the element is inside an iframe or another browsing context.
4. Check whether the element is hidden, disabled, or covered.
5. Check whether the locator matches zero, one, or multiple elements.
6. Check whether the page structure or attributes changed.
7. Check whether the failure is actually a synchronization problem rather than a locator problem.

Do not immediately replace a locator with a longer XPath or add arbitrary waits.

Fix the root cause rather than hiding the symptom.

## 8. Final locator checklist

- [ ] The locator identifies the intended element.
- [ ] The locator is unique in the relevant context.
- [ ] It uses stable and meaningful attributes where possible.
- [ ] It avoids unnecessary DOM dependencies.
- [ ] It follows the existing project conventions.
- [ ] It has been verified against the DOM when inspection was necessary.
