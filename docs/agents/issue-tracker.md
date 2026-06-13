# Issue tracker: Local Markdown

Issues and PRDs for this repo live as markdown files in `.scratch/`.

## Conventions

- One feature per directory: `.scratch/<feature-slug>/`
- The PRD is `.scratch/<feature-slug>/PRD.md`
- Implementation issues are `.scratch/<feature-slug>/issues/<NN>-<slug>.md`, numbered from `01`
- Triage state is recorded as a `Status:` line near the top of each issue file (see `triage-labels.md` for the role strings)
- Comments and conversation history append to the bottom of the file under a `## Comments` heading

## Status values

| Status | Meaning |
|--------|---------|
| `needs-triage` | Not yet reviewed |
| `needs-info` | Waiting on more information |
| `ready-for-agent` | Fully specified, ready for an AFK agent |
| `ready-for-human` | Requires human implementation |
| `in-progress` | Currently being worked on |
| `done` | Completed |
| `wontfix` | Will not be actioned |

## Keeping the index up to date

When starting an issue: update its `Status:` line to `in-progress` and update the index below.
When finishing an issue: update its `Status:` line to `done` and update the index below.
The index below should always reflect the current state of all issue files.

## When a skill says "publish to the issue tracker"

Create a new file under `.scratch/<feature-slug>/` (creating the directory if needed) and add a row to the index below.

## When a skill says "fetch the relevant ticket"

Read the file at the referenced path. The user will normally pass the path or the issue number directly.

---

## Issue index: sms-router

| # | Issue | Status |
|---|-------|--------|
| 01 | [Domain model: Message, MessageStatus, request/response DTOs](.scratch/sms-router/issues/01-domain-model.md) | done |
| 02 | [Carrier Router](.scratch/sms-router/issues/02-carrier-router.md) | done |
| 03 | [Opt-out Registry](.scratch/sms-router/issues/03-optout-registry.md) | done |
| 04 | [Message Store](.scratch/sms-router/issues/04-message-store.md) | done |
| 05 | [Phone number validation](.scratch/sms-router/issues/05-phone-number-validation.md) | done |
| 06 | [Message Service](.scratch/sms-router/issues/06-message-service.md) | done |
| 07 | [REST layer](.scratch/sms-router/issues/07-rest-layer.md) | done |
| 08 | [Unit tests](.scratch/sms-router/issues/08-unit-tests.md) | done |
| 09 | [Integration tests](.scratch/sms-router/issues/09-integration-tests.md) | done |
| 10 | [README](.scratch/sms-router/issues/10-readme.md) | done |
