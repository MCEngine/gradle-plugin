---
name: Agent Entry File
description: Summary of MCEngine/gradle-plugin for agents, with what the convention plugin does, its boundaries and links to the detailed agent docs.
---

# gradle-plugin

`MCEngine/gradle-plugin` builds `io.github.mcengine.build-logic`, a Gradle convention
plugin that replaces the root `build.gradle` each MCEngine-family Minecraft plugin used to
copy. Applied to a plugin's root project, it sets group and version, the Java toolchain and
repositories on every module, GitHub Packages publishing on the listed modules, and Shadow on
the engine module.

## Contents

* `src/main/groovy/io/github/mcengine/gradleplugin/`: `MCEngineBuildPlugin` and the
  `mcengineBuild { }` extension.
* `src/functionalTest/`: TestKit tests against a sample plugin layout.
* `build.gradle`: the plugin build and its publishing.
* `.github/workflows/`: callers of the shared `MCEngine/actions` workflows.

## Key boundaries

* The plugin runs in the consumer's Gradle daemon, so it targets Java 17 bytecode.
* Its id, coordinates, extension properties and Shadow version are a contract with every
  consumer build.
* It is applied to the root project only.

## Where to read next

| Need | File |
|---|---|
| Layout, commands, version carrier, release flow | [`.agents/wiki/context/repository-map.md`](.agents/wiki/context/repository-map.md) |
| How the plugin applies its conventions | [`.agents/architecture/plugin-design.md`](.agents/architecture/plugin-design.md) |
| Functional tests | [`.agents/rules/testing.md`](.agents/rules/testing.md) |
| Publishing this plugin | [`.agents/rules/publishing.md`](.agents/rules/publishing.md) |
| Step-by-step procedures for repeatable tasks | [`.agents/index/skills-index.md`](.agents/index/skills-index.md) |
| Every index | [`.agents/index/root-index.md`](.agents/index/root-index.md) |
| Prior work | [`.agents/index/memory-index.md`](.agents/index/memory-index.md) |

Branching, commits, pull requests and the plan workflow follow the owner's shared
conventions and are not restated in this repository.
