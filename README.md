![Soul Catcher Plus Compat](art/branding/logo-banner-compat-v2.png)

# Soul Catcher Plus Compat

Optional creature integrations for [Soul Catcher Plus](https://github.com/1PixelDemon1/soul-catcher-plus). Install the matching Minecraft builds of both JARs on the server and clients. The creature mods and their libraries are installed separately. Compat does not bundle them or the core.

| Minecraft | Branch | Forge build target | Declared Forge minimum | Game Java |
|---|---|---|---|---|
| 1.16.5 | `develop` | 36.2.42 | 36.2.26 | 8 |
| 1.19.2 | `forge/1.19.2` | 43.5.0 | 43.1.10 | 17 |
| 1.20.1 | `forge/1.20.1` | 47.4.28 | 47.1.4 | 17 |
| 26.3 | `forge/26.3` | 66.1.0 | 66.0.0 | 25 |

The 1.3.0.1 addon accepts core 1.3.0.1, 1.3.0, or 1.3.0-prerelease for the same Minecraft version. Forge minima come from mod metadata. See the [1.3.0.1 release notes](docs/releases/1.3.0.1.md) for the tested startup matrix.

## Creature integrations

- **L_Ender’s Cataclysm** — Mute companion boss tracks, exclude owners from the shared target scan and protect terrain from supported boss effects.
- **Meet Your Fight** — Suppress encounter music when a soul boss spawns.
- **Mutant Monsters** — Companion skeletons omit death parts. Companion creeper explosions spare terrain, and death pull skips players.

- **Ice and Fire** — Dragon souls retain color and growth stage, stop aging and use a 100-block owner range. Detached previews hold a neutral pose. Hydra previews retain their head state. Siren souls show the monster form while attacking and cannot charm allies. Terrain hooks cover dragons, Cyclopes, Sea Serpents and Death Worms.
- **The Twilight Forest** — Soul descendants of the Snow Queen, Lich, Ur-Ghast and supported spiders inherit ownership. Lich master searches and clone cleanup respect ownership and lineage. Terrain hooks cover companion attacks and falling ice.
- **Mowzie’s Mobs** — Supported area attacks exclude allies. The addon protects terrain from soul ice breath and has version-specific terrain hooks for the Sculptor (1.19.2) and Elokosa (1.20.1).
- **Aquamirae** — Hooks suppress Cornelia’s boss music for companion souls and protect terrain from the Maze Mother’s ice breaking where the native hooks are present. Aquamirae 7.x requires separate validation.

| Minecraft | Ice and Fire / Citadel profile | Twilight Forest profile | Mowzie’s Mobs profile | Aquamirae profile |
|---|---|---|---|---|
| 1.16.5 | 2.1.12 patch 1 / 1.8.1 | 4.0.870 | 1.5.27 | 5.4.0 / Obscure API 11 |
| 1.19.2 | 2.1.13 beta 3 / 2.1.4 | 4.2.1518 | 1.6.3 | — |
| 1.20.1 | 2.1.13 beta 5 / 2.6.3 | 4.3.2508 | 1.8.2 | — |
| 26.3 | — | — | — | — |

The table shows pinned development dependencies. A dash means the branch has no bundled Gradle profile for that mod. Creature integrations on 26.3 remain unverified.

## Standalone development

Choose the branch, then run `python scripts/bootstrap.py` or configure a JDK manually. Use JDK 17 for Gradle on all three legacy branches. The 1.16.5 game runs on Java 8. The 26.3 branch uses JDK 25 for Gradle and the game.

Copy `local.properties.example` to ignored `local.properties`. Set `soulcatcherplusJar` to an installable core JAR matching the branch. Windows paths accept forward slashes.

```properties
soulcatcherplusJar=C:/Minecraft/mods/soulcatcherplus-1.3.0.1+1.16.5.jar
```

Set the path before importing Gradle into the IDE. The core JAR provides compile-time API signatures and is loaded in the development game. The legacy builds use ForgeGradle to remap the JAR by content hash. The 26.3 build uses the unobfuscated JAR directly. Rebuild or replace the configured JAR to pick up core changes.

```powershell
.\scripts\gradle.ps1 build -x test
.\scripts\gradle.ps1 runClient
.\scripts\gradle.ps1 runServer
```

Use `-PsoulcatcherplusJar=C:/Minecraft/mods/soulcatcherplus-1.3.0.1+1.16.5.jar` to override the local setting. Add `--offline` once the selected dependencies are cached. `JAVA_HOME`, `GRADLE_USER_HOME`, and `SOULCATCHER_GAME_JAVA` on 1.16.5 can select local tooling.

- On 1.16.5, optional run flags are `-PwithIceAndFire`, `-PwithTwilightForest`, `-PwithMowzies`, and `-PwithAquamirae`.
- On 1.19.2 and 1.20.1, optional run flags are `-PwithIceAndFire`, `-PwithTwilightForest`, and `-PwithMowzies`.

Runtime JARs are written to `build/<minecraft-version>/libs/`. The legacy `playtestZip` task packages the original runtime dependencies. The 1.16.5 Ice and Fire development profile prepares an ignored remapped copy for local launch. QA commands require a QA-enabled core JAR.

[MIT](LICENSE)
