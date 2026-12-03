package com.leclowndu93150.thaumaturge.port;

import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * 1.20.1 has no activator rail class: vanilla builds {@code Blocks.ACTIVATOR_RAIL} through the protected
 * {@code PoweredRailBlock(Properties, isActivator)} constructor, which 1.21 replaced. This subclass is the only way to
 * reach that flag from outside the block package.
 */
public final class TTActivatorRailBlock extends PoweredRailBlock {
    public TTActivatorRailBlock(BlockBehaviour.Properties properties) {
        super(properties, true);
    }
}
