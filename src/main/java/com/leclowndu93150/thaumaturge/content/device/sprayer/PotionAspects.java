package com.leclowndu93150.thaumaturge.content.device.sprayer;

import com.leclowndu93150.thaumaturge.api.aspect.AspectIndexAccess;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.Aspects;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import com.leclowndu93150.thaumaturge.port.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import com.leclowndu93150.thaumaturge.port.component.PotionContents;

final class PotionAspects {
    private static final int REDUCTION_PERCENT = 66;
    private static final int PERCENT = 100;
    private static final int ALKIMIA_PER_REAGENT = 3;
    private static final int FALLBACK_AMOUNT = 5;
    private static final int ASPECT_CAP = 10;
    private static final int MAX_SEARCH_LEVEL = 16;

    private PotionAspects() {}

    static AspectList of(ServerLevel level, ItemStack stack) {
        Optional<Holder<Potion>> potion = DataComponents.POTION_CONTENTS.get().getOrDefault(stack, PotionContents.EMPTY)
                .potion();
        List<ItemStack> reagents = potion.isPresent() ? reagentsAlongRoute(level, potion.get()) : List.of();
        if (reagents.isEmpty()) {
            return fallback(level);
        }
        return trimToCap(reduce(total(level, reagents)));
    }

    private static AspectList fallback(ServerLevel level) {
        return AspectList.EMPTY
                .add(aspect(level, TTAspects.PRAECANTATIO), FALLBACK_AMOUNT)
                .add(aspect(level, TTAspects.ALKIMIA), FALLBACK_AMOUNT);
    }

    private static Holder<IAspect> aspect(ServerLevel level, ResourceKey<IAspect> key) {
        Holder<IAspect> holder = Aspects.resolve(level, key);
        if (holder == null) {
            throw new IllegalStateException("Aspect " + key.location() + " is not registered");
        }
        return holder;
    }

    private static AspectList total(ServerLevel level, List<ItemStack> reagents) {
        Holder<IAspect> alkimia = aspect(level, TTAspects.ALKIMIA);
        AspectList sum = AspectList.EMPTY;
        for (ItemStack reagent : reagents) {
            sum = sum.add(AspectIndexAccess.of(reagent)).add(alkimia, ALKIMIA_PER_REAGENT);
        }
        return sum;
    }

    private static AspectList reduce(AspectList sum) {
        AspectList reduced = AspectList.EMPTY;
        for (AspectInstance entry : sum.entries()) {
            int remaining = entry.amount() - entry.amount() * REDUCTION_PERCENT / PERCENT;
            if (remaining > 0) {
                reduced = reduced.add(entry.aspect(), remaining);
            }
        }
        return reduced;
    }

    private static AspectList trimToCap(AspectList list) {
        AspectList trimmed = list;
        while (trimmed.size() > ASPECT_CAP) {
            AspectInstance weakest = trimmed.entries().get(0);
            for (AspectInstance entry : trimmed.entries()) {
                if (entry.amount() < weakest.amount()) {
                    weakest = entry;
                }
            }
            trimmed = trimmed.without(weakest.aspect());
        }
        return trimmed;
    }

    private static List<ItemStack> reagentsAlongRoute(ServerLevel level, Holder<Potion> target) {
        // Parked: 1.20.1 keeps its brewing mixes in a private static list, and PotionBrewing.Mix is generic
        // (T from, Ingredient ingredient, T to), so an @Accessor cannot be generated for the two holders - the
        // mixin annotation processor cannot resolve a field whose type is a type variable. The upstream accessor
        // was therefore dropped instead of being shipped broken; the sprayer offers no extra reagents.
        return List.of();
    }
}
