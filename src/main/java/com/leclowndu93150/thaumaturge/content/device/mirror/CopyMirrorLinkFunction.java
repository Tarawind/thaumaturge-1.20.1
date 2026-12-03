package com.leclowndu93150.thaumaturge.content.device.mirror;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTLootTypes;
import java.util.Set;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.ValidationContext;

/**
 * Keeps a linked mirror's link when it is broken.
 *
 * <p>1.21 does this with {@code minecraft:copy_components} over the mirror's implicit components; 1.20.1 stacks have
 * no component map, so this reads the block entity's link and writes it onto the drop, which is what
 * {@link BlockMirror#setPlacedBy} reads back when the mirror is placed again.
 */
public final class CopyMirrorLinkFunction implements LootItemFunction {
    public static final CopyMirrorLinkFunction INSTANCE = new CopyMirrorLinkFunction();
    public static final LootItemFunction.Builder BUILDER = () -> INSTANCE;
    public static final Serializer<CopyMirrorLinkFunction> SERIALIZER = new Serializer<>() {
        @Override
        public void serialize(JsonObject json, CopyMirrorLinkFunction value, JsonSerializationContext ctx) {}

        @Override
        public CopyMirrorLinkFunction deserialize(JsonObject json, JsonDeserializationContext ctx) {
            return INSTANCE;
        }
    };

    private CopyMirrorLinkFunction() {}

    @Override
    public LootItemFunctionType getType() {
        return TTLootTypes.COPY_MIRROR_LINK.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.BLOCK_ENTITY);
    }

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        if (context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof BlockEntityMirrorBase mirror
                && mirror.link() != null) {
            // Keep the stored link even when the partner is unloaded or no longer reciprocal: breaking the mirror is
            // exactly when that stored address needs to survive, and the block entity itself owns the data.
            GlobalPos link = mirror.link();
            TTDataComponents.MIRROR_LINK.get().set(stack, link);
        }
        return stack;
    }
}
