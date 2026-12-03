package com.leclowndu93150.thaumaturge.compat.jei.category;

import com.leclowndu93150.thaumaturge.compat.jei.AspectStrip;
import com.leclowndu93150.thaumaturge.compat.jei.ThaumaturgeJeiPlugin;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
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
import net.minecraft.world.item.ItemStack;

/** The crucible: the item that goes in, the essentia it costs, and what comes out. */
public final class CrucibleCategory implements IRecipeCategory<CrucibleRecipe> {
    public static final RecipeType<CrucibleRecipe> TYPE = ThaumaturgeJeiPlugin.type("crucible", CrucibleRecipe.class);
    private static final int WIDTH = 132;
    private static final int HEIGHT = 72;
    private static final int INPUT_X = 2;
    private static final int INPUT_Y = 2;
    private static final int OUTPUT_X = 105;
    private static final int OUTPUT_Y = 2;

    private final IDrawable background;
    private final IDrawable icon;

    public CrucibleCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = helper.createDrawableItemStack(new ItemStack(TTBlocks.CRUCIBLE.get()));
    }

    @Override
    public RecipeType<CrucibleRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.thaumaturge.crucible");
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
    public void setRecipe(IRecipeLayoutBuilder builder, CrucibleRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, INPUT_Y).addIngredients(recipe.catalyst());
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y).addItemStack(recipe.rawResult());
    }

    @Override
    public void draw(CrucibleRecipe recipe, IRecipeSlotsView slots, GuiGraphics gui, double mouseX, double mouseY) {
        List<com.leclowndu93150.thaumaturge.api.aspect.AspectInstance> aspects =
                recipe.aspects().entries();
        gui.drawString(
                Minecraft.getInstance().font,
                Component.translatable("jei.thaumaturge.in_water"),
                2,
                26,
                0x808080,
                false);
        AspectStrip.draw(gui, aspects, 2, 40);
    }
}
