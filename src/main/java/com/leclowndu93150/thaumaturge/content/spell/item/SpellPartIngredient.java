package com.leclowndu93150.thaumaturge.content.spell.item;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.leclowndu93150.thaumaturge.api.spell.FocusTier;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.IIngredientSerializer;

/**
 * Focus ingredient that matches any focus whose spell contains the listed parts. 1.21 models this as an
 * {@code ICustomIngredient} handed to an ingredient type; 1.20.1 has no such layer, so it is an {@link Ingredient}
 * subclass carried by {@link #SERIALIZER} through {@code CraftingHelper}'s ingredient table instead.
 */
public class SpellPartIngredient extends Ingredient {
    public static final MapCodec<SpellPartIngredient> CODEC =
            RecordCodecBuilder.mapCodec(i -> i.group(// 1.20.1's list codec already accepts a single value where a list is expected.
                            com.leclowndu93150.thaumaturge.port.PortCodecs.validate(
                                    ResourceKey.codec(SpellPart.REGISTRY_KEY).listOf(),
                                    list -> list.isEmpty()
                                            ? DataResult.error(() -> "Spell part ingredient needs at least one part")
                                            : DataResult.success(list))
                            .fieldOf("parts")
                            .forGetter(ingredient -> List.copyOf(ingredient.parts())))
                    .apply(i, list -> new SpellPartIngredient(Set.copyOf(list))));


    private static final Codec<ResourceKey<SpellPart>> PART_CODEC = ResourceKey.codec(SpellPart.REGISTRY_KEY);

    /** Accepts either a single part id or a list of them. */
    private static final Codec<List<ResourceKey<SpellPart>>> PARTS_CODEC =
            Codec.either(PART_CODEC.listOf(), PART_CODEC)
                    .xmap(
                            either -> either.map(list -> list, List::of),
                            Either::left)
                    .flatXmap(
                            list -> list.isEmpty()
                                    ? DataResult.error(() -> "Spell part ingredient needs at least one part")
                                    : DataResult.success(list),
                            DataResult::success);

    public static final IIngredientSerializer<SpellPartIngredient> SERIALIZER = new Serializer();

    private final Set<ResourceKey<SpellPart>> parts;

    private SpellPartIngredient(Set<ResourceKey<SpellPart>> parts) {
        super(Stream.empty());
        this.parts = Set.copyOf(parts);
    }

    public static Ingredient of(List<ResourceKey<SpellPart>> parts) {
        return new SpellPartIngredient(Set.copyOf(parts));
    }

    public Set<ResourceKey<SpellPart>> parts() {
        return this.parts;
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {
        Spell spell = stack == null ? null : Spells.spellOf(stack);
        if (spell == null) {
            return false;
        }
        Set<ResourceKey<SpellPart>> present = new HashSet<>();
        spell.root().forEach(node -> present.add(node.part()));
        return present.containsAll(this.parts);
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IIngredientSerializer<? extends Ingredient> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public ItemStack[] getItems() {
        return focusedStacks().toArray(ItemStack[]::new);
    }

    private Stream<ItemStack> focusedStacks() {
        return BuiltInRegistries.ITEM
                .holders()
                .filter(holder -> FocusTier.DATA_MAP.get(holder) != null)
                .map(holder -> new ItemStack(holder.value()));
    }

    public List<ItemStack> displayStacks() {
        List<ResourceKey<SpellPart>> ordered = new ArrayList<>(this.parts);
        ordered.sort((a, b) -> a.location().compareTo(b.location()));
        SpellNode chain = null;
        for (int index = ordered.size() - 1; index >= 0; index--) {
            SpellNode node = SpellNode.of(ordered.get(index));
            chain = chain == null ? node : node.then(chain);
        }
        Spell sample = Spell.empty().withRoot(SpellNode.of(Spell.ORIGIN).then(chain));
        return focusedStacks()
                .map(stack -> {
                    Spells.setSpell(stack, sample);
                    return stack;
                })
                .toList();
    }

    /** JSON and network form of the ingredient, registered as {@code thaumaturge:focus_element}. */
    public static final class Serializer implements IIngredientSerializer<SpellPartIngredient> {

        @Override
        public SpellPartIngredient parse(FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            List<ResourceKey<SpellPart>> parts = new ArrayList<>(size);
            for (int index = 0; index < size; index++) {
                parts.add(ResourceKey.create(SpellPart.REGISTRY_KEY, buf.readResourceLocation()));
            }
            return new SpellPartIngredient(Set.copyOf(parts));
        }

        @Override
        public SpellPartIngredient parse(JsonObject json) {
            return CODEC.codec()
                    .parse(JsonOps.INSTANCE, json)
                    .getOrThrow(false, message -> {
                        throw new JsonParseException("Invalid spell part ingredient: " + message);
                    });
        }

        @Override
        public void write(FriendlyByteBuf buf, SpellPartIngredient ingredient) {
            buf.writeVarInt(ingredient.parts().size());
            ingredient.parts().forEach(part -> buf.writeResourceLocation(part.location()));
        }
    }
}
