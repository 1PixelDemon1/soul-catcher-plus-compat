# Soul Catcher Plus Compat

Standalone ForgeGradle project. All mod-specific adapters, mixins, profiles and metadata
belong here; generic ownership, summoning and extension APIs belong to the core mod.
Creature mods remain optional. Never bundle core or third-party classes in the addon.

`develop` targets Forge 1.16.5 (36.2.42), Java 8 runtime / Java 17 + Jabel compiler.
`forge/1.19.2` and `forge/1.20.1` target their matching Forge versions, Java 17.
`main` is the public baseline. Keep Git operations local; no push, tags or releases
without an explicit user request. Do not rewrite history or existing release tags.

The core is an installable JAR dependency, never an adjacent source checkout.
Configure `soulcatcherplusJar` in ignored `local.properties`, following
`local.properties.example`, or pass `-PsoulcatcherplusJar=<path>`.
Use the matching Minecraft build of a core version accepted by the branch’s Gradle configuration.
ForgeGradle deobfuscates it for compilation and the development runtime. Its content
SHA identifies the dependency so replacing the same filename refreshes the remap cache.
Changing core sources does not update this JAR automatically.

Use the installed minecraft-modding skill for mod code, matching the actual port APIs.
Build: `.\scripts\gradle.ps1 build -x test --offline`.
Client16: `.\scripts\gradle.ps1 runClient --offline -PwithTwilightForest -PwithAquamirae`.
QA commands exist only if the chosen core JAR provides them; normal release JARs do not.
Java tooling may be installed with `python scripts/bootstrap.py`. No core repository
or shared Gradle cache is required. Explicit JAVA_HOME/GRADLE_USER_HOME settings are honored.
Outputs: `build/<minecraft_version>/libs/soulcatcherplus-compat-<mod_version>.jar`.

Request a read-only `code_quality_reviewer` review after substantive code changes.
Compile and launch the current development client for manual checks; confirm startup
from logs. Never force-close a running client or discard worlds. Automated tests,
GameTests and game UI automation require a separate request. Keep paths, dependencies,
caches, tools, build outputs and local worlds ignored. Do not commit local.properties.

Current development targets the matching core 1.3.0.1 JAR. Supported 1.3.0 variants are listed in README.md.
The Ferrous Wroughtnaut adapter and profile were removed at the user's request;
do not reintroduce them when porting. Keep the generic Mowzie area-attack ally filter.
Future 1.19.2 releases must target Forge 43.5.0; 1.20.1 retains Forge 47.4.28.

`forge/26.3` targets Forge 66.1.0 and Java 25. It uses ForgeGradle 7 and the
unobfuscated installable core JAR directly; do not use fg.deobf or reobfJar there.
Creature integrations on 26.3 are unverified until matching third-party builds are
available and checked. Use the matching Java 25 scripts on that branch.

## Approved banner for the next release

Use `art/branding/logo-banner-compat-v2.png` for GitHub and other banner placements
starting with the next explicitly requested Compat release, including its ports.
This is the user-approved variant with smaller glowing cyan COMPAT lettering
right-aligned below CATCHER. Preserve its transparency and aspect ratio.
The runtime mod icon remains `src/main/resources/logo.png`.
Keep historical release artifacts and notes unchanged. Retain only approved,
used artwork in the repository; drafts and cleanup backups belong in ignored
local tooling directories. Branding guidance belongs here, without extra READMEs.

Ice and Fire development uses `-PwithIceAndFire`: 2.1.12-1.16.5-patch-1 with
Citadel 1.8.1. These are optional runtime mods, not bundled dependencies.
Dragon form identity uses color and growth stage; retain the captured age in
previews and freeze companion growth. Terrain hooks must preserve entity damage.

`scripts/ice_and_fire_dev.gradle` normalizes only the three verified Dread scale
forwarders in an ignored development dependency before official remapping. Keep
the original IAF JAR for compilation/playtest archives and never bundle it.
Generated dev dependencies live in `.tools`, surviving Gradle `clean`.
