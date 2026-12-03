---
name: Publishing Rules
description: Where MCEngine/gradle-plugin publishes itself, which workflow inputs and secrets that needs, and what a change to publishing must keep.
---

# Publishing Rules

How a consumer's modules are published, and this plugin's own coordinates, are in
`wiki/information/publishing.md`.

## Where it goes

* **GitHub Packages:** the plugin jar and the plugin marker, through the `GitHubPackages`
  repository in `build.gradle`, using `GITHUB_ACTOR` and `GITHUB_TOKEN`.
* **Gradle Plugin Portal:** through `com.gradle.plugin-publish`. The Publish caller passes
  `publish-plugin-portal: true` and `secrets: inherit`, so the shared workflow can read
  `GRADLE_PUBLISH_KEY` and `GRADLE_PUBLISH_SECRET`.
* **GitHub release:** Release attaches `build/libs/gradle-plugin-{version}.jar`, named in the
  `jars` input of `.github/workflows/release.yml`.

## Rules

* **The plugin id `io.github.mcengine.build-logic` and the coordinates
  `io.github.mcengine:gradle-plugin` are public.** Every consumer build names them.
* **The Shadow version on the classpath is the family's Shadow version.** Changing it changes
  every consumer's shaded jar on their next plugin upgrade.
* **Keep the `gradlePlugin { }` display name, description and tags accurate**, since the
  Plugin Portal shows them. They describe what the plugin does for any multi-module
  Bukkit, Spigot, Paper or Folia build, not for one organization: the portal rejected
  0.1.2 as "company-specific or personal" and "trivial".
* **The portal `website` is the documentation,
  <https://mcengine.github.io/mcengine/gradle-plugin/>.** Its source is
  `docs/mcengine/gradle-plugin/` in `MCEngine/mcengine.github.io`; update it with any
  change a user would notice.
* **No extension convention names a person or an organization.** The `developer*`
  properties are unset by default; each consumer sets its own.
