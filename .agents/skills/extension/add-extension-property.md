---
name: Add an Extension Property
description: Steps for adding a property to the mcengineBuild extension, giving it a default and reading it in the plugin.
---

# Add an Extension Property

The property names are a contract with every consumer build:
[Publishing Rules](../../rules/publishing.md). Design choices this keeps:
[Plugin Design](../../architecture/plugin-design.md).

## Steps

1. **Declare it.** Add an abstract getter (`Property<T>` or `ListProperty<T>`) with a
   Javadoc line naming its default to `MCEngineBuildExtension` in
   `src/main/groovy/io/github/mcengine/gradleplugin/`.
2. **Give it a default.** In `MCEngineBuildPlugin.createExtension`, set a scalar with
   `.convention(...)` (a `root.providers.gradleProperty(...)` provider when it falls back to
   `gradle.properties`), and a module list with `.set([...])` so `add` extends it.
3. **Finalize it.** Add it to the `values` list in `createExtension` so
   `finalizeValueOnRead()` covers it.
4. **Read it.** Use it in `configureSubproject` or the helper it calls. Prefer passing the
   provider (`map`, `zip`) over calling `get()`, and reject a missing required value
   through `required(...)` with a message naming both the Gradle property and the extension
   property.
5. **Test it.** Cover the default and an override; see
   [Add a Functional Test](../testing/add-functional-test.md).
6. **Document it.** Add a row, and an example or error if it has one, to
   `wiki/information/extension.md`, and update `wiki/information/conventions.md` if it changes
   what a module gets.
7. **Verify.** Run `./gradlew build`.
