---
name: Plugin Design
description: How MCEngineBuildPlugin applies its conventions to a consumer build, and the design choices a change must keep.
---

# Plugin Design

What the plugin configures, for a maintainer, is in `wiki/information/conventions.md`, and
every `mcengineBuild { }` property is in `wiki/information/extension.md`. This file holds the
choices behind them.

## Rules

* **Root project only.** `apply` throws when applied to a subproject.
* **Subprojects are configured in `beforeEvaluate`.** The root script has finished, so its
  `mcengineBuild { }` values are known, and the module's own `publishing { }` already sees
  `maven-publish`. Do not move this to `afterEvaluate` or to plugin apply time.
* **Subprojects with no build file stay bare**, so intermediate folders such as `platforms`
  get no `java` plugin.
* **Extension values are read once.** Every property uses `finalizeValueOnRead()`, so the
  first configured subproject fixes them for all.
* **Module lists are set, not conventions.** `publishedModules` and `shadowModules` start
  with `set(...)`, so `publishedModules.add('tools')` extends the default. A convention made
  `add` drop the defaults.
* **Modules match by name or by full path** (`engine` or `:platforms:engine`).
* **The artifactId is `${rootProject.name}-${project.name}`**, so two plugins in one group do
  not both publish `api`.
* **A listed module with no publication of its own still gets `mavenJava`** from the `java`
  component.
* **Missing `git-org-name` or `git-repository` fails the build** with a message naming the
  property, but only for a module that publishes.
* **Credentials come from `GITHUB_ACTOR` and `GITHUB_TOKEN`** through providers, so the
  configuration cache stays valid.
* **Groovy with `@CompileStatic`, compiled for Java 17.** The plugin runs inside the
  consumer's Gradle daemon, not on the Java 25 toolchain it configures.
* **Shadow is an `implementation` dependency** (`com.gradleup.shadow:shadow-gradle-plugin`),
  so it lands on the consumer's classpath. A consumer must drop the version from its own
  `id 'com.gradleup.shadow'`, because Gradle refuses a version for a plugin already on the
  classpath.
