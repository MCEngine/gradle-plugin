---
name: 0004 Repository-Qualified Artifact Ids
description: Published modules use the artifactId rootProject.name-project.name.
tags:
  - agents/decision
date: 2026-11-08
status: accepted
related:
  - "[[plugin-design]]"
---

# 0004 Repository-Qualified Artifact Ids

## Context

Several plugins publish modules with the same names (`api`, `common`, `bukkit`) under one group.

## Decision

Set `artifactId` to `${rootProject.name}-${project.name}`.

## Consequences

Two plugins in one group do not collide on `api`. A consumer's artifact name changes if it renames its root project.

## Evidence

- `src/main/groovy/io/github/mcengine/gradleplugin/MCEngineBuildPlugin.groovy`
- [[2026-11-08-gradle-convention-plugin]]
