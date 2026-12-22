package io.github.mcengine.gradleplugin

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.file.FileCopyDetails
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.tasks.bundling.Jar
import org.gradle.language.jvm.tasks.ProcessResources

/** Makes one module the server jar, {@code {pluginName}-{version}.jar}, with every library module inside. */
@CompileStatic
final class EngineJar {

    /** The library modules a server jar bundles, when the build has them. */
    static final List<String> BUNDLED_MODULES = ['api', 'common', 'tools', 'bukkit']

    private EngineJar() {
    }

    static void apply(Project project, MCEngineBuildExtension extension) {
        String pluginName = extension.pluginName.get()
        project.extensions.getByType(BasePluginExtension).archivesName.convention(pluginName)

        DependencyHandler dependencies = project.dependencies
        dependencies.add('compileOnly', extension.engineApi.get())
        BUNDLED_MODULES.each { String module ->
            if (project.rootProject.findProject(":${module}") != null) {
                dependencies.add('implementation', dependencies.project([path: ":${module}".toString()]))
            }
        }

        // The shadow jar takes the plain jar's name, so the plain jar is off.
        project.tasks.named('jar', Jar) { Jar jar -> jar.enabled = false }
        project.tasks.withType(ShadowJar).configureEach { ShadowJar jar ->
            jar.archiveClassifier.set('')
            jar.mergeServiceFiles()
        }
        expandDescriptor(project, pluginName)
    }

    private static void expandDescriptor(Project project, String pluginName) {
        Map<String, Object> values = [version: project.version.toString(), group: project.group.toString(),
                name: pluginName] as Map<String, Object>
        project.tasks.named('processResources', ProcessResources) { ProcessResources task ->
            task.inputs.properties(values)
            task.filteringCharset = 'UTF-8'
            task.filesMatching('plugin.yml') { FileCopyDetails details -> details.expand(values) }
        }
    }
}
