---
name: release-a-version
description: Steps for releasing a new version of the plugin through a release/{version} pull request. Use when the owner asks for a release.
metadata:
  tags: agents/skill area/release
  related: "plugin-publishing plugin-build"
  updated: "2026-12-24"
---

# Release a Version

Outcome: a merged `release/{version}` pull request that makes the Publish and Release workflows publish and tag `v{version}`.

## When to Use

- The owner asks for a release. Never change `project-version` outside this procedure.

## Prerequisites

- The changes to ship are already merged into `master`.
- Choose the version by semantic versioning. A changed default or POM content is a MINOR bump.
- Public and never changed by a release: the plugin id `io.github.mcengine.build-logic` and the coordinates `io.github.mcengine:gradle-plugin`.

## Steps

1. Branch from `master` as `release/{version}`.
2. Set `project-version` to `{version}` in `gradle.properties`.
3. Add `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md` for the notes (examples: `wiki/logs/0/3/0/CHANGELOG.md`).
   In `skills/gradle-plugin-apply-build-logic/SKILL.md`, set the plugin version in the examples to `{version}`.
4. Commit as `release: {version}` and open the pull request.
5. Merge into `master`. `.github/workflows/publish.yml` builds, publishes to GitHub Packages and the Gradle Plugin Portal (secrets `GRADLE_PUBLISH_KEY`, `GRADLE_PUBLISH_SECRET`) and tags `v{version}`, then `.github/workflows/release.yml` attaches the jar.
6. To retry a failed Publish, run `workflow_dispatch` on `master`. To release an earlier tag, run Release with its `tag` input.

## Verification

```bash
./gradlew build
```

- The `v{version}` tag and a GitHub release with `build/libs/gradle-plugin-{version}.jar` exist after the workflows finish.

## Related

- `.agents/release/plugin-publishing.md`: where the release goes and what it must keep.
