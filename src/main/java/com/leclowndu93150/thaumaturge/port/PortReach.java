package com.leclowndu93150.thaumaturge.port;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeMod;

/** 1.20.1 exposes reach as a Forge attribute rather than a player method. */
public final class PortReach {
    private PortReach() {}

    /** 1.21's {@code Entity#canInteractWithBlock(pos, padding)}: eye to block centre within reach. */
    public static boolean canInteractWithBlock(net.minecraft.world.entity.player.Player player,
            net.minecraft.core.BlockPos pos, double padding) {
        double reach = block(player) + padding;
        return player.getEyePosition()
                .distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= reach * reach;
    }

    public static double block(Player player) {
        return player.getAttributeValue(ForgeMod.BLOCK_REACH.get());
    }

    public static double entity(Player player) {
        return player.getAttributeValue(ForgeMod.ENTITY_REACH.get());
    }
}
