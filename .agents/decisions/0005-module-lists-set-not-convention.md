---
name: 0005 Module Lists Are Set, Not Conventions
description: publishedModules and shadowModules start with set(...) so add extends the defaults.
tags:
  - agents/decision
date: 2026-11-08
status: accepted
related:
  - "[[plugin-design]]"
---

# 0005 Module Lists Are Set, Not Conventions

## Context

With a convention default, `publishedModules.add('tools')` dropped `api`, `common` and `bukkit`.

## Decision

Initialize both lists with `set(...)` in `createExtension`.

## Consequences

Consumers extend the defaults with `add` and replace them with an assignment.

## Evidence

- [[2026-11-08-gradle-convention-plugin]] (Task 2)
- `src/main/groovy/io/github/mcengine/gradleplugin/MCEngineBuildPlugin.groovy`
