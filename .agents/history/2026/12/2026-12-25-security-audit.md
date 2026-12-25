---
name: 2026-12-25 Security Audit
description: Own libraries are looked up only in GitHub Packages, the Gradle download is checked, and the release passes two named secrets.
tags:
  - agents/history
  - area/plugin
date: 2026-12-25
---

# 2026-12-25 Security Audit

- A build asked Maven Central, SpigotMC and PaperMC for `io.github.{owner}` libraries before GitHub Packages, so a library of the same name there would have been used. `PackageRepositories` now closes every other remote repository for these groups. `mavenLocal()` stays open for tests of unreleased versions.
- The Gradle wrapper has a `distributionSha256Sum`.
- `publish.yml` passes the two Gradle Plugin Portal secrets by name instead of `secrets: inherit`. It needs `MCEngine/actions` of the same date, which declares them.
- Verified with 19 functional tests.
