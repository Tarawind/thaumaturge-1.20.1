package com.leclowndu93150.thaumaturge.compat.jei.category;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.compat.jei.ThaumaturgeJeiPlugin;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneShapedCraftingRecipe;
import com.leclowndu93150.thaumaturge.content.taint.item.EssentiaCrystalFactory;
import com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * The arcane workbench: a three by three grid of ingredients, the product, and the vis and crystal cost that make the
 * station different from a crafting table.
 *
 * <p>All nine grid positions and the crystal cost slots are always laid out, even when a position is empty, so their
 * order matches the workbench menu's slot order. JEI's recipe transfer maps input slots to menu slots by position;
 * skipping empty positions would shift every later ingredient into the wrong workbench slot.
 */
public final class ArcaneWorkbenchCategory implements IRecipeCategory<ArcaneCraftingRecipe> {
    public static final RecipeType<ArcaneCraftingRecipe> TYPE =
            ThaumaturgeJeiPlugin.type("arcane_workbench", ArcaneCraftingRecipe.class);
    private static final int WIDTH = 150;
    private static final int HEIGHT = 104;
    private static final int GRID_X = 2;
    private static final int GRID_Y = 2;
    private static final int CELL = 18;
    private static final int OUTPUT_X = 105;
    private static final int OUTPUT_Y = 20;
    private static final int CRYSTAL_X = 105;
    private static final int CRYSTAL_Y = 48;
    private static final int CRYSTAL_COLUMNS = 2;

    private final IDrawable background;
    private final IDrawable icon;

    public ArcaneWorkbenchCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = helper.createDrawableItemStack(new ItemStack(TTBlocks.ARCANE_WORKBENCH.get()));
    }

    @Override
    public RecipeType<ArcaneCraftingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.thaumaturge.arcane_workbench");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ArcaneCraftingRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> ingredients = recipe.getIngredients();
        int width = recipe instanceof ArcaneShapedCraftingRecipe shaped ? shaped.getWidth() : 3;
        int height = recipe instanceof ArcaneShapedCraftingRecipe shaped ? shaped.getHeight() : 3;

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                IRecipeSlotBuilder slot =
                        builder.addSlot(RecipeIngredientRole.INPUT, GRID_X + column * CELL, GRID_Y + row * CELL);
                int index = row * width + column;
                if (column < width && row < height && index < ingredients.size()) {
                    Ingredient ingredient = ingredients.get(index);
                    if (!ingredient.isEmpty()) {
                        slot.addIngredients(ingredient);
                    }
                }
            }
        }

        for (int i = 0; i < MenuArcaneWorkbench.PRIMAL_ORDER.size(); i++) {
            ResourceKey<IAspect> aspect = MenuArcaneWorkbench.PRIMAL_ORDER.get(i);
            Optional<AspectInstance> cost = crystalCost(recipe.crystalCost(), aspect);
            if (cost.isPresent()) {
                builder.addSlot(
                                RecipeIngredientRole.INPUT,
                                CRYSTAL_X + (i % CRYSTAL_COLUMNS) * CELL,
                                CRYSTAL_Y + (i / CRYSTAL_COLUMNS) * CELL)
                        .addItemStack(EssentiaCrystalFactory.of(cost.get().aspect(), cost.get().amount()));
            }
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y)
                .addItemStack(recipe.getResultItem(Minecraft.getInstance().level.registryAccess()));
    }

    private static Optional<AspectInstance> crystalCost(AspectList costs, ResourceKey<IAspect> aspect) {
        return costs.entries().stream()
                .filter(instance -> instance.aspect().is(aspect))
                .findFirst();
    }

    @Override
    public void draw(
            ArcaneCraftingRecipe recipe,
            IRecipeSlotsView slots,
            GuiGraphics gui,
            double mouseX,
            double mouseY) {
        gui.drawString(
                Minecraft.getInstance().font,
                Component.translatable("jei.thaumaturge.vis", recipe.visCost()),
                64,
                60,
                0x808080,
                false);
    }
}
