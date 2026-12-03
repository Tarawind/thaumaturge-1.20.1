package com.leclowndu93150.thaumaturge.compat.jei.category;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectComponents;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.compat.jei.ThaumaturgeJeiPlugin;
import com.leclowndu93150.thaumaturge.compat.jei.ingredient.AspectIngredientRenderer;
import com.leclowndu93150.thaumaturge.compat.jei.ingredient.AspectIngredientType;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Which two aspects combine into which third one, the composition chart the book shows. */
public final class AspectCompositionCategory implements IRecipeCategory<AspectCompositionCategory.Composition> {
    public static final RecipeType<Composition> TYPE =
            ThaumaturgeJeiPlugin.type("aspect_composition", Composition.class);

    private static final int WIDTH = 100;
    private static final int HEIGHT = 26;

    private static final int LEFT_X = 6;
    private static final int LEFT_Y = 5;
    private static final int RIGHT_X = 38;
    private static final int RIGHT_Y = 5;
    private static final int RESULT_X = 78;
    private static final int RESULT_Y = 5;

    private final IDrawable background;
    private final IDrawable icon;

    public AspectCompositionCategory(IGuiHelper helper, @Nullable Holder<IAspect> iconAspect) {
        this.background = helper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = iconAspect == null
                ? helper.createDrawableItemStack(new ItemStack(TTItems.SALIS_MUNDUS.get()))
                : helper.createDrawableIngredient(AspectIngredientType.INSTANCE, new AspectInstance(iconAspect, 1));
    }

    @Override
    public RecipeType<Composition> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.thaumaturge.category.aspect_composition");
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
    public void setRecipe(IRecipeLayoutBuilder builder, Composition recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, LEFT_X, LEFT_Y)
                .setCustomRenderer(AspectIngredientType.INSTANCE, AspectIngredientRenderer.INSTANCE)
                .addIngredient(AspectIngredientType.INSTANCE, new AspectInstance(recipe.left(), 1));
        builder.addSlot(RecipeIngredientRole.INPUT, RIGHT_X, RIGHT_Y)
                .setCustomRenderer(AspectIngredientType.INSTANCE, AspectIngredientRenderer.INSTANCE)
                .addIngredient(AspectIngredientType.INSTANCE, new AspectInstance(recipe.right(), 1));
        builder.addSlot(RecipeIngredientRole.OUTPUT, RESULT_X, RESULT_Y)
                .setCustomRenderer(AspectIngredientType.INSTANCE, AspectIngredientRenderer.INSTANCE)
                .addIngredient(AspectIngredientType.INSTANCE, new AspectInstance(recipe.result(), 1));
    }

    @Override
    public void draw(Composition recipe, IRecipeSlotsView slots, GuiGraphics gui, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;

        gui.drawString(
                font, "+", ((LEFT_X + 16) + RIGHT_X) / 2 - 3, 10, 0xFF000000 | ChatFormatting.DARK_GRAY.getColor(), false);
        gui.drawString(
                font,
                "=",
                ((RIGHT_X + 16) + RESULT_X) / 2 - 3,
                10,
                0xFF000000 | ChatFormatting.DARK_GRAY.getColor(),
                false);

        gui.pose().pushPose();
        gui.pose().scale(0.5F, 0.5F, 1F);
        drawCentredName(gui, font, recipe.left(), LEFT_X, 45);
        drawCentredName(gui, font, recipe.right(), RIGHT_X, 45);
        drawCentredName(gui, font, recipe.result(), RESULT_X, 45);
        gui.pose().popPose();
    }

    private static void drawCentredName(GuiGraphics gui, Font font, Holder<IAspect> aspect, int slotX, int y) {
        Component name = AspectComponents.name(aspect);
        int width = font.width(name) / 2;
        gui.drawString(
                font,
                name,
                (slotX + 8 - (width / 2)) * 2,
                y,
                0xFF000000 | ChatFormatting.DARK_GRAY.getColor(),
                false);
    }

    public static List<Composition> collect(Iterable<Holder.Reference<IAspect>> all) {
        ArrayList<Composition> out = new ArrayList<>();
        for (Holder.Reference<IAspect> result : all) {
            IAspect value = result.value();
            if (value.isPrimal()) {
                continue;
            }
            List<Holder<IAspect>> components = value.components();
            if (components.size() != 2) {
                continue;
            }
            out.add(new Composition(components.get(0), components.get(1), result));
        }
        return out;
    }

    public record Composition(Holder<IAspect> left, Holder<IAspect> right, Holder<IAspect> result) {
        public String displayName() {
            return AspectComponents.name(result).getString();
        }
    }
}
