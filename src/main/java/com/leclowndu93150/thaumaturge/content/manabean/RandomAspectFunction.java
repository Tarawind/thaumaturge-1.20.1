package com.leclowndu93150.thaumaturge.content.manabean;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTLootTypes;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.ValidationContext;
import org.jspecify.annotations.Nullable;

/**
 * Gives a dropped mana bean its own random aspect.
 *
 * <p>Mana pods used to copy the pod's aspect onto every bean. The bean is now a wild sample: each bean rolls a fresh
 * aspect when the pod is broken, so a stand of pods yields a mixed handful instead of copies of one aspect. The roll
 * is uniform over the aspect registry, the same pool {@link ItemManaBean}'s inventory tick uses when an old bean has
 * no aspect at all.
 */
public final class RandomAspectFunction implements LootItemFunction {
    public static final RandomAspectFunction INSTANCE = new RandomAspectFunction();
    public static final LootItemFunction.Builder BUILDER = () -> INSTANCE;
    public static final Serializer<RandomAspectFunction> SERIALIZER = new Serializer<>() {
        @Override
        public void serialize(JsonObject json, RandomAspectFunction value, JsonSerializationContext ctx) {}

        @Override
        public RandomAspectFunction deserialize(JsonObject json, JsonDeserializationContext ctx) {
            return INSTANCE;
        }
    };

    private RandomAspectFunction() {}

    @Override
    public LootItemFunctionType getType() {
        return TTLootTypes.RANDOM_ASPECT.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.ORIGIN);
    }

    @Override
    public void validate(ValidationContext context) {}

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        Holder<IAspect> aspect = roll(context.getLevel().registryAccess(), context.getRandom());
        if (aspect != null) {
            TTDataComponents.CRYSTAL_ASPECT.get().set(stack, new AspectInstance(aspect, 1));
        }
        return stack;
    }

    /** One uniform draw from every registered aspect, or null when the registry is empty. */
    public static @Nullable Holder<IAspect> roll(HolderLookup.Provider registries, RandomSource random) {
        List<Holder.Reference<IAspect>> aspects = registries
                .lookupOrThrow(IAspect.REGISTRY_KEY)
                .listElements()
                .toList();
        if (aspects.isEmpty()) {
            return null;
        }
        return aspects.get(random.nextInt(aspects.size()));
    }
}
