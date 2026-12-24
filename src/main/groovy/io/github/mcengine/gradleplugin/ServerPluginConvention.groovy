package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaLibraryPlugin

/**
 * What a module of a server plugin gets when the build names its plugin: the
 * server APIs, the sibling modules it is always built from, and the server jar.
 *
 * <p>The server jar comes from the shadow module, such as {@code platforms/engine}.
 * A build without one gets it from {@code bukkit}.
 *
 * <p>Sibling dependencies are added only where every layout agrees. How
 * {@code common} and {@code tools} depend on each other differs between
 * plugins, so those modules declare it themselves.
 */
@CompileStatic
final class ServerPluginConvention {

    private ServerPluginConvention() {
    }

    static void apply(Project project, MCEngineBuildExtension extension) {
        project.pluginManager.apply(JavaLibraryPlugin)
        ServerRepositories.declare(project.repositories)
        project.extensions.getByType(BasePluginExtension).archivesName.convention(
                "${project.rootProject.name}-${project.name}".toString())
        TestConvention.apply(project, extension)

        List<String> shadowModules = extension.shadowModules.get()
        if (project.name == BukkitModule.NAME) {
            BukkitModule.addDependencies(project, extension)
            if (!project.rootProject.subprojects.any { Project each -> isServerJarModule(each, shadowModules) }) {
                BukkitModule.addServerJar(project, extension)
            }
        } else if (MCEngineBuildPlugin.matches(project, shadowModules)) {
            EngineModule.apply(project, extension)
        }
    }

    // Naming bukkit itself in shadowModules asks for the same as naming nothing.
    private static boolean isServerJarModule(Project project, List<String> shadowModules) {
        project.name != BukkitModule.NAME && MCEngineBuildPlugin.matches(project, shadowModules)
    }
}
