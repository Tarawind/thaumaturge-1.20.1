package com.leclowndu93150.thaumaturge.content.essentia.jar;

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
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.ValidationContext;

/**
 * Keeps an essentia jar's contents and label when the jar is broken.
 *
 * <p>1.21 does this with {@code minecraft:copy_components}; 1.20.1 stacks have no component map, and the port's
 * stand-in for that function wrote nothing, so a filled jar came back empty. This reads the jar's block entity and
 * writes the same {@code ESSENTIA_CONTENTS} and {@code ASPECT_FILTER} components the item already understands, which
 * {@link AbstractBlockJar#setPlacedBy} applies when the jar is placed again.
 */
public final class CopyJarContentsFunction implements LootItemFunction {
    public static final CopyJarContentsFunction INSTANCE = new CopyJarContentsFunction();
    public static final LootItemFunction.Builder BUILDER = () -> INSTANCE;
    public static final Serializer<CopyJarContentsFunction> SERIALIZER = new Serializer<>() {
        @Override
        public void serialize(JsonObject json, CopyJarContentsFunction value, JsonSerializationContext ctx) {
            // No fields to write: the function always copies the whole jar.
        }

        @Override
        public CopyJarContentsFunction deserialize(JsonObject json, JsonDeserializationContext ctx) {
            return INSTANCE;
        }
    };

    private CopyJarContentsFunction() {}

    @Override
    public LootItemFunctionType getType() {
        return TTLootTypes.COPY_JAR_CONTENTS.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.BLOCK_ENTITY);
    }

    @Override
    public void validate(ValidationContext context) {
        // No fields to validate: the function always copies the whole jar.
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        if (context.getParamOrNull(LootContextParams.BLOCK_ENTITY) instanceof AbstractBlockEntityJar jar) {
            jar.writeItemContents(stack, context.getLevel().registryAccess());
        }
        return stack;
    }
}
