---
name: 2026-12-24 Server Jar From Bukkit
description: Let bukkit build the server jar so plugins can delete platforms/engine, for release 0.5.0.
tags:
  - agents/history
  - area/plugin
date: 2026-12-24
---

# 2026-12-24 Server Jar From Bukkit

## Goal

Plugins whose `platforms/engine` holds only resources can move them to `bukkit` and delete the module.

## Tasks

1. `feat/bukkit-server-jar`: the convention, its tests and its docs.
2. `release/0.5.0`: the version and the change log. MINOR, because a new layout is supported and existing ones build the same.

## Task 1: feat/bukkit-server-jar

- `EngineJar` became `EngineModule` (a module of its own), `BukkitModule` (the server jar from `bukkit`) and `ServerJar` (what both share). Decision: [[0008-server-jar-from-bukkit]].
- Verified with 18 functional tests, and by building 19 plugins from a local publication with `platforms/engine` deleted: every server jar holds the same files, byte for byte, as the jar of the old layout.

## Task 2: release/0.5.0

- `project-version` is 0.5.0, with its change log. Work is in #24.
