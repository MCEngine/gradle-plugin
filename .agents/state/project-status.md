---
name: Project Status
description: Current state of MCEngine/gradle-plugin, including implemented capabilities, build and test health, and versions.
tags:
  - agents/state
updated: 2026-12-04
---

# Project Status

> [!abstract] Snapshot
> Version 0.2.0 of the `io.github.mcengine.build-logic` convention plugin is released. Its design and tests are documented in `.agents/`. The Plugin Portal resubmission is pending, see [[open-work]].

## Implemented Capabilities

- Identity, Java toolchain, UTF-8 and repositories on every module: complete, see [[plugin-design]]
- GitHub Packages publishing of the listed modules with repository-qualified artifactIds: complete, see [[plugin-publishing]]
- Shadow on the shadow modules: complete, see [[0003-shadow-on-plugin-classpath]]
- TestKit functional tests: complete, see [[functional-tests]]
- Publish and Release through the shared workflows: complete, see [[plugin-publishing]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | not run | 2026-12-04 |
| Functional tests | `./gradlew functionalTest` | not run | 2026-12-04 |

## Versions and Environment

- Plugin version `0.2.0`: `project-version` in `gradle.properties`.
- Gradle wrapper 9.5.0: `gradle/wrapper/gradle-wrapper.properties`.
- Java 17 bytecode, Groovy: `build.gradle`.
- `com.gradle.plugin-publish` 2.2.1 and `shadow-gradle-plugin` 9.4.1: `build.gradle`.

## Last Change

- [[2026-12-04-update-agent-docs|2026-12-04 Update Agent Docs]]
