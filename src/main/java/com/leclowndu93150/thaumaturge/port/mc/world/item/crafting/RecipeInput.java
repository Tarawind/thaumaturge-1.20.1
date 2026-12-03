package com.leclowndu93150.thaumaturge.port.mc.world.item.crafting;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 1.20.1 stand-in for the 1.20.2+ {@code RecipeInput}: the read-only view of the items a recipe matches
 * against.
 *
 * <p>1.20.1 generics are {@code Recipe<C extends Container>}, so this extends {@link Container} and
 * supplies no-op mutation; a recipe input is a snapshot, never something a recipe writes back into.
 */
public interface RecipeInput extends Container {

    @Override
    ItemStack getItem(int index);

    int size();

    @Override
    default int getContainerSize() {
        return size();
    }

    @Override
    default boolean isEmpty() {
        for (int i = 0; i < size(); i++) {
            if (!getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    default ItemStack removeItem(int slot, int amount) {
        return ItemStack.EMPTY;
    }

    @Override
    default ItemStack removeItemNoUpdate(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    default void setItem(int slot, ItemStack stack) {
    }

    @Override
    default void setChanged() {
    }

    @Override
    default boolean stillValid(Player player) {
        return true;
    }

    @Override
    default void clearContent() {
    }
}
