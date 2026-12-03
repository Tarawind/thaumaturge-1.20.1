package com.leclowndu93150.thaumaturge.content.recipe.label;
import net.minecraft.resources.ResourceLocation;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.capability.PortCapabilities;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import com.leclowndu93150.thaumaturge.api.essentia.IItemEssentia;
import com.leclowndu93150.thaumaturge.content.item.LabelItem;
import com.leclowndu93150.thaumaturge.content.recipe.SimpleRecipeSerializer;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import net.minecraft.core.RegistryAccess;

public final class LabelFilterRecipe extends CustomRecipe {
    public static final LabelFilterRecipe INSTANCE = new LabelFilterRecipe(TTIds.rl("label_filter"));
    public static final MapCodec<LabelFilterRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, LabelFilterRecipe> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<LabelFilterRecipe> SERIALIZER =
            new SimpleRecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private LabelFilterRecipe(ResourceLocation id) {
        super(TTIds.rl("label_filter"), CraftingBookCategory.MISC);
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        return checkAndGetAspectFromInput(input) != null;
    }

    private @Nullable Holder<IAspect> checkAndGetAspectFromInput(CraftingContainer input) {
        boolean hasLabel = false;
        Holder<IAspect> aspect = null;
        for (int slot = 0; slot < input.getContainerSize(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.is(TTItems.LABEL.get())) {
                if (hasLabel) return null;
                hasLabel = true;
                continue;
            }

            if (stack.is(TTItems.PHIAL.get())) {
                if (aspect != null) return null;
                IItemEssentia essentia = PortCapabilities.get(stack, EssentiaCapabilities.CONTAINER);
                if (essentia == null || essentia.getAspects().isEmpty()) return null;
                aspect = essentia.getAspects().entries().get(0).aspect();
            } else if (!stack.isEmpty()) {
                return null;
            }
        }
        if (!hasLabel) return null;
        return aspect;
    }

    @Override
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        Holder<IAspect> aspect = checkAndGetAspectFromInput(input);
        if (aspect == null) return ItemStack.EMPTY;
        return LabelItem.withAspect(aspect);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
        NonNullList<ItemStack> result = NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);

        for (int slot = 0; slot < result.size(); ++slot) {
            ItemStack item = input.getItem(slot);
            if (item.is(TTItems.PHIAL.get())) result.set(slot, item.copyWithCount(1));
            else result.set(slot, item.hasCraftingRemainingItem() ? item.getCraftingRemainingItem() : ItemStack.EMPTY);
        }

        return result;
    }
}
