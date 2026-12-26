---
name: 2026-12-26 License in the Server Jar
description: The server jar carries the LICENSE file of the repository as META-INF/LICENSE.
tags:
  - agents/history
  - area/plugin
date: 2026-12-26
---

# 2026-12-26 License in the Server Jar

- No server jar held its license, though each license asks for its text beside every copy. `ServerJar` now adds `LICENSE` from the root of the repository as `META-INF/LICENSE`.
- The functional tests check it for both layouts of the server jar.
