#!/usr/bin/env node
// Task usage report: time, tokens and models per task, with per-agent and per-model breakdown.
//
// Usage:
//   node .claude/scripts/task-report.js <task-id> [options]
//
// The task window is taken from two user messages found in the Claude Code session logs:
//   "Start task: <task-id>"  ...  "End task: <task-id>"
// The logs live in ~/.claude/projects/<project>/ and are scanned across ALL sessions, so the
// start and end markers may be in different sessions.
//
// Options:
//   --start-text "<text>"  use the first user message that is exactly this text (case-insensitive)
//                          as the start, for tasks that began without a "Start task:" marker
//   --start-at <timestamp> use the first user message at or after this ISO timestamp as the start
//                          (exact choice when the same text appears in several sessions)
//   --idle-gap <minutes>   gaps between messages longer than this are not counted as active time (default 10)
//   --project <dir>        Claude project log directory (default: derived from the current directory)
//   --json                 print raw numbers as JSON instead of the markdown report

const fs = require('fs');
const os = require('os');
const path = require('path');

// ---------- arguments ----------
const argv = process.argv.slice(2);
const opts = { idleGapMin: 10, startText: null, startAt: null, project: null, json: false };
const positional = [];
for (let i = 0; i < argv.length; i++) {
  const a = argv[i];
  if (a === '--start-text') opts.startText = argv[++i];
  else if (a === '--start-at') opts.startAt = argv[++i];
  else if (a === '--idle-gap') opts.idleGapMin = Number(argv[++i]);
  else if (a === '--project') opts.project = argv[++i];
  else if (a === '--json') opts.json = true;
  else positional.push(a);
}
const taskId = positional[0];
if (!taskId) {
  console.error('Usage: node task-report.js <task-id> [--start-text "<text>"] [--start-at <timestamp>] [--idle-gap <min>] [--project <dir>] [--json]');
  process.exit(2);
}
if (!Number.isFinite(opts.idleGapMin) || opts.idleGapMin <= 0) {
  console.error('--idle-gap must be a positive number of minutes');
  process.exit(2);
}

// ---------- locate logs ----------
const projectDir = opts.project ||
  path.join(os.homedir(), '.claude', 'projects', process.cwd().replace(/[^a-zA-Z0-9]/g, '-'));
if (!fs.existsSync(projectDir)) {
  console.error('Project log directory not found: ' + projectDir);
  process.exit(1);
}

function readJsonl(file) {
  const out = [];
  for (const line of fs.readFileSync(file, 'utf8').split('\n')) {
    if (!line.trim()) continue;
    try { out.push(JSON.parse(line)); } catch (e) { /* skip a truncated line */ }
  }
  return out;
}

const sessionFiles = fs.readdirSync(projectDir)
  .filter(f => f.endsWith('.jsonl'))
  .map(f => path.join(projectDir, f));

// ---------- find markers ----------
function userText(rec) {
  if (rec.type !== 'user' || rec.isMeta || !rec.message) return null;
  const c = rec.message.content;
  if (typeof c === 'string') return c;
  if (Array.isArray(c)) {
    if (c.some(b => b.type === 'tool_result')) return null; // tool output, not a prompt
    return c.filter(b => b.type === 'text').map(b => b.text).join('\n');
  }
  return null;
}

const esc = s => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
// The marker must close the message, so it may follow other text ("commit please. End task: id-1").
const startRe = new RegExp('\\bstart\\s+task\\s*:\\s*' + esc(taskId) + '\\s*$', 'i');
const endRe = new RegExp('\\bend\\s+task\\s*:\\s*' + esc(taskId) + '\\s*$', 'i');

const sessions = sessionFiles.map(file => ({ file, records: readJsonl(file) }));

const userMsgs = [];
for (const s of sessions) {
  for (const r of s.records) {
    const t = userText(r);
    if (t !== null && r.timestamp) userMsgs.push({ ts: r.timestamp, text: t.trim(), session: path.basename(s.file, '.jsonl') });
  }
}
userMsgs.sort((a, b) => a.ts.localeCompare(b.ts));

let start = null;
let startNote = '';
if (opts.startAt) {
  if (!Number.isFinite(Date.parse(opts.startAt))) { console.error('--start-at must be an ISO timestamp'); process.exit(2); }
  start = userMsgs.find(m => m.ts >= new Date(opts.startAt).toISOString());
  startNote = 'first message at or after ' + opts.startAt;
} else if (opts.startText) {
  const wanted = opts.startText.trim().toLowerCase();
  const matches = userMsgs.filter(m => m.text.toLowerCase() === wanted);
  start = matches[0];
  startNote = 'message "' + opts.startText + '"';
  if (matches.length > 1) console.error('Warning: ' + matches.length + ' messages match; using the earliest (' + matches[0].ts + '). Use --start-at to pick another: ' + matches.map(m => m.ts).join(', '));
} else {
  start = userMsgs.find(m => startRe.test(m.text));
  startNote = '"Start task: ' + taskId + '"';
}
if (!start) {
  console.error('Start marker not found (' + startNote + ') in ' + projectDir);
  process.exit(1);
}
const endMsg = userMsgs.find(m => m.ts > start.ts && endRe.test(m.text));

let lastActivity = start.ts;
for (const s of sessions) for (const r of s.records) if (r.timestamp && r.timestamp > lastActivity) lastActivity = r.timestamp;
const startTs = start.ts;
const endTs = endMsg ? endMsg.ts : lastActivity;
const inWindow = ts => ts && ts >= startTs && ts <= endTs;

// ---------- collect usage per agent ----------
function emptyTotals() { return { input: 0, output: 0, cacheWrite: 0, cacheRead: 0, messages: 0 }; }
function addUsage(t, u) {
  t.input += u.input_tokens || 0;
  t.output += u.output_tokens || 0;
  t.cacheWrite += u.cache_creation_input_tokens || 0;
  t.cacheRead += u.cache_read_input_tokens || 0;
  t.messages += 1;
}
const total = t => t.input + t.output + t.cacheWrite + t.cacheRead;

// One API message is logged several times (once per content block): keep one record per message id.
function dedupAssistant(records) {
  const byId = new Map();
  for (const r of records) {
    if (r.type !== 'assistant' || !r.message || !r.message.usage || !inWindow(r.timestamp)) continue;
    const id = r.message.id || r.uuid;
    const prev = byId.get(id);
    if (!prev || (r.message.usage.output_tokens || 0) >= (prev.message.usage.output_tokens || 0)) byId.set(id, r);
  }
  return [...byId.values()];
}

// Active time: sum of gaps between consecutive records that are not longer than the idle gap.
function activeMs(timestamps) {
  const ts = timestamps.map(t => Date.parse(t)).filter(Number.isFinite).sort((a, b) => a - b);
  const cap = opts.idleGapMin * 60000;
  let sum = 0;
  for (let i = 1; i < ts.length; i++) {
    const gap = ts[i] - ts[i - 1];
    if (gap <= cap) sum += gap;
  }
  return sum;
}

function summarize(label, kind, records, allRecords, extra) {
  const msgs = dedupAssistant(records);
  if (msgs.length === 0) return null;
  const totals = emptyTotals();
  const models = new Map();
  for (const m of msgs) {
    addUsage(totals, m.message.usage);
    const model = m.message.model || 'unknown';
    const e = models.get(model) || { count: 0, tokens: emptyTotals() };
    e.count += 1;
    addUsage(e.tokens, m.message.usage);
    models.set(model, e);
  }
  const topModel = [...models.entries()].sort((a, b) => b[1].count - a[1].count)[0][0];
  const stamps = allRecords.filter(r => inWindow(r.timestamp)).map(r => r.timestamp);
  return Object.assign({ label, kind, totals, models, topModel, activeMs: activeMs(stamps),
    firstTs: stamps.slice().sort()[0], lastTs: stamps.slice().sort().pop() }, extra || {});
}

const agents = [];

// main agent: assistant records of the top-level session files
const mainRecords = sessions.flatMap(s => s.records.filter(r => !r.isSidechain));
const main = summarize('Main agent', 'main', mainRecords, mainRecords);
if (main) agents.push(main);

// subagents: <session-id>/subagents/agent-*.jsonl (+ .meta.json)
const subs = [];
for (const s of sessions) {
  const dir = path.join(path.dirname(s.file), path.basename(s.file, '.jsonl'), 'subagents');
  if (!fs.existsSync(dir)) continue;
  for (const f of fs.readdirSync(dir).filter(n => n.endsWith('.jsonl'))) {
    const base = f.replace(/\.jsonl$/, '');
    let meta = {};
    try { meta = JSON.parse(fs.readFileSync(path.join(dir, base + '.meta.json'), 'utf8')); } catch (e) { /* no meta */ }
    const records = readJsonl(path.join(dir, f));
    const sum = summarize('', 'sub', records, records, { agentType: meta.agentType || 'subagent', description: meta.description || '', id: base.replace(/^agent-/, '') });
    if (sum) subs.push(sum);
  }
}
subs.sort((a, b) => a.firstTs.localeCompare(b.firstTs));
const perType = {};
for (const sa of subs) {
  perType[sa.agentType] = (perType[sa.agentType] || 0) + 1;
  sa.label = sa.agentType + ' #' + perType[sa.agentType] + (sa.description ? ' (' + sa.description + ')' : '');
  agents.push(sa);
}

// ---------- aggregate ----------
const grand = emptyTotals();
const modelTotals = new Map();
for (const a of agents) {
  for (const k of Object.keys(grand)) grand[k] += a.totals[k];
  for (const [model, e] of a.models) {
    const t = modelTotals.get(model) || emptyTotals();
    for (const k of Object.keys(t)) t[k] += e.tokens[k];
    modelTotals.set(model, t);
  }
}
const totalActive = agents.reduce((s, a) => s + a.activeMs, 0);

// ---------- output ----------
const fmtN = n => n.toLocaleString('en-US');
function fmtDur(ms) {
  const s = Math.round(ms / 1000);
  const h = Math.floor(s / 3600), m = Math.floor((s % 3600) / 60), sec = s % 60;
  return (h ? h + 'h ' : '') + (h || m ? m + 'm ' : '') + sec + 's';
}
const wallMs = Date.parse(endTs) - Date.parse(startTs);

if (opts.json) {
  console.log(JSON.stringify({
    taskId, start: startTs, end: endTs, endMarkerFound: !!endMsg, wallClockMs: wallMs,
    tokens: Object.assign({ total: total(grand) }, grand),
    agents: agents.map(a => ({ label: a.label, activeMs: a.activeMs, topModel: a.topModel, tokens: Object.assign({ total: total(a.totals) }, a.totals) })),
    models: [...modelTotals].map(([m, t]) => ({ model: m, tokens: Object.assign({ total: total(t) }, t) }))
  }, null, 2));
  process.exit(0);
}

const out = [];
out.push('# Task report: ' + taskId);
out.push('');
out.push('- **Start:** ' + startTs + ' (' + startNote + ')');
out.push('- **End:** ' + endTs + (endMsg ? ' ("End task: ' + taskId + '")' : ' (no "End task" marker found; using the last logged activity, so the task may still be open)'));
out.push('- **Total execution time (wall-clock):** ' + fmtDur(wallMs));
out.push('- **Active time (all agents, idle gaps over ' + opts.idleGapMin + ' min excluded):** ' + fmtDur(totalActive) + ' (agents may run in parallel, so this can exceed wall-clock time)');
out.push('- **Total tokens:** ' + fmtN(total(grand)) + ' (input ' + fmtN(grand.input) + ', output ' + fmtN(grand.output) + ', cache write ' + fmtN(grand.cacheWrite) + ', cache read ' + fmtN(grand.cacheRead) + ')');
out.push('- **Models used:** ' + ([...modelTotals.keys()].join(', ') || 'none'));
out.push('');
out.push('## Breakdown by agent');
out.push('');
out.push('| Agent | Active time | Total tokens | Input | Output | Cache write | Cache read | Most frequent model |');
out.push('|---|---|---|---|---|---|---|---|');
for (const a of agents) {
  out.push('| ' + [a.label, fmtDur(a.activeMs), fmtN(total(a.totals)), fmtN(a.totals.input), fmtN(a.totals.output), fmtN(a.totals.cacheWrite), fmtN(a.totals.cacheRead), a.topModel].join(' | ') + ' |');
}
out.push('');
out.push('## Breakdown by model');
out.push('');
out.push('| Model | Total tokens | Input | Output | Cache write | Cache read | Messages |');
out.push('|---|---|---|---|---|---|---|');
for (const [model, t] of [...modelTotals].sort((a, b) => total(b[1]) - total(a[1]))) {
  out.push('| ' + [model, fmtN(total(t)), fmtN(t.input), fmtN(t.output), fmtN(t.cacheWrite), fmtN(t.cacheRead), fmtN(t.messages)].join(' | ') + ' |');
}
out.push('');
out.push('_Tokens are summed from the API usage recorded in the session logs, one entry per unique API message. Cache read tokens are normally the largest share and are usually billed at a lower rate._');
console.log(out.join('\n'));
