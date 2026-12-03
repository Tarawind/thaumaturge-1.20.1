package com.leclowndu93150.thaumaturge.api.recipe;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public interface DustTrigger extends Recipe<DustTriggerInput>, ResearchGated {

    /**
     * 1.20.1 still asks recipes for an id; the recipe manager tracks the real one in its holder, so dust triggers
     * report the empty id the way vanilla recipes without a fixed id do.
     */
    @Override
    default ResourceLocation getId() {
        return com.leclowndu93150.thaumaturge.port.recipe.PortRecipeIds.of(this);
    }

    @Override
    default boolean isSpecial() {
        return true;
    }

    default List<BlockPos> sparkle(Level level, Player player, BlockPos pos, DustTriggerPlacement placement) {
        return List.of(pos);
    }

    default @Nullable DustTriggerPlacement findPlacement(DustTriggerInput input) {
        return null;
    }

    default boolean isMultiblock() {
        return false;
    }

    @Override
    default boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    void execute(DustTriggerInput input, Player player, @Nullable DustTriggerPlacement placement, Direction useFace);
}
