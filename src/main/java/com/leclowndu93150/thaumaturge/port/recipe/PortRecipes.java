package com.leclowndu93150.thaumaturge.port.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

/** 1.20.1 keeps recipe ids beside the recipes; this pairs them back up. */
public final class PortRecipes {
    private PortRecipes() {}

    @SuppressWarnings("unchecked")
    public static List<RecipeHolder<?>> all(RecipeManager manager) {
        List<RecipeHolder<?>> out = new ArrayList<>();
        for (ResourceLocation id : manager.getRecipeIds().toList()) {
            Recipe<?> recipe = manager.byKey(id).orElse(null);
            if (recipe != null) {
                out.add(new RecipeHolder<>(id, recipe));
            }
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Recipe<?>> List<RecipeHolder<T>> allFor(RecipeManager manager, RecipeType<T> type) {
        List<RecipeHolder<T>> out = new ArrayList<>();
        for (ResourceLocation id : manager.getRecipeIds().toList()) {
            Recipe<?> recipe = manager.byKey(id).orElse(null);
            if (recipe != null && recipe.getType() == type) {
                out.add(new RecipeHolder<>(id, (T) recipe));
            }
        }
        return out;
    }
}
