package com.leclowndu93150.thaumaturge.content.manabean;

import com.leclowndu93150.thaumaturge.data.worldgen.biome.TTBiomes;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ManaPodFeature extends Feature<NoneFeatureConfiguration> {
    private static final int SURFACE_BELOW = 24;
    private static final int SURFACE_ABOVE = 8;
    private static final int CAVE_BELOW = 8;
    private static final int CAVE_ABOVE = 8;
    private static final int CAVE_SCAN_RADIUS = 2;
    private static final int CHUNK_WIDTH = 16;
    private static final int CHUNK_MASK = CHUNK_WIDTH - 1;
    private static final int MAX_PODS_PER_PATCH = 5;
    private static final int YOUNGEST_START_STAGE = 2;
    private static final int OLDEST_START_STAGE = BlockEntityManaPod.MAX_AGE;

    public ManaPodFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean cave = level.getBiome(origin).is(TTBiomes.MAGICAL_FOREST_CAVES);
        // The surface feature runs once per chunk and covers all of it; the cave feature still runs several times
        // per chunk, so it only searches a small box around its own origin.
        int reach = cave ? CAVE_SCAN_RADIUS : CHUNK_MASK;
        int chunkX = origin.getX() & ~CHUNK_MASK;
        int chunkZ = origin.getZ() & ~CHUNK_MASK;
        int minX = Math.max(chunkX, origin.getX() - reach);
        int maxX = Math.min(chunkX + CHUNK_MASK, origin.getX() + reach);
        int minZ = Math.max(chunkZ, origin.getZ() - reach);
        int maxZ = Math.min(chunkZ + CHUNK_MASK, origin.getZ() + reach);
        int below = cave ? CAVE_BELOW : SURFACE_BELOW;
        int above = cave ? CAVE_ABOVE : SURFACE_ABOVE;

        // Pods belong under a log that overhangs open air, and only some trees offer such a spot. Sampling a few
        // columns misses them almost every time, so walk the area once and keep the highest hanging spot per column.
        List<BlockPos> sites = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                int anchor = cave
                        ? origin.getY()
                        : level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
                int bottom = Math.max(level.getMinBuildHeight() + 1, anchor - below);
                int top = Math.min(level.getMaxBuildHeight() - 1, anchor + above);
                for (int y = top; y >= bottom; y--) {
                    cursor.set(x, y, z);
                    if (hangsOverAir(level, cursor) && BlockManaPod.canGrowAt(level, cursor)) {
                        sites.add(cursor.immutable());
                        break;
                    }
                }
            }
        }
        if (sites.isEmpty()) {
            return false;
        }

        int wanted = cave ? 1 : Math.min(MAX_PODS_PER_PATCH, sites.size());
        for (int placed = 0; placed < wanted && !sites.isEmpty(); placed++) {
            hangPod(level, random, sites.remove(random.nextInt(sites.size())));
        }
        return true;
    }

    private static void hangPod(WorldGenLevel level, RandomSource random, BlockPos site) {
        int stage = random.nextIntBetweenInclusive(YOUNGEST_START_STAGE, OLDEST_START_STAGE);
        level.setBlock(
                site,
                BlockManaPod.placementState(level, site).setValue(BlockManaPod.AGE, stage),
                Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(site) instanceof BlockEntityManaPod pod) {
            pod.rollSpawnAspect(level, random);
        }
    }

    private static boolean hangsOverAir(WorldGenLevel level, BlockPos pos) {
        return level.isEmptyBlock(pos) && level.isEmptyBlock(pos.below());
    }
}
