---
name: Add a Subproject Convention
description: Steps for making the plugin apply a new plugin or setting to every subproject or to a listed set of modules.
---

# Add a Subproject Convention

When and where subprojects are configured, and why:
[Plugin Design](../../architecture/plugin-design.md).

## Steps

1. **Pick the scope.** Every project goes in `applyIdentity`; every subproject with a build
   file goes in `configureSubproject` after the `java` plugin is applied; a listed set of
   modules goes behind `matches(project, extension.{list}.get())`, as publishing and Shadow
   do. All are in `MCEngineBuildPlugin` under `src/main/groovy/io/github/mcengine/gradleplugin/`.
2. **Add a module list if needed.** A convention that only some modules get needs its own
   list property; follow [Add an Extension Property](../extension/add-extension-property.md).
3. **Apply by id or class.** Use `project.pluginManager.apply(...)`. A third-party plugin
   must be on the consumer's classpath, which means an `implementation` dependency in
   `build.gradle`, as Shadow is.
4. **Stay configuration-cache safe.** Read environment variables and Gradle properties
   through `project.providers`, and configure tasks with `configureEach`.
5. **Test it.** Extend the `PROBE` script if the result is not yet printed, then assert on
   the affected and unaffected modules; see
   [Add a Functional Test](../testing/add-functional-test.md).
6. **Document it.** Update `wiki/information/conventions.md`, and the class Javadoc of
   `MCEngineBuildPlugin` that lists what it configures.
7. **Verify.** Run `./gradlew build`.
