---
name: Agent Entry File
description: Entry point for AI agents working in MCEngine/gradle-plugin. Summarizes the repository and links to detailed docs, skills, current state, and history.
tags:
  - agents/entry
updated: 2026-12-04
---

# Agent Entry File

> [!info] Audience
> This file and everything under `.agents/` are written for AI agents working in this repository. Human-facing documentation lives in `README.md` and `wiki/`.

`MCEngine/gradle-plugin` builds `io.github.mcengine.build-logic`, a Gradle convention plugin that replaces the root `build.gradle` each MCEngine-family Minecraft plugin copied. Applied to a plugin's root project, it sets group and version, the Java toolchain and repositories on every module, GitHub Packages publishing on the listed modules, and Shadow on the engine module. Consumer builds apply it; it is published to GitHub Packages and the Gradle Plugin Portal.

## Tech Stack

- Groovy plugin with `@CompileStatic`, Java 17 bytecode, from `build.gradle`.
- Gradle wrapper 9.9.4, `java-gradle-plugin`, `maven-publish`, `com.gradle.plugin-publish` 2.2.1.
- `com.gradleup.shadow:shadow-gradle-plugin:9.6.1` on the plugin classpath; Gradle TestKit with JUnit Jupiter for tests.

## Repository Map

| Path | Purpose |
|------|---------|
| `src/main/groovy/io/github/mcengine/gradleplugin/` | `MCEngineBuildPlugin`, the `mcengineBuild { }` extension and one class per convention. |
| `src/functionalTest/` | TestKit tests against a sample plugin layout. |
| `build.gradle`, `settings.gradle`, `gradle.properties` | The plugin build, its publishing and `project-version`. |
| `.github/workflows/` | `publish.yml` and `release.yml`, callers of the shared workflows. |
| `skills/` | Published skills for builds that use the plugin, one job per file. |
| `wiki/` | Human documentation and per-version change logs in `wiki/logs/`. |

## Key Boundaries

- The plugin runs in the consumer's Gradle daemon, so it targets Java 17 bytecode, see [Plugin Build](.agents/gradle-build/plugin-build.md).
- The plugin id, coordinates, extension properties and Shadow version are public contracts, see [Plugin Publishing](.agents/release/plugin-publishing.md).
- Subprojects are configured in `beforeEvaluate`, and the plugin applies to the root project only, see [Plugin Design](.agents/plugin/plugin-design.md).

## External Integrations

- Publish and Release call the shared `MCEngine/actions` workflows at `@master`, see [Plugin Publishing](.agents/release/plugin-publishing.md).
- Consumer builds (such as MCStory) apply `io.github.mcengine.build-logic`; the contract is in [Plugin Design](.agents/plugin/plugin-design.md).

## Documentation

- [Plugin Design](.agents/plugin/plugin-design.md): what the plugin applies and the rules a source change must keep
- [Plugin Build](.agents/gradle-build/plugin-build.md): identity, build files, version carrier and commands
- [Functional Tests](.agents/testing/functional-tests.md): the TestKit suite and its rules
- [Plugin Publishing](.agents/release/plugin-publishing.md): where releases go and the public contracts

## Skills

For changing this repository:

- [Add an Extension Property](.agents/skills/add-extension-property/SKILL.md): a new `mcengineBuild { }` setting
- [Add a Subproject Convention](.agents/skills/add-subproject-convention/SKILL.md): a new convention applied to modules
- [Add a Functional Test](.agents/skills/add-functional-test/SKILL.md): cover a behavior with TestKit
- [Release a Version](.agents/skills/release-a-version/SKILL.md): a `release/{version}` pull request
- [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md): keep these docs current

For using the plugin in another build (published, public contract only):

- [gradle-plugin-apply-build-logic](skills/gradle-plugin-apply-build-logic/SKILL.md): set up a plugin build.
- [gradle-plugin-change-modules](skills/gradle-plugin-change-modules/SKILL.md): choose published and shaded modules.

## State and History

- [Project Status](.agents/state/project-status.md): current state of the repository
- [Open Work](.agents/state/open-work.md): in-progress and planned work
- [Known Issues](.agents/state/known-issues.md): known bugs and limitations
- [History Index](.agents/history/history-index.md): chronological record of changes
- [Decisions Index](.agents/decisions/decisions-index.md): significant technical decisions

## Working Rules

- Before starting a task, read Project Status and Open Work.
- Do not change `project-version` outside a release.
- After changing the repository, update the affected `.agents/` files and add a history entry, as described in [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md).
