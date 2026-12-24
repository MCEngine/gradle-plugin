# The `mcengineBuild { }` extension

Set in the root `build.gradle`, after the `plugins { }` block. Values are read when the
first subproject is configured and are final from then on, so a module build cannot
change them.

| Property | Type | Default |
|---|---|---|
| `publishedModules` | `List<String>` | `['api', 'common', 'bukkit']` |
| `shadowModules` | `List<String>` | `['engine']` |
| `javaVersion` | `Integer` | `25` |
| `gitOrgName` | `String` | `git-org-name` from `gradle.properties` |
| `gitRepository` | `String` | `git-repository` from `gradle.properties` |
| `pomUrl` | `String` | `https://github.com/{gitOrgName}/{gitRepository}` |
| `developerId` | `String` | unset; unset or `''` leaves `<developers>` out of the POM |
| `developerName` | `String` | unset |
| `developerUrl` | `String` | unset |
| `packageRepositories` | `List<String>` | `[]`; each entry is `owner/repository` |
| `pluginName` | `String` | unset; setting it turns on the [server plugin conventions](conventions.md) |
| `bukkitApi` | `String` | `org.spigotmc:spigot-api:26.4-R0.1-SNAPSHOT` |
| `engineApi` | `String` | `dev.folia:folia-api:26.3.build.31-stable` |
| `junitVersion` | `String` | `6.1.3` |

`bukkitApi`, `engineApi` and `junitVersion` are read only when `pluginName` is set, and
`engineApi` only when the build has a shadow module. A build with `pluginName` and no
shadow module gets its server jar from [`bukkit`](conventions.md#where-the-server-jar-comes-from).

The first two lists start with a value, so both forms work:

```groovy
mcengineBuild {
    publishedModules.add('tools')                              // extend the default
    publishedModules = ['api', 'common', 'bukkit', 'tools']    // or replace it
}
```

## Examples

A server plugin that uses another repository's library:

```groovy
mcengineBuild {
    pluginName = 'MCLog'
    packageRepositories = ['MCEngine/plugin-libs']
}
```

A plugin whose POM points at its website and names its developer:

```groovy
mcengineBuild {
    pomUrl = 'https://example.org/docs'
    developerId = 'example-dev'
    developerName = 'Example Developer'
    developerUrl = 'https://example.org'
}
```

A build without `pluginName` that publishes only its API and shades nothing:

```groovy
mcengineBuild {
    publishedModules = ['api']
    shadowModules = []
}
```

## Errors

| Message | Cause |
|---|---|
| `publishes to GitHub Packages but has no git-org-name` (or `git-repository`) | A published module exists and neither `gradle.properties` nor the extension names the repository. |
| `mcengineBuild.packageRepositories needs 'owner/repository'` | An entry has no owner, or more than one `/`. |
| `configures a whole build: apply it to the root project, not :api` | The plugin was applied in a module build. |
