---
name: maintain-agent-docs
description: How the agent docs of MCEngine/gradle-plugin are organized and how to keep them current after every task.
metadata:
  tags: agents/skill area/agent-docs
  related: "project-status history-index"
  updated: "2026-12-24"
---

# Maintain Agent Docs

Outcome: `AGENTS.md` and `.agents/**` stay accurate after every change to this repository.

## When to Use

- After any change to code, build files, workflows, structure or docs in this repository.

## Conventions

- `AGENTS.md` and everything under `.agents/` are written for AI agents. Human documentation is `README.md` and `wiki/`. Reference it by path and do not copy it.
- These docs cover only this repository. Name other repositories (`MCEngine/actions`, the consumer plugins) only at the contract level, with no links into them.
- Folders under `.agents/`: `plugin/` (plugin source design), `gradle-build/` (the Gradle build; not `build/`, which `.gitignore` ignores), `testing/`, `release/`, `skills/`, `state/`, `history/`, `decisions/`.
- The root `skills/{skill-id}/SKILL.md` files are for users of the plugin and are published on the website: public contract only.
- Every skill, in both places, must be followable with only its `SKILL.md`: inline the facts, one job each, links only as optional "Related".
- When the plugin id, an extension property, a default or a convention changes, change the `skills/` file that shows it in the same commit.
- File names are lowercase kebab-case and unique across `.agents/`, except each `SKILL.md`. History is `.agents/history/{YYYY}/{MM}/{YYYY-MM-DD}-{slug}.md`. Decisions are `.agents/decisions/{NNNN}-{slug}.md`.
- Inside `.agents/` link with wikilinks by file name (`[[plugin-design]]`, `[[plugin-design|Plugin Design]]`). `AGENTS.md` uses relative Markdown links.
- Every file starts with frontmatter keys `name` then `description`, plus `tags` with exactly one type tag: `agents/entry`, `agents/overview`, `agents/domain`, `agents/skill`, `agents/state`, `agents/history` or `agents/decision`.
- `.agents/plans/` is git-ignored scratch space.

## Steps

1. Read `AGENTS.md`, [[project-status]], [[open-work]] and [[known-issues]], then the docs for the area you change.
2. Update the domain doc, skill or state file as soon as a change makes it inaccurate. Keep `source-paths` current.
3. Remove finished items from [[open-work]] and fixed bugs from [[known-issues]].
4. Record a significant technical choice as a new decision and add it to [[decisions-index]].
5. Write a history entry under `.agents/history/{YYYY}/{MM}/` and add it to the top of [[history-index]].
6. Update [[project-status]] (snapshot, health, Last Change) and the `updated` date of every file you changed.
7. When you add, move or remove an agent file, update the links in `AGENTS.md` and every wikilink to it.

## Verification

```bash
find .agents -name '*.md' ! -name SKILL.md -exec basename {} \; | sort | uniq -d
for f in AGENTS.md $(find .agents -name '*.md' -not -path '.agents/plans/*'); do head -n1 "$f" | grep -qx -- '---' || echo "$f"; done
```

- Both commands print nothing, and every wikilink resolves to a file name under `.agents/`.
