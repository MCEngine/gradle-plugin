---
name: gradle-plugin-apply-build-logic
description: Lets a multi-module Minecraft server plugin build replace its root build script with the io.github.mcengine.build-logic convention plugin. Use it when setting up a new Bukkit, Spigot, Paper or Folia plugin build, or removing copied allprojects and subprojects blocks.
metadata:
  tags: agents/skill plugin/gradle-plugin
  updated: "2026-12-24"
---

# Apply the MCEngine Build Logic Plugin

Outcome: one small root `build.gradle` configures every module and builds `{pluginName}-{version}.jar`.

## When to Use

- A new or existing Gradle build of a server plugin should use `io.github.mcengine.build-logic`.

## Prerequisites

- Gradle 9 with its wrapper.
- A Java 25 JDK that Gradle finds, or the `org.gradle.toolchains.foojay-resolver-convention` settings plugin.
- The plugin is on the Gradle Plugin Portal, so no `pluginManagement` block is needed. If the build has one, it must
  list `gradlePluginPortal()`.

## Steps

1. `settings.gradle`, with the modules you have:

```groovy
plugins {
    id 'org.gradle.toolchains.foojay-resolver-convention' version '1.0.0'
}

rootProject.name = 'exampleplugin'

include 'api'
include 'common'
include 'bukkit'
```

2. `gradle.properties`:

```properties
project-group=io.github.exampleorg
git-org-name=ExampleOrg
git-repository=exampleplugin
project-version=0.1.0
```

`git-org-name` and `git-repository` are required, because `api`, `common` and `bukkit` publish to GitHub Packages.

3. The whole root `build.gradle`:

```groovy
plugins {
    id 'io.github.mcengine.build-logic' version '0.5.0'
}

mcengineBuild {
    pluginName = 'ExamplePlugin'
}
```

Apply it to the root project only. Set every `mcengineBuild` value here; a module cannot change it.

4. Delete from the module builds what the plugin now does: `plugins { id 'java' }`, `repositories`, `publishing`,
   `test`, the server API, JUnit, and `jar`, `shadowJar` and `processResources` setup of the server jar. A module needs a
   `build.gradle` only for its own dependencies. A `com.gradleup.shadow` line in a module must have no version.

5. Declare the dependencies the plugin does not add, for example `common/build.gradle`:

```groovy
dependencies {
    api project(':api')
}
```

6. In `bukkit/src/main/resources/plugin.yml`, use the expanded values. Any other literal `$` in this
   file must be escaped as `\$`.

```yaml
name: ${name}
version: '${version}'
main: ${group}.exampleplugin.bukkit.ExamplePlugin
api-version: '1.20'
```

## What `pluginName` Adds

| Module | Gets |
|---|---|
| every module | `group`, `version`, `mavenCentral()`, Java toolchain 25, UTF-8 |
| every module with a build file or `src` | `java-library`, the SpigotMC and PaperMC repositories, JUnit, jar name `{rootProject.name}-{module}` |
| `bukkit` | the Spigot API, `api` of `:api` and `:common`, `compileOnly` of `:tools`, the expanded `plugin.yml`, and Shadow, which builds the server jar with `api`, `common` and `tools` bundled |
| `platforms:engine`, only if you need it | the server jar instead of `bukkit`, for code compiled against the Folia API |
| `api`, `common`, `bukkit` | publishing to GitHub Packages as `{rootProject.name}-{module}` |

Without `pluginName` you get only identity, the toolchain, publishing and Shadow, and you declare the rest.

## Other Settings

| Property | Default |
|---|---|
| `javaVersion` | `25` |
| `bukkitApi` | `org.spigotmc:spigot-api:26.4-R0.1-SNAPSHOT` |
| `engineApi` | `dev.folia:folia-api:26.3.build.31-stable` |
| `junitVersion` | `6.1.3` |
| `packageRepositories` | `[]` |
| `gitOrgName`, `gitRepository` | from `gradle.properties` |
| `pomUrl` | `https://github.com/{gitOrgName}/{gitRepository}` |
| `developerId`, `developerName`, `developerUrl` | unset; no `developers` block in the POM |

To use libraries that another repository publishes to GitHub Packages:

```groovy
mcengineBuild {
    pluginName = 'ExamplePlugin'
    packageRepositories = ['MCEngine/plugin-libs']
}
```

Such a registry serves only the group `io.github.{owner}` (lower case) and needs the environment variables
`GITHUB_ACTOR` and `GITHUB_TOKEN` (a token with `read:packages`). Publishing needs them too.

## Errors

| Message contains | Fix |
|---|---|
| `apply it to the root project` | Apply the plugin only in the root build. |
| `publishes to GitHub Packages but has no git-org-name` (or `git-repository`) | Add it to `gradle.properties`. |
| `the plugin is already on the classpath with an unknown version` | Remove the Shadow version in the module. |
| `packageRepositories needs 'owner/repository'` | Use exactly `owner/repository`. |

## Verification

```bash
./gradlew build
```

`build/libs/ExamplePlugin-0.1.0.jar` exists.
