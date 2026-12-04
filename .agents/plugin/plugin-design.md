---
name: Plugin Design
description: How MCEngineBuildPlugin applies its conventions to a consumer build, and the design rules a change to the plugin source must keep.
tags:
  - agents/domain
  - area/plugin
related:
  - "[[functional-tests]]"
  - "[[0002-configure-subprojects-in-before-evaluate]]"
source-paths:
  - src/main/groovy/io/github/mcengine/gradleplugin/
updated: 2026-12-04
---

# Plugin Design

`MCEngineBuildPlugin` and the `mcengineBuild { }` extension (`MCEngineBuildExtension`) in `src/main/groovy/io/github/mcengine/gradleplugin/` are the whole plugin. What the plugin configures, for a maintainer, is in `wiki/information/conventions.md`, and every `mcengineBuild { }` property is in `wiki/information/extension.md`. This file holds the rules behind them.

## Structure

| Path | Role |
|------|------|
| `src/main/groovy/io/github/mcengine/gradleplugin/MCEngineBuildPlugin.groovy` | Plugin entry: `apply`, `createExtension`, `applyIdentity`, `configureSubproject` and the publishing and Shadow helpers. |
| `src/main/groovy/io/github/mcengine/gradleplugin/MCEngineBuildExtension.groovy` | The `mcengineBuild { }` extension: abstract `Property` and `ListProperty` getters with a Javadoc line per default. |

## Rules and Invariants

- **Root project only.** `apply` throws a `GradleException` when applied to a subproject.
- **Subprojects are configured in `beforeEvaluate`.** The root script has finished, so its `mcengineBuild { }` values are known, and the module's own `publishing { }` already sees `maven-publish`. Do not move this to `afterEvaluate` or to plugin apply time. See [[0002-configure-subprojects-in-before-evaluate]].
- **Subprojects with no build file stay bare**, so intermediate folders such as `platforms` get no `java` plugin.
- **Extension values are read once.** Every property is in the `values` list of `createExtension` and uses `finalizeValueOnRead()`, so the first configured subproject fixes them for all.
- **Module lists are set, not conventions.** `publishedModules` (default `api`, `common`, `bukkit`) and `shadowModules` (default `engine`) start with `set(...)`, so `publishedModules.add('tools')` extends the default. See [[0005-module-lists-set-not-convention]].
- **Modules match by name or by full path** (`engine` or `:platforms:engine`).
- **The artifactId is `${rootProject.name}-${project.name}`**, so two plugins in one group do not both publish `api`. See [[0004-repository-qualified-artifact-ids]].
- **A listed module with no publication of its own still gets `mavenJava`** from the `java` component.
- **Missing `git-org-name` or `git-repository` fails the build** with a message naming the property, but only for a module that publishes.
- **`developerId`, `developerName` and `developerUrl` have no default.** An unset or empty `developerId` leaves the POM `<developers>` block out. See [[0006-no-personal-pom-defaults]].
- **Credentials come from `GITHUB_ACTOR` and `GITHUB_TOKEN`** through providers, so the configuration cache stays valid.
- **Groovy with `@CompileStatic`, compiled for Java 17.** See [[0001-groovy-plugin-for-java-17]].
- **Shadow is an `implementation` dependency** (`com.gradleup.shadow:shadow-gradle-plugin`), so it lands on the consumer's classpath. See [[0003-shadow-on-plugin-classpath]].

^design-rules

## Related

- [[functional-tests|Functional Tests]]: how each rule is covered by TestKit.
- [[plugin-publishing|Plugin Publishing]]: why the id, extension names and Shadow version are public contracts.
