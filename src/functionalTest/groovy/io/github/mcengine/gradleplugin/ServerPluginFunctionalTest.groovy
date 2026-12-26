package io.github.mcengine.gradleplugin

import java.util.jar.JarFile
import org.gradle.testkit.runner.BuildResult
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Runs real builds of a server plugin, a build that sets {@code pluginName}, and reads back the
 * dependencies of each module and the server jar. Nothing here resolves a server API, so the tests
 * need neither a network nor a Java 25 toolchain.
 */
class ServerPluginFunctionalTest extends SampleBuild {

    private static final String PROBE = '''
gradle.projectsEvaluated {
    subprojects.each { p ->
        def line = "PROBE ${p.path} java=${p.plugins.hasPlugin('java')}"
        ['api', 'implementation', 'compileOnly', 'testImplementation', 'testRuntimeOnly'].each { name ->
            def names = p.configurations.findByName(name)?.dependencies?.collect { it.name }?.sort() ?: []
            line += " ${name}=${names.join(',')}"
        }
        line += " jar=${p.extensions.findByName('base')?.archivesName?.get()}"
        line += " repos=${p.repositories.collect { it.name }.join(',')}"
        println line
    }
}
'''

    @BeforeEach
    void writeServerPlugin() {
        write('settings.gradle', '''
rootProject.name = 'mclog'
include 'api', 'common', 'tools', 'bukkit', 'platforms:engine'
''')
        write('gradle.properties', '''
project-group=io.github.mcvassago
git-org-name=MCVassago
git-repository=mclog
project-version=0.6.0
''')
        write('api/src/main/java/sample/Api.java', 'package sample; public interface Api { }')
        write('common/src/main/resources/common.txt', 'common')
        write('common/build.gradle', "dependencies { api project(':api') }\n")
        write('tools/src/main/resources/tools.txt', 'tools')
        write('bukkit/src/main/resources/bukkit.txt', 'bukkit')
        writeDescriptor('platforms/engine')
        write('LICENSE', 'The license')
        writeRoot('')
    }

    @Test
    void eachModuleGetsItsDependencies() {
        Map<String, String> probe = probe(run('help'))

        assertContains(probe[':bukkit'], ' api=api,common implementation= compileOnly=spigot-api,tools ')
        assertContains(probe[':platforms:engine'],
                ' api= implementation=api,bukkit,common,tools compileOnly=folia-api ')
        ['api', 'common', 'tools', 'bukkit', 'platforms:engine'].each { String module ->
            assertContains(probe[":${module}"], ' testImplementation=junit-jupiter testRuntimeOnly=junit-platform-launcher ')
            assertContains(probe[":${module}"], ' repos=MavenRepo,SpigotMC,PaperMC')
        }
        assertContains(probe[':api'], ' jar=mclog-api ')
        assertContains(probe[':platforms:engine'], ' jar=MCLog ')
        assertContains(probe[':platforms'], 'java=false')
    }

    @Test
    void aLayoutWithoutToolsStillBuilds() {
        write('settings.gradle', '''
rootProject.name = 'mclog'
include 'api', 'common', 'bukkit', 'platforms:engine'
''')

        Map<String, String> probe = probe(run('help'))

        assertContains(probe[':bukkit'], ' api=api,common implementation= compileOnly=spigot-api ')
        assertContains(probe[':platforms:engine'], ' implementation=api,bukkit,common ')
    }

    @Test
    void packageRepositoriesAddOneRegistryEach() {
        writeRoot('''
mcengineBuild { packageRepositories = ['MCEngine/mclibs'] }
''', '''
gradle.projectsEvaluated {
    def repository = project(':api').repositories.getByName('GitHubPackages-mclibs')
    println "URL ${repository.url}"
}
''')

        BuildResult result = run('help')

        assertContains(result.output, 'URL https://maven.pkg.github.com/MCEngine/mclibs')
    }

    @Test
    void aGroupOfPackageRepositoriesIsNeverLookedUpElsewhere() {
        writeRoot('''
mcengineBuild { packageRepositories = ['MCEngine/mclibs'] }
subprojects { repositories { maven { name = 'Local'; url = rootProject.file('repo') } } }
''', '''
gradle.projectsEvaluated {
    // Only the others are left, so the error lists each one that was asked.
    def repositories = project(':api').repositories
    repositories.remove(repositories.getByName('GitHubPackages-mclibs'))
}
''')
        write('api/build.gradle', '''
configurations { probe }
dependencies { probe 'io.github.mcengine:missing:1' }
tasks.register('probe') {
    def files = configurations.probe
    inputs.files(files)
    doLast { files.files }
}
''')

        String output = runner(':api:probe').buildAndFail().output

        assertContains(output, 'Could not find io.github.mcengine:missing:1')
        assertContains(output, '/repo/io/github/mcengine/missing/1/missing-1.pom')
        assertFalse((output =~ /https:\S+missing-1\.pom/).find(), output)
    }

    @Test
    void failsOnAPackageRepositoryWithoutAnOwner() {
        writeRoot("mcengineBuild { packageRepositories = ['mclibs'] }\n")

        assertContains(runner('help').buildAndFail().output, "needs 'owner/repository', not 'mclibs'")
    }

    @Test
    void theEngineJarBundlesEveryModuleAndTheExpandedDescriptor() {
        writeRootWithLocalServerApi('')

        BuildResult result = run('--configuration-cache', 'assemble')

        assertContains(result.output, 'BUILD SUCCESSFUL')
        assertServerJar('platforms/engine/build/libs')
        assertFalse(new File(projectDir, 'platforms/build').exists())
        assertFalse(new File(projectDir, 'build/libs').exists())
    }

    @Test
    void aBuildWithoutAnEngineModuleGetsTheServerJarFromBukkit() {
        writeBukkitOnlyLayout()
        writeRootWithLocalServerApi('')

        BuildResult result = run('--configuration-cache', 'assemble')

        assertContains(result.output, 'BUILD SUCCESSFUL')
        assertServerJar('build/libs')
    }

    @Test
    void theBukkitLibraryStaysThinWhenItAlsoBuildsTheServerJar() {
        writeBukkitOnlyLayout()
        writeRootWithLocalServerApi('''
subprojects {
    plugins.withId('maven-publish') {
        publishing.repositories { maven { name = 'Probe'; url = rootProject.file('published') } }
    }
}
''')

        run(':bukkit:publishMavenJavaPublicationToProbeRepository')

        File library = new File(projectDir, 'published/io/github/mcvassago/mclog-bukkit/0.6.0')
        assertEquals(['mclog-bukkit-0.6.0.jar'], library.list().findAll { it.endsWith('.jar') })
        new JarFile(new File(library, 'mclog-bukkit-0.6.0.jar')).withCloseable { JarFile jar ->
            assertTrue(jar.getEntry('bukkit.txt') != null)
            ['plugin.yml', 'tools.txt', 'common.txt'].each { String entry ->
                assertTrue(jar.getEntry(entry) == null, entry)
            }
        }
        ['pom', 'module'].each { String kind ->
            String metadata = new File(library, "mclog-bukkit-0.6.0.${kind}").text
            assertContains(metadata, 'mclog-common')
            assertFalse(metadata.contains('mclog-tools'), kind)
            assertFalse(metadata.toLowerCase().contains('shadow'), kind)
        }
    }

    private void writeBukkitOnlyLayout() {
        write('settings.gradle', '''
rootProject.name = 'mclog'
include 'api', 'common', 'tools', 'bukkit'
''')
        assertTrue(new File(projectDir, 'platforms').deleteDir())
        writeDescriptor('bukkit')
    }

    private void writeDescriptor(String module) {
        write("${module}/src/main/resources/plugin.yml",
                'name: ${name}\nversion: ${version}\nmain: ${group}.Main\n')
    }

    private void assertServerJar(String folder) {
        File libs = new File(projectDir, folder)
        assertEquals(['MCLog-0.6.0.jar'], libs.list() as List<String>)
        new JarFile(new File(libs, 'MCLog-0.6.0.jar')).withCloseable { JarFile jar ->
            ['sample/Api.class', 'common.txt', 'tools.txt', 'bukkit.txt'].each { String entry ->
                assertTrue(jar.getEntry(entry) != null, entry)
            }
            assertEquals('name: MCLog\nversion: 0.6.0\nmain: io.github.mcvassago.Main\n',
                    jar.getInputStream(jar.getEntry('plugin.yml')).text)
            assertEquals('The license', jar.getInputStream(jar.getEntry('META-INF/LICENSE')).text)
        }
    }

    // An empty server API from a local repository: the real ones need Java 25 and a network.
    private void writeRootWithLocalServerApi(String extra) {
        write('repo/sample/server-api/1/server-api-1.pom', '''
<project>
  <modelVersion>4.0.0</modelVersion>
  <groupId>sample</groupId><artifactId>server-api</artifactId><version>1</version><packaging>pom</packaging>
</project>'''.trim())
        writeRoot('''
mcengineBuild {
    bukkitApi = 'sample:server-api:1'
    engineApi = 'sample:server-api:1'
}
subprojects { repositories { maven { url = rootProject.file('repo'); content { includeGroup 'sample' } } } }
''' + extra)
    }

    private void writeRoot(String body, String probe = PROBE) {
        write('build.gradle', """
plugins { id 'io.github.mcengine.build-logic' }
mcengineBuild {
    pluginName = 'MCLog'
    javaVersion = ${RUNNING_JAVA}
}
""" + body + probe)
    }

    private static void assertContains(String actual, String expected) {
        assertTrue(actual.contains(expected), actual)
    }
}
