package io.github.mcengine.gradleplugin

import groovy.transform.CompileStatic
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property

/**
 * The {@code mcengineBuild { }} block a plugin's root build script uses to tune
 * the conventions {@link MCEngineBuildPlugin} applies.
 *
 * <p>Every value has a convention, so a root build that only applies the plugin
 * gets the family defaults. Values are read once, when the first subproject is
 * configured, and are final from then on: set them in the root build script.
 *
 * <p>Module lists match a subproject by its name ({@code engine}) or by its full
 * path ({@code :platforms:engine}).
 */
@CompileStatic
abstract class MCEngineBuildExtension {

    /** The name of the extension in the root project. */
    static final String NAME = 'mcengineBuild'

    /** The modules published to GitHub Packages; {@code api}, {@code common} and {@code bukkit} by default. */
    abstract ListProperty<String> getPublishedModules()

    /**
     * The modules {@code com.gradleup.shadow} is applied to; {@code engine} by default. With
     * {@code pluginName} set, a build that has none of them gets its server jar from {@code bukkit}.
     */
    abstract ListProperty<String> getShadowModules()

    /** The Java toolchain every module compiles with; 25 by default. */
    abstract Property<Integer> getJavaVersion()

    /** The GitHub organization; {@code git-org-name} from {@code gradle.properties} by default. */
    abstract Property<String> getGitOrgName()

    /** The GitHub repository; {@code git-repository} from {@code gradle.properties} by default. */
    abstract Property<String> getGitRepository()

    /** The POM {@code <url>}; {@code https://github.com/{gitOrgName}/{gitRepository}} by default. */
    abstract Property<String> getPomUrl()

    /** The POM developer id; unset by default, and unset or empty leaves the {@code <developers>} block out. */
    abstract Property<String> getDeveloperId()

    /** The POM developer name; unset by default. */
    abstract Property<String> getDeveloperName()

    /** The POM developer URL; unset by default. */
    abstract Property<String> getDeveloperUrl()

    /**
     * Other repositories, as {@code owner/repository}, whose GitHub Packages libraries the modules
     * use; empty by default. Each registry serves only the group {@code io.github.{owner}}.
     */
    abstract ListProperty<String> getPackageRepositories()

    /**
     * The plugin name, such as {@code MCLog}; unset by default. Setting it turns on the server plugin
     * conventions: the server APIs, JUnit, module jar names and the server jar.
     */
    abstract Property<String> getPluginName()

    /** The server API the {@code bukkit} module compiles against. Used when {@code pluginName} is set. */
    abstract Property<String> getBukkitApi()

    /** The server API the shadow modules compile against. Used when {@code pluginName} is set. */
    abstract Property<String> getEngineApi()

    /** The JUnit version of every module's tests. Used when {@code pluginName} is set. */
    abstract Property<String> getJunitVersion()
}
