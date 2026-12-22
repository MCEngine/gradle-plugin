package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Delete

/**
 * The {@code io.github.mcengine.build-logic} convention plugin: decides which
 * convention each module of a build gets.
 *
 * <ul>
 *   <li>{@link JavaConvention} on every module;</li>
 *   <li>{@link PublishingConvention} on each module in
 *       {@link MCEngineBuildExtension#getPublishedModules()};</li>
 *   <li>{@code com.gradleup.shadow} on each module in
 *       {@link MCEngineBuildExtension#getShadowModules()};</li>
 *   <li>{@link ServerPluginConvention}, only when
 *       {@link MCEngineBuildExtension#getPluginName()} is set.</li>
 * </ul>
 *
 * <p>A subproject is configured just before its own build file runs. By then the
 * root build script has finished, so its {@code mcengineBuild { }} values are
 * known, and a module's own {@code publishing { }} block already sees
 * {@code maven-publish} applied.
 */
@CompileStatic
class MCEngineBuildPlugin implements Plugin<Project> {

    /** The plugin id. */
    static final String ID = 'io.github.mcengine.build-logic'

    static final String SHADOW_PLUGIN_ID = 'com.gradleup.shadow'

    @Override
    void apply(Project project) {
        if (project != project.rootProject) {
            throw new GradleException("${ID} configures a whole build: apply it to the root project, not ${project.path}")
        }

        MCEngineBuildExtension extension = ExtensionDefaults.create(project)

        project.allprojects { Project each -> applyIdentity(each) }
        registerRootClean(project)

        project.subprojects { Project subproject ->
            subproject.beforeEvaluate { configureSubproject(subproject, extension) }
        }
    }

    private static void applyIdentity(Project project) {
        Object group = project.findProperty('project-group')
        if (group != null) {
            project.group = group
        }
        Object version = project.findProperty('project-version')
        if (version != null) {
            project.version = version.toString()
        }
        project.repositories.mavenCentral()
    }

    // The root project applies no language plugin, so it has no clean task of
    // its own. Registered late so a root build that still declares one wins.
    private static void registerRootClean(Project root) {
        root.afterEvaluate {
            if (!root.tasks.names.contains('clean')) {
                root.tasks.register('clean', Delete) { Delete task ->
                    task.delete(root.layout.buildDirectory)
                }
            }
        }
    }

    private static void configureSubproject(Project project, MCEngineBuildExtension extension) {
        boolean serverPlugin = extension.pluginName.isPresent()
        if (!isModule(project, serverPlugin)) {
            return
        }

        boolean shadowed = matches(project, extension.shadowModules.get())
        JavaConvention.apply(project, extension)
        PackageRepositories.apply(project, extension)
        if (matches(project, extension.publishedModules.get())) {
            PublishingConvention.apply(project, extension)
        }
        if (shadowed) {
            project.pluginManager.apply(SHADOW_PLUGIN_ID)
        }
        if (serverPlugin) {
            ServerPluginConvention.apply(project, extension, shadowed)
        }
    }

    // Intermediate folders such as `platforms` have neither and stay bare. A
    // server plugin's module needs no build file when it adds nothing.
    private static boolean isModule(Project project, boolean serverPlugin) {
        project.buildFile.exists() || (serverPlugin && project.file('src').directory)
    }

    private static boolean matches(Project project, List<String> modules) {
        modules.contains(project.name) || modules.contains(project.path)
    }
}
