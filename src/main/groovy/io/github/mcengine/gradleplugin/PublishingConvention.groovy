package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPom
import org.gradle.api.publish.maven.MavenPomDeveloper
import org.gradle.api.publish.maven.MavenPomDeveloperSpec
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.maven.plugins.MavenPublishPlugin

/** Publishes one module to GitHub Packages as {@code {root project}-{module}}. */
@CompileStatic
final class PublishingConvention {

    /** The name of the GitHub Packages repository every published module gets. */
    static final String REPOSITORY_NAME = 'GitHubPackages'

    /** The publication created for a published module that declares none. */
    static final String PUBLICATION_NAME = 'mavenJava'

    private PublishingConvention() {
    }

    static void apply(Project project, MCEngineBuildExtension extension) {
        String org = required(extension.gitOrgName, 'git-org-name', 'gitOrgName')
        String repository = required(extension.gitRepository, 'git-repository', 'gitRepository')
        // Qualify the coordinates with the repository name: the bare module name
        // would make every plugin in a group publish a colliding `api`.
        String artifactId = "${project.rootProject.name}-${project.name}"

        project.pluginManager.apply(MavenPublishPlugin)
        PublishingExtension publishing = project.extensions.getByType(PublishingExtension)
        GitHubPackages.declare(project, publishing.repositories, REPOSITORY_NAME, "${org}/${repository}")

        publishing.publications.withType(MavenPublication).configureEach { MavenPublication publication ->
            publication.artifactId = artifactId
            configurePom(publication.pom, artifactId, extension)
        }

        // A module that declares no publication of its own still publishes its jar.
        project.afterEvaluate {
            if (publishing.publications.isEmpty()) {
                publishing.publications.create(PUBLICATION_NAME, MavenPublication) { MavenPublication publication ->
                    publication.from(project.components.getByName('java'))
                }
            }
        }
    }

    private static void configurePom(MavenPom pom, String artifactId, MCEngineBuildExtension extension) {
        pom.name.convention(artifactId)
        pom.url.set(extension.pomUrl)
        if (!extension.developerId.isPresent() || extension.developerId.get().isEmpty()) {
            return
        }
        pom.developers { MavenPomDeveloperSpec developers ->
            developers.developer { MavenPomDeveloper developer ->
                developer.id.set(extension.developerId)
                developer.name.set(extension.developerName)
                developer.url.set(extension.developerUrl)
            }
        }
    }

    private static String required(Property<String> value, String gradleProperty, String extensionProperty) {
        if (!value.isPresent() || value.get().trim().isEmpty()) {
            throw new GradleException("${MCEngineBuildPlugin.ID} publishes to GitHub Packages but has no ${gradleProperty}: "
                    + "set it in gradle.properties or mcengineBuild.${extensionProperty} in the root build script")
        }
        value.get()
    }
}
