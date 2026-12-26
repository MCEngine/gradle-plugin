---
name: Plugin Design
description: How MCEngineBuildPlugin applies its conventions to a consumer build, and the design rules a change to the plugin source must keep.
tags:
  - agents/domain
  - area/plugin
related:
  - "[[functional-tests]]"
  - "[[0007-server-plugin-conventions-by-name]]"
  - "[[0008-server-jar-from-bukkit]]"
  - "[[0002-configure-subprojects-in-before-evaluate]]"
source-paths:
  - src/main/groovy/io/github/mcengine/gradleplugin/
updated: 2026-12-25
---

# Plugin Design

The plugin is the classes in `src/main/groovy/io/github/mcengine/gradleplugin/`, one responsibility each. What the plugin configures, for a maintainer, is in `wiki/information/conventions.md`, and every `mcengineBuild { }` property is in `wiki/information/extension.md`. This file holds the rules behind them.

## Structure

| Path | Role |
|------|------|
| `MCEngineBuildPlugin.groovy` | Plugin entry. Decides which convention each module gets (`configureSubproject`), and sets the identity of every project (`applyIdentity`). |
| `MCEngineBuildExtension.groovy` | The `mcengineBuild { }` extension: abstract `Property` and `ListProperty` getters with a Javadoc line per default. |
| `ExtensionDefaults.groovy` | Creates the extension, sets every default and finalizes the values on read. |
| `JavaConvention.groovy` | The `java` plugin, the toolchain and UTF-8 on one module. |
| `PublishingConvention.groovy` | `maven-publish`, the artifactId, the POM and the default publication of one module. |
| `PackageRepositories.groovy` | The registries in `packageRepositories`, each limited to its owner's group. Every other remote repository is closed for that group. |
| `ServerPluginConvention.groovy` | What a server plugin's module gets when `pluginName` is set, and which module builds the server jar. |
| `ServerRepositories.groovy` | The SpigotMC and PaperMC repositories. |
| `TestConvention.groovy` | JUnit Jupiter, with `compileOnly` on the test classpath. |
| `BukkitModule.groovy` | The dependencies of `bukkit`, and its server jar when the build has no shadow module. |
| `EngineModule.groovy` | A shadow module that builds the server jar: the Folia API and the bundled modules. |
| `ServerJar.groovy` | What both share: the name of the shadow jar and the expanded `plugin.yml`. |
| `GitHubPackages.groovy` | Declares one GitHub Packages repository with the credentials of the environment. |

## Rules and Invariants

- **Root project only.** `apply` throws a `GradleException` when applied to a subproject.
- **Subprojects are configured in `beforeEvaluate`.** The root script has finished, so its `mcengineBuild { }` values are known, and the module's own `publishing { }` already sees `maven-publish`. Do not move this to `afterEvaluate` or to plugin apply time. See [[0002-configure-subprojects-in-before-evaluate]].
- **Subprojects with no build file stay bare**, so intermediate folders such as `platforms` get no `java` plugin. With `pluginName` set, a subproject that has a `src` folder is a module even without a build file.
- **Everything specific to a server plugin is behind `pluginName`.** A build that does not set it must get exactly the generic conventions. See [[0007-server-plugin-conventions-by-name]].
- **Extension values are read once.** Every property is in the `values` list of `ExtensionDefaults.create` and uses `finalizeValueOnRead()`, so the first configured subproject fixes them for all.
- **Module lists are set, not conventions.** `publishedModules` (default `api`, `common`, `bukkit`) and `shadowModules` (default `engine`) start with `set(...)`, so `publishedModules.add('tools')` extends the default. See [[0005-module-lists-set-not-convention]].
- **Modules match by name or by full path** (`engine` or `:platforms:engine`).
- **A group of `packageRepositories` is only looked up in GitHub Packages** and in local folders such as `mavenLocal()`, never in Maven Central, SpigotMC, PaperMC or a remote repository a module adds. Keep it so: a stranger could offer a library of the same name there.
- **The artifactId is `${rootProject.name}-${project.name}`**, so two plugins in one group do not both publish `api`. See [[0004-repository-qualified-artifact-ids]].
- **A listed module with no publication of its own still gets `mavenJava`** from the `java` component.
- **`bukkit` builds the server jar when no shadow module exists**, into the root `build/libs/`. Its published library stays thin: Shadow's variant is off, `tools` is only in the `bundledModules` configuration, and `plugin.yml` is left out of the library jar. See [[0008-server-jar-from-bukkit]].
- **The server jar carries the `LICENSE` of the repository** as `META-INF/LICENSE`, because every license here asks for its text beside each copy. A build without the file gets nothing. `ServerJar` adds it.
- **Missing `git-org-name` or `git-repository` fails the build** with a message naming the property, but only for a module that publishes.
- **`developerId`, `developerName` and `developerUrl` have no default.** An unset or empty `developerId` leaves the POM `<developers>` block out. See [[0006-no-personal-pom-defaults]].
- **Credentials come from `GITHUB_ACTOR` and `GITHUB_TOKEN`** through providers, so the configuration cache stays valid.
- **Groovy with `@CompileStatic`, compiled for Java 17.** See [[0001-groovy-plugin-for-java-17]].
- **Shadow is an `implementation` dependency** (`com.gradleup.shadow:shadow-gradle-plugin`), so it lands on the consumer's classpath. See [[0003-shadow-on-plugin-classpath]].

^design-rules

## Related

- [[functional-tests|Functional Tests]]: how each rule is covered by TestKit.
- [[plugin-publishing|Plugin Publishing]]: why the id, extension names and Shadow version are public contracts.
