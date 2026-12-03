package com.leclowndu93150.thaumaturge.port;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

/** 1.20.1 fills a world-gen chest by asking its block entity for the loot table. */
public final class PortLoot {
    private PortLoot() {}

    public static void setLootTable(WorldGenLevel level, RandomSource random, BlockPos pos,
            ResourceLocation table) {
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(table, random.nextLong());
        }
    }
}
