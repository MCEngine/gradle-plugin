---
name: add-subproject-convention
description: Steps for making the plugin apply a new plugin or setting to every project, every subproject, or a listed set of modules.
metadata:
  tags: agents/skill area/plugin
  related: "plugin-design"
  updated: "2026-12-22"
---

# Add a Subproject Convention

Outcome: the plugin applies a new plugin or setting to the right modules of a consumer build, with tests and docs.

## When to Use

- Every consumer module, or a listed set of modules, should get a new plugin or setting from `io.github.mcengine.build-logic`.

## Prerequisites

- Read [[plugin-design#^design-rules|the plugin design rules]], in particular when subprojects are configured.

## Steps

1. **Pick the scope.** Every project goes in `applyIdentity`. Every subproject with a build file goes in `configureSubproject` after the `java` plugin is applied. A listed set of modules goes behind `matches(project, extension.{list}.get())`, as publishing and Shadow do. All are in `MCEngineBuildPlugin` under `src/main/groovy/io/github/mcengine/gradleplugin/`, which only decides. What the convention does goes in its own `{Name}Convention` class with one static `apply(project, extension)`.
2. **Add a module list if needed.** A convention that only some modules get needs its own list property. Follow [Add an Extension Property](../add-extension-property/SKILL.md).
3. **Apply by id or class.** Use `project.pluginManager.apply(...)`. A third-party plugin must be on the consumer's classpath, which means an `implementation` dependency in `build.gradle`, as Shadow is.
4. **Stay configuration-cache safe.** Read environment variables and Gradle properties through `project.providers`, and configure tasks with `configureEach`.
5. **Test it.** Extend the `PROBE` script if the result is not yet printed, then assert on the affected and unaffected modules with [Add a Functional Test](../add-functional-test/SKILL.md).
6. **Document it.** Update `wiki/information/conventions.md`, and the class Javadoc of `MCEngineBuildPlugin` that lists what it configures.

## Verification

```bash
./gradlew build
```
