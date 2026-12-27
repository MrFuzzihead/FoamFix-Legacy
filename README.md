# FoamFix/1.7

[![](https://img.shields.io/badge/Minecraft-1.7.10-62a34a)](https://minecraft.wiki/w/Java_Edition_1.7.10)
[![](https://img.shields.io/badge/Forge-10.13.4.1614-1e2b4f)](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html)
[![](https://img.shields.io/badge/GTNH-Hodgepodge%20compatible-2ea44f)](https://github.com/GTNewHorizons/Hodgepodge)

The 1.7.10 optimization and bugfix mod. Riding on the FoamFix name, but quite different indeed: most of
FoamFix's optimizations apply specifically to the 1.8–1.12.2 era codebase, both on Forge's and Minecraft's
end.

The primary goal of this fork is compatibility with
[GTNewHorizons' Hodgepodge](https://github.com/GTNewHorizons/Hodgepodge). When Hodgepodge is installed,
overlapping FoamFix mixins defer to Hodgepodge so the two mods do not fight over the same vanilla methods or
change each other's chunk-loading, item-bounce, chat-link, or BiblioCraft fixes.

The mod incorporates elements from the following third-party projects:

* BugfixMod by Vincent Lee (williewillus) — various bugfixes and tweaks.

## What it does

| Area | Features |
|---|---|
| Chunk loading | GhostBuster guards for vanilla grass, vines, and liquids, plus modded fluid blocks and Biomes O' Plenty grass; `/ghostbuster` debug logging |
| Client fixes | Boat desync reduction, heart blink and heart flash restoration, tool desync fix, held-item NBT icon rendering, Tessellator alpha-pass crash fix, sound-system unpause fix |
| Gameplay fixes | Hopper and stair item-bounce fixes, snowball knockback fix, chicken lure tweak, village anvil tweak, ArrowDing sound tweak |
| Compatibility | Ears 1.8+ skin support, Linux chat link handling, BiblioCraft path sanitization, optional Biomes O' Plenty, BiblioCraft, Galacticraft, and Hodgepodge awareness |
| Infrastructure | Mixin-based patches (no ASM coremod patchers or access transformer), JUnit/Mockito tests, JaCoCo coverage, and in-game game tests |

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 1.7.10 |
| Minecraft Forge | 10.13.4.1614 |
| [GTNewHorizons' Hodgepodge](https://github.com/GTNewHorizons/Hodgepodge) | optional, recommended in GTNH packs |
| Biomes O' Plenty, BiblioCraft, Galacticraft | optional, compile-time integration targets |
| Java | 8 bytecode target; Java 17+ via lwjgl3ify is supported |

## Building

Everything is handled by the `com.gtnewhorizons.gtnhconvention` plugin:

```sh
./gradlew build              # compile, unit tests, format check, coverage gate
./gradlew test               # unit tests only
./gradlew jacocoTestReport   # HTML coverage -> build/reports/jacoco/test/html
./gradlew gameTestServer     # dev server + in-game assertions, then exits
./gradlew gameTestClient     # dev client + in-game assertions, then exits
./gradlew runClient          # dev client
./gradlew runServer          # dev server
```

### Tests

| Command | What it runs |
|---|---|
| `./gradlew test` | 42 headless JUnit 4 tests (JUnit 4.13.2 + Mockito 4.11.0, Java 8 launcher) |
| `./gradlew check` | the above plus Spotless, Checkstyle, the JaCoCo coverage floor and the gameTest compile |
| `./gradlew gameTestServer` | boots a real dedicated server, runs the in-game server assertions, then exits with the result |
| `./gradlew gameTestClient` | boots the client, runs the client-side mixed-in checks, then exits with the result |
| `./gradlew runServer -PsmokeTest` | boots a real server, prints `FOAMFIX_SMOKE_TEST_OK` and exits |

The in-game test mod lives in `src/gameTest/java` and is never shipped. It verifies mod startup, configuration
loading, exact side/proxy wiring, world state, mixin application by config, and the presence or absence of
optional-mod mixins. The Hodgepodge compatibility exclusions are covered by unit tests.

## Configuration

`config/foamfix.cfg`, generated on first launch. The GhostBuster section controls chunk-loading protection and
the `/ghostbuster` debug command; the bugfixes and tweaks sections control the individual fixes. Existing
Hodgepodge users automatically skip FoamFix mixins that Hodgepodge already covers.

## Contributing

Bug reports and pull requests are welcome. Please keep new behavior covered by unit tests or game tests,
especially when changing a mixin target or adding an optional-mod integration.

## License

See [LICENSE](LICENSE).

## Credit

FoamFix/1.7 was created by asie and incorporates BugfixMod by williewillus, with contributions from
CuleGooner, Forge, Mojang, and jonathan2520. This fork is maintained by MrFuzzihead for the GTNH pack.
