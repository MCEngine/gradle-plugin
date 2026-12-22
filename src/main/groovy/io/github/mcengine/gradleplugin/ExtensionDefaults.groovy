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
        extension.javaVersion.convention(25)
        extension.gitOrgName.convention(root.providers.gradleProperty('git-org-name'))
        extension.gitRepository.convention(root.providers.gradleProperty('git-repository'))
        extension.pomUrl.convention(extension.gitOrgName.zip(extension.gitRepository) { String org, String repo ->
            "https://github.com/${org}/${repo}".toString()
        })

        // The first subproject reads these; a later change would leave the
        // modules configured before it disagreeing with the ones after.
        List<HasConfigurableValue> values = [extension.publishedModules, extension.shadowModules,
                extension.javaVersion, extension.gitOrgName, extension.gitRepository, extension.pomUrl,
                extension.developerId, extension.developerName, extension.developerUrl] as List<HasConfigurableValue>
        values.each { HasConfigurableValue value -> value.finalizeValueOnRead() }
        extension
    }
}
