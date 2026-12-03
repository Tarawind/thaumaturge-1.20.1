package com.leclowndu93150.thaumaturge.port.registry;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;

public class DeferredItem<T extends Item> implements Supplier<T>, ItemLike {

    private final ResourceLocation id;

    public DeferredItem(ResourceLocation id) {
        this.id = id;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get() {
        return (T) ForgeRegistries.ITEMS.getValue(id);
    }

    @Override
    public Item asItem() {
        return get();
    }

    public ResourceLocation getId() {
        return id;
    }

    public boolean isPresent() {
        return get() != null;
    }

    public ResourceKey<Item> getKey() {
        return ResourceKey.create(Registries.ITEM, id);
    }

    @Override
    public String toString() {
        return "DeferredItem[" + id + "]";
    }
}
