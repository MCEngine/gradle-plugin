package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion

/** The {@code java} plugin, the Java toolchain and UTF-8 sources on one module. */
@CompileStatic
final class JavaConvention {

    private JavaConvention() {
    }

    static void apply(Project project, MCEngineBuildExtension extension) {
        project.pluginManager.apply(JavaPlugin)
        project.extensions.getByType(JavaPluginExtension).toolchain.languageVersion.set(
                extension.javaVersion.map { Integer version -> JavaLanguageVersion.of(version) })
        project.tasks.withType(JavaCompile).configureEach { JavaCompile task ->
            task.options.encoding = 'UTF-8'
        }
    }
}
