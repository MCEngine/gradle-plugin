---
name: Plugin Build
description: The Gradle build of MCEngine/gradle-plugin, its identity, version carrier, build settings and the commands that build and test it.
tags:
  - agents/domain
  - area/build
related:
  - "[[functional-tests]]"
  - "[[plugin-publishing]]"
source-paths:
  - build.gradle
  - gradle.properties
  - settings.gradle
  - gradle/wrapper/gradle-wrapper.properties
updated: 2026-12-04
---

# Plugin Build

A single-project Gradle build (`rootProject.name` is `gradle-plugin` in `settings.gradle`) that produces the `io.github.mcengine.build-logic` plugin jar and its plugin marker.

## Identity

- Coordinates: group `io.github.mcengine` (`project-group`), artifact `gradle-plugin`.
- Plugin id `io.github.mcengine.build-logic`, implementation class `io.github.mcengine.gradleplugin.MCEngineBuildPlugin`, declared in `gradlePlugin { }` in `build.gradle`.
- **Version carrier:** `project-version` in `gradle.properties`. Do not change it outside a release, see [Release a Version](../skills/release-a-version/SKILL.md). ^version-carrier

## Structure

| Path | Role |
|------|------|
| `build.gradle` | Plugins `java-gradle-plugin`, `groovy`, `maven-publish`, `com.gradle.plugin-publish` 2.2.1. Java 17 bytecode, Shadow as `implementation`, the `functionalTest` source set and task, `gradlePlugin { }`, and the `GitHubPackages` repository. |
| `gradle.properties` | `project-group`, `git-org-name`, `git-repository`, `project-version`, and configuration cache, parallel and build cache on. |
| `gradle/wrapper/gradle-wrapper.properties` | Gradle wrapper 9.9.4. |

## Commands

| Command | Purpose |
|---------|---------|
| `./gradlew build` | Compile, then run `check`, which depends on `functionalTest`. This is the full verification. |
| `./gradlew functionalTest` | Only the TestKit tests, see [[functional-tests]]. |
| `./gradlew publishToMavenLocal` | Publish locally to try the plugin from a consumer build. |

^build-commands

## Rules and Invariants

- Keep Java 17 bytecode (`sourceCompatibility`, `targetCompatibility` and `options.release = 17`). The plugin runs inside the consumer's Gradle daemon, see [[0001-groovy-plugin-for-java-17]].
- `check` depends on `functionalTest`. Keep that dependency so `./gradlew build` runs the TestKit suite.

## Related

- [[plugin-publishing|Plugin Publishing]]: where the build output goes.
