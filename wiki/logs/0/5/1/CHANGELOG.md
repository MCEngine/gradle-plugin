# Changelog: 0.5.1

**Released:** 2026-12-25

Looks up the libraries of MCEngine family plugins in one place only.

## Fixed

- A library of an owner in `packageRepositories` is looked up in GitHub Packages only. Before, public repositories were asked for the same name first, so a stranger could have offered a library there. A local folder such as `mavenLocal()` still works.

## Upgrading

Raise the version of `io.github.mcengine.build-logic`. Nothing else changes.
