# MCEngine Gradle Plugin

`io.github.mcengine.build-logic` is a convention plugin for multi-module Minecraft
server plugin builds on Bukkit, Spigot, Paper and Folia. Applied to the root project, it
replaces the `allprojects { }` / `subprojects { }` block such builds copy between
repositories:

* `group` and `version` from `gradle.properties`, and `mavenCentral()` everywhere;
* the `java` plugin, a Java toolchain (25 by default) and UTF-8 on every module;
* GitHub Packages publishing for the modules other plugins compile against, with
  repository-qualified artifactIds (`example-plugin-api`) so two plugins never collide;
* Shadow 9.6.1 on the module that becomes the server jar;
* with `pluginName` set, the rest of a server plugin build too: the Spigot and Folia
  APIs, JUnit, the module dependencies, the expanded `plugin.yml` and the
  `{pluginName}-{version}.jar`.

```groovy
plugins {
    id 'io.github.mcengine.build-logic' version '0.3.0'
}

mcengineBuild {
    pluginName = 'ExamplePlugin'
}
```

## Skills

For using the plugin (each file is complete on its own):

- [Apply the build logic](skills/gradle-plugin-apply-build-logic/SKILL.md)
- [Change the published or shaded modules](skills/gradle-plugin-change-modules/SKILL.md)

For changing this repository:

- [Add an extension property](.agents/skills/add-extension-property/SKILL.md)
- [Add a subproject convention](.agents/skills/add-subproject-convention/SKILL.md)
- [Add a functional test](.agents/skills/add-functional-test/SKILL.md)
- [Release a version](.agents/skills/release-a-version/SKILL.md)
- [Maintain agent docs](.agents/skills/maintain-agent-docs/SKILL.md)

## Documentation

The full documentation is at <https://mcengine.github.io/mcengine/gradle-plugin/>:
[getting started](https://mcengine.github.io/mcengine/gradle-plugin/getting-started/),
[what it configures](https://mcengine.github.io/mcengine/gradle-plugin/conventions/),
[configuration](https://mcengine.github.io/mcengine/gradle-plugin/configuration/),
[publishing](https://mcengine.github.io/mcengine/gradle-plugin/publishing/),
[migrating a build](https://mcengine.github.io/mcengine/gradle-plugin/migrating/) and
[the change log](https://mcengine.github.io/mcengine/gradle-plugin/logs/).

The same topics are in this repository's [wiki](wiki):
[applying the plugin](wiki/guides/applying-the-plugin.md),
[migrating a plugin](wiki/guides/migrating-a-plugin.md),
[developing the plugin](wiki/guides/developing.md),
[conventions](wiki/information/conventions.md),
[the `mcengineBuild { }` extension](wiki/information/extension.md),
[publishing](wiki/information/publishing.md) and [release notes](wiki/logs).
