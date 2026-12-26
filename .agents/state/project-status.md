---
name: Project Status
description: Current state of MCEngine/gradle-plugin, including implemented capabilities, build and test health, and versions.
tags:
  - agents/state
updated: 2026-12-26
---

# Project Status

> [!abstract] Snapshot
> Version 0.6.0 of the `io.github.mcengine.build-logic` convention plugin is released on GitHub Packages and the Gradle Plugin Portal. Planned work is in [[open-work]].

## Implemented Capabilities

- Identity, Java toolchain, UTF-8 and repositories on every module: complete, see [[plugin-design]]
- GitHub Packages publishing of the listed modules with repository-qualified artifactIds: complete, see [[plugin-publishing]]
- Shadow on the shadow modules: complete, see [[0003-shadow-on-plugin-classpath]]
- Server plugin conventions behind `pluginName`, and `packageRepositories`: complete, see [[plugin-design]]
- Server jar from `bukkit` in builds without a shadow module: complete, see [[0008-server-jar-from-bukkit]]
- `LICENSE` of the repository inside the server jar: complete, see [[plugin-design]]
- Skills for consumer builds in `skills/`: complete
- TestKit functional tests: complete, see [[functional-tests]]
- Publish and Release through the shared workflows: complete, see [[plugin-publishing]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | passed | 2026-12-26 |
| Functional tests | `./gradlew functionalTest` | 19 passed | 2026-12-26 |

## Versions and Environment

- Plugin version `0.6.0`: `project-version` in `gradle.properties`.
- Gradle wrapper 9.9.4: `gradle/wrapper/gradle-wrapper.properties`.
- Java 17 bytecode, Groovy: `build.gradle`.
- `com.gradle.plugin-publish` 2.2.1 and `shadow-gradle-plugin` 9.6.1: `build.gradle`.

## Last Change

- [[2026-12-26-license-in-server-jar|2026-12-26 License in the Server Jar]]
