---
name: 2026-12-03 Plugin Portal Approval
description: Changes made to get io.github.mcengine.build-logic approved on the Gradle Plugin Portal, through release 0.2.0.
tags:
  - agents/history
  - area/release
date: 2026-12-03
---

# 2026-12-03 Plugin Portal Approval

**Status:** released in 0.2.0; resubmit on the portal after Publish

## Goal

The Gradle Plugin Portal rejected `io.github.mcengine.build-logic` 0.1.2 for three
reasons: namespace verification, "looks company-specific or personal", and "looks
trivial". Fix all three and resubmit.

## Objective

* Namespace: the public repository `MCEngine/gradle-portal-verification-L2OEFTEL`
  exists, so the `io.github.mcengine` namespace verifies. Nothing to change.
* Not personal: no POM default names a person. `developerId`, `developerName` and
  `developerUrl` have no convention, so a POM has no `<developers>` block unless the
  build sets them.
* Not company specific: the portal listing describes what the plugin does for any
  multi-module Bukkit, Spigot, Paper or Folia build. Display name "Minecraft plugin
  build conventions"; tags `minecraft`, `bukkit`, `spigot`, `paper`, `folia`,
  `conventions`, `shadow`.
* Not trivial: the portal `website` points at the full documentation,
  <https://mcengine.github.io/mcengine/gradle-plugin/>, which covers getting started,
  every convention, the extension, publishing and migrating. The README links to it.
* Release 0.2.0 (MINOR, because a default changed) publishes to the portal.

## Decisions

* **0.2.0, not 0.1.3:** removing the developer defaults changes the POM every
  consumer publishes, so it is not a fix.
* **vcsUrl** stays `https://github.com/MCEngine/gradle-plugin`.
* **Consumers** that want a `<developers>` block set the three properties in
  `mcengineBuild { }` when they move to 0.2.0.

## Tasks

1. `plan/plugin-portal-approval`: this record.
2. `build/plugin-portal-metadata`: portal metadata, no developer defaults, tests, wiki
   and README.
3. `release/0.2.0`: version, change log, repository map.
4. After Publish, resubmit the plugin on the portal.
