package com.leclowndu93150.thaumaturge.content.aura.node;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTLootTypes;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.ValidationContext;

/**
 * Keeps the aura node inside a jar when the jar is broken.
 *
 * <p>1.21 does this with {@code minecraft:copy_components}; 1.20.1 stacks have no component map, and the port's
 * stand-in for that function wrote nothing, so a broken jar-of-node came back as a plain jar with a freshly rolled
 * node at best. This reads the jar's block entity and writes the same {@code NODE_DATA} the item carries, which
 * {@link BlockJarNode#setPlacedBy} applies when the jar is placed again.
 */
public final class CopyNodeDataFunction implements LootItemFunction {
    public static final CopyNodeDataFunction INSTANCE = new CopyNodeDataFunction();
    public static final LootItemFunction.Builder BUILDER = () -> INSTANCE;
    public static final Serializer<CopyNodeDataFunction> SERIALIZER = new Serializer<>() {
        @Override
        public void serialize(JsonObject json, CopyNodeDataFunction value, JsonSerializationContext ctx) {}

        @Override
        public CopyNodeDataFunction deserialize(JsonObject json, JsonDeserializationContext ctx) {
            return INSTANCE;
        }
    };

    private CopyNodeDataFunction() {}

    @Override
    public LootItemFunctionType getType() {
        return TTLootTypes.COPY_NODE_DATA.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.BLOCK_ENTITY);
    }

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        if (context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof BlockEntityJarNode jar) {
            TTDataComponents.NODE_DATA.get().set(stack, jar.nodeData());
        }
        return stack;
    }
}
