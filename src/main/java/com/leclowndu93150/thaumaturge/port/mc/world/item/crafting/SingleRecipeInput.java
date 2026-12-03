package com.leclowndu93150.thaumaturge.port.mc.world.item.crafting;

import net.minecraft.world.item.ItemStack;

/** 1.20.2+ recipe input holding one stack, added back for the port. */
public record SingleRecipeInput(ItemStack item) implements RecipeInput {

    @Override
    public ItemStack getItem(int index) {
        if (index != 0) {
            throw new IllegalArgumentException("No item for index " + index);
        }
        return item;
    }

    @Override
    public int size() {
        return 1;
    }
}
