---
name: 0007 Server Plugin Conventions By Name
description: Setting pluginName turns on every convention specific to a server plugin; without it the plugin stays generic.
tags:
  - agents/decision
date: 2026-12-22
status: accepted
related:
  - "[[plugin-design]]"
---

# 0007 Server Plugin Conventions By Name

## Context

Consumer plugins repeated the server APIs, JUnit, the sibling module dependencies and the engine jar in every module build. Adding them unconditionally would break the builds that already declare them.

## Decision

`pluginName` is the switch. Set, it names the server jar and applies `ServerPluginConvention` to every module. Unset, a build gets what 0.2.0 gave it. How `common` and `tools` depend on other modules differs between plugins, so the convention does not touch those edges.

## Consequences

A consumer root build is the plugin id and one name, and most module builds shrink to their own dependencies. The server API and JUnit versions are defaults of this plugin, so moving every consumer to a new Minecraft version is one release here.

## Evidence

- `src/main/groovy/io/github/mcengine/gradleplugin/ServerPluginConvention.groovy`
- `src/functionalTest/groovy/io/github/mcengine/gradleplugin/ServerPluginFunctionalTest.groovy`
- [[2026-12-22-server-plugin-conventions]]
