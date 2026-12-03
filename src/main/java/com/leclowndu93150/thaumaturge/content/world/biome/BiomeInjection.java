package com.leclowndu93150.thaumaturge.content.world.biome;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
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
     * A replacement for a sampled vanilla biome, or {@code null} to keep the original. {@code x} and {@code z} are
     * biome coordinates (block coordinates divided by four), exactly as the biome source receives them. The reference
     * region function is sampled in block coordinates, so they are scaled back up before choosing the cell.
     */
    public static @Nullable Holder<Biome> replace(Holder<Biome> original, int x, int z) {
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
            if (current.magicalForestCaves != null
                    && regionFor(Target.LUSH_CAVES, blockX, blockZ, current.seed) == Region.MAGICAL) {
                return current.magicalForestCaves;
            }
            return null;
        }
        if (key.equals(BEACH)) {
            if (current.taintedLands != null
                    && regionFor(Target.BEACH, blockX, blockZ, current.seed) == Region.TAINTED) {
                return current.taintedLands;
            }
            return null;
        }
        if (!key.equals(FOREST) && !key.equals(FLOWER_FOREST)) {
            return null;
        }
        return switch (regionFor(Target.FOREST, blockX, blockZ, current.seed)) {
            case MAGICAL -> current.magicalForest;
            case TAINTED -> current.taintedLands;
            case DEFAULT -> null;
        };
    }

    /**
     * The region a target biome selects for one block position. The same cell value is used for every target, as in
     * Lithostitched; the weights differ because a region only participates for the biomes in its {@code biomes} list.
     */
    static Region regionFor(Target target, int blockX, int blockZ, long seed) {
        int magicalWeight = target.magical ? MAGICAL_WEIGHT : 0;
        int taintedWeight = target.tainted ? TAINTED_WEIGHT : 0;
        int totalWeight = DEFAULT_WEIGHT + magicalWeight + taintedWeight;
        int bucket = (int) (regionValue(blockX, blockZ, seed) * totalWeight) + 1;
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
        return unit(nearestX, nearestZ, REGION_SALT + 2, seed);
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
