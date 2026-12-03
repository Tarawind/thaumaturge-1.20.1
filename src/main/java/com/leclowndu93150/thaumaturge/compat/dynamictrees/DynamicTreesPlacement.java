package com.leclowndu93150.thaumaturge.compat.dynamictrees;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

/**
 * Facade for the Dynamic Trees integration.
 *
 * <p>The real implementation is kept beside this file as {@code DynamicTreesPlacement.java.parked}. It is written
 * against Dynamic Trees for 1.21, whose API lives under {@code com.dtteam.dynamictrees} and uses
 * {@code DynamicTreeGenerationContext}; 1.20.1 moved to {@code com.ferreusveritas.dynamictrees} with a different
 * generation contract. Without that artifact on the classpath the file cannot compile at all, so every entry point here
 * reports "no dynamic tree" and the callers fall back to vanilla behaviour. Restore the parked file once the 1.20.1
 * Dynamic Trees dependency is added.
 */
public final class DynamicTreesPlacement {
    private DynamicTreesPlacement() {}

    public static boolean place(FeaturePlaceContext<TreeConfiguration> context) {
        return Feature.TREE.place(context);
    }

    public static boolean supportsManaPod(LevelReader level, BlockPos branchPos) {
        return false;
    }

    public static int manaPodLift(LevelReader level, BlockPos branchPos) {
        return 0;
    }

    public static boolean isDynamicBranch(BlockState state) {
        return false;
    }
}
