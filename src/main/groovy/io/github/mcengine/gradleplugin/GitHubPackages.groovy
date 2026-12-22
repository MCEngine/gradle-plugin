package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.artifacts.repositories.PasswordCredentials

/** Declares the GitHub Packages registry of one repository, with the credentials of the environment. */
@CompileStatic
final class GitHubPackages {

    private GitHubPackages() {
    }

    static MavenArtifactRepository declare(Project project, RepositoryHandler repositories, String name, String slug) {
        String actor = project.providers.environmentVariable('GITHUB_ACTOR').getOrNull()
        String token = project.providers.environmentVariable('GITHUB_TOKEN').getOrNull()
        repositories.maven { MavenArtifactRepository maven ->
            maven.name = name
            maven.url = project.uri("https://maven.pkg.github.com/${slug}")
            maven.credentials { PasswordCredentials credentials ->
                credentials.username = actor
                credentials.password = token
            }
        }
    }
}
