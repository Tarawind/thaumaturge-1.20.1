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
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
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
 * the registered regions divide that value range by weight. The default overworld region has weight 100, magical
 * forest 60 and tainted lands 10, so a forest cell is magical in 60/170 of the range and tainted in 10/170, while a
 * beach cell (the magical region does not cover beaches) is tainted in 10/110. Magical forest caves use the same
 * magical-forest region as the surface, so a lush-caves cell is magical in 60/160 of the range. This class reproduces
 * that mapping rather than using an arbitrary threshold: the region size and the share of each replacement are those
 * of the reference. A replacement changes the whole target biome in the cell, which is why a ring is many hundreds of
 * blocks across rather than a speckled patch.
 *
 * <p>Only cells that actually contain a forest are converted. A converted sample needs a converted forest neighbour
 * and must belong to a connected forest component of at least 16 samples. That keeps
 * vanilla's single-cell forest specks (which climate boundaries produce), small islands and boundary tips from
 * turning into one-block magical-forest dots, while a real forest inside a qualifying cell still converts as one
 * contiguous patch.
 */
public final class BiomeInjection {
    private static final ResourceKey<Biome> MAGICAL_FOREST = thaumaturge("magical_forest");
    private static final ResourceKey<Biome> MAGICAL_FOREST_CAVES = thaumaturge("magical_forest_caves");
    private static final ResourceKey<Biome> TAINTED_LANDS = thaumaturge("tainted_lands");
    private static final ResourceKey<Biome> FOREST = vanilla("forest");
    private static final ResourceKey<Biome> FLOWER_FOREST = vanilla("flower_forest");
    private static final ResourceKey<Biome> BEACH = vanilla("beach");
    private static final ResourceKey<Biome> LUSH_CAVES = vanilla("lush_caves");

    /** Lithostitched's overworld region noise: one 500-block Voronoi cell per unit at this frequency. */
    private static final double REGION_FREQUENCY = 0.002;

    /** FastNoiseLite's two-dimensional cellular jitter at the reference's jitter value of 1. */
    private static final double CELL_JITTER = 0.43701595;

    /** Salt from {@code lithostitched:region/overworld} in the 1.21.1 reference. */
    private static final int REGION_SALT = 304658814;

    /** Region weights from {@code data/thaumaturge/lithostitched/region/*.json} in the reference. */
    private static final int DEFAULT_WEIGHT = 100;

    private static final int MAGICAL_WEIGHT = 60;
    private static final int TAINTED_WEIGHT = 10;

    private static final int HASH_SHIFT = 8;
    private static final double HASH_RANGE = 1 << 24;

    /**
     * Offsets, in blocks, of the coarse grid sampled inside one Voronoi cell to decide whether the cell contains a
     * real forest. A cell is 500 blocks across; this 9x9 grid spans 640 blocks around the feature point, so a forest
     * in a corner of the cell is still sampled, while points that fall over a boundary are discarded. The decision is
     * made once per cell and then applies to every forest sample in it, so a threshold can no longer flip from one
     * 4-block sample to the next and leave single-sample specks or fringes.
     */
    private static final int[] CELL_SAMPLE_OFFSETS = {-320, -240, -160, -80, 0, 80, 160, 240, 320};

    /** At least this many sampled points must fall inside the cell before its forest coverage is trusted. */
    private static final int CELL_MIN_SAMPLES = 8;

    /** A cell needs at least a quarter of its sampled area forested (and at least three points) to be converted. */
    private static final int CELL_FOREST_MIN = 3;

    private static final int CELL_FOREST_DIVISOR = 4;

    /** Set while the vanilla source is sampled for coverage or connectivity; stops the replacement recursing. */
    private static final ThreadLocal<Boolean> RAW_SAMPLE = ThreadLocal.withInitial(() -> false);

    /**
     * Upper bound on the per-server coverage cache. One entry is one cell at one biome height; a long-running server
     * exploring a large world would otherwise keep every visited cell forever. Clearing is safe: the next query
     * recomputes the same answer from the vanilla source.
     */
    private static final int CELL_CACHE_LIMIT = 4096;

    /** Upper bound on the raw forest-sample cache used by connectivity and component checks. */
    private static final int FOREST_CACHE_LIMIT = 65_536;

    /** Upper bound on the connected-component cache for forest samples. */
    private static final int COMPONENT_CACHE_LIMIT = 131_072;

    /** A forest component smaller than this is a tiny island and is not converted. */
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
     * cell. {@code source} and {@code sampler} are used to test the untouched vanilla forest around the sample (cell
     * coverage and neighbour connectivity); they must be the source and sampler this sample came from.
     */
    public static @Nullable Holder<Biome> replace(
            Holder<Biome> original, int x, int y, int z, Climate.Sampler sampler, BiomeSource source) {
        if (RAW_SAMPLE.get()) {
            return null;
        }
        ResourceKey<Biome> key = original.unwrapKey().orElse(null);
        // Most samples are plains, oceans, deserts and so on. Reject them before computing a 500-block Voronoi cell;
        // only the four replacement targets need one.
        if (!isReplacementTarget(key)) {
            return null;
        }
        State current = state();
        if (current == null) {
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
        Cell cell = cellAt(blockX, blockZ, current.seed);
        Region region = regionFor(Target.FOREST, cell);
        Holder<Biome> target = switch (region) {
            case MAGICAL -> current.magicalForest;
            case TAINTED -> current.taintedLands;
            case DEFAULT -> null;
        };
        if (target == null || !cellHasForest(current, cell, source, sampler, y)) {
            return null;
        }
        if (!forestComponentAt(current, source, sampler, x, y, z)
                || !connectsToConvertedForest(current, cell, region, source, sampler, x, y, z)) {
            return null;
        }
        return target;
    }

    static boolean isReplacementTarget(ResourceKey<Biome> key) {
        return key != null
                && (key.equals(LUSH_CAVES)
                        || key.equals(BEACH)
                        || key.equals(FOREST)
                        || key.equals(FLOWER_FOREST));
    }

    /**
     * Whether the Voronoi cell contains enough vanilla forest to be worth converting. The answer is cached for the
     * cell and height, so every forest sample at that height gets the same answer. A lone vanilla forest cell (4x4
     * blocks) or a narrow strip therefore stays vanilla, and converting a forest cannot stop and start between
     * neighbouring samples and leave a speck of magical forest in the middle of a vanilla forest. Height is part of
     * the key because a cell can hold a forest at the surface and a cave biome below it; sharing one answer would make
     * the result depend on which height happened to be sampled first.
     */
    private static boolean cellHasForest(
            State current, Cell cell, BiomeSource source, Climate.Sampler sampler, int quartY) {
        CellSample key = new CellSample(cell.x(), cell.z(), quartY);
        Boolean cached = current.cellForest.get(key);
        if (cached != null) {
            return cached;
        }
        boolean forest = sampleCellForest(cell, current.seed, quartY, source, sampler);
        Boolean raced = current.cellForest.putIfAbsent(key, forest);
        if (current.cellForest.size() > CELL_CACHE_LIMIT) {
            current.cellForest.clear();
        }
        return raced != null ? raced : forest;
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
     * samples. That removes 1-, 2- and 3-sample islands, so a converted magical patch is never an 8x8 or 12x12
     * splotch. The search stops at the threshold, and every visited sample caches the result.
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
                    if (!isForest(source.getNoiseBiome(nx, quartY, nz, sampler))) {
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
     * Whether this forest sample has a vanilla-forest 4-neighbour in the same cell or a neighbouring cell of the same
     * region whose coverage passes. That neighbour is itself converted (same cell gate and region), so one neighbour
     * is enough to guarantee that every converted forest sample belongs to a connected patch. A lone 4x4 forest speck
     * has no forest neighbour and is rejected, which is what produced the one-block dots in 1.1.23.
     */
    private static boolean connectsToConvertedForest(
            State current,
            Cell cell,
            Region region,
            BiomeSource source,
            Climate.Sampler sampler,
            int x,
            int y,
            int z) {
        boolean previous = RAW_SAMPLE.get();
        RAW_SAMPLE.set(true);
        try {
            for (int direction = 0; direction < 4; direction++) {
                int neighbourX = direction == 0 ? x + 1 : direction == 1 ? x - 1 : x;
                int neighbourZ = direction == 2 ? z + 1 : direction == 3 ? z - 1 : z;
                if (!forestAt(current, source, sampler, neighbourX, y, neighbourZ)) {
                    continue;
                }
                Cell neighbourCell = cellAt(neighbourX * 4, neighbourZ * 4, current.seed);
                if (neighbourCell.equals(cell)
                        || regionFor(Target.FOREST, neighbourCell) == region
                                && cellHasForest(current, neighbourCell, source, sampler, y)) {
                    return true;
                }
            }
            return false;
        } finally {
            RAW_SAMPLE.set(previous);
        }
    }

    /** Cached raw forest test for a neighbouring sample; the same sample is asked about from four directions. */
    private static boolean forestAt(
            State current, BiomeSource source, Climate.Sampler sampler, int x, int y, int z) {
        CellSample key = new CellSample(x, z, y);
        Boolean cached = current.forestSamples.get(key);
        if (cached != null) {
            return cached;
        }
        boolean forest = isForest(source.getNoiseBiome(x, y, z, sampler));
        Boolean raced = current.forestSamples.putIfAbsent(key, forest);
        if (current.forestSamples.size() > FOREST_CACHE_LIMIT) {
            current.forestSamples.clear();
        }
        return raced != null ? raced : forest;
    }

    /** Samples a coarse grid inside one cell and reports whether enough of it is vanilla forest. */
    static boolean sampleCellForest(
            Cell cell, long seed, int quartY, BiomeSource source, Climate.Sampler sampler) {
        int featureX = featureBlockX(cell, seed);
        int featureZ = featureBlockZ(cell, seed);
        int inside = 0;
        int forest = 0;
        boolean previous = RAW_SAMPLE.get();
        RAW_SAMPLE.set(true);
        try {
            for (int offsetX : CELL_SAMPLE_OFFSETS) {
                for (int offsetZ : CELL_SAMPLE_OFFSETS) {
                    int blockX = featureX + offsetX;
                    int blockZ = featureZ + offsetZ;
                    if (!cellAt(blockX, blockZ, seed).equals(cell)) {
                        continue;
                    }
                    inside++;
                    if (isForest(source.getNoiseBiome(
                            QuartPos.fromBlock(blockX), quartY, QuartPos.fromBlock(blockZ), sampler))) {
                        forest++;
                    }
                }
            }
        } finally {
            RAW_SAMPLE.set(previous);
        }
        return inside >= CELL_MIN_SAMPLES
                && forest >= CELL_FOREST_MIN
                && forest * CELL_FOREST_DIVISOR >= inside;
    }

    private static boolean isForest(Holder<Biome> biome) {
        ResourceKey<Biome> key = biome.unwrapKey().orElse(null);
        return key != null && (key.equals(FOREST) || key.equals(FLOWER_FOREST));
    }

    /**
     * The region a target biome selects for one block position. The same cell value is used for every target, as in
     * Lithostitched; the weights differ because a region only participates for the biomes in its {@code biomes} list.
     */
    static Region regionFor(Target target, int blockX, int blockZ, long seed) {
        return regionFor(target, cellAt(blockX, blockZ, seed));
    }

    static Region regionFor(Target target, Cell cell) {
        int magicalWeight = target.magical ? MAGICAL_WEIGHT : 0;
        int taintedWeight = target.tainted ? TAINTED_WEIGHT : 0;
        int totalWeight = DEFAULT_WEIGHT + magicalWeight + taintedWeight;
        int bucket = (int) (cell.value() * totalWeight) + 1;
        if (bucket > DEFAULT_WEIGHT + magicalWeight) {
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

    /** The block x coordinate of a cell's feature point, used as the centre of its coverage grid. */
    static int featureBlockX(Cell cell, long seed) {
        return Mth.floor((cell.x() + signedUnit(cell.x(), cell.z(), REGION_SALT, seed) * CELL_JITTER)
                / REGION_FREQUENCY);
    }

    /** The block z coordinate of a cell's feature point, used as the centre of its coverage grid. */
    static int featureBlockZ(Cell cell, long seed) {
        return Mth.floor((cell.z() + signedUnit(cell.x(), cell.z(), REGION_SALT + 1, seed) * CELL_JITTER)
                / REGION_FREQUENCY);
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

    enum Region {
        DEFAULT,
        MAGICAL,
        TAINTED
    }

    /** One Voronoi cell: its integer lattice coordinates and its value in {@code [0, 1)}. */
    record Cell(int x, int z, double value) {}

    /** Cache key for the forest-coverage answer: a cell at one biome height. */
    record CellSample(int x, int z, int y) {}

    enum Target {
        FOREST(true, true),
        BEACH(false, true),
        LUSH_CAVES(true, false);

        final boolean magical;
        final boolean tainted;

        Target(boolean magical, boolean tainted) {
            this.magical = magical;
            this.tainted = tainted;
        }
    }

    private static final class State {
        final MinecraftServer server;
        final long seed;
        final @Nullable BiomeSource overworldSource;
        final @Nullable Holder<Biome> magicalForest;
        final @Nullable Holder<Biome> magicalForestCaves;
        final @Nullable Holder<Biome> taintedLands;
        final Map<CellSample, Boolean> cellForest = new ConcurrentHashMap<>();
        final Map<CellSample, Boolean> forestSamples = new ConcurrentHashMap<>();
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
