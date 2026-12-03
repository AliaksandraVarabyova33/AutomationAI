---
name: close-task
description: Closes a finished QA automation task. Use only when the user writes "End task: <task-id>" (for example "End task: SCRUM-2") after merging the Pull Request manually.
---

# Close the task

The user merges the Pull Request manually before this stage. Never merge it yourself.

1. Identify the Jira issue key (the task id) and the PR. Take the PR number and URL from the conversation. If they are not there, find the PR by its branch name with the GitHub tools and ask the user if it is ambiguous.
2. Check the PR state. If it is not merged, tell the user and ask before continuing. If the state cannot be read, say so and continue only on the user's word that it is merged.
3. Generate the usage report with the `task-report` skill: `node .claude/scripts/task-report.js <task-id>`.
   - The start is the user's `Start task: <task-id>` message. If there is none, use the message that started the workflow with `--start-at <timestamp>`.
   - If the script fails or finds no start marker, report the exact error and ask the user. Do not estimate numbers.
4. Add one comment to the Jira issue, in English, with `addOrEditJiraIssueComment` (use the `cloudId` from CLAUDE.md). It contains:
   - The PR number and URL, and that it was merged by the user.
   - The script's report as is: wall-clock time, active time, total tokens with the cache read/write/output/input split, models, and the per-agent table.
   - No numbers that are not in the script output, and no credentials or log contents.
5. Only after the comment was posted, close the issue: read the transitions (`getTransitionsForJiraIssue`, via `discover` if not loaded) and apply the one leading to Done with `transitionJiraIssue`. If there is none, or it needs fields you do not have, report that and ask the user. Do not guess a transition id.
6. Report each outcome separately: report generated, comment posted (with link), PR number added, issue transitioned (with new status). If a step fails, say which one. On retry do not repeat steps that already succeeded.

Tokens spent after the `End task` message, including this report, are not counted.
