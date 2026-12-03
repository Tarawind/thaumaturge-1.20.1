package com.leclowndu93150.thaumaturge.port.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;

/**
 * Wraps a finished recipe in Forge's {@code forge:conditional} shape, so a recipe only loads when its conditions
 * pass. The advancement is written unchanged (1.20.1 has no conditional-advancement helper in the datagen path).
 */
public final class ConditionalFinishedRecipe implements FinishedRecipe {

    private final FinishedRecipe recipe;
    private final ICondition[] conditions;

    public ConditionalFinishedRecipe(FinishedRecipe recipe, ICondition[] conditions) {
        this.recipe = recipe;
        this.conditions = conditions;
    }

    @Override
    public void serializeRecipeData(JsonObject json) {
        JsonObject holder = new JsonObject();
        holder.add("conditions", CraftingHelper.serialize(conditions));
        holder.add("recipe", recipe.serializeRecipe());
        JsonArray recipes = new JsonArray();
        recipes.add(holder);
        json.add("recipes", recipes);
    }

    @Override
    public ResourceLocation getId() {
        return recipe.getId();
    }

    @Override
    public RecipeSerializer<?> getType() {
        return ConditionalRecipe.SERIALZIER;
    }

    @Override
    public @Nullable JsonObject serializeAdvancement() {
        return recipe.serializeAdvancement();
    }

    @Override
    public @Nullable ResourceLocation getAdvancementId() {
        return recipe.getAdvancementId();
    }
}
