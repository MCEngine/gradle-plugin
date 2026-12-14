---
name: 2026-12-04 Update Agent Docs
description: Rebuilt the agent docs of this repository to follow the agent docs rules.
tags:
  - agents/history
  - area/agent-docs
date: 2026-12-04
related:
  - "[Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md)"
---

# 2026-12-04 Update Agent Docs

## Summary

Rebuilt `AGENTS.md` and `.agents/` into domain folders, skills, state, decisions and history. No code, build or version change.

## Changes

- Moved to domain docs: `plugin/plugin-design.md`, `gradle-build/plugin-build.md`, `testing/functional-tests.md`, `release/plugin-publishing.md` (from `architecture/`, `wiki/context/`, `rules/`).
- Moved to history: the two task records from `memory/tasks/` into `history/2026/11/` and `history/2026/12/`, content kept.
- Updated skills `skills/extension/add-extension-property.md`, `skills/conventions/add-subproject-convention.md`, `skills/testing/add-functional-test.md` to the skill template.
- Created `skills/release/release-a-version.md`, `skills/agent-docs/maintain-agent-docs.md`, `state/` (3 files), `decisions/` (index and 0001 to 0006) and `history/history-index.md`.
- Removed `index/` (six index files) and the empty `memory/` folder. `AGENTS.md` is now the index.
- Rewrote `AGENTS.md`. Reworded the `.agents/plans/` comment in `.gitignore`.

## Verification

- Build and tests: not run.

## Agent Docs Updated

- [[project-status]]: Last Change link.
- [Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md): folder map and procedure.

## Follow-ups

- [ ] See [[open-work]].
