---
name: Functional Tests
description: How the TestKit functional tests of MCEngine/gradle-plugin work, and what a change to the plugin must add.
tags:
  - agents/domain
  - area/testing
related:
  - "[Add a Functional Test](../skills/add-functional-test/SKILL.md)"
  - "[[plugin-design]]"
source-paths:
  - src/functionalTest/
updated: 2026-12-22
---

# Functional Tests

The tests are in `src/functionalTest/groovy/io/github/mcengine/gradleplugin/` (JUnit Jupiter 6.1.3 with Gradle TestKit), run by the `functionalTest` task. `MCEngineBuildPluginFunctionalTest.groovy` covers the generic conventions, `ServerPluginFunctionalTest.groovy` those behind `pluginName`, and their base class `SampleBuild.groovy` writes and runs the sample builds.

## Rules and Invariants

- **Every behavior change gets a functional test** in the suite that covers it.
- **Tests build an MCStory-shaped sample** (`api`, `common`, `tools`, `bukkit`, `platforms:spigotmc`, `platforms:engine`) in a JUnit `@TempDir` and run it with `GradleRunner`.
- **Tests assert on a probe, not on compiled output.** A `gradle.projectsEvaluated` probe prints one `PROBE` line per subproject, so no Java 25 toolchain is needed.
- **No test resolves a real server API.** The server jar tests use an empty `sample:server-api` from a repository it writes, because the real ones need Java 25 and a network.
- **Tests that apply Shadow pin the toolchain to the running JVM**, because Shadow resolves a module's Java compiler while it is configured. Only the default-value test leaves it at 25.
- **Failure cases use `buildAndFail()`** and assert on the error text.
- `./gradlew build` runs them, because `check` depends on `functionalTest` (see [[plugin-build#^build-commands]]).

^test-rules

## Related

- [Add a Functional Test](../skills/add-functional-test/SKILL.md): the procedure for a new case.
