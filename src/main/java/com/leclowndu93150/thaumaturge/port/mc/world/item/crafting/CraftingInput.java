package com.leclowndu93150.thaumaturge.port.mc.world.item.crafting;

import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;

/**
 * 1.20.1 stand-in for the 1.20.2+ {@code CraftingInput}: a width x height grid of stacks.
 *
 * <p>It doubles as a {@link CraftingContainer} so the ported workbench and pattern crafter can hand it
 * to 1.20.1 recipe lookups ({@code getRecipeFor(RecipeType.CRAFTING, …)}) and to vanilla and modded
 * crafting recipes unchanged.
 */
public final class CraftingInput implements RecipeInput, CraftingContainer {

    private final int width;
    private final int height;
    private final List<ItemStack> items;

    private CraftingInput(int width, int height, List<ItemStack> items) {
        this.width = width;
        this.height = height;
        this.items = List.copyOf(items);
    }

    public static CraftingInput of(int width, int height, List<ItemStack> items) {
        return new CraftingInput(width, height, items);
    }

    public static Positioned ofPositioned(int left, int top, CraftingInput input) {
        return new Positioned(left, top, input);
    }

    public static Positioned ofPositioned(int width, int height, List<ItemStack> items) {
        return new Positioned(0, 0, of(width, height, items));
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public ItemStack getItem(int index) {
        return index >= 0 && index < items.size() ? items.get(index) : ItemStack.EMPTY;
    }

    public ItemStack getItem(int x, int y) {
        return getItem(x + y * width);
    }

    public List<ItemStack> items() {
        return items;
    }

    public int ingredientCount() {
        int count = 0;
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        NonNullList<ItemStack> copy = NonNullList.create();
        copy.addAll(items);
        return copy;
    }

    @Override
    public void fillStackedContents(StackedContents contents) {
        for (ItemStack stack : items) {
            contents.accountSimpleStack(stack);
        }
    }

    public record Positioned(int left, int top, CraftingInput input) {
    }
}
