package com.leclowndu93150.thaumaturge.content.recipe.workbench;

import com.leclowndu93150.thaumaturge.port.PortCodecs;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.recipe.IArcaneCraftingInput;
import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import com.leclowndu93150.thaumaturge.content.recipe.SimpleRecipeSerializer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.NonNullList;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.RecipeMatcher;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ArcaneShapelessCraftingRecipe extends ArcaneCraftingRecipe {
    public static final MapCodec<ArcaneShapelessCraftingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec((i) -> i.group(
                    Codec.STRING.optionalFieldOf("group", "").forGetter((o) -> o.group),
                    ExtraCodecs.POSITIVE_INT.fieldOf("vis").forGetter(o -> o.vis),
                    ResearchGate.CODEC.optionalFieldOf("research").forGetter(o -> o.gate),
                    ArcaneCraftingRecipe.PRIMAL_ASPECTS_CODEC
                            .fieldOf("crystals")
                            .forGetter(o -> o.aspects),
                    ItemStack.CODEC.fieldOf("result").forGetter((o) -> o.result),
                    Codec.list(PortCodecs.INGREDIENT)
                            .fieldOf("ingredients")
                            .forGetter((o) -> o.ingredients))
            .apply(i, ArcaneShapelessCraftingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArcaneShapelessCraftingRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8,
                    (o) -> o.group,
                    ByteBufCodecs.VAR_INT,
                    (o) -> o.vis,
                    ByteBufCodecs.optional(ResearchGate.STREAM_CODEC),
                    o -> o.gate,
                    AspectList.STREAM_CODEC,
                    o -> o.aspects,
                    com.leclowndu93150.thaumaturge.port.PortCodecs.ITEM_STACK,
                    (o) -> o.result,
                    PortCodecs.INGREDIENT_STREAM.apply(ByteBufCodecs.list()),
                    (o) -> o.ingredients,
                    ArcaneShapelessCraftingRecipe::new);

    public static final RecipeSerializer<ArcaneShapelessCraftingRecipe> SERIALIZER =
            new SimpleRecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    private final ItemStack result;
    private final List<Ingredient> ingredients;

    public ArcaneShapelessCraftingRecipe(
            String group,
            int vis,
            Optional<ResearchGate> researchGate,
            AspectList aspects,
            ItemStack result,
            List<Ingredient> ingredients) {
        super(group, vis, researchGate, aspects);
        this.result = result;
        this.ingredients = ingredients;
    }

    @Override
    public @NonNull RecipeSerializer<ArcaneShapelessCraftingRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public boolean matches(IArcaneCraftingInput input, Level level) {
        if (this.ingredients.isEmpty() || input.ingredientCount() != this.ingredients.size()) {
            return false;
        } else if (input.size() == 1 && this.ingredients.size() == 1) {
            return this.ingredients.get(0).test(input.getItem(0));
        } else {
            // RecipeMatcher only calls Ingredient#test. Asking StackedContents instead builds each
            // ingredient's stacking ids, and a modded ingredient with a broken id cache (the
            // Index 4 out of bounds for length 4 crash) takes the whole screen down with it.
            ArrayList<ItemStack> nonEmptyItems = new ArrayList<>(input.ingredientCount());

            for (ItemStack item : input.items().subList(0, input.width() * input.height())) {
                if (!item.isEmpty()) {
                    nonEmptyItems.add(item);
                }
            }

            return RecipeMatcher.findMatches(nonEmptyItems, this.ingredients) != null;
        }
    }

    public @Nullable ItemStack result() {
        return this.result;
    }

    public List<Ingredient> ingredients() {
        return this.ingredients;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.addAll(this.ingredients);
        return list;
    }

    @Override
    public ItemStack assemble(IArcaneCraftingInput input, RegistryAccess registries) {
        return assembleResult(this.result, input);
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return this.result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= this.ingredients.size();
    }
}
