package com.leclowndu93150.thaumaturge.port.data;

import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 1.20.1 writer for a live {@link Recipe}: the 1.21 datagen API hands builders a finished recipe, while the ported
 * builders hand over the recipe object, so the JSON is produced from the type's own codec through
 * {@link PortRecipeSerializer}.
 */
public final class PortFinishedRecipe implements FinishedRecipe {

    private final ResourceLocation id;
    private final Recipe<?> recipe;
    private final @Nullable AdvancementHolder advancement;
    private final @Nullable HolderLookup.Provider registries;

    public PortFinishedRecipe(
            ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement,
            @Nullable HolderLookup.Provider registries) {
        this.id = id;
        this.recipe = recipe;
        this.advancement = advancement;
        this.registries = registries;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void serializeRecipeData(JsonObject json) {
        RecipeSerializer<Recipe<?>> serializer = (RecipeSerializer<Recipe<?>>) this.recipe.getSerializer();
        if (!(serializer instanceof PortRecipeSerializer<?>)) {
            // 1.20.1 has no serializer-side JSON writer at all; vanilla recipe types have to be written by the
            // provider itself (see TTRecipeProvider#saveShapedWithComponents).
            throw new IllegalStateException(
                    "No 1.20.1 JSON writer for recipe serializer " + serializer.getClass().getName());
        }
        ((PortRecipeSerializer<Recipe<?>>) serializer).toJson(json, this.recipe, this.registries);
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getType() {
        return recipe.getSerializer();
    }

    @Override
    public @Nullable JsonObject serializeAdvancement() {
        return advancement == null ? null : advancement.builder().serializeToJson();
    }

    @Override
    public @Nullable ResourceLocation getAdvancementId() {
        return advancement == null ? null : advancement.id();
    }
}
