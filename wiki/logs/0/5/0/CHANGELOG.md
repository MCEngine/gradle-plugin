# Changelog — 0.5.0

**Released:** 2026-12-24

A server plugin no longer needs a `platforms/engine` module that holds only resources.

## Added

- A build that sets `pluginName` and has no shadow module gets its server jar from
  `bukkit`, as `build/libs/{pluginName}-{version}.jar` in the root. The published `bukkit`
  library stays thin: no other module, no `plugin.yml`, and no `tools` in its POM.

## Unchanged

- A build that keeps `platforms/engine` builds the same jar in the same folder.

## Upgrading a plugin

Change the version to `0.5.0`. To drop `platforms/engine`, follow
[Removing `platforms/engine`](../../../../guides/migrating-a-plugin.md#removing-platformsengine).
