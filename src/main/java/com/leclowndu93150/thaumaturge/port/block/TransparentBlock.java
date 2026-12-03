package com.leclowndu93150.thaumaturge.port.block;

import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** 1.20.1 stand-in for the 1.20.2+ {@code TransparentBlock}: seam-free same-block face culling. */
public class TransparentBlock extends HalfTransparentBlock {

    public TransparentBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }
}
