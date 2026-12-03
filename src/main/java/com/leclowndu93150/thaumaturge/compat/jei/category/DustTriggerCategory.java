package com.leclowndu93150.thaumaturge.compat.jei.category;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.recipe.DustTrigger;
import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import com.leclowndu93150.thaumaturge.compat.jei.ThaumaturgeJeiPlugin;
import com.leclowndu93150.thaumaturge.compat.jei.drawables.AlphaDrawable;
import com.leclowndu93150.thaumaturge.compat.jei.utils.ResearchUtils;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerMultiblockRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerSimpleRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerTagRecipe;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import java.util.ArrayList;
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
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Salis mundus transformations: dust plus a target block becomes something else. */
public final class DustTriggerCategory implements IRecipeCategory<DustTrigger> {
    public static final RecipeType<DustTrigger> TYPE = ThaumaturgeJeiPlugin.type("dust_trigger", DustTrigger.class);

    private static final int WIDTH = 144;
    private static final int HEIGHT = 54;

    private static final int DUST_SLOT_X = 6;
    private static final int DUST_SLOT_Y = 18;
    private static final int TARGET_SLOT_X = 56;
    private static final int TARGET_SLOT_Y = 18;
    private static final int RESULT_SLOT_X = 118;
    private static final int RESULT_SLOT_Y = 18;

    private final IDrawable background;
    private final IDrawable icon;

    private final IDrawable resultIcon = new AlphaDrawable(
            new ResourceLocation(TTIds.MODID, "textures/gui/gui_researchbook_overlay.png"), 41, 7, 30, 30);

    public DustTriggerCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = helper.createDrawableItemStack(new ItemStack(TTItems.SALIS_MUNDUS.get()));
    }

    @Override
    public RecipeType<DustTrigger> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.thaumaturge.category.dust_trigger");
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
    public void setRecipe(IRecipeLayoutBuilder builder, DustTrigger recipe, IFocusGroup focuses) {
        Component usage = Component.translatable("jei.thaumaturge.dust_trigger.usage");
        builder.addSlot(RecipeIngredientRole.INPUT, DUST_SLOT_X + 1, DUST_SLOT_Y + 1)
                .addItemStack(new ItemStack(TTItems.SALIS_MUNDUS.get()))
                .addTooltipCallback((view, tooltip) -> tooltip.add(usage));

        IRecipeSlotBuilder targetSlot =
                builder.addSlot(RecipeIngredientRole.CATALYST, TARGET_SLOT_X + 1, TARGET_SLOT_Y + 1);
        if (recipe instanceof DustTriggerSimpleRecipe simple) {
            targetSlot.addItemStack(new ItemStack(simple.target()));
        } else if (recipe instanceof DustTriggerTagRecipe tagRecipe) {
            TagKey<Block> tag = tagRecipe.targetTag();
            List<ItemStack> stacks = stacksFromBlockTag(tag);
            if (!stacks.isEmpty()) {
                targetSlot.addItemStacks(stacks);
            }
            Component tagLabel = Component.translatable(
                    "jei.thaumaturge.dust_trigger.target.tag", Component.literal("#" + tag.location()));
            targetSlot.addTooltipCallback((view, tooltip) -> tooltip.add(tagLabel));
        }

        ItemStack result = resultStack(recipe);
        if (!result.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, RESULT_SLOT_X + 1, RESULT_SLOT_Y + 1)
                    .addItemStack(result);
        }
    }

    private static List<ItemStack> stacksFromBlockTag(TagKey<Block> tag) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Holder<Block> blockHolder : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
            ItemStack stack = new ItemStack(blockHolder.value());
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }
        return stacks;
    }

    @Override
    public void draw(DustTrigger recipe, IRecipeSlotsView slots, GuiGraphics gui, double mouseX, double mouseY) {
        resultIcon.draw(gui, RESULT_SLOT_X - 6, RESULT_SLOT_Y - 6);

        Font font = Minecraft.getInstance().font;
        gui.pose().pushPose();
        gui.pose().scale(2, 2, 2);
        gui.drawString(
                font,
                "+",
                (((DUST_SLOT_X + 16) + TARGET_SLOT_X) / 2 - 5) / 2,
                20 / 2,
                0xFF000000 | ChatFormatting.DARK_GRAY.getColor(),
                false);
        gui.drawString(
                font,
                "=",
                (((TARGET_SLOT_X + 16) + RESULT_SLOT_X) / 2 - 5) / 2,
                20 / 2,
                0xFF000000 | ChatFormatting.DARK_GRAY.getColor(),
                false);
        gui.pose().popPose();

        if (!recipe.doesPassGate(Minecraft.getInstance().player)) {
            gui.renderItem(Items.BARRIER.getDefaultInstance(), ((TARGET_SLOT_X + 16) + RESULT_SLOT_X) / 2 - 8, 20);
        }
    }

    @Override
    public List<Component> getTooltipStrings(
            DustTrigger recipe, IRecipeSlotsView slots, double mouseX, double mouseY) {
        Optional<ResearchGate> gate = recipe.researchGate();
        boolean locked = !recipe.doesPassGate(Minecraft.getInstance().player);
        int barrierX = ((TARGET_SLOT_X + 16) + RESULT_SLOT_X) / 2;
        if (locked
                && gate.isPresent()
                && mouseX > barrierX - 8
                && mouseX < barrierX + 10
                && mouseY > 20
                && mouseY < 36) {
            return ResearchUtils.generateMissingResearchList(gate.get());
        }
        return List.of();
    }

    /** What a dust trigger turns into, whichever kind of trigger it is; shared with the multiblock category. */
    public static ItemStack resultStack(DustTrigger recipe) {
        if (recipe instanceof DustTriggerSimpleRecipe simple) {
            return simple.result();
        }
        if (recipe instanceof DustTriggerTagRecipe tag) {
            return tag.result();
        }
        if (recipe instanceof DustTriggerMultiblockRecipe multi) {
            return multi.result();
        }
        return ItemStack.EMPTY;
    }
}
