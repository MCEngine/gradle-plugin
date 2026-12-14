---
name: add-extension-property
description: Steps for adding a property to the mcengineBuild extension, giving it a default and reading it in the plugin. Use when consumers need a new setting.
metadata:
  tags: agents/skill area/plugin
  related: "plugin-design plugin-publishing"
  updated: "2026-12-14"
---

# Add an Extension Property

Outcome: a new `mcengineBuild { }` property with a default, finalized on read, covered by tests and documented.

## When to Use

- A consumer build needs a new setting in `mcengineBuild { }`.

## Prerequisites

- Read [[plugin-design#^design-rules|the plugin design rules]]. Property names are a public contract, see [[plugin-publishing#^publishing-rules]].

## Steps

1. **Declare it.** Add an abstract getter (`Property<T>` or `ListProperty<T>`) with a Javadoc line naming its default to `MCEngineBuildExtension` in `src/main/groovy/io/github/mcengine/gradleplugin/`.
2. **Give it a default.** In `MCEngineBuildPlugin.createExtension`, set a scalar with `.convention(...)` (a `root.providers.gradleProperty(...)` provider when it falls back to `gradle.properties`), and a module list with `.set([...])` so `add` extends it.
3. **Finalize it.** Add it to the `values` list in `createExtension` so `finalizeValueOnRead()` covers it.
4. **Read it.** Use it in `configureSubproject` or the helper it calls. Prefer passing the provider (`map`, `zip`) over calling `get()`, and reject a missing required value through `required(...)` with a message naming both the Gradle property and the extension property.
5. **Test it.** Cover the default and an override with [Add a Functional Test](../add-functional-test/SKILL.md).
6. **Document it.** Add a row, and an example or error if it has one, to `wiki/information/extension.md`, and update `wiki/information/conventions.md` if it changes what a module gets.

## Verification

```bash
./gradlew build
```

## Related

- [Add a Subproject Convention](../add-subproject-convention/SKILL.md): when the property drives a new convention.
