package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.provider.HasConfigurableValue

/** Creates the {@code mcengineBuild { }} extension with the family defaults. */
@CompileStatic
final class ExtensionDefaults {

    private ExtensionDefaults() {
    }

    static MCEngineBuildExtension create(Project root) {
        MCEngineBuildExtension extension = root.extensions.create(MCEngineBuildExtension.NAME, MCEngineBuildExtension)

        // The lists start with a value rather than a convention, so a root build
        // can both replace them (`publishedModules = [...]`) and extend them
        // (`publishedModules.add('tools')`).
        extension.publishedModules.set(['api', 'common', 'bukkit'])
        extension.shadowModules.set(['engine'])
        extension.packageRepositories.set([] as List<String>)
        extension.javaVersion.convention(25)
        extension.gitOrgName.convention(root.providers.gradleProperty('git-org-name'))
        extension.gitRepository.convention(root.providers.gradleProperty('git-repository'))
        extension.pomUrl.convention(extension.gitOrgName.zip(extension.gitRepository) { String org, String repo ->
            "https://github.com/${org}/${repo}".toString()
        })
        extension.bukkitApi.convention('org.spigotmc:spigot-api:26.4-R0.1-SNAPSHOT')
        extension.engineApi.convention('dev.folia:folia-api:26.3.build.31-stable')
        extension.junitVersion.convention('6.1.3')

        // The first subproject reads these; a later change would leave the
        // modules configured before it disagreeing with the ones after.
        List<HasConfigurableValue> values = [extension.publishedModules, extension.shadowModules,
                extension.packageRepositories, extension.javaVersion, extension.gitOrgName, extension.gitRepository,
                extension.pomUrl, extension.developerId, extension.developerName, extension.developerUrl,
                extension.pluginName, extension.bukkitApi, extension.engineApi,
                extension.junitVersion] as List<HasConfigurableValue>
        values.each { HasConfigurableValue value -> value.finalizeValueOnRead() }
        extension
    }
}
