package com.leclowndu93150.thaumaturge.api.recipe;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

/**
 *
 * @since 1.0.0
 */
public interface IArcaneRecipe extends ResearchGated, Recipe<IArcaneCraftingInput> {
    /** 1.20.1 still asks recipes for an id; the serializer recorded the one the recipe was decoded under. */
    @Override
    default ResourceLocation getId() {
        return com.leclowndu93150.thaumaturge.port.recipe.PortRecipeIds.of(this);
    }

    int visCost();

    AspectList crystalCost();
}
