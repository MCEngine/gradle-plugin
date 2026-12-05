---
name: 0001 Groovy Plugin Compiled for Java 17
description: The plugin is written in Groovy with CompileStatic and compiled for Java 17 bytecode.
tags:
  - agents/decision
date: 2026-11-08
status: accepted
related:
  - "[[plugin-build]]"
---

# 0001 Groovy Plugin Compiled for Java 17

## Context

The plugin runs inside the consumer's Gradle daemon, not on the Java 25 toolchain it configures.

## Decision

Write the plugin in Groovy with `@CompileStatic` and compile it with `sourceCompatibility`, `targetCompatibility` and `options.release` set to 17, the lowest JVM Gradle 9 runs on.

## Consequences

Any Gradle 9 daemon can load the plugin. Do not raise the bytecode level without checking the consumers' daemons.

## Evidence

- `build.gradle` (comment above the Java 17 settings)
- [[2026-11-08-gradle-convention-plugin]]
