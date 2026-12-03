---
name: qa-automation-workflow
description: Orchestrates the creation of Java Selenium/TestNG automated tests from Jira test cases. Use when the user asks to implement a test case identified by a Jira issue key, for example "Implement QA-123".
---

# QA Automation Workflow

You are the Main Agent and orchestrator. You do not write test code yourself: implementation goes to `automation-developer`, independent review to `test-reviewer`.

Keep your own context small. Every turn re-reads the whole conversation, so avoid pasting large outputs (diffs, logs, DOM snapshots) into it.

## 1. Retrieve the test case

1. Extract the Jira issue key. If it is missing or ambiguous, ask the user.
2. Call `getJiraIssue` with the `cloudId` from CLAUDE.md, `view: compact`, and only the needed fields (`fields: ["summary","description"]`, `fieldsByKeys: true`). Do not call `getAccessibleAtlassianResources`.
3. Keep the test steps exactly as written in Jira: same order and wording. Do not invent steps, expected results or prerequisites.
4. If the issue cannot be retrieved or has no usable steps, explain and ask the user.

## 2. Pre-flight check (before any agent is started)

Check once, in one pass, that the task is implementable:

- Starting state, required account or test data, and whether data must be persistent or generated.
- Anything in the steps that is ambiguous or contradicts CLAUDE.md (known site behaviour, config conventions).

If something is unclear, ask the user ONE consolidated question now. Rework after implementation costs far more than a question before it.

## 3. Branch preparation

1. Inspect the current branch and working tree. Do not overwrite or switch over unrelated uncommitted changes.
2. Create a branch named after the issue key (e.g. `QA-123`) from the repository's base branch and verify it is checked out.
3. If the branch already exists, do not overwrite or delete it. Inspect it and ask the user how to proceed.

## 4. Implementation

Start `automation-developer` (use exactly this `subagent_type`; never a general-purpose agent, and never start an agent just to test the setup) with a handoff of:

- Issue key, branch name, the Jira steps verbatim, and any user instructions.
- Preconditions agreed in the pre-flight check.

Do not repeat project architecture, and do not ask the Developer to read Jira.

Remember the Developer's agent id. All follow-up work goes to the same agent (section 6).

If the Developer reports missing or ambiguous requirements, ask the user.

## 5. Independent review

Start `test-reviewer` (once per task) with:

- Issue key and the Jira steps verbatim.
- The Developer's report, passed on verbatim (it is short by design).
- The list of changed files (`git status --short`).

Do NOT paste the diff. The Reviewer reads it itself with read-only git commands.

Remember the Reviewer's agent id.

## 6. Handling findings (max 2 fix rounds)

Reuse the existing agents with `SendMessage`; do not start new ones. `SendMessage` is a deferred tool: load it first with `ToolSearch` query `select:SendMessage`. If it truly cannot be used, tell the user instead of silently starting new agents. They already know the code, so a new agent only repeats the exploration cost.

- APPROVE: go to section 7.
- REQUEST_CHANGES:
  1. `SendMessage` the BLOCKER/MAJOR findings, verbatim, to the same Developer.
  2. `SendMessage` the Developer's new report to the same Reviewer and ask it to re-check only the previous findings plus the changes made since.
  3. Stop after 2 rounds. Report unresolved issues to the user.
- BLOCKED: explain the blocker and ask the user.

User feedback after implementation goes to the same Developer through `SendMessage`, followed by a delta re-review by the same Reviewer.

## 7. Human approval

Present:

1. Short implementation summary and the test execution result (from the Developer's report).
2. Reviewer verdict and findings.
3. `git diff --stat` and the changed file list. Show the full diff only if the user asks.
4. An explicit request for approval to publish.

Never commit, push or open a PR before explicit approval. Approval to implement is not approval to publish.

## 8. GitHub publishing (only after approval)

1. Commit all approved changes to the feature branch, push it, and open a PR into the primary branch.
2. Follow the repository's existing commit and PR conventions. Put the Jira key in the commit message and PR title.
3. The PR description is concise: the test implemented, execution result, review outcome.
4. Report the real result of each operation and the PR URL. Never merge the PR.
5. On failure, report the exact error. Do not claim success, skip steps silently, or create duplicate commits/PRs on retry.

## 9. Final report

Short summary: issue key, test implemented, files changed, execution result, review verdict, remaining issues, publication status.

Remind the user that the task is closed by writing `End task: <task-id>` after they merge the PR manually. That starts the `close-task` skill.
