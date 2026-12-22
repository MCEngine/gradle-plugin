package io.github.mcengine.gradleplugin

import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.junit.jupiter.api.io.TempDir

/** Writes a sample build into a temporary folder, runs it through TestKit and reads its probe lines. */
abstract class SampleBuild {

    // Shadow resolves the module's Java compiler while it is configured, so a
    // build that applies it needs the toolchain installed. Tests pin the
    // toolchain to the JVM running them; only the defaults test leaves 25.
    protected static final int RUNNING_JAVA = Runtime.version().feature()

    @TempDir
    File projectDir

    protected BuildResult run(String... arguments) {
        runner(arguments).build()
    }

    protected GradleRunner runner(String... arguments) {
        GradleRunner.create()
                .withProjectDir(projectDir)
                .withPluginClasspath()
                .withArguments((arguments as List<String>) + ['--stacktrace'])
                .forwardOutput()
    }

    protected static Map<String, String> probe(BuildResult result) {
        Map<String, String> lines = [:]
        result.output.readLines().findAll { it.startsWith('PROBE ') }.each { String line ->
            lines[line.split(' ')[1]] = line + ' '
        }
        lines
    }

    protected void write(String path, String content) {
        File file = new File(projectDir, path)
        file.parentFile.mkdirs()
        file.text = content
    }
}
