package com.leclowndu93150.thaumaturge.port.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public interface IBlockCapabilityProvider<R, C> {
    R getCapability(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity, C context);
}
