# Thaumaturge 1.20.1 - version reference

Bump `version` in `build.gradle` (it becomes `mod_version` in `mods.toml`) for every significant change, rebuild the
release jar and add an entry here. The current jar is `thaumaturge-1.1.34-tbproto-1.20.1.jar`, built against
Forge 47.4.10.

## 1.1.34-tbproto - 2026-12-05

- TerraBlender, when installed, now owns the overworld Magical Forest through a region of weight 2
  (`thaumaturge:magical_forest`). The default mapping is TerraBlender's modified vanilla overworld with forest and
  flower forest replaced; `useBopTerraBlenderBuilder = true` switches to Biomes O' Plenty's overworld builder and
  replaces `biomesoplenty:woodland`, with a vanilla fallback when BOP is absent. The native whole-cell rule keeps
  tainted lands and the cave biomes; only its magical-forest branch is gated off. Without TerraBlender the jar boots
  on the 1.1.27 rule unchanged. TerraBlender is a compile-only dependency here (3.0.1.10 from the Modrinth Maven).
- Mana pods now generate where the feature needs them: a log directly above air that has air below it. The old pass
  walked one column upward and re-rolled x/z on every non-air step, so it almost never tested a column with a log
  overhead. The feature now scans every column of the chunk once, keeps the highest hanging spot per column and
  hangs up to five pods per chunk; the placed feature drops `in_square` and counts one call per chunk. The cave path
  keeps its 12 calls, each scanning a 5x5 column box for a single pod.
- Same-sweep measurement, seed `tbproto-2026-12-05`, 81 forced chunks of Magical Forest: 13 pods in 6 chunks with
  the 1.1.29 prototype, 50 pods in 10 chunks on 1.1.34. 42 of the 50 have no leaf neighbour; all carry aspects. The biome covers
  21 of the sweep's chunks, so 10 of the 21 carry pods.
- The cave path changed with the same rewrite but was not exercised: no magical-forest-caves biome appeared in the
  swept area.
- 579 tests green, 0 failures.
- Existing chunks keep their terrain; pods appear only in chunks generated from this version on.
- Jar `thaumaturge-1.1.34-tbproto-1.20.1.jar` (sha256
  ac2d828aeab6d6b1d5d4a4e220633fb9870a261b8ce95116289246c580b2ed94, 34,744,435 bytes) built from this working tree
  with LF endings, 579 tests green. Pod and biome behaviour was verified with the identical feature code in the
  pre-label build (sha256 cdf52d841ee8fcc886c0552ab25236a13fd106ca2a1548297c195f1e096e76e5); the label is in the
  packaged language files for all 12 locales. A rebuild from the same commit embeds fresh timestamps and so has a
  different hash (converting line endings changes its size too), so hash the artifact you build.
- Prototype builds 1.1.28 through 1.1.33 were local iterations and are not published in this repository; their
  changes are folded into this entry.

## 1.1.27 - 2026-12-04

- Magical Forest ships the 1.1.26 whole-cell rule: a magical cell whose feature point is inland temperate converts
  its whole surface land area, so one cell is one biome the size of a vanilla forest. A per-column rewrite was tested
  this round and is not shipped: on fresh worlds it split a cell's land into hundreds of small patches instead of
  one biome.
- Fresh whole-cell world (seed 42424242), post-stop surface scans of the top non-air block, window (1207,-644)
  radius 256: 16,641 samples, 10,744 magical (64.6%), forest-sized patches of 7,838, 2,443 and 469 samples
  (408x412, 288x192 and 188x128 blocks) plus four small patches of 3, 2, 1 and 1 stride-samples (4x12, 4x8, 4x4 and
  4x4 blocks) on steep terrain. Window (1793,355): two forest-sized patches, no smaller ones. Stored-biome scans at
  y=30 and y=0 found zero magical forest samples in both windows, so caves stay vanilla.
- The four small patches are the known residual: they are surface columns whose top cell sits above the valley floor
  (a sharp peak or a cliff ledge), which a whole-cell depth rule cannot include without converting underground
  samples. Removing them would trade them for holes along every steep slope.
- 579 tests green, 0 failures.
- Existing chunks keep their biomes; the change applies to chunks generated from 1.1.27 on.
- Release jar `thaumaturge-1.1.27-1.20.1.jar` (sha256 8934b964d092c4b9d87ad64563088a4dae901a61e33cba56900570272b6b5bc2,
  34,737,843 bytes). Published source: `Tarawind/thaumaturge-1.20.1` at `cb29609`; repository build sha256
  `6f43129ba7afef10c9c1244b39971a59649f4ad82e7677501dc412425de2eaf8`, 579 tests green.

## 1.1.26 - 2026-12-04

- Magical Forest is now one normal-sized biome per region cell instead of forest-shaped fragments. A magical cell
  whose feature point is inland temperate converts its whole surface land area: every surface land sample in the cell
  becomes Magical Forest, whatever the original biome was. A cell is ~500 blocks across, so the patch is about the
  size of a vanilla forest; rivers and lakes can split its land, and a hot or cold corner of an otherwise temperate
  cell converts too (the gate is on the feature point).
- A sample also needs three of its four horizontal neighbours to be convertible samples of the same cell, and the
  converted component it belongs to must hold at least 512 samples (about 90x90 blocks). The neighbour rule removes
  one-wide spits and cell-edge slivers; the component rule removes islets that a one-wide land bridge props up and
  the river-separated strips too small to read as a biome. Both caches are bounded. The price is that a magical cell
  whose land never reaches 512 connected samples, for example one split by wide rivers, stays vanilla.
- The surface gate includes the top solid block: the game samples a section slightly below its top block, so the old
  0.1 depth bound left one-cell vanilla holes inside a converted patch. 0.19 covers the surface shell and still stops
  below the 0.2 cave band; the surface rule does not convert cave biomes (lush caves keep their own Magical Forest
  Caves replacement).
- Surface region weights are retuned for the whole-cell conversion: default 100, surface magical 10, surface tainted
  5, with beach tainted 10 and lush-cave magical 60. The forest tainted weight moved from 10 to 5 with the magical
  weight so the tainted share of forest cells stays near the reference's 10/170; a whole-cell magical patch covers
  much more area than the reference's forest-only replacement.
- Fresh-world checks on seed 42424242, scanned post-stop (top non-air block of every column, `surface_scan.py`).
  Window around cell (4,1)'s feature point (1793,355), `world_biome_126g`: `Done (42.901s)`, 0 ERROR/FATAL; 5,184
  chunks generated (81 overlapping tiles) and saved; 66,049 samples, 9,011 magical (13.6%), exactly two patches of
  6014 and 2997 samples with bounding boxes 348x488 and 276x372 blocks, zero 1- to 4-sample patches and zero interior
  samples without a magical neighbour. Window around cell (2,-1)'s feature point (1207,-644), same world after 1,024
  more chunks: 16,641 samples, 10,757 magical (64.6%), three patches of 7838, 2443 and 469 samples (408x412, 288x192
  and 188x128 blocks) plus four 1- to 3-sample dots on sharp peaks and ridges. Those dots are where a column's
  surface section samples at a different height than its neighbours, so the same column converts at one y and not
  another; a biome source sees a 3D sample, not a column's surface height, so this rule cannot remove them. They are
  rare (none in the first window, four in the second) and are not the scattered fragments of 1.1.25.
- The 13.6% and 64.6% are the share of each window inside one converted cell, not a world share. The check is one
  seed and two windows; the rules make small patches unlikely rather than impossible, and the y=71 scans in earlier
  entries overstate fragmentation because a fixed y draws holes wherever the terrain height differs from it.
- 579 tests green, 0 failures. `BiomeInjectionFieldTest` covers the region shares, the inland-temperate cell gate and
  its boundaries, the surface depth gate, and the minimum component on a plain sample grid (small island, large
  component, and an islet propped up by a one-wide bridge).
- Existing chunks keep the biomes they were generated with; the change applies to chunks generated from 1.1.26 on.
- Release jar `thaumaturge-1.1.26-1.20.1.jar`
  (sha256 457d0c0cafcdddafb882ae4fd718aeb55365117805242a228d58e1d887acb3ea, 34,737,843 bytes) copied to the Desktop.
- Published source: `Tarawind/thaumaturge-1.20.1` at `093bfab`; repository build sha256
  `bc1fa908d4e3253a768bad279ceac046377b65604ae4baa849eedfff6b474ed8`, 579 tests green.

## 1.1.25 - 2026-12-04

- Performance follow-up to 1.1.24. Every biome sample used to compute a 500-block Voronoi cell before checking
  whether its biome was one of the four replacement targets; plains, oceans, deserts and every other biome paid that
  cost for nothing. Non-target biomes now return before any cell math; only the four targets need a cell. The
  connected-component cache also stores the whole component the BFS visited instead of only the sample that asked,
  so a large forest no longer repeats the same 16-sample search for every one of its samples.
- This is a work-reduction change, not a timed benchmark. The 289-chunk RCON force-load was dominated by command-queue
  delay and the fixed 25-second save pause: all three runs took about 27 seconds from the first `Marked chunk` line to
  `Saved the game`, so the differing shell times do not measure generation. Both 1.1.25 servers stayed alive, saved,
  and logged no ERROR/FATAL or watchdog.
- No generation regression observed. Post-stop stored scans have the same patch structure (patches [1913, 286, 89],
  [1912, 286, 89] and [1916, 287, 89]); the first three runs had 0 one-sample patches. The final artifact's fresh-world
  scan is [1912, 287, 89, 1] with one isolated magical sample at (-800, 388), beside `thaumaturge:eerie` columns from
  dark-node runtime spread, not a generated singleton. A few edge samples also vary between same-jar, same-seed runs,
  so the scan is not a bit-for-bit determinism oracle. 575 tests green.
- Release jar `thaumaturge-1.1.25-1.20.1.jar`
  (sha256 05c2e2f848bf46b5b8bc725918c942e24b88c4de8d9e27e47ce5755b2a091940, 34,737,633 bytes) copied to the Desktop.
- Published source: `Tarawind/thaumaturge-1.20.1` at `2151fdf`; repository build sha256
  `baef30fb933ab546c2725345dfb27ce679e03acc4025db694ae2b33b26b15ec1`, 575 tests green.

## 1.1.24 - 2026-12-04

- Fixed the Magical Forest generating as scattered one-cell splotches instead of full patches. 1.1.23 replaced every
  `minecraft:forest` and `minecraft:flower_forest` sample inside a magical or tainted cell. Vanilla's climate
  boundaries produce lone 4x4-block forest samples, and each one became an isolated 4x4 magical-forest dot in plains
  or beside a river.
- The conversion decision is now made per 500-block Voronoi cell, not per sample. A cell is sampled on a 9x9 grid at
  80-block spacing (640 blocks across, so a forest in a corner is seen even when the feature point sits near an edge);
  only points inside the cell count, and at least eight of them must exist, at least three must be vanilla forest,
  and forest must be at least a quarter of the sampled points. The answer is cached per cell and biome height, with a
  bounded cache.
- Every forest or flower-forest sample in a qualifying cell converts, so a forest patch is replaced as a whole and no
  threshold can flip between neighbouring samples. A sample also needs one vanilla-forest 4-neighbour in the same
  cell, or in a neighbouring cell of the same region whose coverage passes, and it must belong to a connected
  forest component of at least 16 samples. The component check rejects isolated 1-, 2- and 3-sample islands, including the
  8x8 and 12x12 splotches the earlier one-neighbour rule could still leave. The neighbour and component answers are
  cached, so the added worldgen cost is one raw biome lookup per sample, not a per-sample search.
- Rivers stay rivers. Converting them turned a river sample into an isolated magical dot whenever its bank was not
  itself converted; leaving the river as a natural gap is cleaner than that. The per-sample 32-block inset and the
  3x3 solid-forest rule from intermediate builds were removed: the inset cut forest at cell edges into islands, and
  the solid rule fragmented large patches while its raw biome lookups made a 289-chunk force-load trip the dedicated
  server's 60-second watchdog.
- Live check on a fresh world (seed 1874414209, `world_biome_fix21`): `Done (42.614s)`, 0 ERROR/FATAL. `locate biome`
  found magical forest at [-688, 70, 320]; 289 chunks force-loaded in 38 seconds; `save-all flush` succeeded; the
  server stayed alive with no watchdog and stopped cleanly. A 256x256 stored-biome scan at y=71, repeated after the
  server stopped, found 4225 samples, 2285 magical samples (54.1%) and three patches of 1911, 285 and 89 samples.
  There were **zero one-sample patches and zero interior samples without a magical neighbour**; the 89 patch is a
  separate real forest patch, not a dot. The 1.1.23 world on the same scan had 290 hits in patches of 288, 1 and 1.
- A fuzzy scan through `execute if biome` reports 2312 hits in patches [2204, 101, 1, 1, 1, 1, 1, 1]. Those seven
  singles are biome-blending samples at stored patch edges, not chunk data; the stored scan is the authoritative one.
  `magical_forest_caves` and `tainted_lands` still locate and generate.
- Tests: 572 green, 0 failures. `BiomeInjectionFieldTest` covers the 500-block cells and region shares, full/half/no
  forest cells, a single 4x4 speck, a 2-sample island, a 16-sample component and an off-centre forest that the wider
  coverage grid still samples.
- Existing chunks keep the biomes they were generated with. The fix applies to chunks generated from 1.1.24 onward;
  to repair an explored area, delete or regenerate those chunks (or explore beyond them).
- Release jar `thaumaturge-1.1.24-1.20.1.jar`
  (sha256 ce8565460866d8ebaaa4607b062f97e5443a35b885756c9b3dcbb0dcd157c917, copied to the Desktop).
  The repository tree's own build is sha256 c5f84081380f33301dccaec6e69f38ca783830d0168983022ac8f911ce20971c (572 tests
  green there too); source and tests are published on `Tarawind/thaumaturge-1.20.1` at `e448604`.

## 1.1.23 - 2026-12-04

- Fixed the arcane workbench crashing while its screen rendered, reported as
  `java.lang.ArrayIndexOutOfBoundsException: Index 4 out of bounds for length 4` at `IntArrayList.add` from
  `Ingredient.getStackingIds` and blamed on `ArcaneShapelessCraftingRecipe.matches`. Matching a shapeless arcane recipe
  fell through to vanilla `StackedContents.canCraft`, which asks every ingredient for its stacking ids; one ingredient
  in the player's pack has an id cache that throws there, and because the screen re-matches the grid on every frame the
  exception killed the game. Shapeless matching now runs through Forge's `RecipeMatcher` for every recipe instead of
  only the non-simple ones: it calls `Ingredient.test(stack)` and never builds the id list. Shaped arcane recipes
  already tested ingredients directly.
- For every shipped recipe the rules are unchanged: each non-empty grid slot still counts once, order still does not
  matter, and a grid whose filled-slot count differs from the ingredient count still does not match. One edge case
  changes, and only for malformed or custom ingredients: an ingredient that resolves to nothing used to be dropped by
  the picker, so the recipe could still match; it now never matches. A custom ingredient is judged by its own `test`,
  which is the ingredient contract, instead of by its stacking ids.
- `ArcaneCraftingInput` was hardened while it was open: its `StackedContents` is built on first request instead of on
  every screen frame, and cropping a partial grid now copies the slots after the original grid up to the end of the
  backing list instead of assuming indices 9..15 exist. The workbench's own sixteen-slot inventory copies the same six
  crystal slots and the wand as before; a caller that supplies only grid slots no longer gets
  `IndexOutOfBoundsException` from `ArcaneCraftingInput.of` when its grid is partial.
- `ArcaneShapelessCraftingRecipeTest` adds an ingredient whose `getStackingIds` throws the reported exception and
  checks that the recipe matches it, matches it out of order, and rejects a mismatched grid without ever consulting
  the ids. A fourth case feeds the same ingredient to `StackedContents.canCraft` and gets the crash's own stack
  (`RecipePicker` -> `Ingredient.getStackingIds` -> `ArrayIndexOutOfBoundsException: Index 4 out of bounds for length
  4`), so the ingredient is a verified reproducer and not just a stand-in. It has to carry a real item value: an
  ingredient with no entries is filtered out as empty by the picker before it ever asks for ids.
  `ArcaneCraftingInputTest` covers all six cropped crystal slots and the wand, a grid-only 3x3 crop (the old fixed
  9..15 tail loop read past its end) and the short-list crop that used to throw. 565 tests green (558 before, 7 new).
- Checked in a client: both built jars reached the title screen with 0 ERROR/FATAL and no crash report - the
  repository jar in `runclient332.log`, the Desktop release jar in `runclient333.log`. The workbench screen itself was
  not opened - that needs the reporter's pack and mouse input - so the screen's path is covered by the tests above,
  not by a click-through.
- Checked on the production test server with the release jar: `Done (12.600s)`, 0 ERROR/FATAL, the nine crystal-drop
  paths still pass (`crystal_server22.log`, `drops22.txt`), clean RCON stop. The jar built from the source repository
  repeated the check before the push: `Done (12.768s)`, 0 ERROR/FATAL, 9/9 (`crystal_server23.log`, `drops23.txt`),
  clean stop.
- Release jar `thaumaturge-1.1.23-1.20.1.jar`
  (sha256 4c7f353674c8ba491e0036833ca5e85b837bcb187793a5f75f57d5499b06fa51) copied to the Desktop; the repository
  tree's own jar is sha256 99f6c27f61482ff759d085665ddc30d0e07d97f1ac55eb026b470bbea000fa10. The 1.1.23 source,
  tests included, is published on `Tarawind/thaumaturge-1.20.1`; no jar is attached.

## 1.1.22 - 2026-12-04

- Fixed the natural vis crystals dropping "Unknown Vis Crystal". The 1.21.1 tables set the `crystal_aspect` component
  with `minecraft:set_components`; 1.20.1 has no such loot function and the port's stand-in did nothing, so a mined
  `crystal_terra` - and every other cluster - arrived with no aspect. A new function, `thaumaturge:crystal_aspect`,
  writes the component the table names: the seven clusters use their own aspect, and taint rock and the thaumic slime
  use `vitium`. Drop counts (size + 1) are unchanged and no table gained or lost a fortune roll: the clusters never
  had one, and taint rock's `table_bonus` chance is untouched. An aspect the player has not discovered still reads
  "Unknown Aspect Vis Crystal" through `AspectComponents.name`, the same gate every aspect name goes through.
- `CrystalAspectLootTest` reads the nine shipped tables and fails if one loses its aspect function or names the wrong
  aspect, and applies the function to a stack through a mocked level and registry. The table cases failed against
  1.1.21's data and pass now; the apply cases cover the half that was actually broken. The resolved name itself is not
  unit-tested because this JVM cannot build the item (Forge's `Item` constructor writes to a frozen registry); it was
  read off the live server's loot message, which renders the same `getName` a tooltip uses:
  `Dropped 3 [Terra Vis Crystal]`.
- The dead no-op loot function and its `thaumaturge:noop` registration are gone; no table referenced them any more.
  `SetComponentsFunction` and `NoopItemFunction` had no other users, and a silently doing-nothing component write is
  how this bug survived.
- Checked on the production test server through the same table a player break runs (`/loot ... mine`): all seven
  clusters dropped their own aspect at the right count (`Terra Vis Crystal`, `Count: 3b`, `crystal_aspect: terra`),
  and taint rock and the slime each dropped a `vitium` crystal. Server `Done (11.742s)`, clean stop; that first load
  logged Forge's "unidentified mapping" notices for mods this test world had carried, and later loads logged none. The
  jar built from the source repository was put through the same check after the push: 9/9 again, `Done (13.088s)`,
  0 ERROR/FATAL, clean RCON stop.
- Release jar `thaumaturge-1.1.22-1.20.1.jar`, 558 tests green. The pack itself was not launched here.

## 1.1.21 - 2026-12-03

- Fixed the new-world crash an ATM 9 No Frills instance hit. It was reproduced and then cleared on the production
  test server with the Thermal build from the report: `thermal_core-1.20.1-11.0.6.24.jar` (the copy nested inside
  `thermal_foundation-1.20.1-11.0.6.70.jar`) plus `cofh_core-1.20.1-11.0.2.56.jar`. 1.1.20 died with
  `BottlerRecipeManager.refresh(BottlerRecipeManager.java:226)` and the reported NPE; 1.1.21 reached
  `Done (11.538s)` on the same install with 0 ERROR/FATAL. The pack itself was not launched here. Thermal's fluid
  encapsulator (`cofh.thermal.core.util.managers.machine.BottlerRecipeManager#refresh`) walks every flowing fluid in the
  registry, resolves its source and runs `new ItemStack(still.getBucket())`. Flux goo's properties are never given a bucket
  supplier (`TTFluids.props()` has no `.bucket(...)` call, and upstream 1.21.1 is the same even though the mod ships
  `thaumaturge:flux_goo_bucket`), and `BaseFlowingFluid.Properties#getBucket` answered `null`, so the NPE (`Cannot invoke
  "net.minecraft.world.level.ItemLike.m_5456_()" because "p_41604_" is null`) escaped from the tag update that runs
  while a world is being created. The properties now answer `Items.AIR` for a fluid with no bucket, and for a bucket
  supplier that answers null — the same answer Forge's own `ForgeFlowingFluid#getBucket` gives. Thermal takes its
  "not a bucket" branch, and adds its usual bucket recipes for liquid death and purifying, which do have buckets.
- The flux-goo bucket item is deliberately left unwired, matching upstream: handing the fluid that supplier would
  make Thermal add bucket recipes for flux goo and would give the block a bucket item form when scanned, neither of
  which upstream has. The item itself is unchanged and still obtainable. Thermal's bucket loop therefore skips flux
  goo, while its florb loop does not (the goo block is not air), so Thermal gains a florb recipe for flux goo — the
  same treatment it gives any modded fluid that has a block.
- The thaumometer's fluid scan and `BlueprintSource`'s block representation no longer build an item form out of a
  missing bucket. Scanning flux goo used to reach `new ItemStack(null)` and throw; it now yields no item form at all
  (flux goo has no `BlockItem`, so a scanned goo block has no aspects that way), and a bucketless fluid block falls
  back to the block's own item instead of an empty stack.
- `BaseFlowingFluidBucketTest` pins the contract in four cases, including the exact `new ItemStack(still.getBucket())`
  expression Thermal runs and the fluid's delegation to its properties. Verified against a live registry on a
  dedicated server with a throwaway probe (deleted afterwards): all 10 flowing fluids answer a bucket, 2 of them empty
  (both flux goo halves), 0 null. The unit test cannot build a `Fluid` because the test JVM's registry is frozen
  inside `Fluid.<init>`, so it targets `Properties` and reaches the delegation through a mock without a constructor.
- Only the fluid shim, the two bucket call sites and the new test changed; no pack file was touched and no other mod
  interaction was altered.
- Full build: 553 tests, 0 failures, 0 errors, 0 skipped.

## 1.1.20 - 2026-12-03

- Regression coverage for the wisp glow atlas. `WispGlowTextureTest` pins `WispRenderer` to the generated
  premultiplied `auranodes_glow.png` copy and its additive alpha-test layer, so wisps cannot quietly return to the
  straight-alpha node atlas, whose transparent texels add bright RGB and grow a halo. The renderer's quads and its
  texture location go through the same accessors the test reads.
- `NodeTextureGlowReloadTest` pins the reload by inspecting the texture it actually installs: every pixel of the wisp
  strip is premultiplied (soft texels lose colour, transparent glow texels lose theirs) while every other strip stays
  bit-identical; each reload releases the previous registration before registering a fresh `DynamicTexture` under the
  same id; and an atlas that cannot be read makes no texture-manager call at all, so wisps keep drawing whatever was
  registered before.
- Two guards cover the wiring and the authored data: one asserts the `@SubscribeEvent` listener that rebuilds the
  glow is still handed to the reload event, and one reads the real 2048x2048 atlas to pin the soft-alpha glow frames
  to strip 25, so a moved animation fails instead of silently haloing. The wisp animation's first frame is derived
  from that same strip constant, so the sampled frames are always the premultiplied ones.
- The reload body moved behind a package-private `NodeTexture.replaceGlow(TextureManager, ResourceManager)` seam,
  with the pixel step private and the atlas grid shared with the renderer instead of declared twice. A real
  `TextureManager` cannot run in the unit-test JVM (its close path asks `Minecraft.getInstance()`), so the manager
  interactions are mocked and the release-before-register order is pinned explicitly. The listener still runs the
  same steps in the same order, so there is no behaviour change.
- Published on GitHub under the author's written permission (see `PERMISSION.md`). The 1.1.14 licensing hold is lifted
  for this repository only: CurseForge, Modrinth and other distribution platforms remain prohibited.
- Full build: 549 tests, 0 failures, 0 errors, 0 skipped.

## 1.1.19 - 2026-12-03

- Fixed the remaining black aura-node discs by separating the two render paths. The unaided/empty node now has its own
  `textures/misc/node_faint.png` star, drawn through the normal translucent-emissive shader at 0.12 scale and 1.0
  alpha; it is independent of the animated atlas. Empty revealed nodes use the depth-independent variant of the same
  star. A full test room of twelve nodes now shows two rows of tiny faint white stars when unaided, with no opaque
  discs.
- Revealed shells and cores use the authored straight-alpha atlas with the normal translucent-emissive shader
  (depth-independent variant when goggles or the thaumometer reveal nodes). Every normal, dark, tainted, pure, hungry,
  unstable and energized test node renders, including the cyan energized ring and the unstable node's particles. The
  additive premultiplied path was retried on its own atlas, but still painted opaque black halos around revealed
  shells in this renderer, so nodes deliberately stay on normal blending. That keeps the aspect-coloured shells
  slightly more muted than the reference's additive white shells rather than shipping black halos.
- `WispRenderer` again uses a dedicated generated premultiplied glow atlas. It had kept using the shared raw atlas
  after the first pass removed the dynamic premultiply copy, which would have added the bright RGB of transparent
  texels around wisps.
- Restored the reference shell envelope for nodes with a single aspect. The port's compressed `LONE_MAX_RADIUS` cap
  overlapped the shell with the core and made lone nodes read as small dots; they now use the same breathing shell size
  as nodes with several aspects, with a unit test for the restored full envelope.
- Removed the stale pending 1.21 node-layer test that asserted the old additive-everything/draw-nothing behaviour. The
  debug JAR was checked in a Forge 1.20.1 client against the 1.21.1 reference server; the full Gradle build and test
  suite pass (543 tests).

## 1.1.18 - 2026-12-03

- Toned the ungoggled aura-node mote back down to the reference twinkle. 1.1.16 fixed the black disc by drawing a
  translucent white star at 0.35 alpha, but against a daytime sky that read as a white blob. The reference uses a
  much fainter sprite (its 10% brightness is the visible comparison); the port now uses `FAINT_ALPHA=0.10` with the
  same star strip and frame animation, so it peaks about 9 RGB above the sky instead of about 33 and only catches the
  eye as a twinkle. The node keeps depth testing, the single `NODE_TRANSLUCENT` flush, and the four-point star shape;
  goggles and the thaumometer still reveal the full coloured shells.

## 1.1.17 - 2026-12-02

- Biome generation now follows the 1.21.1 reference region definition instead of the port's earlier 384-block noise.
  `BiomeInjection` samples the reference 500-block Voronoi cell field (frequency `0.002`, salt `304658814`, jitter
  `1`) and divides the cell value by the reference weights: overworld default `100`, magical forest `60`, tainted
  lands `10`. Forest and flower forest become magical in `60/170` of their cells and tainted in `10/170`; beach is
  tainted in `10/110`; lush caves are magical in `60/160`. A whole target cell is replaced, so a region is a full
  biome rather than a speckled patch. The native sampler does not reproduce Lithostitched's domain-shift noise, so
  boundaries are not seed-identical to 1.21.1; cell size and shares are the reference values.
- Added six `BiomeInjectionFieldTest` cases: value normalization, 500-block cell size, boundary spacing, forest
  shares, beach/lush-cave target restrictions and one shared region value.
- Eldritch Ring: `thaumaturge:magical_forest` was added to `#thaumaturge:has_structure/eldritch_obelisk` in both the
  provider and `src/main`/`src/generated` resources, so the mod's own overworld forest biome can host the structure.
- A fresh normal world (seed `freshbiomes`, structures on) generated a natural `thaumaturge:eldritch_obelisk` at
  altar `-552 82 40` (chunk `-35,2`). `thaumaturge selftest structures` reports
  `chunks=4802 defined=true mound=3 obelisk=1`, `sites=cult_ritual=ok guardian_watch=ok dormant=ok` and no missing
  biomes. The natural site selected by that structure was dormant, so the guardian test forced the `guardian_watch`
  site on the same natural altar; the altar activated (`activated:1b, budget:2`) and an `Eldritch Guardian` spawned
  at `[-552.2, 81, 34.4]`. The reference 4/2/4 site weights are unchanged.
- Fixed a `StackOverflowError` when a loot table was rolled through `AddTableLootModifier`: `getRandomItems`
  re-entered Forge's global loot hook with the parent table's id, so the modifier matched its own appended table
  repeatedly. The appended table is now read with `getRandomItemsRaw`, which bypasses the recursive hook. A
  regression test (`AddTableLootModifierTest`) verifies the appended table takes the raw path.
- Greatwood worldgen follows the 1.21.1 reference without a data change: natural rarity 25, rare rarity 125,
  `magical_forest` gets the extra `trees_magic_forest` selector (greatwood `1/12`, silverwood `1/18`) on top of
  the `has_greatwood` feature, so it is much denser there than in ordinary forests.
- `eldritch_portal` is the ritual-created block, not a worldgen structure; the wild structure is the Eldritch
  Ring/Obelisk (`thaumaturge:eldritch_obelisk`).
- Build: 543 tests, 0 failures/errors/skips; release `thaumaturge-1.1.17-1.20.1.jar` 34,727,184 bytes, sha256
  `d8fa6292827087f73ce6b155470d295f3dc2539445e941c59e81c58dd0cf4a9b`.

## 1.1.16 - 2026-12-02

- Fixed the aura-node rendering reported from a 1.20.1 test world:
  - Nodes without goggles are a faint translucent white star again instead of an opaque dim disc. The old faint path
    scaled an opaque white sprite to 10% brightness, and that dark disc sat on the sky as the black hole in the
    report. The faint layer now uses the translucent node type at 0.15 alpha, so it can only lighten what is behind
    it, and the normal star strip (not the aspect strip, whose cell is a filled disc).
    `HIDDEN_BRIGHTNESS_MULTIPLIER` is 1.0; `FAINT_ALPHA` is 0.35 so the daytime star stays legible against a
    bright sky.
  - The faint sprite is flushed with its own translucent type immediately after it is drawn, and only that sprite.
    Batched in the deferred pass it inherited the previous draw's state and was drawn opaque: the old 10% white
    became the black disc, and an intermediate 35% build became a flat white disc. One flush for the single faint
    sprite fixes it. The goggle shells measured pixel-identical with and without a flush, so they stay batched.
  - Goggle nodes render their coloured aspect shells through the node's alpha-additive type, whose transparency
    state is source alpha / destination one. The node atlas keeps straight alpha, so one/one would add the bright
    RGB of transparent texels and produce the blotches. The shared `ADDITIVE_TRANSPARENCY` state used by unrelated
    effects was restored to vanilla one/one; only `LIGHTNING_TRANSPARENCY`, which the node type uses, keeps source
    alpha.
- Fixed the portal renderer crash `java.lang.IllegalStateException: Not filled all elements of the vertex` at
  `PortVertex.m_5752_` from `OccludingEffectRenderer.portalVertex`. `PortVertex` now defers colour, UV, overlay,
  light and normal writes and flushes them in the delegate's actual vertex-format order at `endVertex`, instead of
  assuming a fixed order. `PortVertexTest` covers the format orders (five tests).
- Build: 540 tests, 0 failures/errors/skips; `verifyHookOverrides` and `verifyLicensePackaging` pass. Release
  `thaumaturge-1.1.16-1.20.1.jar` sha256
  `9876dc7a94fac5c1c75ffb50d7de8c59e6e17470f8effe04d69accc31883c650`; debug jar sha256
  `e84657fc548183dd0359dfcbe433ca46f2011e705eff06fae8a27351a58dea75`.
- Verified in the local test world from a pinned camera six blocks back, with the debug-only
  `thaumaturge.closeup.aimnode` property (server teleports can land the player on a neighbouring park block):
  - Ungoggled day: a soft white four-point star on the sky, peak 204 against a sky of 171 (+33), no dark disc.
  - Ungoggled night: a field of soft four-point stars on the dark sky, no black disc. The only solid white disc in
    the shot is the moon at the right edge.
  - Goggled day, re-shot with the final jar after the blend-state revert: white cores with coloured aspect glows
    (including a green/cyan shell), zero pixels darker than RGB 30, no black blotches.
  - Goggled day: white cores with coloured aspect glows and shells; no pixel in the crop is darker than RGB 30.
  - The goggle run with a trial per-layer flush disabled is pixel-identical (image difference bbox `None`), so the
    goggle shells stay batched. Only the single faint sprite is flushed; without that flush it is drawn opaque (a
    flat white disc at 0.35, and the old 10% version was the black disc).
- Biome generation is unchanged and was re-checked on the current build in a normal world (`world_biome`):
  `/locate biome` finds `thaumaturge:magical_forest` at [320, 92, 288], `thaumaturge:tainted_lands` at
  [768, 92, 768] and `thaumaturge:magical_forest_caves` at [352, 28, -160]. The flat close-up test world finds none
  because the injection targets the overworld's multi-noise source, not superflat. Existing chunks are unchanged by
  design; a pack world that already generated its terrain needs new chunks or a fresh world to show the biomes.

## 1.1.14 - 2026-12-02

- Ported the first four portable fixes from the upstream 1.21.1 data-loss/aura pass (through `82f7035`):
  - Aura nodes no longer stop refilling an aspect once it is completely empty. The feeder walked the current
    (already drained) aspect list instead of the node's base aspects, so a depleted aspect could never qualify
    for a refill; it now walks the base list and compares the current amount. `NodeRefillRegressionTest` drains
    a one-point aspect to zero and requires the next feeding tick to restore it for unlocked, locked and
    advanced-locked nodes.
  - Echo no longer multiplies itself. A cast that was already scheduled as an echo now passes through once and
    does not schedule further echoes, so a chain of four echoes produces one effect per link instead of an
    exponential burst. The replay marker is a private `echo_replay` spell stat; `EchoModifierTest` drives a
    four-link chain and counts effects and scheduled repeats.
  - The vis amulet no longer drains aura for a wand that cannot accept the vis. It trial-adds the same
    `CENTIVIS_PER_VIS` through the real-vis path before spending aura, and commits the real vis instead of a
    display unit. `AmuletVisRechargeTest` checks that a full wand drains nothing and that a wand with room drains
    exactly one vis and commits 100 centivis.
  - A recharge pedestal now keeps the last vis in an aura node for upgraded wands. The old wood-rod/iron-cap
    check used `||`, so any wand with either part qualified; it now requires both. `BlockRechargePedestalPortTest`
    pins the minimum draw for all four wood/iron combinations.

  Regression coverage: the four JUnit classes run in the plain test JVM, and the debug-only `aurafixes` selftest
  drives the real node feeder, amulet tick and recharge pedestal in a loaded world. On porttest2 it reports
  `nodeRefill=true amuletRealVis=true pedestalKeepsLastVis=true pedestalPlainDrew=true`:
  the drained node refills under all three lock states, a wand with a 50-centivis gap gets 50 real centivis for the
  one aura it spends, a silverwood-iron wand leaves a one-vis node alone, and a wooden-iron wand takes that last vis.

  Distribution compliance: the upstream `LICENSE` and `CREDITS.md` now sit at the port root and are packaged in the
  jar as `META-INF/LICENSE` and `META-INF/CREDITS.md`; the source handoff carries both at its root. The upstream
  license is All Rights Reserved and section 3.1 requires prior written permission before publishing a modified
  version in source or binary form, so the packaged 1.1.14 handoff is not distributed to any third party until that
  written permission is recorded. A `verifyLicensePackaging` build guard now fails any jar missing either notice, and the
  local test copies were refreshed to the compliant jar.

  Deferred until this portable pass is settled: Sable/sublevel alembic overlay (`58b2970`) and the asset/client
  visual commits (`f7219d4`, `2e301e2`, `791b9b0`, `9e7fd7d`, `1349c22`, `9a5b3ea`, `00c8c5e`, `cfb109f`,
  `bd3aaee`, `9f7e0d5`, `70d313c`).

## 1.1.13 - 2026-12-02

- Essentia jars: breaking a normal, void or creative jar now returns it with its stored essentia and aspect label.
  1.20.1 stacks have no component map, and the port's `copy_components` stand-in wrote nothing, so the three jar
  loot tables now use `CopyJarContentsFunction`, which copies `ESSENTIA_CONTENTS` and `ASPECT_FILTER` from the jar's
  block entity. `AbstractBlockJar.setPlacedBy` writes both back through `setAspects` and `setAspectFilter`, clamping
  the amount to the target jar's capacity; the restore is no longer skipped when the placer is null. The dead
  `CopyComponentsFunction` is removed. The `lootcopy` selftest now round-trips a normal, void and creative jar, a
  filter-only jar, an unlabeled contents-only jar, and an over-capacity item (300 units clamped to 250 on placement).

## 1.1.12 - 2026-12-02

- Loot data: breaking a linked magic mirror, an aspect-painted banner or a jar-of-node now returns the item with its
  state. 1.20.1 stacks have no component map, and the port's `copy_components` stand-in wrote nothing; the mirror's
  dedicated copy also refused to write its link unless the partner was loaded and reciprocal, so a mirror pointed at
  an unloaded chunk still came back blank. The mirror now copies whatever link the block entity holds; banners carry
  a new `BANNER_ASPECT` component through `CopyBannerAspectFunction`; jars carry `NODE_DATA` through
  `CopyNodeDataFunction`. Placing each drop restores the same state, and a new `lootcopy` selftest breaks and
  replaces all three, requiring the data to survive both halves.
- Mana beans: pods have four growth stages (0..3) instead of eight, and a grown pod drops 1.3 beans on average - one
  guaranteed plus a 30% second roll. Each dropped bean rolls its own random aspect instead of copying the pod's, so a
  stand yields a mixed handful. An immature pod still drops nothing.
- Mana beans plant on the side of a log as well as underneath it. A side click hangs the pod beside the log, and the
  pod's new `MOUNT` property rotates its model, outline and collision box to the four sides; the blockstate covers
  all 100 age/lift/mount combinations. The no-room message now says "under or beside the log" in all 12 locales.
  The `manabean` selftest plants and breaks all four horizontal mounts, and samples the real loot table 400 times:
  it requires 480..560 beans (1.2..1.4 per pod), every bean to carry an aspect, and at least two distinct aspects.

## 1.1.11 - 2026-12-02

- Runic matrix: the runes now read in daylight. The glyph overlay sat at 0.33..0.77 of full brightness, which
  looked like a smudge on the animated cube; it now swings between 0.64 and 1.0, and the active-altar close-up
  shows every rune of the face.
- Bellows: the block again uses the 1.21.1 texture and model (128x128 bellows body), byte-identical to the reference
  jar; the item model samples the full sprite instead of the old 13.5 UV crop. The 32x32 stand-in that shipped in
  the port was a different drawing.
- Magic mirrors: a mirror placed from a linked stack never received the link. 1.20.1 has no
  `applyImplicitComponents`, so the `MIRROR_LINK` component stayed on the item and both block entities were
  unlinked, which made every transport bounce. Placement now copies the link onto the block entity, and loot
  copies it back to the dropped item. A floor mirror's pane sits in the block above, where `entityInside` can
  never fire, so the mirror also sweeps the volume in front of its face for item entities. Ejected items are
  placed clear of the pane and tagged with the mirror that spat them out, so they land and stay instead of being
  swallowed and re-ejected forever, and a link whose partner chunk is merely unloaded stays intact until it loads.
  The debug selftest links two mirrors, throws a stack into the second, receives it at the first, then ticks both
  for two more seconds and requires the pair to stay quiet.
- Biomes: worlds were speckled with one-chunk patches instead of full biomes. The mixin hooked both
  `getNoiseBiome(x,y,z,sampler)` and its `Climate.TargetPoint` overload, and the coordinate overload calls the
  TargetPoint one internally, so the climate hash was applied before the outer hook saw an already-modded biome.
  With the TargetPoint hook gone and the lattice replaced by smooth value noise (384-block regions, 96-block
  detail), a normal-world scan shows one contiguous magical forest instead of spots.
- Aura nodes: an unrevealed node drew every aspect shell at a faint alpha, which stacked into the bright
  broken-texture blob seen without goggles. Unrevealed nodes now draw nothing at all; goggles or a held
  thaumometer reveal the aspects, and the bare-handed close-up is empty sky.

## 1.1.10 - 2026-12-02

- Mana beans: the bean now plants itself. Right-click a log with a bean in hand - any face, as long as the block
  directly under the log is air - and a mana pod appears hanging from that log, carrying the bean's aspect. It
  grows through the eight age stages on random ticks and drops one bean (a second one two times in three at full
  age) with the same aspect, so a row of logs is a working aspect farm.
- Mana pods dropped aspectless beans: the port's stand-in for 1.21's `minecraft:copy_components` loot function is
  a no-op, so every harvested bean lost the aspect the pod had carried. A real `thaumaturge:copy_pod_aspect`
  function reads the pod's block entity and writes the aspect onto the drop; the datagen now emits it for both
  pools.
- Clicking a log with a bean when there is no room under it (solid ground, another block) used to fall through to
  eating the bean. It now refuses the placement and shows "A mana pod needs air directly under the log" on the
  action bar, so a bean is never spent by a click meant to plant it. Eating still works everywhere else.

## 1.1.9 - 2026-12-02

- Infusion pillars, real fix: every mesh model sampled its texture through 1.20.1's `TextureAtlasSprite#getU(double)`
  and `#getV(double)`, which take 0..16 texture coordinates, while the meshes are authored in 0..1. Every quad was
  therefore squeezed into a 1/16 corner of its sprite: the pillar read as a flat dark blob and the cutout pass dropped
  the rest of the mesh. Mesh quads now map 0..1 straight onto the sprite's bounds - the fix every baked `.ttmesh`
  block goes through, from the pillars to the furnace, scanner and obelisk. The same normalised-to-0..16 mistake
  was also sampling a corner of the sprite in the essentia tube overlay, the eldritch lock plate, the golem seal
  glyph and both infusion particle sets; all of them now share one `SpriteUv` helper, and a unit test fails if
  production code calls the 0..16 sprite helpers again. Blocks drawn by their own block entity renderer that only submit mesh parts (the node stabilizer and
  transducer) needed no change.
- Infusion pillars: the three models no longer set `flip_v`. Their mesh and texture are byte-identical to the
  1.21.1 ones, which render correctly without it, and 1.1.8's flip was a wrong diagnosis.

## 1.1.8 - 2026-12-02

- Infusion pillars: the three pillar meshes rendered only their base block. The mesh's 36 quads carry texture
  coordinates that land inside the painted islands only when V is mirrored, and without it 8 quads fall on the
  transparent gaps between islands, where the cutout pass discards them; the close-up shows the
  ring and cap missing with only the base drawing. The format already has a per-model switch for this, so the arcane, ancient and eldritch pillar models now
  set `flip_v: true` and the floating ring and cap draw with the base instead of leaving a bare cube under a
  selection outline. Meshes that were authored the other way, such as the node stabilizer, are untouched.
- Aura nodes: two fixes. A node carrying a single bright aspect drew that one shell at its full charge radius, up to
  a two-block flat coloured disc with no structure to read, so a lone aspect shell now compresses only the part of
  its envelope above a 0.48 half-radius: ordinary lone aspects keep exactly the orb they had, the bright case stops
  at just over the core instead of filling the view, and the breathing survives because the envelope is scaled, not
  clamped (multi-aspect nodes keep their orbiting shells). Separately, an unaided node (no goggles, no thaumometer)
  is dimmer: its faint alpha is 0.17 instead of 0.20. Revealed rendering is otherwise unchanged.

## 1.1.7 - 2026-12-02

- Salis Mundus and the Arcane Workbench: sprinkling the powder on a crafting table opened the table's menu instead
  of converting it. The powder only ran from `useOn`, which Minecraft calls after the clicked block's own use, and a
  crafting table consumes that click by opening its menu; every block that consumes the click hides the trigger the
  same way, while blocks that pass it through (bookshelf, cauldron) already worked. The item now answers Forge's
  `onItemUseFirst` hook, which runs before the block on both sides: a matching dust trigger converts first, and a
  trigger blocked by research reports it and consumes the click rather than opening the menu underneath. Unlike the
  1.21.1 original, whose `allowUseOnCraftingTable` cancels the block only while the player crouches, the hook runs
  before the block at any posture, so sprinkling works without crouching. The client half leaves the hook at PASS;
  the use packet is built and sent whatever that prediction returns, so the server, where the trigger runs, still
  receives the click. The self-test now clicks through `ServerPlayerGameMode.useItemOn` (the real right-click path)
  instead of calling `useOn` directly, which is why it used to pass while the game failed.

## 1.1.6 - 2026-12-01

- Arcane workbench: the inventory now exposes its live item list as a `CraftingContainer` and replaces slots directly
  during a craft, instead of calling `setItem` for every slot. The old path fired the menu's change listener while the
  craft transaction was still open, so taking a result could throw `IllegalStateException: An open transaction must be
  supplied as the parent`. It also wrote saved inventory data into a copy, so a workbench's contents were lost on load.
  Change notifications now happen once at the root commit; an aborted craft restores the grid and wand without
  publishing anything. Regression tests cover abort, nested commit and the live item view.
- Thaumometer lens: the readout listed aspect amounts but drew no aspect glyphs. Discovered aspects now use the
  translucent emissive icon type and draw the colored glyph, including its dark fill, beside the amount; undiscovered aspects
  draw the same way with the unknown icon tinted by their aspect color, so the question mark stays legible on the blue
  glass. The icons sit at the readout front plane, clear of the scanner glass, with their amounts beside the glyph as in
  the 1.21.1 reference.
- Worldgen: the 1.21.1 lithostitched `region`/`biome_injector` data cannot run on 1.20.1 (lithostitched 1.4.12
  predates that API), and the port's old condition namespace would not have been evaluated even if it could. The
  overworld now injects the Magical Forest, Tainted Lands and underground Magical Forest Caves through a native
  biome-source mixin. The three biome-generation configs still control it; lithostitched is no longer required and
  the dead 1.21 data has been removed.
- Worldgen verification (debug only): the normal-world gate now counts natural structure starts and whole-column
  biome palettes over both the census area and the world-spawn area, reports each centre separately, and generates
  every start to FEATURES to confirm its piece actually places blocks, checked against a block only that structure
  produces. On the test seed all seven natural starts placed their pieces (four mounds, three eldritch obelisks), as
  the full-column scan shows. All three obelisk site templates load, and all three enabled biomes generate, including
  the underground Magical Forest Caves; the old point samples missed the cave biome because it occupies a tiny
  fraction of each chunk.
- Labyrinth: a fresh world allocated its first maze and region as slot 0. The maze planned and generated, but all four
  encounters spawned no primary boss. New mazes and regions now start at 1, and loaded data is clamped, so the first
  labyrinth is playable; the self-test also normalises temporary difficulty for the boss encounters and restores it.
  Worlds that already contain a zero-slot maze need that maze reset or retired; the zero slot never spawned bosses.
- Review pass over the whole tree: three latent defects fixed in the 1.20.1 compatibility layer. A registry view built
  before Forge had filled its registry was frozen and cached empty, so every later lookup would have seen no entries;
  empty views are no longer cached. Asking for a registry from the main menu hit a bare `NullPointerException`; it now
  reports that no level is loaded yet. Writing a data component to the shared `ItemStack.EMPTY` singleton would have
  leaked the value into every empty stack, and a value whose codec failed to encode was dropped without a trace; the
  singleton is refused and encode failures are logged. The `RegistryAccess` wrapper is also no longer cached (the
  cache held its own keys alive), a codec-backed payload with a missing value reports a decode error instead of an
  NPE, and a round-trip test now covers the component stand-in.
- Creative menu and models: the three pillar blocks declared `thaumaturge:cutout_no_cull`, which resolves to the
  entity render type `entity_cutout_no_cull`. A block model cannot use a non-chunk render type, so every pillar
  state and the three pillar item icons failed to bake and rendered as the missing-model checkerboard. The models
  now use the default chunk `cutout`, as upstream does; all twelve states bake and the icons draw. The creative
  capture now also logs any registered item the tab never offers: every remaining exclusion matches upstream (the
  lead/silver/tin clusters are tag-gated on those ingots existing).
- Creative capture and closeup harness (debug only): each page now starts at slot 0 (the old capture skipped the first
  item of every page), pages are positioned by absolute row through the menu's own scroll offset instead of wheel
  notches (the notches clamped at the end, so part of the 587 entries was never photographed and the last pages
  repeated), and the run reports the distinct items and the stacks it actually photographed. The closeup pass gained
  the three pillar meshes, the eldritch altar, the essentia plumbing, and a banner/wall/taint-fibre/flux-goo exhibit
  (blocks that report no baked quads and draw through block entities, multipart states or a fluid), and joins the server when only `thaumaturge.closeup` is set: the shared join helper
  listed every capture flag except that one, so the client sat on the title screen until the runner killed it. The mesh
  loader now rejects any render type that is not a chunk render type at bake, naming both the type and the model, so
  the old `Attempted to create chunk render type set with a non-chunk render type` failure cannot come back without a
  clear reason. Both runners watch the game log for stalls (the launcher wrapper goes quiet once the game starts) and
  sweep for the client a second time after shutdown.
- Attachment synchronisation: the 1.21.1 original gets client copies of synced data attachments from NeoForge, while
  the 1.20.1 port only ever wrote them on the server. Three features therefore did nothing on a client: the donator
  cape never drew (its visibility stayed server-side), champion mobs showed neither their tint nor their particles
  (the client's trait set was always empty), and the hover enchantment never emitted its discharge. Synced attachment
  types now send a `ClientboundAttachmentSyncPayload` whenever the value changes and once when a player starts
  tracking the entity (or the player joins, respawns or changes dimension), decoded into the client's own attachment
  bag. Knowledge and the aspect pool keep their existing dedicated packets (warp has no client reader); a round-trip
  test covers the wire format.

- Aura node rendering: 1.1.5 replaced each node's camera-facing sprite with a UV sphere that sampled a single texel
  of the node atlas per vertex and halved its alpha, and 1.1.6 inherited it. Nodes seen through a thaumometer or
  revealing goggles came out as a dark, faceted ball instead of the animated aura sprite the 1.1.2/1.1.4 builds show.
  The camera-facing sprite and full alpha are back. Unaided players see the same orb, layers and colours at a fifth of
  its opacity: clearly dimmer than the goggled view (which also halves colour brightness and draws the node through
  walls) but no longer the opaque black disc or a plain white sparkle. Stabilizer bubbles are independent of that
  reveal and stay visible, as in 1.21.1. This matches the references: a dim bare-handed node, colored orbs with
  goggles, and a scanned node showing large glyphs.
- Aura node atlas blending: the glow strips were premultiplied and then blended with `SRC_ALPHA`, applying their alpha
  twice. Every glow lost its soft falloff and, worse, the translucent entropy aspects (Perditio and Vacuos, which use
  one-minus-source blending) painted their premultiplied halo over the world as an opaque black ball, hiding the core
  and any brighter aspects behind it: a field of natural nodes showed rows of black spheres, and a node with only
  entropy aspects was one black disc. The atlas now loads exactly as authored, so additive layers keep their full soft
  glow and distance fade and contrast aspects read as a dark veil. The premultiply was there for 1.21.1's `ONE + ONE`
  additive state, which the port does not use because it needs the vertex alpha to fade.

- Node stabilizer field: the 1.1.5 dark UV-sphere bubble was the remaining visual regression for both the node
  stabilizer and the advanced node stabilizer. The 1.21.1 renderer draws the iridescent `node_bubble.png` as one
  camera-facing quad (white for the normal stabilizer, `0xFF7A52` for the advanced one) at the reference 0.3 opacity.
  That billboard and tint are back, and the bubble is always visible; only aura nodes need revealing gear or a
  thaumometer.

## 1.1.5 - 2026-12-01

- Arcane workbench JEI transfer: the 1.21.1 original registers recipe-transfer handlers for the workbench, but the
  1.20.1 port had dropped them. JEI could display an arcane recipe but its transfer button had nothing registered, so
  a recipe could not be pulled into the bench. The workbench now accepts arcane recipes (nine grid slots plus the
  crystal types it is still missing) and vanilla crafting recipes through JEI. The workbench is also listed as a
  catalyst for vanilla crafting recipes, which it can already craft. The arcane category now always lays out all
  nine grid positions and the crystal cost slots in menu order, so transfer maps every ingredient to the right slot.

## 1.1.4 - 2026-12-01

- Thaumometer: the scanner mesh is now drawn by a dedicated no-cull special renderer (the same mechanism that
  fixed the wand icons). The item model is `builtin/entity`, which is required for `ItemRenderer` to invoke the
  custom renderer; the shared mesh model had culled every inward-wound quad and was never marked custom, so the item
  was empty in the GUI and hand. The renderer binds `item/scanner` with `entityCutoutNoCull` and `item/scanscreen`
  with `entityTranslucent`, centered on the item pivot. The old block-layer mixin, the redundant atlas file and the
  redundant model render type are gone.
- Aura node: its billboards are now 8x16 matcap spheres sampled from the node texture strip, and the per-vertex
  alpha is halved to offset the double-sided additive pass, so the node reads as a 3D orb without getting brighter.
- Node stabilizer field: replaced the crossed billboards with a camera-space matcap UV sphere and a dark,
  translucent tint (`0x2A2E38`, advanced `0x3A2830`). It is now a slightly transparent dark glass ball instead of a
  bright rainbow disc, and it keeps its volume and highlight from every angle.
- Mana beans are plantable on any log, on any face, without the magical-biome check; the biome tag now only gates
  natural worldgen pods. Planting still requires an air block directly below the clicked log, and the pod keeps
  growing through its eight ages.
- Infusion pillars (arcane, ancient, eldritch) use a new no-cull `thaumaturge:cutout_no_cull` mesh render type in
  their block models. The shared cutout layer culled the inward-wound shaft quads, which is why the shaft and the
  ancient/eldritch pillars were effectively invisible; this keeps the reference stone textures and draws both sides.

## 1.1.3 - 2026-12-01

- Wand and staff item icons: the rod and caps now use the vanilla cutout layer in every display context (the custom
  `tt_entity_flat` layer only survived the first-person no-cull hand path, so GUI and third-person lost the solid
  parts while the runes still drew). The focus cube uses vanilla translucent. The inventory and hotbar now show the
  full model instead of only the floating runes.
- Arcane bellows and the three infusion pillars now use the cutout item/block layer, so the transparent parts of
  their textures no longer paint black.
- The infusion pillar (arcane) model pointed at a stray `pillar_arcane` texture that is not in the reference; it now
  uses `block/pillar_normal` like the reference model does.
- The bellows block/item texture was a 128x128 copy with a different layout; the reference 32x32 texture is back, so
  the item's UVs line up again.
- Salis Mundus on a crafting table: the dust trigger recipe was gated behind First Steps, which silently returned the
  interaction to the table. The workbench trigger is no longer research-gated, so right-clicking converts the table.
- The node stabilizer's field is now three intersecting hologram planes instead of one camera-facing disc, so it
  reads as a 3D bubble from every angle.
- Aura node billboards: the node's deferred and depth-ignored layers now draw at `AFTER_PARTICLES`, the stage that
  still carries the level pose, instead of `AFTER_LEVEL`. On 1.20.1 `AFTER_LEVEL` no longer has that pose, so the
  billboards were pinned to the screen and followed the camera instead of staying over their block. The eldritch
  portal overlay moved with the same queue.

## 1.1.2 - 2026-12-01

- Fixed the invisible 1.20.1 custom geometry: all 133 `PortRender.addVertex` chains (wands and staffs, thaumometer,
  aura node billboards, infusion halo, orbs, beams and the other custom renders) now close their vertices with
  `endVertex()`. 1.21 finishes a vertex inside the consumer, so the ported code had dropped the call; 1.20.1's
  `BufferBuilder` then never committed the geometry and drew nothing. The already-correct `GolemMeshes` helper was the
  reference pattern. Verified in game: the wand renders in the hand, the thaumometer scanner renders in view and the
  aura node's glow particles are visible.
- Wand first-person carry height restored to the reference value (`-0.65F * BASE_SCALE` instead of a temporary
  `0.20F` tuning offset).
- Brass golem colour: `PortColors.fromArgb32` now converts ARGB to the ABGR layout `NativeImage.setPixelRGBA`
  expects. The generated brass skin was writing gold as blue. The same conversion also corrects the taint overlay
  pixel paths. Added `PortColorsTest`.
- The render probe now hands the player back after its last shot: it saves the selected hotbar slot and stack at the
  start, restores both at tick 260, turns the HUD and first-person camera back on and stops forcing the slot every
  tick. Verified log: `renderprobe finished: player released in slot 0`.
- Versioned the jar and updated the tooling (`bootstrap.py`, probe/selftest scripts) to the new artifact name.
- Still open: custom item hotbar icons (wand BEWLR and thaumometer mesh) are blank in the GUI, and the thaumometer's
  gold readout ring is not drawn.

## 1.1.1 - 2026-11-30

- Item client extensions are resolved lazily (`LazyClientItemExtensions` + `ItemClientExtensionsMixin`), so
  `builtin/entity` items are no longer left with no renderer; this fixed the empty creative slots and held models.
- Model/atlas/texture audit against the 1.21.1 reference: arcane bellows UVs, 1.20.1 armour trim list and the
  distinct infusion pillar palettes.
- Selftest brought to 39/39, worldgen and infusion probes stabilised, release jar rebuilt and checked against the
  Desktop copy. See `STATUS.md` for the detailed round log.

## 1.0.0

- Initial 1.20.1 port.
