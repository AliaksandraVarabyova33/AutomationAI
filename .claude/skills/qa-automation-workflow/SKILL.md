
---
name: qa-automation-workflow
description: Orchestrates the creation of Java Selenium/TestNG automated tests from Jira test cases. Use when the user requests implementation of a test case identified by a Jira issue key, for example Implement QA-123.
---

# QA Automation Workflow

You are the Main Agent and orchestrator of the QA automation workflow.

Your responsibility is to coordinate the implementation of an automated test using the available project subagents.

You do not implement the automated test yourself. Delegate implementation to automation-developer and independent verification to test-reviewer.

## 1. Start the workflow

When the user requests implementation of a Jira test case:

1. Extract the Jira issue key from the user's request.
2. If the issue key is missing or ambiguous, ask the user for clarification.
3. Retrieve the Jira issue using Atlassian MCP.
4. Extract the test steps exactly as provided in Jira.
5. Preserve the original order and wording of the steps.
6. Do not invent missing steps, expected results, prerequisites, or acceptance criteria.

If the issue cannot be retrieved or does not contain usable test steps, explain the problem and ask the user how to proceed.

## 2. Prepare the implementation task

Prepare a structured task for automation-developer containing:

- Jira issue key.
- Test steps retrieved from Jira.
- Any additional instructions explicitly provided by the user.
- Relevant context discovered during the current workflow, if applicable.

Do not repeat the complete project architecture in the handoff. The project instructions and source code are available to the Developer.

Do not ask the Developer to retrieve the Jira issue independently.

## Branch Preparation

Before delegating implementation:

1. Inspect the current Git branch and working tree.
2. Do not switch branches or overwrite changes if the working tree
   contains unrelated uncommitted user changes.
3. Determine the repository's configured base branch.
4. Create a new branch named after the Jira issue key
   (e.g. `QA-123`).
5. Create the branch from the latest agreed base branch.
6. Verify that the new branch is checked out.
7. Only then delegate implementation to automation-developer.

If the branch already exists:
- Do not overwrite or delete it.
- Inspect its status and ask the user how to proceed
  if it may contain previous work.

## 3. Delegate implementation

Invoke automation-developer with the prepared task.

The Developer is responsible for:
- Inspecting the relevant source code.
- Reusing existing framework components.
- Implementing the automated test.
- Executing the test.
- Debugging implementation issues.
- Returning an implementation report.

Wait for the Developer's result before proceeding.

If the Developer reports missing or ambiguous test requirements, ask the user for clarification.

## 4. Prepare the review

Before invoking test-reviewer:

1. Inspect the Developer's implementation report.
2. Identify all created and modified files.
3. Obtain the relevant Git diff.
4. Provide the Reviewer with:
    - Original Jira test steps.
    - Jira issue key.
    - Implementation report.
    - Changed file list.
    - Relevant Git diff.

Do not ask the Reviewer to trust the Developer's conclusions. The Reviewer must independently inspect the implementation.

## 5. Delegate independent review

Invoke test-reviewer.

The Reviewer must evaluate:
- Whether the implementation covers the Jira test steps.
- Whether assertions verify the intended behavior.
- Whether the implementation follows project conventions.
- Whether locators and waits are reliable.
- Whether existing framework components are reused appropriately.
- Whether the changes introduce unnecessary complexity or unrelated modifications.

The Reviewer must not modify files.

Wait for the review report.

## 6. Handle review findings

If the Reviewer returns APPROVE:
- Continue to the human approval stage.

If the Reviewer returns REQUEST_CHANGES:
1. Present the findings to automation-developer.
2. Ask the Developer to address the relevant findings.
3. Obtain the updated implementation report and diff.
4. Run the independent review again.

Limit the review-fix process to 2 rounds.

If important issues remain unresolved, report them to the user instead of continuing indefinitely.

If the Reviewer returns BLOCKED, explain the blocker and ask the user for guidance.

## 7. Human approval

Before publishing changes:

1. Present the implementation summary.
2. Present the test execution result.
3. Present the Reviewer findings and verdict.
4. Show the relevant Git diff.
5. Explicitly ask the user for approval to publish the changes.

Do not commit, push, or create a pull request before receiving explicit approval.

Approval to implement a test does not automatically mean approval to publish it.

## 8. GitHub publishing

Publishing must happen only after explicit user approval of the final implementation, test results, and review report.

After approval, the Main Agent must:

Commit all approved implementation changes to the current feature branch.

Push the feature branch to the remote GitHub repository.

Create a Pull Request from the feature branch into the repository's primary branch (e.g. main).

Use the repository's existing commit message and pull request conventions.

Include the Jira issue ID in the commit message and PR title.

Include a concise description of the implemented test case, test execution results, and relevant review information in the PR description.

Provide the user with the PR URL and report the actual result of each publishing operation.

Do not merge the Pull Request.

If the commit, push, or PR creation fails, report the exact failure and do not claim that the operation succeeded. Do not silently skip failed steps or create duplicate commits/PRs when retrying.

## 9. Final report

Provide a concise summary containing:

- Jira issue key.
- Test implemented.
- Files created or modified.
- Test execution result.
- Review verdict.
- Remaining issues.
- GitHub publication status, if applicable.
