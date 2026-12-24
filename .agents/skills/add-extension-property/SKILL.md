---
name: add-extension-property
description: Steps for adding a property to the mcengineBuild extension, giving it a default and reading it in the plugin. Use when consumers need a new setting.
metadata:
  tags: agents/skill area/plugin
  related: "plugin-design plugin-publishing"
  updated: "2026-12-24"
---

# Add an Extension Property

Outcome: a new `mcengineBuild { }` property with a default, finalized on read, covered by tests and documented.

## When to Use

- A consumer build needs a new setting in `mcengineBuild { }`.

## Prerequisites

- Property names are a public contract: consumer builds name them. Never rename one.
- No default may name a person or an organization.
- A build that does not set `pluginName` must get exactly the generic conventions.
- Source is Groovy with `@CompileStatic`, compiled for Java 17.
- `check` runs the TestKit suite in `src/functionalTest/`, so `./gradlew build` verifies everything.

## Steps

1. **Declare it.** Add an abstract getter (`Property<T>` or `ListProperty<T>`) with a Javadoc line naming its default to `MCEngineBuildExtension` in `src/main/groovy/io/github/mcengine/gradleplugin/`.
2. **Give it a default.** In `ExtensionDefaults.create`, set a scalar with `.convention(...)` (a `root.providers.gradleProperty(...)` provider when it falls back to `gradle.properties`), and a module list with `.set([...])` so `add` extends it.
3. **Finalize it.** Add it to the `values` list in `ExtensionDefaults.create` so `finalizeValueOnRead()` covers it.
4. **Read it.** Use it in the convention class it drives, or in `MCEngineBuildPlugin.configureSubproject` when it decides which convention a module gets. Prefer passing the provider (`map`, `zip`) over calling `get()`, and reject a missing required value as `PublishingConvention.required` does, with a message naming both the Gradle property and the extension property.
5. **Test it.** Cover the default and an override with `@Test` methods in `MCEngineBuildPluginFunctionalTest.groovy` (or `ServerPluginFunctionalTest.groovy` for behavior behind `pluginName`) in `src/functionalTest/groovy/io/github/mcengine/gradleplugin/`: call `writeRoot(body)` with your `mcengineBuild { }` block, then `probe(run('help'))` and assert on the `PROBE` lines.
6. **Document it.** Add a row, and an example or error if it has one, to `wiki/information/extension.md`, update `wiki/information/conventions.md` if it changes what a module gets, and update the tables in `skills/gradle-plugin-apply-build-logic/SKILL.md` (and `skills/gradle-plugin-change-modules/SKILL.md` for a module list).

## Verification

```bash
./gradlew build
```

## Related

- `.agents/plugin/plugin-design.md`: all design rules.
