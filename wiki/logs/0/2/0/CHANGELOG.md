# Changelog — 0.2.0

**Released:** 2026-12-03

Ready for the Gradle Plugin Portal: the listing and the defaults describe a plugin for
any multi-module Bukkit, Spigot, Paper or Folia build.

## Changed

- `developerId`, `developerName` and `developerUrl` have no default any more, so a
  published POM has no `<developers>` block unless the build sets them.
- The Plugin Portal display name is "Minecraft plugin build conventions", with a
  description of what the plugin configures and the tags `minecraft`, `bukkit`,
  `spigot`, `paper`, `folia`, `conventions` and `shadow`.
- The portal website is the documentation,
  <https://mcengine.github.io/mcengine/gradle-plugin/>, and the README links to it.

## Upgrading a plugin

Change the version to `0.2.0`. To keep a `<developers>` block in the POM, set it in the
root `build.gradle`:

```groovy
mcengineBuild {
    developerId = 'your-id'
    developerName = 'Your Name'
    developerUrl = 'https://example.org'
}
```
