---
name: 2026-12-22 Server Plugin Conventions
description: Split the plugin into one class per convention and let it build a whole server plugin from its name, for release 0.3.0.
tags:
  - agents/history
  - area/plugin
date: 2026-12-22
---

# 2026-12-22 Server Plugin Conventions

**Status:** in progress

## Goal

Every plugin module repeats the same server API, JUnit, sibling module and Shadow configuration. Move it here, so a plugin's root build is its name and its modules declare only what is their own.

## Tasks

1. `feat/module-convention`:
   - split `MCEngineBuildPlugin` into one class per convention, with no change in behavior;
   - move Shadow to 9.6.1, the version the newest plugins already use;
   - add the server plugin conventions, turned on by `pluginName`;
   - add `packageRepositories` for libraries published by other repositories.
2. `release/0.3.0`: the version and the change log.

## Task 1: feat/module-convention

- `MCEngineBuildPlugin` only decides which convention a module gets. `ExtensionDefaults`, `JavaConvention`, `PublishingConvention` and `GitHubPackages` do the work. The existing functional tests pass unchanged; their helpers moved to `SampleBuild`.
- Shadow is 9.6.1. A build that named 9.6.1 itself, beside this plugin, no longer needs to.
