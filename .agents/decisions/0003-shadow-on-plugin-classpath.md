---
name: 0003 Shadow on the Plugin Classpath
description: Shadow is an implementation dependency of the plugin and is applied automatically to the shadow modules.
tags:
  - agents/decision
date: 2026-11-08
status: accepted
related:
  - "[[plugin-design]]"
---

# 0003 Shadow on the Plugin Classpath

## Context

Consumers shade the server jar of the engine module and need one Shadow version across the family.

## Decision

Declare `com.gradleup.shadow:shadow-gradle-plugin:9.4.1` as `implementation` and apply it to `shadowModules` (default `engine`).

## Consequences

Consumers drop the version from `id 'com.gradleup.shadow'`, because Gradle refuses a version for a plugin already on the classpath. Changing the Shadow version changes every consumer's shaded jar.

## Evidence

- `build.gradle` (dependencies block)
- [[2026-11-08-gradle-convention-plugin]]
