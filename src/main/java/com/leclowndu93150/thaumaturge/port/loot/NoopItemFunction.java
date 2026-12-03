package com.leclowndu93150.thaumaturge.port.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.registry.TTLootTypes;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.ValidationContext;

/**
 * Stands in for the 1.21 loot functions that read or write item data components. 1.20.1 stacks carry no components,
 * so the function is a no-op; it exists so the datagen output stays loadable.
 */
public final class NoopItemFunction implements LootItemFunction {
    public static final NoopItemFunction INSTANCE = new NoopItemFunction();
    public static final Serializer<NoopItemFunction> SERIALIZER = new Serializer<>() {
        @Override
        public void serialize(JsonObject json, NoopItemFunction value, JsonSerializationContext ctx) {}

        @Override
        public NoopItemFunction deserialize(JsonObject json, JsonDeserializationContext ctx) {
            return INSTANCE;
        }
    };
    public static final LootItemFunction.Builder BUILDER = () -> INSTANCE;

    private NoopItemFunction() {}

    @Override
    public LootItemFunctionType getType() {
        return TTLootTypes.NOOP_FUNCTION.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of();
    }

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        return stack;
    }
}
