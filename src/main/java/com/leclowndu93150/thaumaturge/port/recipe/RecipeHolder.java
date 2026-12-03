package com.leclowndu93150.thaumaturge.port.recipe;

import com.leclowndu93150.thaumaturge.port.recipe.RecipeHolder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

public class RecipeHolder<R extends Recipe<?>> {

    private final ResourceLocation id;
    private final R value;

    public RecipeHolder(ResourceLocation id, R value) {
        this.id = id;
        this.value = value;
    }

    public ResourceLocation id() {
        return id;
    }

    public R value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RecipeHolder<?> holder && holder.id.equals(id) && holder.value.equals(value);
    }

    @Override
    public int hashCode() {
        return 31 * id.hashCode() + value.hashCode();
    }

    @Override
    public String toString() {
        return "RecipeHolder[" + id + "]";
    }
}
