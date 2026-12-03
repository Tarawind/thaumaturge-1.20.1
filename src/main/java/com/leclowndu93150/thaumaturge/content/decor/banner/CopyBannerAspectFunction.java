package com.leclowndu93150.thaumaturge.content.decor.banner;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTLootTypes;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.ValidationContext;

/**
 * Keeps the aspect painted on a banner when the banner is broken.
 *
 * <p>1.21 does this with {@code minecraft:copy_components}; 1.20.1 stacks have no component map, and the port's
 * stand-in for that function wrote nothing, so a banner with an aspect came back blank. This reads the banner's block
 * entity and writes the same aspect onto the drop, which {@link AbstractBannerBlock#setPlacedBy} reads back when the
 * banner is placed again.
 */
public final class CopyBannerAspectFunction implements LootItemFunction {
    public static final CopyBannerAspectFunction INSTANCE = new CopyBannerAspectFunction();
    public static final LootItemFunction.Builder BUILDER = () -> INSTANCE;
    public static final Serializer<CopyBannerAspectFunction> SERIALIZER = new Serializer<>() {
        @Override
        public void serialize(JsonObject json, CopyBannerAspectFunction value, JsonSerializationContext ctx) {}

        @Override
        public CopyBannerAspectFunction deserialize(JsonObject json, JsonDeserializationContext ctx) {
            return INSTANCE;
        }
    };

    private CopyBannerAspectFunction() {}

    @Override
    public LootItemFunctionType getType() {
        return TTLootTypes.COPY_BANNER_ASPECT.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.BLOCK_ENTITY);
    }

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        if (context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof BlockEntityBanner banner) {
            ResourceKey<IAspect> aspect = banner.aspect();
            if (aspect != null) {
                TTDataComponents.BANNER_ASPECT.get().set(stack, aspect);
            }
        }
        return stack;
    }
}
