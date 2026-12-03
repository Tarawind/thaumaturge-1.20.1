package com.leclowndu93150.thaumaturge.debug;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Places a block for a test without letting it leave its cell.
 *
 * <p>A fluid block placed as an ordinary source spreads the moment anything nearby updates, and a wall of every block
 * therefore turned the exhibit volume into an ocean: the camera ended up inside flux goo and every screenshot was
 * unreadable. Anything whose default state carries a fluid is therefore boxed in stone first, with a glass window on the
 * side the camera looks from so the fluid is still visible.
 */
public final class SealedPlacement {

    private SealedPlacement() {}

    /** True when this state would spread if it were placed on its own. */
    public static boolean isFluid(BlockState state) {
        return !state.getFluidState().isEmpty();
    }

    /**
     * Places {@code state} at {@code pos}. Solids go down as they are; a fluid gets a stone shell around the cell and a
     * glass pane on its south face, so it can be photographed but not escape.
     */
    public static void place(ServerLevel level, BlockPos pos, BlockState state) {
        if (!isFluid(state)) {
            level.setBlock(pos, state, 2);
            return;
        }
        for (Direction direction : Direction.values()) {
            level.setBlock(pos.relative(direction), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        }
        // The camera stands south of the exhibit, so the south face is the window.
        level.setBlock(pos.south(), Blocks.GLASS.defaultBlockState(), 2);
        level.setBlock(pos, state, 2);
    }
}
