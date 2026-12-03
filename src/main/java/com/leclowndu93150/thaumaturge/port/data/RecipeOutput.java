package com.leclowndu93150.thaumaturge.port.data;

import java.util.Arrays;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.common.crafting.conditions.ICondition;

/**
 * 1.20.1 stand-in for the 1.21 datagen {@code RecipeOutput}. 1.20.1 recipe providers take a
 * {@code Consumer<FinishedRecipe>}, so this wraps that sink and keeps the 1.21 call shape
 * {@code accept(id, recipe, advancement)}.
 */
public class RecipeOutput implements Consumer<FinishedRecipe> {

    private final Consumer<FinishedRecipe> sink;
    private final ICondition[] conditions;
    private final HolderLookup.Provider registries;

    public RecipeOutput(Consumer<FinishedRecipe> sink) {
        this(sink, null, new ICondition[0]);
    }

    private RecipeOutput(Consumer<FinishedRecipe> sink, @Nullable HolderLookup.Provider registries, ICondition[] conditions) {
        this.sink = sink;
        this.registries = registries;
        this.conditions = conditions;
    }

    public static RecipeOutput of(Consumer<FinishedRecipe> sink) {
        return new RecipeOutput(sink);
    }

    /** Registers the lookup recipes are encoded against, so registry-backed codecs (aspects) can be written. */
    public static RecipeOutput of(Consumer<FinishedRecipe> sink, HolderLookup.Provider registries) {
        return new RecipeOutput(sink, registries, new ICondition[0]);
    }

    public Advancement.Builder advancement() {
        return Advancement.Builder.advancement();
    }

    /** Every recipe accepted through the returned output is wrapped in a Forge conditional recipe. */
    public RecipeOutput withConditions(ICondition... extra) {
        if (extra.length == 0) {
            return this;
        }
        ICondition[] merged = Arrays.copyOf(this.conditions, this.conditions.length + extra.length);
        System.arraycopy(extra, 0, merged, this.conditions.length, extra.length);
        return new RecipeOutput(this.sink, this.registries, merged);
    }

    private void write(FinishedRecipe recipe) {
        sink.accept(conditions.length == 0 ? recipe : new ConditionalFinishedRecipe(recipe, conditions));
    }

    @Override
    public void accept(FinishedRecipe recipe) {
        write(recipe);
    }

    /** Writes an already-finished recipe. */
    public void accept(ResourceLocation id, FinishedRecipe recipe, @Nullable AdvancementHolder holder) {
        write(recipe);
    }

    /** Writes a live recipe through its type's codec. */
    public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder holder) {
        write(new PortFinishedRecipe(id, recipe, holder, this.registries));
    }
}
