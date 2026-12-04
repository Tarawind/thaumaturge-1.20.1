package com.leclowndu93150.thaumaturge.content.recipe.workbench;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ArcaneShapelessCraftingRecipeTest {

    /**
     * An ingredient whose stacking ids cannot be built, like the pack ingredient that crashed the arcane workbench
     * with {@code ArrayIndexOutOfBoundsException: Index 4 out of bounds for length 4}. It carries a real item value,
     * because {@code StackedContents}' picker drops ingredients that look empty before it asks for their ids - the
     * same guard that makes the first, empty version of this class useless as a reproducer.
     */
    private static final class BrokenStackingIdsIngredient extends Ingredient {
        BrokenStackingIdsIngredient(ItemStack stack) {
            super(Stream.of(new Ingredient.ItemValue(stack)));
        }

        @Override
        public IntList getStackingIds() {
            throw new ArrayIndexOutOfBoundsException("Index 4 out of bounds for length 4");
        }
    }

    private static ArcaneShapelessCraftingRecipe recipe(Ingredient... ingredients) {
        return new ArcaneShapelessCraftingRecipe(
                "", 1, Optional.empty(), AspectList.EMPTY, new ItemStack(Items.STONE), List.of(ingredients));
    }

    private static ArcaneCraftingInput input(ItemStack... stacks) {
        return ArcaneCraftingInput.of(stacks.length, 1, List.of(stacks));
    }

    /**
     * The 1.1.22 crash, on the smallest recipe that shows it: {@code StackedContents.canCraft} asks every ingredient
     * for its stacking ids while it builds the picker, and this ingredient throws there. The recipe no longer calls
     * it - the tests below fail if it ever does again - so this pins the ingredient as a faithful reproducer.
     */
    @Test
    void theOldStackedContentsPathReproducesTheReportedCrash() {
        ArcaneShapelessCraftingRecipe recipe = recipe(
                new BrokenStackingIdsIngredient(new ItemStack(Items.STONE)),
                new BrokenStackingIdsIngredient(new ItemStack(Items.DIRT)));

        assertThrows(
                ArrayIndexOutOfBoundsException.class,
                () -> input(new ItemStack(Items.STONE), new ItemStack(Items.DIRT))
                        .stackedContents()
                        .canCraft(recipe, null));
    }

    @Test
    void matchesWithoutBuildingIngredientStackingIds() {
        ArcaneShapelessCraftingRecipe recipe = recipe(
                new BrokenStackingIdsIngredient(new ItemStack(Items.STONE)),
                new BrokenStackingIdsIngredient(new ItemStack(Items.DIRT)));

        assertTrue(recipe.matches(
                input(new ItemStack(Items.STONE), new ItemStack(Items.DIRT)), Mockito.mock(Level.class)));
    }

    @Test
    void ignoresOrderWithoutBuildingIngredientStackingIds() {
        ArcaneShapelessCraftingRecipe recipe = recipe(
                new BrokenStackingIdsIngredient(new ItemStack(Items.STONE)),
                new BrokenStackingIdsIngredient(new ItemStack(Items.DIRT)));

        assertTrue(recipe.matches(
                input(new ItemStack(Items.DIRT), new ItemStack(Items.STONE)), Mockito.mock(Level.class)));
    }

    @Test
    void rejectsMismatchedGridWithoutBuildingIngredientStackingIds() {
        ArcaneShapelessCraftingRecipe recipe = recipe(
                new BrokenStackingIdsIngredient(new ItemStack(Items.STONE)),
                new BrokenStackingIdsIngredient(new ItemStack(Items.DIRT)));

        assertFalse(recipe.matches(
                input(new ItemStack(Items.STONE), new ItemStack(Items.STONE)), Mockito.mock(Level.class)));

        // A partially filled grid is cropped to its bounding box, which reads the crystal slots after the grid.
        ItemStack[] workbench = new ItemStack[16];
        Arrays.fill(workbench, ItemStack.EMPTY);
        workbench[0] = new ItemStack(Items.STONE);
        assertFalse(recipe.matches(
                ArcaneCraftingInput.of(2, 1, List.of(workbench)), Mockito.mock(Level.class)));
    }
}
