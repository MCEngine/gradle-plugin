package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.Project
import org.gradle.api.artifacts.ConfigurationContainer
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.tasks.testing.Test

/** JUnit Jupiter on one module, with everything the module compiles against on the test classpath. */
@CompileStatic
final class TestConvention {

    private TestConvention() {
    }

    static void apply(Project project, MCEngineBuildExtension extension) {
        ConfigurationContainer configurations = project.configurations
        configurations.getByName('testImplementation').extendsFrom(configurations.getByName('compileOnly'))

        DependencyHandler dependencies = project.dependencies
        String version = extension.junitVersion.get()
        dependencies.add('testImplementation', "org.junit.jupiter:junit-jupiter:${version}")
        dependencies.add('testRuntimeOnly', "org.junit.platform:junit-platform-launcher:${version}")

        project.tasks.withType(Test).configureEach { Test task -> task.useJUnitPlatform() }
    }
}
