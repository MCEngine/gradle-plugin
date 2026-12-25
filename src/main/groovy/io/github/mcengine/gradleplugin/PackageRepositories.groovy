package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.artifacts.repositories.RepositoryContentDescriptor

/**
 * Lets a module resolve the libraries other repositories publish to GitHub
 * Packages. Each registry is asked only for its owner's group,
 * {@code io.github.{owner}}, so no other dependency needs a token. No other
 * remote repository is asked for that group, so nobody can offer a library of
 * the same name there. A local folder, such as {@code mavenLocal()}, still is.
 */
@CompileStatic
final class PackageRepositories {

    private static final String NAME_PREFIX = 'GitHubPackages-'

    private PackageRepositories() {
    }

    static void apply(Project project, MCEngineBuildExtension extension) {
        extension.packageRepositories.get().each { String slug ->
            List<String> parts = slug.tokenize('/')
            if (parts.size() != 2) {
                throw new GradleException("mcengineBuild.packageRepositories needs 'owner/repository', not '${slug}'")
            }
            String group = "io.github.${parts[0].toLowerCase(Locale.ROOT)}"
            MavenArtifactRepository maven =
                    GitHubPackages.declare(project, project.repositories, NAME_PREFIX + parts[1], slug)
            maven.content { RepositoryContentDescriptor content -> content.includeGroup(group) }
            hideFromOthers(project, group)
        }
    }

    private static void hideFromOthers(Project project, String group) {
        project.repositories.withType(MavenArtifactRepository).configureEach { MavenArtifactRepository other ->
            if (!other.name.startsWith(NAME_PREFIX) && other.url.scheme != 'file') {
                other.content { RepositoryContentDescriptor content -> content.excludeGroup(group) }
            }
        }
    }
}
