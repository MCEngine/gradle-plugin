package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.artifacts.repositories.RepositoryContentDescriptor

/** The repositories that serve the Spigot, Paper and Folia APIs. */
@CompileStatic
final class ServerRepositories {

    private ServerRepositories() {
    }

    static void declare(RepositoryHandler repositories) {
        repositories.maven { MavenArtifactRepository maven ->
            maven.name = 'SpigotMC'
            maven.url = 'https://hub.spigotmc.org/nexus/content/repositories/snapshots/'
            maven.content { RepositoryContentDescriptor content ->
                content.includeGroup('org.spigotmc')
                content.includeGroup('org.bukkit')
            }
        }
        repositories.maven { MavenArtifactRepository maven ->
            maven.name = 'PaperMC'
            maven.url = 'https://repo.papermc.io/repository/maven-public/'
        }
    }
}
