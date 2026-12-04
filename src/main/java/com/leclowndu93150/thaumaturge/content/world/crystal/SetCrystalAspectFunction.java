package com.leclowndu93150.thaumaturge.content.world.crystal;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTLootTypes;
import com.mojang.logging.LogUtils;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import org.slf4j.Logger;

/**
 * Stamps the crystal a table is about to drop with the aspect that table names.
 *
 * <p>The 1.21.1 tables set the {@code crystal_aspect} component with {@code minecraft:set_components}. 1.20.1 has no
 * such loot function, and the port's stand-in did nothing, so every mined cluster dropped an aspectless stack and the
 * item rendered as "Unknown Vis Crystal". This writes the same value through the port's component shim.
 *
 * <p>The aspect is spelled out in the JSON rather than read from the broken block: the same item is dropped by a block
 * (the clusters, taint rock) and by an entity (the thaumic slime), and the entity has no block to ask.
 */
public final class SetCrystalAspectFunction implements LootItemFunction {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String ASPECT_FIELD = "aspect";

    public static final Serializer<SetCrystalAspectFunction> SERIALIZER = new Serializer<>() {
        @Override
        public void serialize(JsonObject json, SetCrystalAspectFunction value, JsonSerializationContext ctx) {
            json.addProperty(ASPECT_FIELD, value.aspect.location().toString());
        }

        @Override
        public SetCrystalAspectFunction deserialize(JsonObject json, JsonDeserializationContext ctx) {
            ResourceLocation id = new ResourceLocation(GsonHelper.getAsString(json, ASPECT_FIELD));
            return new SetCrystalAspectFunction(ResourceKey.create(IAspect.REGISTRY_KEY, id));
        }
    };

    private final ResourceKey<IAspect> aspect;

    public SetCrystalAspectFunction(ResourceKey<IAspect> aspect) {
        this.aspect = aspect;
    }

    public static LootItemFunction.Builder setAspect(ResourceKey<IAspect> aspect) {
        return () -> new SetCrystalAspectFunction(aspect);
    }

    /** Package-private: the test asserts the serializer keeps this value, nothing else reads it. */
    ResourceKey<IAspect> aspect() {
        return aspect;
    }

    @Override
    public LootItemFunctionType getType() {
        return TTLootTypes.CRYSTAL_ASPECT.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of();
    }

    @Override
    public void validate(ValidationContext context) {
        // The aspect is a registry lookup done when the drop rolls, not a table reference validation can resolve here.
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        Holder<IAspect> holder = context.getLevel()
                .registryAccess()
                .lookupOrThrow(IAspect.REGISTRY_KEY)
                .get(aspect)
                .orElse(null);
        if (holder == null) {
            LOG.warn("Crystal table names aspect {} but it is not in the registry; the drop has no aspect", aspect.location());
            return stack;
        }
        TTDataComponents.CRYSTAL_ASPECT.get().set(stack, new AspectInstance(holder, 1));
        return stack;
    }
}
