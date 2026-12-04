package com.leclowndu93150.thaumaturge.content.recipe.workbench;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Arrays;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

class ArcaneCraftingInputTest {

    @Test
    void croppingAPartialGridKeepsTheCrystalAndWandSlots() {
        ItemStack stone = new ItemStack(Items.STONE);
        ItemStack crystal = new ItemStack(Items.GLASS);
        ItemStack wand = new ItemStack(Items.STICK);
        // The workbench inventory: nine grid slots, six crystal slots, then the wand (SIZE 16).
        ItemStack[] workbench = new ItemStack[16];
        Arrays.fill(workbench, ItemStack.EMPTY);
        workbench[0] = stone;
        for (int i = 9; i < 15; i++) {
            workbench[i] = crystal;
        }
        workbench[15] = wand;

        ArcaneCraftingInput.Positioned positioned = ArcaneCraftingInput.ofPositioned(3, 3, List.of(workbench));
        ArcaneCraftingInput input = positioned.input();

        assertEquals(1, input.width());
        assertEquals(1, input.height());
        assertEquals(1, input.ingredientCount());
        assertEquals(8, input.size());
        assertEquals(8, input.items().size());
        assertSame(stone, input.getItem(0));
        // The crop keeps every crystal slot and the wand, not just the last one.
        for (int i = 1; i <= 6; i++) {
            assertSame(crystal, input.getItem(i), "crystal slot " + i);
        }
        assertSame(wand, input.getItem(7));
        assertSame(wand, input.wandStack());
        assertSame(input.stackedContents(), input.stackedContents());
        // availableCrystals() is not asserted: the test JVM cannot register the mod's crystal item, so every stack
        // here would fall back to air and the item-type check would not mean anything.
    }

    @Test
    void croppingAShortListDoesNotThrow() {
        ArcaneCraftingInput.Positioned positioned = ArcaneCraftingInput.ofPositioned(
                2, 1, List.of(new ItemStack(Items.STONE), ItemStack.EMPTY));

        assertEquals(1, positioned.input().width());
        assertEquals(1, positioned.input().height());
        assertEquals(1, positioned.input().ingredientCount());
        assertEquals(1, positioned.input().size());
    }

    @Test
    void croppingAGridOnlyThreeByThreeInputDoesNotReadPastTheEnd() {
        ItemStack[] grid = new ItemStack[9];
        Arrays.fill(grid, ItemStack.EMPTY);
        grid[0] = new ItemStack(Items.STONE);

        // No crystal or wand slots behind the grid: the old fixed 9..15 tail loop threw here.
        ArcaneCraftingInput.Positioned positioned = ArcaneCraftingInput.ofPositioned(3, 3, List.of(grid));
        ArcaneCraftingInput input = positioned.input();

        assertEquals(1, input.width());
        assertEquals(1, input.height());
        assertEquals(1, input.ingredientCount());
        assertEquals(1, input.size());
        assertSame(input.stackedContents(), input.stackedContents());
    }
}
