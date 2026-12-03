---
name: Repository Map
description: Orientation for agents in MCEngine/gradle-plugin, covering its identity, layout, commands, version carrier and release flow.
---

# Repository Map

## Identity

* Repository `MCEngine/gradle-plugin`, a single-project Gradle build (`rootProject.name` is
  `gradle-plugin`).
* It builds the `io.github.mcengine.build-logic` convention plugin, the root `build.gradle`
  that MCEngine-family Minecraft plugins used to copy.
* Coordinates: group `io.github.mcengine`, artifact `gradle-plugin`.
* **Version carrier:** `project-version` in `gradle.properties` (currently `0.2.0`).
  Changelogs live at `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md`. `0.1.0` and `0.2.0`
  have one; `v0.1.1` and `v0.1.2` were tagged without a changelog.

## Layout

| Path | What it is |
|---|---|
| `build.gradle` | The plugin build: `java-gradle-plugin`, `groovy`, `maven-publish`, `com.gradle.plugin-publish`, Java 17 bytecode, Shadow as `implementation`, the `functionalTest` source set. |
| `gradle.properties` | `project-group`, `git-org-name`, `git-repository`, `project-version`, and configuration cache, parallel and build cache on. |
| `src/main/groovy/io/github/mcengine/gradleplugin/` | `MCEngineBuildPlugin` and `MCEngineBuildExtension`. |
| `src/functionalTest/groovy/io/github/mcengine/gradleplugin/` | `MCEngineBuildPluginFunctionalTest`, the TestKit tests. |
| `.github/workflows/` | Thin callers of the shared `MCEngine/actions` Publish and Release workflows. |
| `wiki/` | Human docs, indexed by [`project-wiki-index.md`](../../index/project-wiki-index.md). |
| `.agents/skills/` | Step-by-step procedures for repeatable tasks, indexed by [`skills-index.md`](../../index/skills-index.md). |
| `.agents/plans/` | Scratch plans, git-ignored. |

## Commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile, then run `check`, which includes `functionalTest`. This is what verify means. |
| `./gradlew functionalTest` | Only the TestKit tests. |
| `./gradlew publishToMavenLocal` | Try the plugin from a local consumer build. |

The Gradle wrapper is 9.5.0. The tests run on any JDK Gradle 9 supports.

## Release flow

A `release/{version}` pull request that sets `project-version` merges into `master`. The
`MCEngine/actions` Publish workflow then builds, publishes and tags `v{version}`, and Release
attaches `build/libs/gradle-plugin-{version}.jar` to the GitHub release. Where it publishes:
[`../../rules/publishing.md`](../../rules/publishing.md).

## Topic files

Listed in [`../../index/agents-index.md`](../../index/agents-index.md).
