---
name: Release a Version
description: Steps for releasing a new version of the plugin through a release/{version} pull request. Use when the owner asks for a release.
tags:
  - agents/skill
  - area/release
related:
  - "[[plugin-publishing]]"
  - "[[plugin-build]]"
updated: 2026-12-04
---

# Release a Version

Outcome: a merged `release/{version}` pull request that makes the Publish and Release workflows publish and tag `v{version}`.

## When to Use

- The owner asks for a release. Never change `project-version` outside this procedure.

## Prerequisites

- The changes to ship are already merged into `master`.
- Choose the version by semantic versioning. A changed default or POM content is a MINOR bump, see [[0006-no-personal-pom-defaults]].

## Steps

1. Branch from `master` as `release/{version}`.
2. Set `project-version` to `{version}` in `gradle.properties`.
3. Add `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md` for the notes (examples: `wiki/logs/0/2/0/CHANGELOG.md`).
4. Commit as `chore(release): release {version}` and open the pull request.
5. Merge into `master`. `.github/workflows/publish.yml` builds, publishes and tags `v{version}`, then `.github/workflows/release.yml` attaches the jar.
6. To retry a failed Publish, run `workflow_dispatch` on `master`. To release an earlier tag, run Release with its `tag` input.

## Verification

```bash
./gradlew build
```

- The `v{version}` tag and a GitHub release with `build/libs/gradle-plugin-{version}.jar` exist after the workflows finish.

## Related

- [[plugin-publishing|Plugin Publishing]]: where the release goes and what it must keep.
