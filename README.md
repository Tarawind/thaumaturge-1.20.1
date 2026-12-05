# Thaumaturge for Minecraft 1.20.1 (Forge)

An unofficial backport of [Thaumaturge](https://github.com/Leclowndu93150/Thaumaturge) — the 1.21.1 NeoForge mod by
Leclowndu93150 — to Minecraft 1.20.1 on Forge.

This repository hosts **source code only**. No jar is attached here; build one for yourself with `./gradlew build`.
Distribution limits are explained below and are not optional.

## Downloading 1.1.34

The 1.1.34 source is the tag [`v1.1.34-tbproto`](https://github.com/Tarawind/thaumaturge-1.20.1/tree/v1.1.34-tbproto).
Download that tag (Code → Download ZIP) rather than `main`, which moves ahead:

```bash
./gradlew build
# build/libs/thaumaturge-1.1.34-tbproto-1.20.1.jar
```

The jar is named `1.1.34-tbproto`; `mods.toml` reports `1.1.34` because the build splits the version at the first `-`.

| | |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.4.x (built against 47.4.10) |
| Java | 17 |
| Python | 3.x — runs the `verifyHookOverrides` checker during `build` |
| Mod id | `thaumaturge` |
| Version | 1.1.34-tbproto |
| Curios | optional, 5.14.x — enables the curio slot items (goggles, curiosity band, hover harness) |
| JEI | optional — nine recipe categories register when it is installed |
| Jade | optional |
| TerraBlender | optional, 3.x — when installed, a region owns the overworld Magical Forest (see Worldgen) |

See [`CHANGELOG.md`](CHANGELOG.md) for what changed in each version.

## Permission and distribution

The upstream Thaumaturge License is All Rights Reserved. Section 3.1 requires prior written permission from the author
before publishing the Software or a modified version of it, in source or binary form. The author gave that permission
for GitHub:

> you can have it on github but don't distribute it on platforms like curseforge or modrinth
>
> — Leclowndu93150, Discord (screenshot: [`docs/permission-discord.png`](docs/permission-discord.png))

What that means for this repository:

* Hosting this source on GitHub is permitted, and this is the only place it is published.
* Publishing this port — source or a jar built from it — on CurseForge, Modrinth or a similar distribution platform is
  **not** permitted. Neither is mirroring, reuploading or repackaging it elsewhere.
* The upstream `LICENSE` stays byte-for-byte at the repository root and is carried as `META-INF/LICENSE` in every
  jar. `CREDITS.md` is carried as `META-INF/CREDITS.md`; it follows the upstream file and records this port's
  differences inside it: 1.20.1 asset paths, the 1.21.1 port inputs, historical replacement credits, a third-party
  code section with a Poly Haven CC0 row, and the asset-audit credit split into `ordeaux` and `Reclipse` instead of
  the upstream joint credit. The `verifyLicensePackaging` Gradle task fails a build whose jar is missing either
  notice.
* `src/debug` is development tooling. The normal build compiles it for the `verifyHookOverrides` check, but only the debug
  jar packages it (`./gradlew build -Pdebug`); the release jar never contains it. Do not distribute a debug jar either.

This backport is not affiliated with or endorsed by the upstream author beyond that permission.

## What this is

A source-level backport rather than a wrapper or a shim jar. The 1.21.1 NeoForge code was moved onto the Forge 1.20.1
APIs: registry and capability lookups, item components, holder/codec handling, entity and block hooks, client render
and GUI events, menu and payload registration, worldgen and structure data. The data set was regenerated for
`pack_format` 15, and the mixin set was reduced to the mixins that have a 1.20.1 target.

The port keeps the upstream behaviour where the API allows it and records the places where it cannot: those are listed
under [Known differences](#known-differences-and-issues) instead of being silently worked around.

## What works

* **Aura nodes.** An unaided node draws a faint white star (`textures/misc/node_faint.png`). Revealing it with goggles
  or the thaumometer draws the coloured aspect shells and cores from the authored straight-alpha atlas with normal
  translucent-emissive blending; the shells are slightly more muted than the reference's additive white shells, because
  the additive path painted opaque black halos in this renderer. Wisps use a dedicated premultiplied glow atlas with an
  additive alpha-test layer, so their transparent texels cannot add a bright rectangular halo.
* **Content.** The full item, block and block-entity registry loads, places and drops; the arcane workbench, crucible,
  infusion altar (plus the infusion enchantments), dust triggers, runic augmentation, thaumatorium, alembics, bellows,
  tubes, essentia reservoir, infernal furnace, smelter, golem press, research table, deconstruction table, eldritch
  altar and the labyrinth data are present. Essentia jars keep their stored essentia and aspect label across breaking
  and placing.
* **Research.** Aspects, research entries, categories, scan entries, spell parts and affinities load from the generated
  data, and the research graph is covered by a reachability solver: every entry is completable and no gate dead-ends.
* **JEI.** Nine categories populate when JEI is installed; the release jar boots without it.
* **Golems and casting.** Press assembly, seals, accessories, courier and combat behaviour, focus assembly and the
  casting paths are exercised by the in-game self-test.
* **Worldgen.** Magical Forest, Tainted Lands and Magical Forest Caves are injected into the overworld's multi-noise
  source using the 1.21.1 reference's 500-block region cells, with surface weights retuned for a whole-cell
  conversion. A magical cell whose feature point is inland temperate converts its whole surface land area, so one
  cell is one patch about the size of a vanilla forest; ocean, river and beach biomes stay vanilla (a pond inside converted land takes the cell's biome), the surface rule does
  not touch caves, and a three-of-four-neighbour rule plus a 512-sample minimum component keeps four-block islets and
  one-wide riverbank spits from becoming magical. A cell whose land never reaches 512 connected samples stays vanilla,
  so a cell split by wide rivers produces no patch at all.
  With TerraBlender installed, an optional region (`thaumaturge:magical_forest`, weight 2) takes over the overworld
  forest instead: the default mapping is TerraBlender's modified vanilla overworld with forest and flower forest
  replaced, and `useBopTerraBlenderBuilder` switches to Biomes O' Plenty's builder, with a vanilla fallback when BOP
  is absent. Mana pods hang under logs that overhang open air in Magical Forest chunks, up to five per chunk. The
  Eldritch Ring generates naturally, and chest and mob loot modifiers append their tables without re-entering Forge's
  global loot hook.

## Known differences and issues

* Biome injection only reaches the overworld's actual multi-noise source; custom dimensions that reuse vanilla forest
  biomes are not modified. Region boundaries differ from a 1.21.1 world with the same seed because the reference's
  Lithostitched domain-shift noise is not reproduced.
* Four small surface patches can remain on steep terrain: they are columns whose top cell sits above the valley
  floor (a sharp peak or a cliff ledge), which the whole-cell depth rule cannot include without converting
  underground samples; a fresh world had four of them (3, 2, 1 and 1 stride-samples) next to three forest-sized
  patches, and converting them would trade them for holes along every steep slope.
* A tall tree's canopy block can stay the vanilla surface biome while the ground under it is magical, so a map that
  samples the top block can show vanilla canopy over a magical patch.
* Worlds created on 1.1.11 with mana pods at age 4-7 may load those pods at an earlier age: the pod now has four ages.
  Break and replant an old pod if it looks stuck.
* A world created before 1.1.6 that already contains a zero-slot labyrinth should retire or reset that maze; the zero
  slot never spawned encounter bosses. New mazes allocate from slot 1.
* The particle-blending, ward-hit-flash and armour-trim-sprite client mixins from 1.21.1 are not ported. They are
  cosmetic and only visible with Fabulous graphics.
* Compat shims for Distant Horizons, Dynamic Trees, FTB Library, Iris, Apothic Enchanting and Sable are not ported.
  Nothing breaks without those mods; the port simply does not special-case them.
* Some wand-part recipes are `forge:conditional` on tags such as `forge:nuggets/copper`. In a pack without copper
  nuggets those recipes are disabled, which is correct behaviour but leaves that wand tier unavailable.

## Building

Java 17 and Python 3 are required. ForgeGradle downloads the Minecraft/Forge artifacts on the first build. The build
accepts either `python3` or `python` and fails with a named message if neither is a working Python 3. On Windows, a deep
clone directory can still exceed the legacy 260-character path limit; enabling `git config --global core.longpaths true`
avoids that.

```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew build
# release jar: build/libs/thaumaturge-1.1.34-tbproto-1.20.1.jar
```

The release jar never contains the debug tooling. A development jar with the in-game harness is built separately and
must not be distributed:

```bash
./gradlew build -Pdebug
# build/libs/thaumaturge-1.1.34-tbproto-1.20.1-debug.jar
```

`./gradlew runClient` and `./gradlew runServer` start a development client/server in `run/`.

Data generation writes to `src/generated/resources` and does not overwrite what ships:

```bash
./gradlew runData
```

`src/main/resources` is the data that is packaged. Copy the generated files you want into it when the data changes.

## Tests

`./gradlew build` runs the JUnit suite (579 tests), the `verifyHookOverrides` static check for dead 1.21 hook
overrides, and `verifyLicensePackaging`. Tests that need a mod-loaded JVM are listed with their reason in
`src/test/excluded-tests.txt` and are excluded one line at a time.

The debug jar adds `/thaumaturge selftest`, which drives scanning, research, the crucible, infusion, wands, casting,
seals and the altar ritual inside a running world, plus persistence, codec round-trip, worldgen and UI-tour harnesses.

## Credits

Thaumaturge is by Leclowndu93150, with contributions from Iglee42, Saereth, Reclipse, DeadSix and Azanor13; see
[`CREDITS.md`](CREDITS.md) for the full list. This 1.20.1 backport is unofficial. The upstream licence in
[`LICENSE`](LICENSE) governs use of the code.
