---
name: Add a Functional Test
description: Steps for adding a TestKit test that builds the sample plugin with the convention plugin and asserts on what each module received.
---

# Add a Functional Test

How the suite works and why: [Testing Rules](../../rules/testing.md).

## Steps

1. **Open the suite.** Add a `@Test` method to
   `src/functionalTest/groovy/io/github/mcengine/gradleplugin/MCEngineBuildPluginFunctionalTest.groovy`.
   `writeSampleBuild` has already written the sample before it runs.
2. **Change only what the case needs.** Overwrite a sample file with `write(path, content)`,
   for example `gradle.properties` or a module's `build.gradle`.
3. **Write the root build.** Call `writeRoot(body)` with the `mcengineBuild { }` block under
   test. Pass `pinJava = false` only to check the Java 25 default, which also turns Shadow off;
   pass `apply = false` to leave the plugin off the root.
4. **Run and read.** For a passing build, call `probe(run('help'))` and assert on each
   module's `PROBE` line, checking the modules that must stay unchanged as well. For POM
   content, run the `generatePomFileFor...Publication` task and read the file under
   `build/publications/`.
5. **Failure cases.** Use `runner(...).buildAndFail()` and assert that the output contains the
   error text.
6. **Verify.** Run `./gradlew functionalTest`, then `./gradlew build`.
