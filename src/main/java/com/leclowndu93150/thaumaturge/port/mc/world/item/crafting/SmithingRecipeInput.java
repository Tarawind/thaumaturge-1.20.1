package com.leclowndu93150.thaumaturge.port.mc.world.item.crafting;

import net.minecraft.world.item.ItemStack;

/** 1.20.2+ recipe input holding the template, base and addition slots, added back for the port. */
public record SmithingRecipeInput(ItemStack template, ItemStack base, ItemStack addition)
        implements RecipeInput {

    @Override
    public ItemStack getItem(int index) {
        return switch (index) {
            case 0 -> template;
            case 1 -> base;
            case 2 -> addition;
            default -> throw new IllegalArgumentException("No item for index " + index);
        };
    }

    @Override
    public int size() {
        return 3;
    }
}
