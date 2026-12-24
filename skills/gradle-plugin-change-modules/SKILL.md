---
name: gradle-plugin-change-modules
description: Lets a build that uses io.github.mcengine.build-logic choose which modules are published to GitHub Packages and which are shaded. Use it when another plugin must compile against one more module, or the server jar is built by a different module.
metadata:
  tags: agents/skill plugin/gradle-plugin
  updated: "2026-12-24"
---

# Change the Published or Shaded Modules

Outcome: the listed modules are published or shaded, and no others.

## When to Use

- One more module, such as `tools`, must be published, or one must stop being published.
- The server jar comes from a module that is not named `engine`.

## Prerequisites

- The root `build.gradle` applies `io.github.mcengine.build-logic`.
- A published build has `git-org-name` and `git-repository` in `gradle.properties`.

## Steps

1. Set the lists in the root `build.gradle`. A module is matched by name (`engine`) or full path
   (`:platforms:engine`).

| Property | Default | Effect |
|---|---|---|
| `publishedModules` | `['api', 'common', 'bukkit']` | `maven-publish` to GitHub Packages as `{rootProject.name}-{module}` |
| `shadowModules` | `['engine']` | the plugin `com.gradleup.shadow` |

2. `add` keeps the default, `=` replaces it:

```groovy
mcengineBuild {
    pluginName = 'ExamplePlugin'
    publishedModules.add('tools')
    shadowModules = [':platforms:engine']
}
```

3. A listed module needs a `build.gradle`, or with `pluginName` set a `src` folder, and must be in `settings.gradle`.
4. With `pluginName` set, every shaded module is a server jar: it bundles `api`, `common`, `tools` and `bukkit` and
   is named `{pluginName}-{version}.jar`.
5. A published module with no publication of its own publishes its `java` component. A module that declares a
   `publishing { }` block must be in `publishedModules`.
6. Do not rename a published module or the root project: consumers use `{project-group}:{rootProject.name}-{module}`.

## Verification

```bash
./gradlew build publishToMavenLocal
```

Under `~/.m2/repository/` (`project-group` as folders) there is one folder per published module.
