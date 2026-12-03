package com.leclowndu93150.thaumaturge.port.datamap.builtin;

import com.leclowndu93150.thaumaturge.port.datamap.DataMapType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class NeoForgeDataMaps {

    public static final DataMapType<Item, FurnaceFuel> FURNACE_FUELS = DataMapType.builder(
                    new ResourceLocation("thaumaturge", "furnace_fuels"), Registries.ITEM, FurnaceFuel.CODEC)
            .build();

    public static final DataMapType<Block, Strippable> STRIPPABLES = DataMapType.builder(
                    new ResourceLocation("thaumaturge", "strippables"), Registries.BLOCK, Strippable.CODEC)
            .build();

    private NeoForgeDataMaps() {
    }
}
