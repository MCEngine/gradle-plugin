# Changelog — 0.4.0

**Released:** 2026-12-24

Server plugins compile against Minecraft 26.4 by default.

## Changed

- `bukkitApi` defaults to `org.spigotmc:spigot-api:26.4-R0.1-SNAPSHOT`.
- `engineApi` defaults to `dev.folia:folia-api:26.3.build.31-stable`, the newest Folia API. Folia has
  published none for 26.4 yet.

## Upgrading a plugin

Change the version to `0.4.0`. To stay on the 26.3 API, set `bukkitApi` in `mcengineBuild { }`.
