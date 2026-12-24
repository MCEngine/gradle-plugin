# Migrating a plugin

Moves an existing plugin from its copied root `build.gradle` to the convention plugin
without changing what it builds or publishes.

## Before

Every plugin's root `build.gradle` carries the same blocks: `allprojects { }` setting
`group`, `version` and `mavenCentral()`; `subprojects { }` applying `java`, the Java 25
toolchain, and — for `api`, `common` and `bukkit` — `maven-publish` with the
`GitHubPackages` repository, the `${rootProject.name}-${project.name}` artifactId and the
POM; and a root `clean` task.

## Steps

1. Remove `pluginManagement { }` from `settings.gradle`, as in
   [Applying the plugin](applying-the-plugin.md), step 1.
2. Replace the root `build.gradle` with the `plugins { }` block and an
   `mcengineBuild { }` block that sets `pluginName` and anything that differs from the
   defaults:

   | The old build… | Becomes |
   |---|---|
   | publishes `api`, `common`, `bukkit` | nothing, the default |
   | also publishes `tools` | `publishedModules.add('tools')` |
   | compiles `bukkit` against the Paper API | `bukkitApi = 'io.papermc.paper:paper-api:…'` |
   | declares the GitHub Packages registry of another plugin | `packageRepositories = ['MCOriax/mcidentity']` |

3. Remove from every module build what the [conventions](../information/conventions.md)
   already do: `plugins { }`, `repositories { }`, `publishing { }`, `base { }`,
   `test { }`, the server API, JUnit, and the `jar`, `shadowJar`, `processResources` and
   export blocks of the server jar. Delete a build file that ends up empty.
4. If `platforms/engine` holds only `plugin.yml`, `config.yml` and tests, move them to
   `bukkit` and delete the module, as below.
5. Leave `gradle.properties` and the workflows as they are.

A build that sets no `pluginName` keeps working with its module builds unchanged, except
that a `version` on `id 'com.gradleup.shadow'` has to go.

## Removing `platforms/engine`

From 0.5.0 `bukkit` builds the server jar when the build has no shaded module.

1. Move `platforms/engine/src/main/resources/` to `bukkit/src/main/resources/`, and its
   tests to `bukkit/src/test/`.
2. Remove `include 'platforms:engine'` from `settings.gradle`, and the folder.
3. Point tests and scripts that read the old paths at the new ones. The server jar is in
   `build/libs/`.

Keep the module when it holds code that must not be in `bukkit`.

## Check the result

```powershell
.\gradlew.bat build; .\gradlew.bat publishToMavenLocal
```

The build passes, the server jar is in `build\libs\`, and
`~\.m2\repository\{group path}\` holds one folder per published module. For MCStory:
`mcstory-api`, `mcstory-common` and `mcstory-bukkit`, each POM with
`<url>https://github.com/MCIpos/mcstory</url>`.

To try an unreleased change to the plugin, point `settings.gradle` at a local clone and drop the version from the root `plugins { }`
block:

```groovy
pluginManagement {
    includeBuild '../gradle-plugin'
}
```

## What can go wrong

| Message | Cause |
|---|---|
| `Plugin [id: 'io.github.mcengine.build-logic', version: '…'] was not found` | `settings.gradle` has a `pluginManagement` block without `gradlePluginPortal()`, or the version is not on the portal yet. |
| `the plugin is already on the classpath with an unknown version` | A module still names a version for `com.gradleup.shadow`. |
| `Could not find method publishing()` in a module | The module is not in `publishedModules` but its build file declares a publication. Add it to the list. |
| `publishes to GitHub Packages but has no git-org-name` | `gradle.properties` lacks `git-org-name` or `git-repository`. |
| `apply it to the root project, not :api` | The plugin was applied in a module build. Apply it once, in the root. |
