package io.github.mcengine.gradleplugin

import com.github.jengelman.gradle.plugins.shadow.ShadowExtension
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.ConfigurationContainer
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.tasks.bundling.Jar

/** The {@code bukkit} module: a published library, and the server jar when no other module builds it. */
@CompileStatic
final class BukkitModule {

    static final String NAME = 'bukkit'

    /** Holds what only the server jar needs, so it never reaches the published library. */
    static final String BUNDLED_CONFIGURATION = 'bundledModules'

    private BukkitModule() {
    }

    // tools is never published with a POM the others can resolve, so bukkit
    // only compiles against it; the server jar bundles it.
    static void addDependencies(Project project, MCEngineBuildExtension extension) {
        DependencyHandler dependencies = project.dependencies
        dependencies.add('compileOnly', extension.bukkitApi.get())
        [api: 'api', common: 'api', tools: 'compileOnly'].each { String module, String configuration ->
            addModule(project, module, configuration)
        }
    }

    static void addServerJar(Project project, MCEngineBuildExtension extension) {
        project.pluginManager.apply(MCEngineBuildPlugin.SHADOW_PLUGIN_ID)
        // The published library must stay thin.
        project.extensions.getByType(ShadowExtension).addShadowVariantIntoJavaComponent.set(false)

        ConfigurationContainer configurations = project.configurations
        Configuration bundled = configurations.dependencyScope(BUNDLED_CONFIGURATION).get()
        configurations.getByName('runtimeClasspath').extendsFrom(bundled)
        addModule(project, 'tools', BUNDLED_CONFIGURATION)

        // A library jar with a plugin.yml would load as a plugin that lacks its other modules.
        project.tasks.named('jar', Jar) { Jar jar -> jar.exclude('plugin.yml') }
        // build/libs of this module holds the library jar, so the server jar goes to the root's.
        project.tasks.withType(ShadowJar).configureEach { ShadowJar jar ->
            jar.destinationDirectory.set(project.rootProject.layout.buildDirectory.dir('libs'))
        }
        ServerJar.apply(project, extension.pluginName.get())
    }

    private static void addModule(Project project, String module, String configuration) {
        if (project.rootProject.findProject(":${module}") != null) {
            project.dependencies.add(configuration, project.dependencies.project([path: ":${module}".toString()]))
        }
    }
}
