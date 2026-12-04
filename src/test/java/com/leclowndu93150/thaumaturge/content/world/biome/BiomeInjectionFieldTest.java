package com.leclowndu93150.thaumaturge.content.world.biome;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import org.junit.jupiter.api.Test;

/**
 * The injected biomes use the 1.21.1 reference's Lithostitched region field: 500-block cells and one value per cell.
 * These assertions measure the cell size, the share of each region and the climate niche that decides whether a
 * magical cell converts, which is what a player sees as a biome.
 */
class BiomeInjectionFieldTest {
    private static final int SAMPLES = 512;
    private static final long SEED = 0x5EED_1234_ABCDL;

    @Test
    void regionValuesStayNormalisedAndVary() {
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (int z = -SAMPLES; z < SAMPLES; z += 3) {
            for (int x = -SAMPLES; x < SAMPLES; x += 3) {
                double value = BiomeInjection.regionValue(x, z, SEED);
                min = Math.min(min, value);
                max = Math.max(max, value);
            }
        }
        assertTrue(min >= 0.0 && max < 1.0, "region value outside [0, 1): " + min + " .. " + max);
        assertTrue(max - min > 0.8, "region value is too flat to divide into regions: " + min + " .. " + max);
    }

    @Test
    void cellsAreAboutFiveHundredBlocksAcross() {
        // Sampling in quart coordinates, as the biome source does: 500 blocks is 125 quart samples.
        double runTotal = 0.0;
        int runCount = 0;
        for (int z = 0; z < SAMPLES; z++) {
            BiomeInjection.Region previous = null;
            int run = 0;
            for (int x = 0; x < SAMPLES; x++) {
                BiomeInjection.Region region =
                        BiomeInjection.regionFor(BiomeInjection.Target.FOREST, x * 4, z * 4, SEED);
                if (region == previous) {
                    run++;
                } else {
                    if (previous != null) {
                        runTotal += run;
                        runCount++;
                    }
                    previous = region;
                    run = 1;
                }
            }
            runTotal += run;
            runCount++;
        }
        double meanRun = runTotal / runCount;
        // A 500-block cell is 125 quart samples across; Voronoi boundaries shorten a row's average run somewhat.
        assertTrue(meanRun >= 70.0, "biome regions average only " + meanRun + " quart samples across");
    }

    @Test
    void cellBoundariesAreFiveHundredBlocksApart() {
        // The reference's fast_noise config uses frequency 0.002 in block coordinates, so cell boundaries are 500
        // blocks apart. Measure the distance between value changes along a long line, not a single sample.
        int changes = 0;
        double previous = BiomeInjection.regionValue(0, 0, SEED);
        for (int x = 1; x <= 50_000; x++) {
            double value = BiomeInjection.regionValue(x, 0, SEED);
            if (value != previous) {
                changes++;
                previous = value;
            }
        }
        assertTrue(changes > 75 && changes < 125, "cells changed " + changes + " times in 50,000 blocks");
        double meanSpan = 50_000.0 / Math.max(1, changes);
        assertTrue(meanSpan > 400.0 && meanSpan < 600.0, "mean cell span " + meanSpan + " blocks");
    }

    @Test
    void magicalSurfaceCellsAreAFewPercentOfTheWorld() {
        // A whole-cell conversion covers the cell's land, not just its forest, so the surface weight is scaled down
        // from the reference's 60 to keep magical forest an uncommon biome instead of replacing most forests.
        int magical = 0;
        int tainted = 0;
        int total = 0;
        for (int z = -200_000; z <= 200_000; z += 500) {
            for (int x = -200_000; x <= 200_000; x += 500) {
                switch (BiomeInjection.regionFor(BiomeInjection.Target.FOREST, x, z, SEED)) {
                    case MAGICAL -> magical++;
                    case TAINTED -> tainted++;
                    case DEFAULT -> {}
                }
                total++;
            }
        }
        double magicalShare = magical / (double) total;
        double taintedShare = tainted / (double) total;
        // 10/115 = 0.087 for magical surface cells, 5/115 = 0.043 for tainted forests.
        assertTrue(magicalShare > 0.075 && magicalShare < 0.100, "magical share " + magicalShare);
        assertTrue(taintedShare > 0.035 && taintedShare < 0.052, "tainted share " + taintedShare);
        assertTrue(taintedShare < magicalShare, "tainted lands must stay rarer than magical forest");
    }

    @Test
    void beachAndCavesKeepTheReferenceShares() {
        int beachTainted = 0;
        int beachMagical = 0;
        int cavesMagical = 0;
        int cavesTainted = 0;
        for (int i = 0; i < 100_000; i++) {
            int x = (i % 317) * 1_000;
            int z = (i / 317) * 1_000;
            if (BiomeInjection.regionFor(BiomeInjection.Target.BEACH, x, z, SEED)
                    == BiomeInjection.Region.TAINTED) {
                beachTainted++;
            }
            if (BiomeInjection.regionFor(BiomeInjection.Target.BEACH, x, z, SEED)
                    == BiomeInjection.Region.MAGICAL) {
                beachMagical++;
            }
            if (BiomeInjection.regionFor(BiomeInjection.Target.LUSH_CAVES, x, z, SEED)
                    == BiomeInjection.Region.MAGICAL) {
                cavesMagical++;
            }
            if (BiomeInjection.regionFor(BiomeInjection.Target.LUSH_CAVES, x, z, SEED)
                    == BiomeInjection.Region.TAINTED) {
                cavesTainted++;
            }
        }
        assertEquals(0, beachMagical, "the magical region does not include beaches");
        assertEquals(0, cavesTainted, "the tainted region does not include lush caves");
        // 10/110 = 0.091 for beaches, 60/160 = 0.375 for lush caves.
        assertTrue(beachTainted > 6_000 && beachTainted < 12_000, "beach tainted samples " + beachTainted);
        assertTrue(cavesMagical > 30_000 && cavesMagical < 45_000, "cave magical samples " + cavesMagical);
    }

    @Test
    void regionsStayNestedAsInTheReference() {
        // One region value drives every target. A cell that is magical for forests must also be magical for lush
        // caves, and a cell that is tainted for forests must also be tainted for beaches: the narrower bands are
        // contained in the wider ones, so two targets can never disagree about a cell's family.
        for (int z = -100_000; z <= 100_000; z += 1_000) {
            for (int x = -100_000; x <= 100_000; x += 1_000) {
                BiomeInjection.Region forest = BiomeInjection.regionFor(BiomeInjection.Target.FOREST, x, z, SEED);
                BiomeInjection.Region beach = BiomeInjection.regionFor(BiomeInjection.Target.BEACH, x, z, SEED);
                BiomeInjection.Region caves =
                        BiomeInjection.regionFor(BiomeInjection.Target.LUSH_CAVES, x, z, SEED);
                if (forest == BiomeInjection.Region.MAGICAL) {
                    assertEquals(
                            BiomeInjection.Region.MAGICAL,
                            caves,
                            "forest magical but caves not magical at " + x + "," + z);
                }
                if (forest == BiomeInjection.Region.TAINTED) {
                    assertEquals(
                            BiomeInjection.Region.TAINTED,
                            beach,
                            "forest tainted but beach not tainted at " + x + "," + z);
                }
            }
        }
    }

    @Test
    void temperateInlandCellCentresAreConvertible() {
        // Temperature 0.2, humidity 0.0, continentalness 0.2: the niche vanilla forests occupy.
        assertTrue(BiomeInjection.isTemperateCellCentre(point(0.2F, 0.0F, 0.2F, 0.0F)));
    }

    @Test
    void theCellCentreBoundariesThemselvesAreIncluded() {
        assertTrue(BiomeInjection.isTemperateCellCentre(point(-0.15F, -0.35F, 0.03F, 0.0F)));
    }

    @Test
    void desertsAreNotTemperateCellCentres() {
        assertFalse(BiomeInjection.isTemperateCellCentre(point(0.2F, -0.6F, 0.2F, 0.0F)));
    }

    @Test
    void oceansCoastsAndNearInlandAreNotCellCentres() {
        // A magical cell has to be centred well inland, so its patch always surrounds the feature point with land
        // instead of being a coastal strip or a lone island.
        assertFalse(BiomeInjection.isTemperateCellCentre(point(0.2F, 0.0F, -0.5F, 0.0F)));
        assertFalse(BiomeInjection.isTemperateCellCentre(point(0.2F, 0.0F, -0.15F, 0.0F)));
        assertFalse(BiomeInjection.isTemperateCellCentre(point(0.2F, 0.0F, 0.0F, 0.0F)));
        assertTrue(BiomeInjection.isTemperateCellCentre(point(0.2F, 0.0F, 0.1F, 0.0F)));
    }

    @Test
    void frozenAndHotBiomesAreNotTemperateCellCentres() {
        assertFalse(BiomeInjection.isTemperateCellCentre(point(-0.6F, 0.0F, 0.2F, 0.0F)));
        assertFalse(BiomeInjection.isTemperateCellCentre(point(0.7F, 0.0F, 0.2F, 0.0F)));
    }

    @Test
    void undergroundIsNotSurfaceLand() {
        // Only the surface shell converts, at every climate: a cave sample is never magical forest.
        assertTrue(BiomeInjection.isSurface(point(0.2F, 0.0F, 0.2F, 0.0F)));
        assertTrue(BiomeInjection.isSurface(point(0.2F, 0.0F, 0.2F, -0.15F)));
        assertFalse(BiomeInjection.isSurface(point(0.2F, 0.0F, 0.2F, 0.5F)));
        assertFalse(BiomeInjection.isSurface(point(0.2F, 0.0F, 0.2F, 0.35F)));
        // Air far above the terrain is not the surface either: without this bound a peak sample counted the air
        // above a valley as convertible neighbours, which is how a four-block magical dot appeared on peaks.
        assertFalse(BiomeInjection.isSurface(point(0.2F, 0.0F, 0.2F, -0.5F)));
        assertFalse(BiomeInjection.isSurface(point(0.2F, 0.0F, 0.2F, 0.4F)));
    }

    @Test
    void aTwoColumnPeakClusterIsBelowTheMagicalComponentMinimum() {
        // A peak cluster is a few columns whose tops share one quart y; because the component is built from columns,
        // it cannot borrow the valley's area and the cluster never converts.
        Set<BiomeInjection.Column> land = new HashSet<>();
        land.add(new BiomeInjection.Column(0, 0));
        land.add(new BiomeInjection.Column(0, 1));
        land.add(new BiomeInjection.Column(1, 1));
        assertFalse(columnComponent(land, 0, 0, 512));
    }

    @Test
    void aTwentyThreeColumnSquareIsALargeComponent() {
        Set<BiomeInjection.Column> land = new HashSet<>();
        for (int x = 0; x < 23; x++) {
            for (int z = 0; z < 23; z++) {
                land.add(new BiomeInjection.Column(x, z));
            }
        }
        assertTrue(columnComponent(land, 0, 0, 512));
    }

    @Test
    void aOneWideColumnBridgeDoesNotSaveASmallIsland() {
        Set<BiomeInjection.Column> land = new HashSet<>();
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                land.add(new BiomeInjection.Column(x, z));
            }
        }
        for (int x = 2; x <= 30; x++) {
            land.add(new BiomeInjection.Column(x, 0));
        }
        for (int x = 30; x < 53; x++) {
            for (int z = -11; z <= 11; z++) {
                land.add(new BiomeInjection.Column(x, z));
            }
        }
        assertFalse(columnComponent(land, 0, 0, 512), "an islet propped up by a one-wide bridge stays below the minimum");
        assertTrue(columnComponent(land, 40, 0, 512), "the mainland is large");
    }

    private static boolean columnComponent(Set<BiomeInjection.Column> land, int x, int z, int threshold) {
        Set<BiomeInjection.Column> seen = new HashSet<>();
        return BiomeInjection.scanColumnComponent(
                new BiomeInjection.Column(x, z), threshold, column -> supportedColumns(land, column), seen);
    }

    /** Land plus the 3-of-4 same-cell neighbour rule, on a column grid. */
    private static boolean supportedColumns(Set<BiomeInjection.Column> land, BiomeInjection.Column column) {
        if (!land.contains(column)) {
            return false;
        }
        int neighbours = 0;
        for (int direction = 0; direction < 4; direction++) {
            int nx = direction == 0 ? column.x() + 1 : direction == 1 ? column.x() - 1 : column.x();
            int nz = direction == 2 ? column.z() + 1 : direction == 3 ? column.z() - 1 : column.z();
            if (land.contains(new BiomeInjection.Column(nx, nz))) {
                neighbours++;
            }
        }
        return neighbours >= 3;
    }

    @Test
    void aSingleForestSampleIsNotALargeComponent() {
        BiomeInjection.Cell cell = BiomeInjection.cellAt(0, 0, SEED);
        int featureX = BiomeInjection.featureBlockX(cell, SEED) >> 2;
        int featureZ = BiomeInjection.featureBlockZ(cell, SEED) >> 2;
        BiomeSource speck = predicateSource((x, z) -> x == featureX && z == featureZ);
        assertFalse(BiomeInjection.forestComponentIsLarge(speck, null, featureX, 0, featureZ));
    }

    @Test
    void aTwoSampleForestIslandIsNotALargeComponent() {
        BiomeInjection.Cell cell = BiomeInjection.cellAt(0, 0, SEED);
        int featureX = BiomeInjection.featureBlockX(cell, SEED) >> 2;
        int featureZ = BiomeInjection.featureBlockZ(cell, SEED) >> 2;
        BiomeSource island = predicateSource(
                (x, z) -> x >= featureX && x <= featureX + 1 && z >= featureZ && z <= featureZ + 1);
        assertFalse(BiomeInjection.forestComponentIsLarge(island, null, featureX, 0, featureZ));
    }

    @Test
    void aSixteenSampleForestIsALargeComponent() {
        BiomeInjection.Cell cell = BiomeInjection.cellAt(0, 0, SEED);
        int featureX = BiomeInjection.featureBlockX(cell, SEED) >> 2;
        int featureZ = BiomeInjection.featureBlockZ(cell, SEED) >> 2;
        BiomeSource forest = predicateSource(
                (x, z) -> x >= featureX && x < featureX + 4 && z >= featureZ && z < featureZ + 4);
        assertTrue(BiomeInjection.forestComponentIsLarge(forest, null, featureX, 0, featureZ));
    }

    @Test
    void componentCacheStoresEveryVisitedSample() {
        Set<BiomeInjection.CellSample> seen = new HashSet<>();
        seen.add(new BiomeInjection.CellSample(1, 2, 3));
        seen.add(new BiomeInjection.CellSample(2, 2, 3));
        seen.add(new BiomeInjection.CellSample(3, 2, 3));
        Map<BiomeInjection.CellSample, Boolean> cache = new HashMap<>();

        BiomeInjection.fillComponentCache(cache, new BiomeInjection.ComponentScan(true, seen), 100);

        assertEquals(3, cache.size());
        assertTrue(cache.values().stream().allMatch(Boolean::booleanValue));
    }

    @Test
    void componentCacheClearsWhenOverItsBound() {
        Set<BiomeInjection.CellSample> seen = new HashSet<>();
        seen.add(new BiomeInjection.CellSample(1, 2, 3));
        seen.add(new BiomeInjection.CellSample(2, 2, 3));
        Map<BiomeInjection.CellSample, Boolean> cache = new HashMap<>();

        BiomeInjection.fillComponentCache(cache, new BiomeInjection.ComponentScan(false, seen), 1);

        assertTrue(cache.isEmpty());
    }

    private static Climate.TargetPoint point(float temperature, float humidity, float continentalness, float depth) {
        return new Climate.TargetPoint(
                Climate.quantizeCoord(temperature),
                Climate.quantizeCoord(humidity),
                Climate.quantizeCoord(continentalness),
                Climate.quantizeCoord(0.0F),
                Climate.quantizeCoord(depth),
                Climate.quantizeCoord(0.0F));
    }

    @Test
    void aSmallIslandIsBelowTheMagicalComponentMinimum() {
        assertFalse(component(square(0, 0, 3), 0, 0, 32));
    }

    @Test
    void aLargeComponentMeetsTheMagicalComponentMinimum() {
        assertTrue(component(square(0, 0, 10), 0, 0, 32));
    }

    @Test
    void aOneWideLandBridgeDoesNotSaveASmallIsland() {
        // The islet has three land neighbours thanks to the bridge, so a 3-of-4 test alone would keep it; the bridge
        // samples have only two land neighbours and do not convert, so the islet is its own small component.
        Set<BiomeInjection.CellSample> land = new HashSet<>();
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                land.add(new BiomeInjection.CellSample(x, z, 0));
            }
        }
        for (int x = 2; x <= 30; x++) {
            land.add(new BiomeInjection.CellSample(x, 0, 0));
        }
        for (int x = 30; x < 42; x++) {
            for (int z = -6; z <= 6; z++) {
                land.add(new BiomeInjection.CellSample(x, z, 0));
            }
        }
        assertFalse(component(land, 0, 0, 32), "an islet propped up by a one-wide bridge stays below the minimum");
        assertTrue(component(land, 36, 0, 32), "the mainland is large");
    }

    private static boolean component(Set<BiomeInjection.CellSample> land, int x, int z, int threshold) {
        Set<BiomeInjection.CellSample> seen = new HashSet<>();
        return BiomeInjection.scanConnectedComponent(
                new BiomeInjection.CellSample(x, z, 0), threshold, sample -> supported(land, sample), seen);
    }

    /** Land plus the 3-of-4 same-cell neighbour rule, on a plain grid. */
    private static boolean supported(Set<BiomeInjection.CellSample> land, BiomeInjection.CellSample sample) {
        if (!land.contains(sample)) {
            return false;
        }
        int neighbours = 0;
        for (int direction = 0; direction < 4; direction++) {
            int nx = direction == 0 ? sample.x() + 1 : direction == 1 ? sample.x() - 1 : sample.x();
            int nz = direction == 2 ? sample.z() + 1 : direction == 3 ? sample.z() - 1 : sample.z();
            if (land.contains(new BiomeInjection.CellSample(nx, nz, sample.y()))) {
                neighbours++;
            }
        }
        return neighbours >= 3;
    }

    private static Set<BiomeInjection.CellSample> square(int x, int z, int size) {
        Set<BiomeInjection.CellSample> land = new HashSet<>();
        for (int dx = 0; dx < size; dx++) {
            for (int dz = 0; dz < size; dz++) {
                land.add(new BiomeInjection.CellSample(x + dx, z + dz, 0));
            }
        }
        return land;
    }

    /** A source that reports forest exactly where the predicate says so. */
    private static BiomeSource predicateSource(java.util.function.BiPredicate<Integer, Integer> forest) {
        return new BiomeSource() {
            @Override
            public java.util.stream.Stream<Holder<Biome>> collectPossibleBiomes() {
                return java.util.stream.Stream.of(FOREST_HOLDER, PLAINS_HOLDER);
            }

            @Override
            public com.mojang.serialization.Codec<? extends BiomeSource> codec() {
                return null;
            }

            @Override
            public Holder<Biome> getNoiseBiome(
                    int x, int y, int z, net.minecraft.world.level.biome.Climate.Sampler sampler) {
                return forest.test(x, z) ? FOREST_HOLDER : PLAINS_HOLDER;
            }
        };
    }

    private static final HolderOwner<Biome> OWNER = new HolderOwner<>() {};
    private static final Holder<Biome> FOREST_HOLDER = Holder.Reference.createStandAlone(
            OWNER, ResourceKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace("forest")));
    private static final Holder<Biome> PLAINS_HOLDER = Holder.Reference.createStandAlone(
            OWNER, ResourceKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace("plains")));
}
