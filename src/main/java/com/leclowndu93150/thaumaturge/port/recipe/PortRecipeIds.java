package com.leclowndu93150.thaumaturge.port.recipe;

import com.leclowndu93150.thaumaturge.port.WeakIdentityCache;
import com.mojang.logging.LogUtils;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import org.slf4j.Logger;

/**
 * 1.20.1 asks every recipe for its own id ({@link Recipe#getId()}) when the recipe list is written to the client. The
 * ported 1.21 recipe classes have no id field, so the 1.20.1 serializers remember the id the recipe was decoded under
 * and hand it back here. Without it every custom recipe reports an empty id, which makes the recipe sync throw
 * {@code Duplicate recipe ignored with ID minecraft:} on the client and drops the client from the world.
 *
 * <p>Ids are keyed by identity, not by equality: a recipe type that ever becomes a record would otherwise share one id
 * between equal instances and sync a recipe under another recipe's name. The cache holds recipes weakly, so a datapack
 * reload does not leave the previous recipe set behind.
 */
public final class PortRecipeIds {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation UNSET = new ResourceLocation("");
    private static final WeakIdentityCache<Recipe<?>, ResourceLocation> IDS = new WeakIdentityCache<>();
    private static final Set<Class<?>> WARNED = ConcurrentHashMap.newKeySet();

    private PortRecipeIds() {}

    public static <T extends Recipe<?>> T assign(T recipe, ResourceLocation id) {
        IDS.computeIfAbsent(recipe, ignored -> id);
        return recipe;
    }

    public static ResourceLocation of(Recipe<?> recipe) {
        ResourceLocation id = IDS.get(recipe);
        if (id == null) {
            if (WARNED.add(recipe.getClass())) {
                LOGGER.warn(
                        "Recipe {} has no id; it was not built by a serializer and will sync as minecraft:",
                        recipe.getClass().getName());
            }
            return UNSET;
        }
        return id;
    }
}
