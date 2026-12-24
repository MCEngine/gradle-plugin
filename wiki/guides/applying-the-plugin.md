# Applying the plugin

How a plugin repository applies `io.github.mcengine.build-logic`. MCStory is the worked
example; every MCEngine-family plugin has the same layout (`api`, `common`, `tools`,
`bukkit`).

## 1. Clean `settings.gradle`

The plugin is on the Gradle Plugin Portal, which Gradle searches by default, so
`settings.gradle` needs no `pluginManagement { }` block:

```groovy
plugins {
    id 'org.gradle.toolchains.foojay-resolver-convention' version '1.0.0'
}

rootProject.name = 'mcstory'

include 'api'
include 'common'
include 'tools'
include 'bukkit'
```

## 2. Replace the root `build.gradle`

The whole root build:

```groovy
plugins {
    id 'io.github.mcengine.build-logic' version '0.5.0'
}

mcengineBuild {
    pluginName = 'MCStory'
}
```

`pluginName` names the server jar and turns on the
[server plugin conventions](../information/conventions.md). Every other setting is in
[the extension reference](../information/extension.md).

## 3. Keep `gradle.properties`

The plugin reads the names every plugin already has:

```properties
project-group=io.github.mcipos
git-org-name=MCIpos
git-repository=mcstory
project-version=0.2.1
```

## 4. Keep only what is a module's own

`bukkit` holds `plugin.yml` and `config.yml` in `src/main/resources/`, and the server jar
is `build/libs/{pluginName}-{version}.jar`.

Each module's `build.gradle` lists the dependencies nobody else has. `api` usually needs
no file at all. `common`, for example:

```groovy
dependencies {
    api project(':api')
    compileOnly 'com.google.code.gson:gson:2.14.0'
}
```

A module that applies Shadow itself names no version, because the plugin already puts
9.6.1 on the build classpath.

## 5. Give the token access, when needed

Building needs a token only when `packageRepositories` is set, and publishing always
needs one.

* **CI.** The shared `MCEngine/actions` Publish and Release workflows set
  `GITHUB_ACTOR` and `GITHUB_TOKEN` for every step.
* **Local builds.** Use a personal token with `read:packages`. In Windows
  PowerShell 5:

  ```powershell
  $env:GITHUB_ACTOR = "your-login"; $env:GITHUB_TOKEN = "ghp_..."; .\gradlew.bat build
  ```

Moving an existing plugin over step by step, and checking the result, is in
[Migrating a plugin](migrating-a-plugin.md).
