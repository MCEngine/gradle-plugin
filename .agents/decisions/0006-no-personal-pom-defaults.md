---
name: 0006 No Personal POM Defaults
description: developerId, developerName and developerUrl have no default, and 0.2.0 shipped the change.
tags:
  - agents/decision
date: 2026-12-03
status: accepted
related:
  - "[[plugin-publishing]]"
---

# 0006 No Personal POM Defaults

## Context

The Gradle Plugin Portal rejected 0.1.2 as company-specific or personal, and the old POM defaults named a person.

## Decision

Remove the three developer defaults. A POM has no `<developers>` block unless the build sets `developerId` and the other properties. Ship it as 0.2.0, not a patch, because the POM every consumer publishes changes.

## Consequences

Consumers that want a developers block set the three properties in `mcengineBuild { }`.

## Evidence

- [[2026-12-03-plugin-portal-approval]]
- `wiki/logs/0/2/0/CHANGELOG.md`
