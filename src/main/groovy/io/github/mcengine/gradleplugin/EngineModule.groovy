package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.tasks.bundling.Jar

/** A module of its own for the server jar, with every library module inside. */
@CompileStatic
final class EngineModule {

    /** The library modules a server jar bundles, when the build has them. */
    static final List<String> BUNDLED_MODULES = ['api', 'common', 'tools', 'bukkit']

    private EngineModule() {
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
        ServerJar.apply(project, pluginName)
    }
}
