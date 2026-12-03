package com.leclowndu93150.thaumaturge.compat.jei.category;

import com.leclowndu93150.thaumaturge.compat.jei.AspectStrip;
import com.leclowndu93150.thaumaturge.compat.jei.ThaumaturgeJeiPlugin;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipe;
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
import net.minecraft.world.item.crafting.Ingredient;

/** The infusion altar: the catalyst on the central pedestal, the components around it, and the essentia it drinks. */
public final class InfusionCategory implements IRecipeCategory<InfusionRecipe> {
    public static final RecipeType<InfusionRecipe> TYPE =
            ThaumaturgeJeiPlugin.type("infusion", InfusionRecipe.class);
    private static final int WIDTH = 150;
    private static final int HEIGHT = 110;
    private static final int CATALYST_X = 58;
    private static final int CATALYST_Y = 20;
    private static final int COMPONENT_X = 2;
    private static final int COMPONENT_Y = 2;
    private static final int CELL = 18;
    private static final int OUTPUT_X = 125;
    private static final int OUTPUT_Y = 20;

    private final IDrawable background;
    private final IDrawable icon;

    public InfusionCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = helper.createDrawableItemStack(new ItemStack(TTBlocks.INFUSION_MATRIX.get()));
    }

    @Override
    public RecipeType<InfusionRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.thaumaturge.infusion");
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
    public void setRecipe(IRecipeLayoutBuilder builder, InfusionRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CATALYST, CATALYST_X, CATALYST_Y)
                .addIngredients(recipe.catalyst());
        List<Ingredient> components = recipe.components();
        for (int index = 0; index < components.size(); index++) {
            Ingredient ingredient = components.get(index);
            if (ingredient.isEmpty()) {
                continue;
            }
            int column = index % 2;
            int row = index / 2;
            builder.addSlot(
                            RecipeIngredientRole.INPUT,
                            COMPONENT_X + column * CELL,
                            COMPONENT_Y + CELL + row * CELL)
                    .addIngredients(ingredient);
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y)
                .addItemStack(recipe.getResultItem(Minecraft.getInstance().level.registryAccess()));
    }

    @Override
    public void draw(InfusionRecipe recipe, IRecipeSlotsView slots, GuiGraphics gui, double mouseX, double mouseY) {
        List<com.leclowndu93150.thaumaturge.api.aspect.AspectInstance> aspects =
                recipe.aspects().entries();
        AspectStrip.draw(gui, aspects, 2, HEIGHT - 20);
    }
}
