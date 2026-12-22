package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaLibraryPlugin

/**
 * What a module of a server plugin gets when the build names its plugin: the
 * server APIs, the sibling modules it is always built from, and the server jar.
 *
 * <p>Sibling dependencies are added only where every layout agrees. How
 * {@code common} and {@code tools} depend on each other differs between
 * plugins, so those modules declare it themselves.
 */
@CompileStatic
final class ServerPluginConvention {

    /** The module that holds the shared code compiled against the server API. */
    static final String BUKKIT_MODULE = 'bukkit'

    private ServerPluginConvention() {
    }

    static void apply(Project project, MCEngineBuildExtension extension, boolean shadowed) {
        project.pluginManager.apply(JavaLibraryPlugin)
        ServerRepositories.declare(project.repositories)
        project.extensions.getByType(BasePluginExtension).archivesName.convention(
                "${project.rootProject.name}-${project.name}".toString())
        TestConvention.apply(project, extension)

        if (shadowed) {
            EngineJar.apply(project, extension)
        } else if (project.name == BUKKIT_MODULE) {
            configureBukkit(project, extension)
        }
    }

    // tools is never published with a POM the others can resolve, so bukkit only
    // compiles against it; the engine jar bundles it.
    private static void configureBukkit(Project project, MCEngineBuildExtension extension) {
        DependencyHandler dependencies = project.dependencies
        dependencies.add('compileOnly', extension.bukkitApi.get())
        [api: 'api', common: 'api', tools: 'compileOnly'].each { String module, String configuration ->
            if (project.rootProject.findProject(":${module}") != null) {
                dependencies.add(configuration, dependencies.project([path: ":${module}".toString()]))
            }
        }
    }
}
