package com.leclowndu93150.thaumaturge.content.world.biome;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jspecify.annotations.Nullable;

/**
 * Adds the port's biomes to the vanilla overworld biome source. The 1.20.1 lithostitched release does not have the
 * 1.21 biome-injector/region API, so this is the native equivalent: the three biomes are added to the source's
 * possible-biome set and the target biomes inside the same regions are replaced at sampling time.
 *
 * <p>The 1.21.1 reference uses Lithostitched's overworld region function: cellular noise at frequency {@code 0.002}
 * in block coordinates, which makes one Voronoi cell 500 blocks across. Each cell has one value in {@code [0, 1)};
 * the registered regions divide that value range by weight. The reference regions are default 100, magical forest 60
 * and tainted lands 10, so a forest cell is magical in 60/170 of the range and tainted in 10/170.
 *
 * <p>The reference injector then replaces only the vanilla forest, flower forest and lush-cave samples inside such a
 * cell. In a pack with several biome mods (ATM 9 has Biomes O' Plenty) most forests are not {@code minecraft:forest},
 * so a magical cell has almost nothing to convert and the biome shows up as a scatter of forest-shaped fragments,
 * with ragged holes where the old coverage and neighbour gates rejected samples. A player sees that as "tiny magical
 * patches" and the compass cannot find a real biome.
 *
 * <p>This class keeps the reference cell field, but a magical cell converts its whole land area: if the cell's
 * feature point is inland and temperate, every surface land sample in the cell becomes magical forest, so one cell is
 * one biome the size of a vanilla forest (rivers and lakes can split its land into a few patches). That no longer
 * depends on which mod supplies the forest, and the cell gate keeps converted jungle, desert or snow edges out unless
 * the whole cell's centre is temperate. A sample also needs three converted horizontal neighbours and a converted
 * component of at least {@link #MIN_MAGICAL_COMPONENT} samples, so islets, one-wide spits and boundary slivers cannot
 * become four-block dots. The surface magical weight is lower than the
 * reference's 60 because a whole-cell conversion covers much more area than a forest-only replacement; it is tuned so
 * magical forest stays an uncommon biome instead of replacing most of the world's forests. Tainted lands and the
 * magical forest caves keep the reference behaviour: they replace forest and beach, and lush caves, in their cells.
 */
public final class BiomeInjection {
    private static final ResourceKey<Biome> MAGICAL_FOREST = thaumaturge("magical_forest");
    private static final ResourceKey<Biome> MAGICAL_FOREST_CAVES = thaumaturge("magical_forest_caves");
    private static final ResourceKey<Biome> TAINTED_LANDS = thaumaturge("tainted_lands");
    private static final ResourceKey<Biome> FOREST = vanilla("forest");
    private static final ResourceKey<Biome> FLOWER_FOREST = vanilla("flower_forest");
    private static final ResourceKey<Biome> BEACH = vanilla("beach");
    private static final ResourceKey<Biome> LUSH_CAVES = vanilla("lush_caves");

    private static final TagKey<Biome> IS_OCEAN = vanillaTag("is_ocean");
    private static final TagKey<Biome> IS_RIVER = vanillaTag("is_river");
    private static final TagKey<Biome> IS_BEACH = vanillaTag("is_beach");

    /** Lithostitched's overworld region noise: one 500-block Voronoi cell per unit at this frequency. */
    private static final double REGION_FREQUENCY = 0.002;

    /** FastNoiseLite's two-dimensional cellular jitter at the reference's jitter value of 1. */
    private static final double CELL_JITTER = 0.43701595;

    /** Salt from {@code lithostitched:region/overworld} in the 1.21.1 reference. */
    private static final int REGION_SALT = 304658814;

    private static final int HASH_SHIFT = 8;
    private static final double HASH_RANGE = 1 << 24;

    /** The default overworld region's weight, from {@code data/lithostitched/lithostitched/region/overworld.json}. */
    private static final int DEFAULT_WEIGHT = 100;

    /**
     * Surface magical weight. The reference uses 60 for a forest-only replacement; converting the whole temperate
     * land area of the cell would cover roughly six times the area at that weight, so this is scaled down to keep the
     * biome's share of the world at a few percent.
     */
    private static final int FOREST_MAGICAL_WEIGHT = 10;

    /** Tainted forest weight, close to the reference's 10/170 share of forests. */
    private static final int FOREST_TAINTED_WEIGHT = 5;

    /** Tainted beach weight, the reference's 10/110 share of beaches. */
    private static final int BEACH_TAINTED_WEIGHT = 10;

    /** Magical lush-cave weight, the reference's 60/160 share of lush caves. */
    private static final int CAVE_MAGICAL_WEIGHT = 60;

    /** Vanilla climate boundaries, quantized exactly as {@link Climate} stores them. */
    private static final long INLAND = Climate.quantizeCoord(0.03F);

    private static final long TEMPERATE_MIN = Climate.quantizeCoord(-0.15F);
    private static final long TEMPERATE_MAX = Climate.quantizeCoord(0.55F);
    private static final long NOT_DRY = Climate.quantizeCoord(-0.35F);

    /**
     * Cave biomes start at depth 0.2. The top few blocks of a column are solid and sit just past 0.1, and the game
     * samples the surface section slightly below the top block, so 0.1 left one-cell holes of vanilla biome in a
     * converted patch; 0.3 includes the surface shell and still stops below most of the cave band.
     */
    private static final long MAX_SURFACE_DEPTH = Climate.quantizeCoord(0.3F);

    /**
     * Depth above the surface that still counts as the surface shell. Without a lower bound the air far above a
     * valley counted as a convertible neighbour for a peak sample, which is how a four-block magical dot appeared on
     * sharp peaks; -0.2 covers the couple of blocks a surface section is sampled above its terrain.
     */
    private static final long MIN_SURFACE_DEPTH = Climate.quantizeCoord(-0.2F);

    /** Set while the vanilla source is sampled for a component search; stops the replacement recursing. */
    private static final ThreadLocal<Boolean> RAW_SAMPLE = ThreadLocal.withInitial(() -> false);

    /**
     * Upper bound on the per-server cell cache. One entry is one Voronoi cell; a long-running server exploring a
     * large world would otherwise keep every visited cell forever. Clearing is safe: the next query recomputes the
     * same answer from the climate sampler.
     */
    private static final int CELL_CACHE_LIMIT = 4096;

    /** Upper bound on the connected-component cache for forest samples. */
    private static final int COMPONENT_CACHE_LIMIT = 131_072;

    /** Upper bound on the surface-sample cache used by the neighbour test. */
    private static final int SURFACE_CACHE_LIMIT = 131_072;

    /** A converted magical component smaller than this (512 columns, about 90x90 blocks) is a strip and stays vanilla. */
    private static final int MIN_MAGICAL_COMPONENT = 512;

    /** Quart y range of the overworld: build height 320 down to -64. */
    private static final int TOP_QUART = 79;
    private static final int BOTTOM_QUART = -16;

    /** No surface quart cell in the column: void, or a depth that never enters the surface band. */
    static final int NO_TOP = Integer.MIN_VALUE;

    /** Upper bound on the per-column surface caches. */
    private static final int COLUMN_CACHE_LIMIT = 262_144;

    /** Upper bound on the magical-component cache. */
    private static final int MAGICAL_COMPONENT_CACHE_LIMIT = 131_072;

    /** A forest component smaller than this is a tiny island and is not converted to tainted lands. */
    private static final int MIN_FOREST_COMPONENT = 16;


    private static volatile @Nullable State state;

    private BiomeInjection() {}

    /** The enabled Thaumaturge biomes, for the biome source's possible-biome set. */
    public static List<Holder<Biome>> holders() {
        State current = state();
        if (current == null) {
            return List.of();
        }
        List<Holder<Biome>> holders = new ArrayList<>(3);
        if (current.magicalForest != null) {
            holders.add(current.magicalForest);
        }
        if (current.magicalForestCaves != null) {
            holders.add(current.magicalForestCaves);
        }
        if (current.taintedLands != null) {
            holders.add(current.taintedLands);
        }
        return holders;
    }

    /** Whether this is the biome source of the server's actual overworld. */
    public static boolean isOverworldSource(BiomeSource source) {
        State current = state();
        return current != null && current.overworldSource == source;
    }

    /**
     * A replacement for a sampled vanilla biome, or {@code null} to keep the original. {@code x}, {@code y} and
     * {@code z} are biome coordinates (block coordinates divided by four), exactly as the biome source receives them.
     * The reference region function is sampled in block coordinates, so they are scaled back up before choosing the
     * cell. {@code source} and {@code sampler} are used for the tainted-forest component test; they must be the
     * source and sampler this sample came from.
     */
    public static @Nullable Holder<Biome> replace(
            Holder<Biome> original, int x, int y, int z, Climate.Sampler sampler, BiomeSource source) {
        if (RAW_SAMPLE.get()) {
            return null;
        }
        State current = state();
        if (current == null) {
            return null;
        }
        ResourceKey<Biome> key = original.unwrapKey().orElse(null);
        if (key == null) {
            return null;
        }
        int blockX = x * 4;
        int blockZ = z * 4;

        if (key.equals(LUSH_CAVES)) {
            if (current.magicalForestCaves == null) {
                return null;
            }
            return regionFor(Target.LUSH_CAVES, cellAt(blockX, blockZ, current.seed)) == Region.MAGICAL
                    ? current.magicalForestCaves
                    : null;
        }
        if (key.equals(BEACH)) {
            if (current.taintedLands == null) {
                return null;
            }
            return regionFor(Target.BEACH, cellAt(blockX, blockZ, current.seed)) == Region.TAINTED
                    ? current.taintedLands
                    : null;
        }

        // Oceans, rivers and beaches never become magical forest. Testing that before the cell math keeps the common
        // ocean samples (most of the world) from paying for a Voronoi lookup on every quart position.
        if (isWater(original)) {
            return null;
        }
        Cell cell = cellAt(blockX, blockZ, current.seed);
        Region region = regionFor(Target.FOREST, cell);
        if (region == Region.TAINTED) {
            // Tainted lands keep the reference's forest-shaped patches; a component test drops lone forest specks.
            if (current.taintedLands == null || !isForest(key)) {
                return null;
            }
            return forestComponentAt(current, source, sampler, x, y, z) ? current.taintedLands : null;
        }
        if (region != Region.MAGICAL || current.magicalForest == null) {
            return null;
        }
        // One magical cell is one biome: if its feature point is inland temperate, the top surface cell of every
        // land column in the cell becomes magical forest, whatever the original surface biome was. The column's top
        // is found from the climate depth, so the decision does not depend on the y the sample happens to be taken
        // at; the stored surface map is coherent instead of gaining a dot wherever a section sampled above its
        // neighbours.
        if (!cellIsTemperate(current, cell, sampler, y)
                || surfaceTop(current, sampler, x, z) != y
                || !isConvertibleColumn(current, source, sampler, cell, x, z)) {
            return null;
        }
        // A column also needs three of its four horizontal neighbours to be convertible columns of the same cell,
        // and the converted column component must be large: a two-column peak cluster is its own tiny component and
        // never converts, while the cell's forest-sized land is far above the minimum.
        return hasThreeConvertibleColumns(current, source, sampler, cell, x, z)
                        && magicalColumnComponentAt(current, source, sampler, cell, x, z)
                ? current.magicalForest
                : null;
    }

    /**
     * Whether one quart position would become magical forest if its cell qualified: surface land, not water. The
     * answer is cached because the four neighbour tests of a sample ask for the same positions the next sample asks
     * about, and a whole cell would otherwise repeat every lookup four times.
     */
    static boolean isConvertibleSample(
            State current, BiomeSource source, Climate.Sampler sampler, int x, int y, int z) {
        CellSample key = new CellSample(x, z, y);
        Boolean cached = current.surfaceSamples.get(key);
        if (cached != null) {
            return cached;
        }
        boolean previous = RAW_SAMPLE.get();
        RAW_SAMPLE.set(true);
        boolean convertible;
        try {
            convertible = !isWater(source.getNoiseBiome(x, y, z, sampler))
                    && isSurface(sampler.sample(x, y, z));
        } finally {
            RAW_SAMPLE.set(previous);
        }
        Boolean raced = current.surfaceSamples.putIfAbsent(key, convertible);
        if (current.surfaceSamples.size() > SURFACE_CACHE_LIMIT) {
            current.surfaceSamples.clear();
        }
        return raced != null ? raced : convertible;
    }

    /**
     * At least three of the four horizontal neighbours must be convertible samples of the same cell; that removes
     * dots, one-wide spits and the four-block slivers a cell edge leaves on land the neighbouring cell owns.
     */
    private static boolean hasThreeConvertibleNeighbours(
            State current, BiomeSource source, Climate.Sampler sampler, Cell cell, int x, int y, int z) {
        int convertible = 0;
        for (int direction = 0; direction < 4 && convertible < 3; direction++) {
            int nx = direction == 0 ? x + 1 : direction == 1 ? x - 1 : x;
            int nz = direction == 2 ? z + 1 : direction == 3 ? z - 1 : z;
            if (cellAt(nx * 4, nz * 4, current.seed).equals(cell)
                    && isConvertibleSample(current, source, sampler, nx, y, nz)) {
                convertible++;
            }
        }
        return convertible >= 3;
    }

    /**
     * Whether the converted component this sample belongs to has at least {@link #MIN_MAGICAL_COMPONENT} samples. The
     * component is built from the samples that pass the cell, surface and neighbour rules, so a one-wide bridge that
     * does not convert cannot connect a small islet to the mainland. The search stops at the threshold and every
     * visited sample is cached, so a cell pays about one extra lookup per sample, not one search per sample.
     */
    private static boolean magicalComponentAt(
            State current, BiomeSource source, Climate.Sampler sampler, Cell cell, int x, int y, int z) {
        CellSample key = new CellSample(x, z, y);
        Boolean cached = current.magicalComponents.get(key);
        if (cached != null) {
            return cached;
        }
        Set<CellSample> seen = new HashSet<>();
        boolean large = scanConnectedComponent(
                key,
                MIN_MAGICAL_COMPONENT,
                sample -> cellAt(sample.x() * 4, sample.z() * 4, current.seed).equals(cell)
                        && isConvertibleSample(current, source, sampler, sample.x(), y, sample.z())
                        && hasThreeConvertibleNeighbours(
                                current, source, sampler, cell, sample.x(), y, sample.z()),
                seen);
        for (CellSample sample : seen) {
            current.magicalComponents.put(sample, large);
        }
        if (current.magicalComponents.size() > MAGICAL_COMPONENT_CACHE_LIMIT) {
            current.magicalComponents.clear();
        }
        return large;
    }

    /**
     * BFS over one connected component of a 4-neighbour sample grid, stopping once {@code threshold} samples were
     * visited; {@code seen} receives every sample the search reached. Package-visible so the minimum-size rule can be
     * tested on a plain grid without a biome source.
     */
    static boolean scanConnectedComponent(
            CellSample origin, int threshold, Predicate<CellSample> converted, Set<CellSample> seen) {
        ArrayDeque<CellSample> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && seen.size() < threshold) {
            CellSample sample = queue.poll();
            for (int direction = 0; direction < 4; direction++) {
                CellSample neighbour = new CellSample(
                        direction == 0 ? sample.x() + 1 : direction == 1 ? sample.x() - 1 : sample.x(),
                        direction == 2 ? sample.z() + 1 : direction == 3 ? sample.z() - 1 : sample.z(),
                        sample.y());
                if (seen.contains(neighbour) || !converted.test(neighbour)) {
                    continue;
                }
                seen.add(neighbour);
                queue.add(neighbour);
                if (seen.size() >= threshold) {
                    break;
                }
            }
        }
        return seen.size() >= threshold;
    }

    /**
     * The top surface quart cell of a column: the highest quart y whose depth is in the surface band and whose quart
     * above is out of it. A biome source only sees 3D samples, so the column height has to come from the climate
     * depth; caching it is what makes the surface rule y-independent and keeps the stored surface map coherent.
     */
    static int surfaceTop(State current, Climate.Sampler sampler, int x, int z) {
        long key = columnKey(x, z);
        Integer cached = current.columnTops.get(key);
        if (cached != null) {
            return cached;
        }
        int top = NO_TOP;
        for (int qy = TOP_QUART; qy >= BOTTOM_QUART; qy -= 4) {
            if (sampler.sample(x, qy, z).depth() < 0) {
                continue;
            }
            for (int candidate = Math.min(qy + 3, TOP_QUART); candidate >= qy; candidate--) {
                if (sampler.sample(x, candidate, z).depth() >= 0
                        && sampler.sample(x, candidate + 1, z).depth() < 0) {
                    top = candidate;
                    break;
                }
            }
            break;
        }
        Integer raced = current.columnTops.putIfAbsent(key, top);
        if (current.columnTops.size() > COLUMN_CACHE_LIMIT) {
            current.columnTops.clear();
        }
        return raced != null ? raced : top;
    }

    /**
     * Whether a column would become magical forest if its cell qualified: it has a surface quart in the band, its
     * original biome at that quart is land (not ocean, river or beach) and it belongs to the cell. The answer does
     * not depend on the y of the sample that asks, so neighbouring columns are compared surface to surface.
     */
    static boolean isConvertibleColumn(
            State current, BiomeSource source, Climate.Sampler sampler, Cell cell, int x, int z) {
        long key = columnKey(x, z);
        Boolean cached = current.convertibleColumns.get(key);
        if (cached != null) {
            return cached;
        }
        int top = surfaceTop(current, sampler, x, z);
        boolean convertible = top != NO_TOP
                && cellAt(x * 4, z * 4, current.seed).equals(cell)
                && !isWater(rawSample(source, sampler, x, top, z));
        Boolean raced = current.convertibleColumns.putIfAbsent(key, convertible);
        if (current.convertibleColumns.size() > COLUMN_CACHE_LIMIT) {
            current.convertibleColumns.clear();
        }
        return raced != null ? raced : convertible;
    }

    /** At least three of the four horizontal neighbour columns must be convertible columns of the same cell. */
    private static boolean hasThreeConvertibleColumns(
            State current, BiomeSource source, Climate.Sampler sampler, Cell cell, int x, int z) {
        int convertible = 0;
        for (int direction = 0; direction < 4 && convertible < 3; direction++) {
            int nx = direction == 0 ? x + 1 : direction == 1 ? x - 1 : x;
            int nz = direction == 2 ? z + 1 : direction == 3 ? z - 1 : z;
            if (isConvertibleColumn(current, source, sampler, cell, nx, nz)) {
                convertible++;
            }
        }
        return convertible >= 3;
    }

    /**
     * Whether the converted column component this column belongs to has at least {@link #MIN_MAGICAL_COMPONENT}
     * columns. The component is built from columns, not samples, so a peak cluster whose columns share one quart y
     * cannot borrow the neighbouring valley's area: a two-column dot is its own small component and stays vanilla.
     */
    private static boolean magicalColumnComponentAt(
            State current, BiomeSource source, Climate.Sampler sampler, Cell cell, int x, int z) {
        long key = columnKey(x, z);
        Boolean cached = current.magicalColumns.get(key);
        if (cached != null) {
            return cached;
        }
        Set<Column> seen = new HashSet<>();
        boolean large = scanColumnComponent(
                new Column(x, z),
                MIN_MAGICAL_COMPONENT,
                column -> isConvertibleColumn(current, source, sampler, cell, column.x(), column.z())
                        && hasThreeConvertibleColumns(
                                current, source, sampler, cell, column.x(), column.z()),
                seen);
        for (Column column : seen) {
            current.magicalColumns.put(columnKey(column.x(), column.z()), large);
        }
        if (current.magicalColumns.size() > COLUMN_CACHE_LIMIT) {
            current.magicalColumns.clear();
        }
        return large;
    }

    /**
     * BFS over one connected component of a 4-neighbour column grid, stopping once {@code threshold} columns were
     * visited; {@code seen} receives every column the search reached. Package-visible so the minimum-size rule can
     * be tested on a plain grid without a biome source.
     */
    static boolean scanColumnComponent(
            Column origin, int threshold, Predicate<Column> converted, Set<Column> seen) {
        ArrayDeque<Column> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);
        while (!queue.isEmpty() && seen.size() < threshold) {
            Column column = queue.poll();
            for (int direction = 0; direction < 4; direction++) {
                Column neighbour = new Column(
                        direction == 0 ? column.x() + 1 : direction == 1 ? column.x() - 1 : column.x(),
                        direction == 2 ? column.z() + 1 : direction == 3 ? column.z() - 1 : column.z());
                if (seen.contains(neighbour) || !converted.test(neighbour)) {
                    continue;
                }
                seen.add(neighbour);
                queue.add(neighbour);
                if (seen.size() >= threshold) {
                    break;
                }
            }
        }
        return seen.size() >= threshold;
    }

    /** Reads the original biome without letting the replacement recurse. */
    private static Holder<Biome> rawSample(
            BiomeSource source, Climate.Sampler sampler, int x, int y, int z) {
        boolean previous = RAW_SAMPLE.get();
        RAW_SAMPLE.set(true);
        try {
            return source.getNoiseBiome(x, y, z, sampler);
        } finally {
            RAW_SAMPLE.set(previous);
        }
    }

    /**
     * Whether the cell's feature point lies in the temperate land niche. The cell gate uses the same boundaries as the
     * per-sample test, so a magical patch always contains its cell's feature point and cannot be a corner sliver of a
     * mostly ocean or desert cell. The 2D climate parameters do not depend on height, so any quart height gives the
     * same answer; temperature, humidity and continentalness are sampled at the feature point.
     */
    private static boolean cellIsTemperate(
            State current, Cell cell, Climate.Sampler sampler, int quartY) {
        long key = cellKey(cell.x(), cell.z());
        Boolean cached = current.temperateCells.get(key);
        if (cached != null) {
            return cached;
        }
        Climate.TargetPoint centre = sampler.sample(
                QuartPos.fromBlock(featureBlockX(cell, current.seed)),
                quartY,
                QuartPos.fromBlock(featureBlockZ(cell, current.seed)));
        boolean temperate = isTemperateCellCentre(centre);
        Boolean raced = current.temperateCells.putIfAbsent(key, temperate);
        if (current.temperateCells.size() > CELL_CACHE_LIMIT) {
            current.temperateCells.clear();
        }
        return raced != null ? raced : temperate;
    }

    /** The surface shell (including the top solid block); air far above it and cave/deep-dark samples are left alone. */
    static boolean isSurface(Climate.TargetPoint point) {
        return point.depth() >= MIN_SURFACE_DEPTH && point.depth() <= MAX_SURFACE_DEPTH;
    }

    /**
     * The niche a magical cell's feature point has to occupy: proper inland, cold to warm, not dry. Requiring the
     * centre to be inland means the converted area always surrounds the feature point with land and can never be a
     * thin coastal sliver or a lone island.
     */
    static boolean isTemperateCellCentre(Climate.TargetPoint point) {
        return point.continentalness() >= INLAND
                && point.temperature() >= TEMPERATE_MIN
                && point.temperature() <= TEMPERATE_MAX
                && point.humidity() >= NOT_DRY;
    }

    static boolean isWater(Holder<Biome> biome) {
        return biome.is(IS_OCEAN) || biome.is(IS_RIVER) || biome.is(IS_BEACH);
    }

    private static boolean isForest(ResourceKey<Biome> key) {
        return key != null && (key.equals(FOREST) || key.equals(FLOWER_FOREST));
    }

    /** Cached connected-component test; one BFS marks every sample it visits, so most of a component is cached. */
    private static boolean forestComponentAt(
            State current, BiomeSource source, Climate.Sampler sampler, int x, int y, int z) {
        CellSample key = new CellSample(x, z, y);
        Boolean cached = current.forestComponents.get(key);
        if (cached != null) {
            return cached;
        }
        ComponentScan scan = scanForestComponent(source, sampler, x, y, z);
        // Fill the cache for the whole visited component, not just the sample that asked. Large forests otherwise
        // repeat the same 16-sample BFS for every one of their samples during chunk generation.
        fillComponentCache(current.forestComponents, scan, COMPONENT_CACHE_LIMIT);
        return scan.large();
    }

    static void fillComponentCache(Map<CellSample, Boolean> cache, ComponentScan scan, int limit) {
        for (CellSample sample : scan.seen()) {
            cache.put(sample, scan.large());
        }
        if (cache.size() > limit) {
            cache.clear();
        }
    }

    /**
     * Whether the vanilla-forest 4-connected component at this sample has at least {@link #MIN_FOREST_COMPONENT}
     * samples. That removes 1-, 2- and 3-sample islands, so a tainted patch is never an 8x8 or 12x12 splotch. The
     * search stops at the threshold, and every visited sample caches the result.
     */
    static boolean forestComponentIsLarge(
            BiomeSource source, Climate.Sampler sampler, int quartX, int quartY, int quartZ) {
        return scanForestComponent(source, sampler, quartX, quartY, quartZ).large();
    }

    /** Result of a component search: whether it reached the minimum, and every sample it visited. */
    record ComponentScan(boolean large, Set<CellSample> seen) {}

    private static ComponentScan scanForestComponent(
            BiomeSource source, Climate.Sampler sampler, int quartX, int quartY, int quartZ) {
        boolean previous = RAW_SAMPLE.get();
        RAW_SAMPLE.set(true);
        try {
            Set<CellSample> seen = new HashSet<>();
            ArrayDeque<CellSample> queue = new ArrayDeque<>();
            CellSample origin = new CellSample(quartX, quartZ, quartY);
            seen.add(origin);
            queue.add(origin);
            while (!queue.isEmpty() && seen.size() < MIN_FOREST_COMPONENT) {
                CellSample sample = queue.poll();
                for (int direction = 0; direction < 4; direction++) {
                    int nx = direction == 0 ? sample.x() + 1 : direction == 1 ? sample.x() - 1 : sample.x();
                    int nz = direction == 2 ? sample.z() + 1 : direction == 3 ? sample.z() - 1 : sample.z();
                    CellSample neighbour = new CellSample(nx, nz, quartY);
                    if (seen.contains(neighbour)) {
                        continue;
                    }
                    if (!isForest(source.getNoiseBiome(nx, quartY, nz, sampler).unwrapKey().orElse(null))) {
                        continue;
                    }
                    seen.add(neighbour);
                    queue.add(neighbour);
                    if (seen.size() >= MIN_FOREST_COMPONENT) {
                        break;
                    }
                }
            }
            return new ComponentScan(seen.size() >= MIN_FOREST_COMPONENT, seen);
        } finally {
            RAW_SAMPLE.set(previous);
        }
    }

    /**
     * The region a target biome selects for one block position. The same cell value is used for every target, as in
     * Lithostitched; the weights differ because a region only participates for the biomes in its {@code biomes} list
     * and because a whole-cell surface replacement covers far more area than a forest-only one.
     */
    static Region regionFor(Target target, int blockX, int blockZ, long seed) {
        return regionFor(target, cellAt(blockX, blockZ, seed));
    }

    static Region regionFor(Target target, Cell cell) {
        int totalWeight = DEFAULT_WEIGHT + target.magicalWeight + target.taintedWeight;
        int bucket = (int) (cell.value() * totalWeight) + 1;
        if (bucket > DEFAULT_WEIGHT + target.magicalWeight) {
            return Region.TAINTED;
        }
        if (bucket > DEFAULT_WEIGHT) {
            return Region.MAGICAL;
        }
        return Region.DEFAULT;
    }

    /**
     * The value of the nearest cell in the overworld region field, in {@code [0, 1)}. Feature points sit on a
     * 500-block integer lattice with FastNoiseLite's cellular jitter; the value belongs to the feature point's cell.
     * Looking at the nine neighbouring cells is enough for a point that can only move 0.437 cells from its lattice
     * position.
     */
    static double regionValue(int blockX, int blockZ, long seed) {
        return cellAt(blockX, blockZ, seed).value();
    }

    /** The Voronoi cell whose feature point is nearest to a block position. */
    static Cell cellAt(int blockX, int blockZ, long seed) {
        double scaledX = blockX * REGION_FREQUENCY;
        double scaledZ = blockZ * REGION_FREQUENCY;
        int centreX = Mth.floor(scaledX + 0.5);
        int centreZ = Mth.floor(scaledZ + 0.5);
        double nearest = Double.MAX_VALUE;
        int nearestX = centreX;
        int nearestZ = centreZ;
        for (int cellX = centreX - 1; cellX <= centreX + 1; cellX++) {
            for (int cellZ = centreZ - 1; cellZ <= centreZ + 1; cellZ++) {
                double pointX = cellX + signedUnit(cellX, cellZ, REGION_SALT, seed) * CELL_JITTER;
                double pointZ = cellZ + signedUnit(cellX, cellZ, REGION_SALT + 1, seed) * CELL_JITTER;
                double dx = pointX - scaledX;
                double dz = pointZ - scaledZ;
                double distance = dx * dx + dz * dz;
                if (distance < nearest) {
                    nearest = distance;
                    nearestX = cellX;
                    nearestZ = cellZ;
                }
            }
        }
        return new Cell(nearestX, nearestZ, unit(nearestX, nearestZ, REGION_SALT + 2, seed));
    }

    /** The block x coordinate of a cell's feature point, used as the centre of its climate gate. */
    static int featureBlockX(Cell cell, long seed) {
        return Mth.floor((cell.x() + signedUnit(cell.x(), cell.z(), REGION_SALT, seed) * CELL_JITTER)
                / REGION_FREQUENCY);
    }

    /** The block z coordinate of a cell's feature point, used as the centre of its climate gate. */
    static int featureBlockZ(Cell cell, long seed) {
        return Mth.floor((cell.z() + signedUnit(cell.x(), cell.z(), REGION_SALT + 1, seed) * CELL_JITTER)
                / REGION_FREQUENCY);
    }

    private static long cellKey(int cellX, int cellZ) {
        return ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
    }

    private static long columnKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    private static double signedUnit(int x, int z, int salt, long seed) {
        return unit(x, z, salt, seed) * 2.0 - 1.0;
    }

    private static double unit(int x, int z, int salt, long seed) {
        int seedHash = (int) (seed ^ (seed >>> 32));
        int hash = Mth.murmurHash3Mixer(x * 73856093 ^ z * 19349663 ^ salt ^ seedHash);
        return (hash >>> HASH_SHIFT) / HASH_RANGE;
    }

    private static @Nullable State state() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        State current = state;
        // A source can be queried while the overworld level is still being constructed; do not cache that
        // incomplete state, or every later query would compare against a null overworld source.
        if (current == null || current.server != server || current.overworldSource == null) {
            current = new State(server);
            state = current;
        }
        return current;
    }

    private static ResourceKey<Biome> thaumaturge(String path) {
        return ResourceKey.create(Registries.BIOME, TTIds.rl(path));
    }

    private static ResourceKey<Biome> vanilla(String path) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("minecraft", path));
    }

    private static TagKey<Biome> vanillaTag(String path) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("minecraft", path));
    }

    enum Region {
        DEFAULT,
        MAGICAL,
        TAINTED
    }

    /** One Voronoi cell: its integer lattice coordinates and its value in {@code [0, 1)}. */
    record Cell(int x, int z, double value) {}

    /** Cache key for a forest component: one biome sample. */
    record CellSample(int x, int z, int y) {}

    /** One surface column; its top quart is found from the depth, so the key does not carry a y. */
    record Column(int x, int z) {}

    /** A replacement target and the share of the cell value range its regions take. */
    enum Target {
        FOREST(FOREST_MAGICAL_WEIGHT, FOREST_TAINTED_WEIGHT),
        BEACH(0, BEACH_TAINTED_WEIGHT),
        LUSH_CAVES(CAVE_MAGICAL_WEIGHT, 0);

        final int magicalWeight;
        final int taintedWeight;

        Target(int magicalWeight, int taintedWeight) {
            this.magicalWeight = magicalWeight;
            this.taintedWeight = taintedWeight;
        }
    }

    private static final class State {
        final MinecraftServer server;
        final long seed;
        final @Nullable BiomeSource overworldSource;
        final @Nullable Holder<Biome> magicalForest;
        final @Nullable Holder<Biome> magicalForestCaves;
        final @Nullable Holder<Biome> taintedLands;
        final Map<Long, Boolean> temperateCells = new ConcurrentHashMap<>();
        final Map<Long, Integer> columnTops = new ConcurrentHashMap<>();
        final Map<Long, Boolean> convertibleColumns = new ConcurrentHashMap<>();
        final Map<Long, Boolean> magicalColumns = new ConcurrentHashMap<>();
        final Map<CellSample, Boolean> surfaceSamples = new ConcurrentHashMap<>();
        final Map<CellSample, Boolean> magicalComponents = new ConcurrentHashMap<>();
        final Map<CellSample, Boolean> forestComponents = new ConcurrentHashMap<>();

        State(MinecraftServer server) {
            this.server = server;
            var overworld = server.overworld();
            this.seed = overworld == null ? 0L : overworld.getSeed();
            this.overworldSource = overworld == null
                    ? null
                    : overworld.getChunkSource().getGenerator().getBiomeSource();
            Registry<Biome> biomes = server.registryAccess().registryOrThrow(Registries.BIOME);
            this.magicalForest = ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST.get()
                    ? biomes.getHolder(MAGICAL_FOREST).orElse(null)
                    : null;
            this.magicalForestCaves = ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST_CAVES.get()
                    ? biomes.getHolder(MAGICAL_FOREST_CAVES).orElse(null)
                    : null;
            this.taintedLands = ThaumaturgeCommonConfig.GENERATE_TAINTED_LANDS.get()
                    ? biomes.getHolder(TAINTED_LANDS).orElse(null)
                    : null;
        }
    }
}
