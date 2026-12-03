package com.leclowndu93150.thaumaturge.compat.jei.category;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.recipe.Blueprint;
import com.leclowndu93150.thaumaturge.api.recipe.BlueprintPart;
import com.leclowndu93150.thaumaturge.api.recipe.BlueprintSource;
import com.leclowndu93150.thaumaturge.api.recipe.BlueprintTarget;
import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import com.leclowndu93150.thaumaturge.compat.jei.ThaumaturgeJeiPlugin;
import com.leclowndu93150.thaumaturge.compat.jei.drawables.AlphaDrawable;
import com.leclowndu93150.thaumaturge.compat.jei.utils.ResearchUtils;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerMultiblockRecipe;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.jspecify.annotations.Nullable;

/**
 * Salis mundus multiblocks (the infusion altar and friends): the blueprint drawn as a rotating block preview with
 * the ingredients it needs, so a player can copy the shape straight out of JEI.
 */
public final class MultiblockCategory implements IRecipeCategory<DustTriggerMultiblockRecipe> {
    public static final RecipeType<DustTriggerMultiblockRecipe> TYPE =
            ThaumaturgeJeiPlugin.type("multiblock_dust_trigger", DustTriggerMultiblockRecipe.class);

    private static final int WIDTH = 144;
    private static final int HEIGHT = 108;

    private static final IDrawable RESULT_ICON = new AlphaDrawable(
            new ResourceLocation(TTIds.MODID, "textures/gui/gui_researchbook_overlay.png"), 41, 7, 30, 30);
    private static final IDrawable ARROW = new AlphaDrawable(
            new ResourceLocation(TTIds.MODID, "textures/gui/gui_researchbook_overlay.png"), 199, 168, 26, 26);

    private static final int DUST_SLOT_X = WIDTH / 2 - ARROW.getWidth() / 2 - 20 - 18;
    private static final int DUST_SLOT_Y = -3;
    private static final int RESULT_SLOT_X = 118;
    private static final int RESULT_SLOT_Y = HEIGHT / 2 - 9;

    private static final float PREVIEW_CENTER_X = (WIDTH - 35) / 2.0F;
    private static final float PREVIEW_CENTER_Y = (HEIGHT + 5) / 2.0F;
    private static final float PREVIEW_SCALE = 15.0F;
    private static final float PREVIEW_ROT_X = 25.0F;
    private static final float PREVIEW_DEPTH = 200.0F;

    private final IDrawable background;
    private final IDrawable icon;
    private final BlockEntityInfusionMatrix matrixPreview =
            new BlockEntityInfusionMatrix(BlockPos.ZERO, TTBlocks.INFUSION_MATRIX.get().defaultBlockState());
    private int rotation = 0;

    public MultiblockCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = helper.createDrawableItemStack(new ItemStack(TTItems.SALIS_MUNDUS.get()));
    }

    @Override
    public RecipeType<DustTriggerMultiblockRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.thaumaturge.category.multiblock_dust_trigger");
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
    public void setRecipe(IRecipeLayoutBuilder builder, DustTriggerMultiblockRecipe recipe, IFocusGroup focuses) {
        Component usage = Component.translatable("jei.thaumaturge.dust_trigger.target.multiblock");
        builder.addSlot(RecipeIngredientRole.INPUT, DUST_SLOT_X + 1, DUST_SLOT_Y + 1)
                .addItemStack(new ItemStack(TTItems.SALIS_MUNDUS.get()))
                .addTooltipCallback((view, tooltip) -> tooltip.add(usage));

        Blueprint blueprint = lookupBlueprint(recipe.blueprintId());
        ItemStack result = recipe.result();
        if (!result.isEmpty() && !isKeptBlueprintInput(blueprint, result)) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, RESULT_SLOT_X + 1, RESULT_SLOT_Y + 1)
                    .addItemStack(result);
        }

        Object2IntMap<BlueprintSource> inputMap = new Object2IntOpenHashMap<>();
        if (blueprint != null) {
            for (int y = 0; y < blueprint.ySize(); y++) {
                for (int x = 0; x < blueprint.xSize(); x++) {
                    for (int z = 0; z < blueprint.zSize(); z++) {
                        BlueprintPart part = blueprint.cell(y, x, z);
                        if (part != null && !part.source().getRepresentations().isEmpty()) {
                            inputMap.computeInt(part.source(), (key, val) -> val == null ? 1 : val + 1);
                        }
                    }
                }
            }
        }
        List<Object2IntMap.Entry<BlueprintSource>> sortedInputs = new ArrayList<>(inputMap.object2IntEntrySet());
        sortedInputs.sort(Comparator.comparingInt(Object2IntMap.Entry::getIntValue));
        Collections.reverse(sortedInputs);
        int index = 0;
        for (Object2IntMap.Entry<BlueprintSource> entry : sortedInputs) {
            List<ItemStack> stacks = entry.getKey().getRepresentations();
            int count = entry.getIntValue();
            builder.addSlot(RecipeIngredientRole.INPUT, 5 + index * 20, HEIGHT - 20)
                    .addItemStacks(stacks.stream()
                            .map(stack -> stack.copyWithCount(count))
                            .toList());
            index++;
        }
    }

    @Override
    public void draw(
            DustTriggerMultiblockRecipe recipe, IRecipeSlotsView slots, GuiGraphics gui, double mouseX, double mouseY) {
        Blueprint blueprint = lookupBlueprint(recipe.blueprintId());
        ItemStack result = recipe.result();
        if (!result.isEmpty() && !isKeptBlueprintInput(blueprint, result)) {
            RESULT_ICON.draw(gui, RESULT_SLOT_X - 6, RESULT_SLOT_Y - 6);
        }
        ARROW.draw(gui, WIDTH / 2 - ARROW.getWidth() / 2 - 20, 0);
        if (!recipe.doesPassGate(Minecraft.getInstance().player)) {
            gui.renderItem(Items.BARRIER.getDefaultInstance(), WIDTH / 2 - ARROW.getWidth() / 2 - 14, 4);
        }
        drawBlueprintPreview(blueprint, gui);
    }

    private void drawBlueprintPreview(@Nullable Blueprint blueprint, GuiGraphics gui) {
        if (blueprint == null) {
            return;
        }
        Map<BlockPos, BlockState> blocks = new HashMap<>();
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (int y = 0; y < blueprint.ySize(); y++) {
            for (int x = 0; x < blueprint.xSize(); x++) {
                for (int z = 0; z < blueprint.zSize(); z++) {
                    BlueprintPart part = blueprint.cell(y, x, z);
                    if (part != null) {
                        int py = -y + (blueprint.ySize() - 1);
                        blocks.put(new BlockPos(x, py, z), part.source().getState());
                        minX = Math.min(minX, x);
                        maxX = Math.max(maxX, x);
                        minY = Math.min(minY, py);
                        maxY = Math.max(maxY, py);
                        minZ = Math.min(minZ, z);
                        maxZ = Math.max(maxZ, z);
                    }
                }
            }
        }
        if (blocks.isEmpty()) {
            return;
        }
        float centerX = (minX + maxX + 1) / 2.0F;
        float centerY = (minY + maxY + 1) / 2.0F;
        float centerZ = (minZ + maxZ + 1) / 2.0F;

        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        MultiBufferSource.BufferSource buffers = gui.bufferSource();
        PoseStack pose = gui.pose();
        pose.pushPose();
        pose.translate(PREVIEW_CENTER_X, PREVIEW_CENTER_Y, PREVIEW_DEPTH);
        pose.scale(PREVIEW_SCALE, -PREVIEW_SCALE, PREVIEW_SCALE);
        pose.mulPose(Axis.XP.rotationDegrees(PREVIEW_ROT_X));
        pose.mulPose(Axis.YP.rotationDegrees(rotation / 8F + 90));
        pose.translate(-centerX, -centerY, -centerZ);
        Lighting.setupFor3DItems();
        for (Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
            BlockPos blockPos = entry.getKey();
            pose.pushPose();
            pose.translate(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            BlockState state = entry.getValue();
            if (state.is(TTBlocks.INFUSION_MATRIX.get())) {
                Minecraft.getInstance()
                        .getBlockEntityRenderDispatcher()
                        .renderItem(
                                matrixPreview, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            } else {
                dispatcher.renderSingleBlock(
                        state,
                        pose,
                        buffers,
                        LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY,
                        ModelData.EMPTY,
                        null);
            }
            pose.popPose();
        }
        buffers.endBatch();
        pose.popPose();
        rotation++;
    }

    private static boolean isKeptBlueprintInput(@Nullable Blueprint blueprint, ItemStack stack) {
        if (blueprint == null || stack.isEmpty()) {
            return false;
        }
        for (int y = 0; y < blueprint.ySize(); y++) {
            for (int x = 0; x < blueprint.xSize(); x++) {
                for (int z = 0; z < blueprint.zSize(); z++) {
                    BlueprintPart part = blueprint.cell(y, x, z);
                    if (part == null || !(part.target() instanceof BlueprintTarget.Keep)) {
                        continue;
                    }
                    for (ItemStack representation : part.source().getRepresentations()) {
                        if (ItemStack.isSameItemSameTags(stack, representation)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private @Nullable Blueprint lookupBlueprint(ResourceLocation blueprintId) {
        RegistryAccess access = ThaumaturgeJeiPlugin.clientRegistryAccess();
        if (access == null) {
            return null;
        }
        ResourceKey<Blueprint> key = ResourceKey.create(Blueprint.REGISTRY_KEY, blueprintId);
        return access.lookup(Blueprint.REGISTRY_KEY)
                .flatMap(lookup -> lookup.get(key))
                .map(Holder::value)
                .orElse(null);
    }

    @Override
    public List<Component> getTooltipStrings(
            DustTriggerMultiblockRecipe recipe, IRecipeSlotsView slots, double mouseX, double mouseY) {
        Optional<ResearchGate> gate = recipe.researchGate();
        boolean locked = !recipe.doesPassGate(Minecraft.getInstance().player);
        int barrierX = WIDTH / 2 - ARROW.getWidth() / 2 - 14;
        if (locked
                && gate.isPresent()
                && mouseX > barrierX
                && mouseX < barrierX + 18
                && mouseY > 4
                && mouseY < 20) {
            return ResearchUtils.generateMissingResearchList(gate.get());
        }
        return List.of();
    }
}
