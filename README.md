![Soul Catcher Plus Compat](art/branding/logo-banner-compat-v2.png)

# Soul Catcher Plus Compat for Fabric 1.19.2

Install this addon alongside Soul Catcher Plus Fabric 1.5.0 for Minecraft 1.19.2,
Fabric Loader 0.20.1 or later and Fabric API. The game runs on Java 17.
Use matching builds on the client and server. Install each desired creature mod
and its dependencies separately.

See the [1.5.0 release notes](docs/releases/1.5.0.md) for all builds and validation.

## Optional integrations

| Fabric build | Config key | Scope |
|---|---|---|
| [Mutant Monsters 4.0.6](https://modrinth.com/mod/mutant-monsters/version/E6MjVWsN) | `mutantmonsters` | Companion creeper explosions and death pull, skeleton death parts |
| [The Twilight Forest 4.2.357](https://www.curseforge.com/minecraft/mc-mods/the-twilight-forest/files/4490392) | `twilightforest` | Minion ownership, lich clones, boss persistence, shield collisions and terrain protection |

For Twilight Forest, install [Porting Lib 2.1.1453](https://modrinth.com/mod/porting_lib/version/CKmrgXKo) alongside the mod. Its bundled 2.1.727 build failed to reload shaders with the development Fabric API.

## Disabling one integration

Compat keeps all integrations in one JAR. On first startup it creates
`config/soulcatcherplus-compat.properties` in the active game or server profile.
Set a key such as `twilightforest=false` and restart to skip that integration's
mixins, adapters, and event behavior. Other integrations stay available.
The file lists keys for the installed Compat build; missing keys default to on.
For multiplayer, use the same switches on the server and clients if you want
the same integrations enabled on both sides.

Look for `Compat [mod-id]` in the startup log. It reports absent, disabled, or
enabled integrations, shows the installed mod version, and reports mixins with
no readable target class. Selected mixins are candidates for application, and
an updated mod can still change individual injection points or behavior.
Disable the affected integration and restart if the pack has a conflict.

## Local development

Run `python scripts/bootstrap.py` to prepare Java 25 for Gradle, Java 17 for
Minecraft and the pinned development mods under `.tools`. Copy
`local.properties.example` to `local.properties` and set `soulcatcherplusJar`
to the installable Fabric core JAR. A command-line `-PsoulcatcherplusJar=...`
overrides the local setting.

```powershell
.\scripts\gradle.ps1 build -x test
.\scripts\gradle.ps1 runClient -PwithTwilightForest -PwithMutantMonsters
```

Omit individual flags to leave those mods out of the development client.
The addon JAR is written to `build/fabric/1.19.2/libs/`. Its dependencies
remain separate. To use existing toolchains, set `JAVA_HOME` to JDK 25 and
`SOULCATCHER_GAME_JAVA` to JDK 17.

[MIT](LICENSE)
