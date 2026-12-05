---
name: 0002 Configure Subprojects in beforeEvaluate
description: Subprojects are configured in beforeEvaluate, after the root script and before the module's own build file.
tags:
  - agents/decision
date: 2026-11-08
status: accepted
related:
  - "[[plugin-design]]"
---

# 0002 Configure Subprojects in beforeEvaluate

## Context

The convention values come from the root `mcengineBuild { }` block, and a module's own `publishing { }` block must already see `maven-publish`.

## Decision

Configure each subproject with a build file in its `beforeEvaluate` hook.

## Consequences

Root values are final when modules are configured, and module build files can extend what the plugin applied. Moving the work to `afterEvaluate` or to apply time breaks one of those two.

## Evidence

- `src/main/groovy/io/github/mcengine/gradleplugin/MCEngineBuildPlugin.groovy`
- [[2026-11-08-gradle-convention-plugin]]
