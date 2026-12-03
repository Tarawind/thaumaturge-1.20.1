package com.leclowndu93150.thaumaturge.port.datamap.builtin;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

public record Strippable(Block strippedBlock) {

    public static final Codec<Strippable> CODEC =
            BuiltInRegistries.BLOCK.byNameCodec().xmap(Strippable::new, Strippable::strippedBlock);
}
