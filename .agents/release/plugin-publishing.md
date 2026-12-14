---
name: Plugin Publishing
description: Where MCEngine/gradle-plugin publishes itself, how a release flows through the shared workflows, and what a change to publishing must keep.
tags:
  - agents/domain
  - area/release
related:
  - "[Release a Version](../skills/release-a-version/SKILL.md)"
  - "[[plugin-build]]"
source-paths:
  - build.gradle
  - .github/workflows/publish.yml
  - .github/workflows/release.yml
updated: 2026-12-04
---

# Plugin Publishing

How a consumer's modules are published, and this plugin's own coordinates, are in `wiki/information/publishing.md`. This file covers where this repository publishes itself.

## Where It Goes

- **GitHub Packages:** the plugin jar and the plugin marker, through the `GitHubPackages` repository in `build.gradle`, using `GITHUB_ACTOR` and `GITHUB_TOKEN`.
- **Gradle Plugin Portal:** through `com.gradle.plugin-publish`. The Publish caller passes `publish-plugin-portal: true` and `secrets: inherit`, so the shared workflow can read `GRADLE_PUBLISH_KEY` and `GRADLE_PUBLISH_SECRET`.
- **GitHub release:** Release attaches `build/libs/gradle-plugin-{version}.jar`, named in the `jars` input of `.github/workflows/release.yml`.

## Release Flow

`.github/workflows/publish.yml` and `release.yml` are thin callers of the shared `MCEngine/actions` workflows at `@master`. A `release/{version}` pull request that sets `project-version` merges into `master`. Publish then builds, publishes and tags `v{version}`, and Release attaches the jar to the GitHub release with `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md` as the notes. `workflow_dispatch` on `master` retries Publish; Release's `tag` input releases an earlier tag. The procedure is [Release a Version](../skills/release-a-version/SKILL.md).

## Rules and Invariants

- **The plugin id `io.github.mcengine.build-logic` and the coordinates `io.github.mcengine:gradle-plugin` are public.** Every consumer build names them.
- **The Shadow version on the classpath is the family's Shadow version** (`9.4.1` in `build.gradle`). Changing it changes every consumer's shaded jar on their next plugin upgrade.
- **Keep the `gradlePlugin { }` display name, description and tags accurate**, since the Plugin Portal shows them. They describe what the plugin does for any multi-module Bukkit, Spigot, Paper or Folia build, not for one organization. See [[2026-12-03-plugin-portal-approval]].
- **The portal `website` is the documentation site, `https://mcengine.github.io/mcengine/gradle-plugin/`**, which `README.md` also links. It is published from the `MCEngine/mcengine.github.io` repository, not from this one.
- **No extension convention names a person or an organization.** See [[0006-no-personal-pom-defaults]].

^publishing-rules

## Related

- [[plugin-build|Plugin Build]]: the build that produces the jar.
