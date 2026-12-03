package com.leclowndu93150.thaumaturge.port.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.RecipeDecode;
import com.leclowndu93150.thaumaturge.port.recipe.PortRecipeIds;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.RegistryOps;
import javax.annotation.Nullable;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * 1.20.1 adapter for the 1.21 codec-shaped recipe serializers: {@link RecipeSerializer} still wants
 * {@code fromJson}/{@code fromNetwork}/{@code toNetwork} here, so they are derived from the {@link MapCodec} and
 * {@link StreamCodec} the ported recipe types already declare.
 */
public interface PortRecipeSerializer<T extends Recipe<?>> extends RecipeSerializer<T> {

    MapCodec<T> codec();

    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec();

    @Override
    default T fromJson(ResourceLocation id, JsonObject json) {
        // Registry-aware, like the encode side: the recipe codecs reference datapack registries (aspects, spell parts).
        T recipe = codec().codec()
                .parse(RecipeDecode.ops(), json)
                .getOrThrow(false, message -> {
                    throw new JsonParseException("Could not parse recipe " + id + ": " + message);
                });
        // The recipe is synced to clients under this id; 1.20.1 reads it back off the recipe itself.
        return PortRecipeIds.assign(recipe, id);
    }

    /** Writes the recipe body (without the {@code type} key); used by the datagen writers. */
    default void toJson(JsonObject json, T value, @Nullable net.minecraft.core.HolderLookup.Provider registries) {
        com.mojang.serialization.DynamicOps<com.google.gson.JsonElement> ops =
                registries == null ? JsonOps.INSTANCE : RegistryOps.create(JsonOps.INSTANCE, registries);
        DataResult<com.google.gson.JsonElement> encoded = codec().codec().encodeStart(ops, value);
        // A failed encode used to be dropped, which wrote recipes with no body at all.
        if (!(encoded.result().orElse(null) instanceof JsonObject body)) {
            throw new IllegalStateException("Could not write recipe " + value + ": "
                    + encoded.error().map(error -> error.message()).orElse("not a JSON object"));
        }
        body.entrySet().forEach(entry -> json.add(entry.getKey(), entry.getValue()));
    }

    @Override
    default T fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
        try {
            T recipe = streamCodec().decode(new RegistryFriendlyByteBuf(buf, PortUtil.registries()));
            return PortRecipeIds.assign(recipe, id);
        } catch (RuntimeException error) {
            // The client drops the connection when a recipe body fails to decode; name the recipe before it does.
            com.mojang.logging.LogUtils.getLogger()
                    .error("Could not decode recipe {} from the recipe sync", id, error);
            throw error;
        }
    }

    @Override
    default void toNetwork(FriendlyByteBuf buf, T value) {
        streamCodec().encode(new RegistryFriendlyByteBuf(buf, PortUtil.registries()), value);
    }
}
