package com.leclowndu93150.thaumaturge.port.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

public class DeferredBlock<T extends Block> implements Supplier<T>, ItemLike {

    private final ResourceLocation id;

    public DeferredBlock(ResourceLocation id) {
        this.id = id;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get() {
        return (T) ForgeRegistries.BLOCKS.getValue(id);
    }

    @Override
    public Item asItem() {
        return get().asItem();
    }

    public ResourceLocation getId() {
        return id;
    }

    public boolean isPresent() {
        return get() != null;
    }

    public ResourceKey<Block> getKey() {
        return ResourceKey.create(Registries.BLOCK, id);
    }

    @Override
    public String toString() {
        return "DeferredBlock[" + id + "]";
    }
}
