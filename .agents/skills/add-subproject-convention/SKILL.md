---
name: add-subproject-convention
description: Steps for making the plugin apply a new plugin or setting to every project, every subproject, or a listed set of modules.
metadata:
  tags: agents/skill area/plugin
  related: "plugin-design"
  updated: "2026-12-24"
---

# Add a Subproject Convention

Outcome: the plugin applies a new plugin or setting to the right modules of a consumer build, with tests and docs.

## When to Use

- Every consumer module, or a listed set of modules, should get a new plugin or setting from `io.github.mcengine.build-logic`.

## Prerequisites

- The plugin applies to the root project only.
- Subprojects are configured in `beforeEvaluate`: the root script has finished, so `mcengineBuild { }` values are known, and a module's own `publishing { }` sees `maven-publish`. Do not move this.
- A subproject with no build file stays bare. With `pluginName` set, a subproject with a `src` folder is a module too.
- Everything specific to a server plugin stays behind `pluginName`.
- Modules match by name or full path. Source is Groovy with `@CompileStatic`, compiled for Java 17.

## Steps

1. **Pick the scope.** Every project goes in `applyIdentity`. Every subproject with a build file goes in `configureSubproject` after the `java` plugin is applied. A listed set of modules goes behind `matches(project, extension.{list}.get())`, as publishing and Shadow do. All are in `MCEngineBuildPlugin` under `src/main/groovy/io/github/mcengine/gradleplugin/`, which only decides. What the convention does goes in its own `{Name}Convention` class with one static `apply(project, extension)`.
2. **Add a module list if needed.** A convention that only some modules get needs its own list property. Declare a `ListProperty<String>` with a Javadoc line in `MCEngineBuildExtension`, give it its default with `.set([...])` in `ExtensionDefaults.create` (not `.convention`, so `add` extends it), and add it to that method's `values` list so it is finalized on read.
3. **Apply by id or class.** Use `project.pluginManager.apply(...)`. A third-party plugin must be on the consumer's classpath, which means an `implementation` dependency in `build.gradle`, as Shadow is.
4. **Stay configuration-cache safe.** Read environment variables and Gradle properties through `project.providers`, and configure tasks with `configureEach`.
5. **Test it.** Extend the `PROBE` script if the result is not yet printed, then add a `@Test` in `src/functionalTest/groovy/io/github/mcengine/gradleplugin/` that calls `writeRoot(body)` and `probe(run('help'))` and asserts on the affected and unaffected modules.
6. **Document it.** Update `wiki/information/conventions.md`, the class Javadoc of `MCEngineBuildPlugin` that lists what it configures, and the tables in `skills/gradle-plugin-apply-build-logic/SKILL.md` or `skills/gradle-plugin-change-modules/SKILL.md`.

## Verification

```bash
./gradlew build
```
