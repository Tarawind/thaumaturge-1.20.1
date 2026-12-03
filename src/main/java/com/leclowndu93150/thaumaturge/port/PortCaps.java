package com.leclowndu93150.thaumaturge.port;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 1.20.1 asks the block entity to drop its capability cache; later versions do it from the level. */
public final class PortCaps {
    private PortCaps() {}

    public static void invalidate(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) {
            be.invalidateCaps();
        }
    }
}
