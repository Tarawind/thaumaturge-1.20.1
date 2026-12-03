package com.leclowndu93150.thaumaturge.compat.jei.ingredient;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import net.minecraft.core.Holder;

/** Aspects as a first-class JEI ingredient, so composition and construct recipes can show them as slots. */
public final class AspectIngredientType implements IIngredientTypeWithSubtypes<Holder<IAspect>, AspectInstance> {
    public static final AspectIngredientType INSTANCE = new AspectIngredientType();
    public static final String UID = "thaumaturge:aspect";

    private AspectIngredientType() {}

    @Override
    @SuppressWarnings("unchecked")
    public Class<? extends Holder<IAspect>> getIngredientBaseClass() {
        return (Class<? extends Holder<IAspect>>) (Class<?>) Holder.class;
    }

    @Override
    public Holder<IAspect> getBase(AspectInstance ingredient) {
        return ingredient.aspect();
    }

    /** The default aspect ingredient: a single point of the given aspect. */
    public AspectInstance getDefaultIngredient(Holder<IAspect> base) {
        return new AspectInstance(base, 1);
    }

    @Override
    public Class<? extends AspectInstance> getIngredientClass() {
        return AspectInstance.class;
    }

    /** The ingredient id; aspect ingredients have no separate registry name. */
    public String getUid() {
        return UID;
    }
}
