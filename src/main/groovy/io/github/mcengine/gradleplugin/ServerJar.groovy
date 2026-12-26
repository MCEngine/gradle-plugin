package io.github.mcengine.gradleplugin

import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.file.CopySpec
import org.gradle.api.file.FileCopyDetails
import org.gradle.language.jvm.tasks.ProcessResources

/** The server jar, {@code {pluginName}-{version}.jar}, of the module that has the {@code plugin.yml}, with the LICENSE of the repository. */
@CompileStatic
final class ServerJar {

    private ServerJar() {
    }

    static void apply(Project project, String pluginName) {
        project.tasks.withType(ShadowJar).configureEach { ShadowJar jar ->
            jar.archiveBaseName.set(pluginName)
            jar.archiveClassifier.set('')
            jar.mergeServiceFiles()
            // A license says that its text goes with every copy. A build without the file gets nothing.
            jar.from(project.rootProject.file('LICENSE')) { CopySpec spec -> spec.into('META-INF') }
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
