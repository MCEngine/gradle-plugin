---
name: 0008 Server Jar From Bukkit
description: The bukkit module builds the server jar when a build has no shadow module, so a plugin needs no platforms/engine.
tags:
  - agents/decision
date: 2026-12-24
status: accepted
related:
  - "[[plugin-design]]"
---

# 0008 Server Jar From Bukkit

## Context

Since every plugin moved to one universal jar, `platforms/engine` held only `plugin.yml`, `config.yml` and tests, next to a `bukkit` module that held all the code. The owner asked to drop it. MCLibs is the exception: its engine holds the Folia scheduler, compiled against the Folia API.

## Decision

With `pluginName` set, `bukkit` builds the server jar when no subproject matches `shadowModules`. The default of `shadowModules` stays `['engine']`, so deleting the module is the whole switch and a build that keeps it changes nothing.

`bukkit` is also a published library, so the library stays thin: Shadow's variant is kept out of the `java` component, `tools` is added through the `bundledModules` configuration that only `runtimeClasspath` extends, and `plugin.yml` is left out of the library jar. The server jar goes to the root `build/libs/`, because `bukkit/build/libs/` holds the library jar and the Release workflow needs a folder with exactly one jar.

## Consequences

A server plugin has one module less. Its server jar moved from `platforms/engine/build/libs/` to `build/libs/`; the shared Release workflow looks in both.

## Evidence

- `src/main/groovy/io/github/mcengine/gradleplugin/BukkitModule.groovy`
- `src/functionalTest/groovy/io/github/mcengine/gradleplugin/ServerPluginFunctionalTest.groovy`
- [[2026-12-24-server-jar-from-bukkit]]
