# What the plugin configures

`io.github.mcengine.build-logic` is applied once, to the root project of a plugin build.
It then configures the root and every subproject.

## Every project

| Setting | Value |
|---|---|
| `group` | `project-group` from `gradle.properties`, when set |
| `version` | `project-version` from `gradle.properties`, when set |
| Repositories | `mavenCentral()` |

The root project also gets a `clean` task that deletes its `build/` folder, unless the
root build declares one itself.

## Every module

A subproject without a `build.gradle` (an intermediate folder such as `platforms`) is
left bare, unless [`pluginName`](extension.md) is set and it has a `src` folder. The
others get:

* the `java` plugin;
* the Java toolchain, 25 unless [`javaVersion`](extension.md) says otherwise;
* `UTF-8` encoding for every `JavaCompile` task.

## Published modules

A subproject whose name or path is in [`publishedModules`](extension.md) (default `api`,
`common`, `bukkit`) also gets `maven-publish` and the settings in
[Publishing](publishing.md). If it declares no publication of its own — MCStory's
`tools` — the plugin adds `mavenJava` from its `java` component.

## Shaded modules

A subproject whose name or path is in [`shadowModules`](extension.md) (default `engine`)
gets `com.gradleup.shadow` applied. Shadow 9.6.1 is a dependency of the plugin, so it is
on the build classpath for every module; any other module can apply it with
`id 'com.gradleup.shadow'` and no version.

With [`pluginName`](extension.md) set and no such subproject in the build, `bukkit` gets
Shadow instead and builds the server jar.

## Server plugins

Setting [`pluginName`](extension.md) says the build is one server plugin, and adds what
every module of one needs. Without it, nothing in this section applies.

| Module | Gets |
|---|---|
| Every module | `java-library`; the SpigotMC and PaperMC repositories; JUnit Jupiter with `useJUnitPlatform()`; its `compileOnly` dependencies on the test classpath; the jar name `{root project}-{module}` |
| `bukkit` | [`bukkitApi`](extension.md) as `compileOnly`; the `api` and `common` modules as `api`; the `tools` module as `compileOnly`; without a shaded module, also the server jar |
| Shaded modules (`engine`), when the build has one | [`engineApi`](extension.md) as `compileOnly`; the `api`, `common`, `tools` and `bukkit` modules, bundled; the jar name `{pluginName}-{version}.jar` |

A module that does not exist is skipped. In the `plugin.yml` of the module that builds
the server jar, `${name}`,
`${version}` and `${group}` are replaced by the plugin name, `project-version` and
`project-group`, so a literal `$` in that file has to be written `\$`.

### Where the server jar comes from

| Layout | `plugin.yml` and `config.yml` in | Server jar |
|---|---|---|
| No shaded module (the usual one) | `bukkit/src/main/resources/` | `build/libs/{pluginName}-{version}.jar` |
| `platforms/engine` | `platforms/engine/src/main/resources/` | `platforms/engine/build/libs/{pluginName}-{version}.jar` |

`bukkit` stays a thin library when it builds the server jar: its published jar holds
neither the other modules nor `plugin.yml`, and its POM does not name `tools`. Keep
`platforms/engine` only when it holds code that must not be in `bukkit`, such as code
compiled against the Folia API.

How `common` and `tools` depend on the other modules differs between plugins, so they
declare it themselves. A module with nothing of its own to declare needs no
`build.gradle`.

## Libraries from other repositories

Each `owner/repository` in [`packageRepositories`](extension.md) adds that repository's
GitHub Packages registry to every module. It is asked only for the group
`io.github.{owner}`, in lower case, and it needs `GITHUB_ACTOR` and `GITHUB_TOKEN`.
No other remote repository is asked for that group, so nobody can offer a library of the
same name on Maven Central. Local folders, such as `mavenLocal()`, are still asked.

## When it happens

Each subproject is configured just before its own build file runs. By then the root
build script has finished, so its `mcengineBuild { }` values are known, and a module's
build file already sees `java` and `maven-publish` applied and can configure them.

Module lists match a subproject by name (`engine`) or by full path
(`:platforms:engine`).
