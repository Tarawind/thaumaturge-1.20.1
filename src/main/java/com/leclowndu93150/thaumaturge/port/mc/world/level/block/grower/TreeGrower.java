package com.leclowndu93150.thaumaturge.port.mc.world.level.block.grower;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/**
 * 1.20.1 names the sapling behaviour class {@code AbstractTreeGrower} and subclasses it per tree; 1.21 replaced that
 * with a data holder carrying the configured features. This keeps the 1.21 shape and answers the 1.20.1 hook.
 */
public class TreeGrower extends AbstractTreeGrower {
    private static final float MEGA_CHANCE = 0.5F;
    private static final float FLOWER_CHANCE = 0.1F;

    private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> tree;
    private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> megaTree;
    private final Optional<ResourceKey<ConfiguredFeature<?, ?>>> flowers;

    public TreeGrower(
            String name,
            Optional<ResourceKey<ConfiguredFeature<?, ?>>> tree,
            Optional<ResourceKey<ConfiguredFeature<?, ?>>> megaTree,
            Optional<ResourceKey<ConfiguredFeature<?, ?>>> flowers) {
        this.tree = tree;
        this.megaTree = megaTree;
        this.flowers = flowers;
    }

    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
        if (this.megaTree.isPresent() && random.nextFloat() < MEGA_CHANCE) {
            return this.megaTree.get();
        }
        if (this.flowers.isPresent() && hasFlowers && random.nextFloat() < FLOWER_CHANCE) {
            return this.flowers.get();
        }
        return this.tree.or(() -> this.megaTree).orElseThrow();
    }
}
