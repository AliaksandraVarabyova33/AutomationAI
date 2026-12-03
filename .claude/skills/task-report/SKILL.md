---
name: task-report
description: Builds a usage report (execution time, tokens, models, per-agent and per-model breakdown) for a task delimited by "Start task: <id>" and "End task: <id>" messages in the session logs. Use when the user asks for task statistics or writes "End task: <id>".
---

# Task report

The user marks a task by sending two plain messages, possibly in different sessions:

- `Start task: <id>`
- `End task: <id>`

The report is computed from the Claude Code session logs, not from memory. Do not estimate or invent numbers.

## Steps

1. Get the task id from the request (for example `/task-report id-1` or "End task: id-1"). If it is missing, ask for it.
2. Run from the project root:

   ```bash
   node .claude/scripts/task-report.js <task-id>
   ```

   Options:
   - `--start-text "<text>"`: use the first user message that is exactly this text (case-insensitive) as the start, for a task that began without a `Start task:` marker. If several messages match, the script warns, uses the earliest and lists the timestamps.
   - `--start-at <ISO timestamp>`: use the first user message at or after this timestamp as the start. Use it when the same text appears in several sessions. Example: `--start-at 2026-12-03T05:38:33.649Z`.
   - `--idle-gap <minutes>`: gaps between messages longer than this are not counted as active time (default 10).
   - `--json`: raw numbers instead of the markdown report.
3. Show the script's output to the user as is. Write all of it in English.
4. If the script reports that the start marker is not found, say so and ask the user for the marker text or a `--start-text` value. If the end marker is missing, the script uses the last logged activity and says so. Pass that note on and do not claim the task is finished.

## Notes

- Messages are scanned across all sessions of the project, so the start and end may be in different sessions.
- The script reads the logs, so tokens spent after the last logged message (including this report) are not included.
- Active time is the sum of gaps between consecutive messages that are shorter than the idle gap. Agents can run in parallel, so the sum of agent times can exceed the wall-clock time.
