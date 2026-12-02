---
name: Testing Rules
description: How the TestKit functional tests of MCEngine/gradle-plugin work, and what a change to the plugin must add.
---

# Testing Rules

* **Every behavior change gets a functional test** in
  `src/functionalTest/groovy/io/github/mcengine/gradleplugin/MCEngineBuildPluginFunctionalTest.groovy`.
* **Tests build an MCStory-shaped sample** (`api`, `common`, `tools`, `bukkit`,
  `platforms:spigotmc`, `platforms:engine`) in a JUnit `@TempDir` and run it with
  `GradleRunner`.
* **Tests assert on a probe, not on compiled output.** A `gradle.projectsEvaluated` probe
  prints one `PROBE` line per subproject, so no Java 25 toolchain is needed.
* **Tests that apply Shadow pin the toolchain to the running JVM**, because Shadow resolves
  a module's Java compiler while it is configured. Only the default-value test leaves it at 25.
* **Failure cases use `buildAndFail()`** and assert on the error text.
* `./gradlew build` runs them, because `check` depends on `functionalTest`.
