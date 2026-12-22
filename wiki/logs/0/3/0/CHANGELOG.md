# Changelog — 0.3.0

**Released:** 2026-12-22

A server plugin build is now its name: one setting supplies the server APIs, JUnit, the
module dependencies and the server jar.

## Added

- `pluginName` turns on the server plugin conventions: `java-library`, the SpigotMC and
  PaperMC repositories, JUnit Jupiter, module jar names, the `bukkit` dependencies, and in
  the shaded module the bundled modules, the expanded `plugin.yml` and
  `{pluginName}-{version}.jar`. A module with a `src` folder needs no `build.gradle`.
- `bukkitApi`, `engineApi` and `junitVersion` change the versions those conventions use.
- `packageRepositories` adds the GitHub Packages registries of other repositories, each
  asked only for its owner's group.

## Changed

- Shadow is 9.6.1, up from 9.4.1.
- Internally, each convention is its own class.

## Upgrading a plugin

Change the version to `0.3.0`. A build that sets no `pluginName` needs nothing else. One
that named Shadow 9.6.1 itself, beside this plugin, can drop that line.

To use the server plugin conventions, set `pluginName` and remove what they replace from
the module builds. The steps are in
[Migrating a plugin](../../../../guides/migrating-a-plugin.md).
