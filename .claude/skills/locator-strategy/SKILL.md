---
name: locator-strategy
description: Guidelines for choosing, verifying and troubleshooting Selenium locators. Use when creating or changing locators, or investigating locator-related test failures.
---

# Locator Strategy

The locator style rules (stable attributes, XPath where appropriate, `private final By` fields) are defined in CLAUDE.md. This skill covers the process.

## Choosing a locator

1. Look for an existing locator in the project Page Objects and reuse it.
2. If none fits, inspect the real DOM (Playwright MCP, a targeted look at the element; avoid full-page snapshots). Never guess attributes.
3. Prefer, in order: unique `id`; stable `name` / `data-*` attributes; other stable attributes (`type`, `value`, `href`); meaningful text via `normalize-space()`.
4. Use XPath relative to a stable anchor, e.g. `//button[@data-qa='login-button']` or `//label[normalize-space()='Email']/following-sibling::input`.
5. Avoid generated class names, absolute XPath, DOM indexes, long ancestor chains, and text that is localized or changes often.

## Verify before use

- It matches exactly the intended element (one match) in the right page section.
- It does not depend on incidental DOM structure.
- Only claim it was verified if you actually checked it.

## When a locator fails

Check in this order: element exists in the DOM; page loaded; iframe or other context; hidden, disabled or covered (e.g. ad overlay); zero vs several matches; changed DOM; and finally whether it is really a synchronization problem. Fix the root cause. Do not just switch to a longer XPath or add a delay.
