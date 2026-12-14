---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the repository.
tags:
  - agents/state
updated: 2026-12-04
---

# Known Issues

## Versions 0.1.1 and 0.1.2 have no change log ^no-changelog-011-012

- **Where:** `wiki/logs/`
- **Symptom:** only `wiki/logs/0/1/0/CHANGELOG.md` and `wiki/logs/0/2/0/CHANGELOG.md` exist, although `project-version` went through 0.1.1 and 0.1.2 (commits `chore: update project version to 0.1.1 (#8)` and `0.1.2 (#9)`).
- **Workaround:** none needed. Release notes for a version come from its `CHANGELOG.md`, see [Release a Version](../skills/release-a-version/SKILL.md).
- **Evidence:** `git log --oneline` and the `wiki/logs/` tree.
