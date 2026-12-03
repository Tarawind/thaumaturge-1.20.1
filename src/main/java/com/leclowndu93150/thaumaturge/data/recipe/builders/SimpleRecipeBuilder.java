package com.leclowndu93150.thaumaturge.data.recipe.builders;

import com.leclowndu93150.thaumaturge.port.data.AdvancementHolder;
import com.leclowndu93150.thaumaturge.port.data.RecipeOutput;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class SimpleRecipeBuilder implements RecipeBuilder {
    protected final ItemStack result;
    protected boolean showNotification = true;

    protected final Map<String, Criterion> criteria = new LinkedHashMap<>();
    protected final RecipeCategory category;

    public SimpleRecipeBuilder(ItemStack result, RecipeCategory category) {
        this.result = result;
        this.category = category;
    }

    @Override
    public SimpleRecipeBuilder unlockedBy(String name, CriterionTriggerInstance criterion) {
        this.criteria.put(name, new Criterion(criterion));
        return this;
    }

    @Override
    public SimpleRecipeBuilder group(@Nullable String group) {
        return this;
    }

    public SimpleRecipeBuilder showNotification(boolean showNotification) {
        this.showNotification = showNotification;
        return this;
    }

    @Override
    public Item getResult() {
        return this.result.getItem();
    }

    /* 1.20.1 drives builders through Consumer<FinishedRecipe>; wrap it so the ported builders keep the 1.21 sink. */

    @Override
    public void save(Consumer<FinishedRecipe> consumer) {
        save(RecipeOutput.of(consumer), defaultId());
    }

    @Override
    public void save(Consumer<FinishedRecipe> consumer, String id) {
        save(RecipeOutput.of(consumer), ResourceLocation.parse(id));
    }

    @Override
    public void save(Consumer<FinishedRecipe> consumer, ResourceLocation id) {
        save(RecipeOutput.of(consumer), id);
    }

    /** Resolves the default id and hands off to the type-specific writer below. */
    public void save(RecipeOutput output) {
        save(output, defaultId());
    }

    public void save(RecipeOutput output, String id) {
        save(output, ResourceLocation.parse(id));
    }

    /** Builders that can write their recipe type override this one. */
    public void save(RecipeOutput output, ResourceLocation id) {
        throw new UnsupportedOperationException(
                getClass().getSimpleName() + " does not write its recipe type yet");
    }

    protected ResourceLocation defaultId() {
        return RecipeBuilder.getDefaultRecipeId(getResult());
    }

    protected @Nullable AdvancementHolder buildAdvancement(RecipeOutput output, ResourceLocation id) {
        if (this.criteria.isEmpty()) {
            return null;
        }
        Advancement.Builder builder = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id));
        this.criteria.forEach((name, criterion) -> builder.addCriterion(name, criterion.getTrigger()));
        ResourceLocation advancementId = id.withPrefix("recipes/" + this.category.getFolderName() + "/");
        return new AdvancementHolder(advancementId, builder.build(advancementId), builder);
    }
}
