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
        assertSame(crystal, input.getItem(1));
        assertSame(wand, input.wandStack());
        assertSame(input.stackedContents(), input.stackedContents());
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
}
