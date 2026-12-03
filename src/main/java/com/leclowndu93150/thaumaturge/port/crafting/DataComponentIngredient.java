package com.leclowndu93150.thaumaturge.port.crafting;

import com.leclowndu93150.thaumaturge.port.DataComponentType;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/**
 * 1.20.1 stand-in for NeoForge's component aware ingredient. 1.20.1 ingredient JSON cannot express component
 * predicates, so only the item list survives; the component is not part of the match.
 */
public final class DataComponentIngredient {

    private DataComponentIngredient() {}

    public static Ingredient of(boolean ignoreData, DataComponentType<?> type, Object value, ItemLike... items) {
        return Ingredient.of(items);
    }
}
