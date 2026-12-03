package com.leclowndu93150.thaumaturge.port;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.level.BlockEvent;

public final class CommonHooks {

    private CommonHooks() {
    }

    /** Parked: 1.20.1 has no living-jump hook (NeoForge added it in 1.21), so there is nothing to fire. */
    public static void onLivingJump(LivingEntity entity) {
    }

    public static BlockEvent.BreakEvent fireBlockBreak(ServerLevel level, GameType gameType, Player player, BlockPos pos,
            BlockState state) {
        return PortEvents.post(new BlockEvent.BreakEvent(level, pos, state, player));
    }
}
