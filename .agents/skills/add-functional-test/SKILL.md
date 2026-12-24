---
name: add-functional-test
description: Steps for adding a TestKit test that builds the sample plugin with the convention plugin and asserts on what each module received.
metadata:
  tags: agents/skill area/testing
  related: "functional-tests"
  updated: "2026-12-24"
---

# Add a Functional Test

Outcome: a new `@Test` case in the TestKit suite that covers one behavior of the plugin.

## When to Use

- Any behavior change to `src/main/groovy/io/github/mcengine/gradleplugin/`.

## Prerequisites

- The sample is an MCStory-shaped build (`api`, `common`, `tools`, `bukkit`, `platforms:spigotmc`, `platforms:engine`) in a JUnit `@TempDir`, run with `GradleRunner`.
- Assert on the probe, not on compiled output: a `gradle.projectsEvaluated` hook prints one `PROBE` line per subproject, so no Java 25 toolchain is needed.
- No test resolves a real server API (it needs Java 25 and a network). The engine jar test uses an empty `sample:server-api` from a repository it writes.
- A test that applies Shadow pins the toolchain to the running JVM, because Shadow resolves a compiler while the module is configured.

## Steps

1. **Open the suite.** Add a `@Test` method to `MCEngineBuildPluginFunctionalTest.groovy` in `src/functionalTest/groovy/io/github/mcengine/gradleplugin/`, or to `ServerPluginFunctionalTest.groovy` for a convention behind `pluginName`. `writeSampleBuild` has already written the sample before it runs. The helpers (`write`, `run`, `runner`, `probe`) are in `SampleBuild.groovy`.
2. **Change only what the case needs.** Overwrite a sample file with `write(path, content)`, for example `gradle.properties` or a module's `build.gradle`.
3. **Write the root build.** Call `writeRoot(body)` with the `mcengineBuild { }` block under test. Pass `pinJava = false` only to check the Java 25 default, which also turns Shadow off. Pass `apply = false` to leave the plugin off the root.
4. **Run and read.** For a passing build, call `probe(run('help'))` and assert on each module's `PROBE` line, checking the modules that must stay unchanged as well. For POM content, run the `generatePomFileFor...Publication` task and read the file under `build/publications/`.
5. **Failure cases.** Use `runner(...).buildAndFail()` and assert that the output contains the error text.

## Verification

```bash
./gradlew functionalTest
./gradlew build
```
