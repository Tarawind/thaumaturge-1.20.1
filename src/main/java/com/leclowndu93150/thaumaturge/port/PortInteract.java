package com.leclowndu93150.thaumaturge.port;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;

/** Player#canInteractWithBlock is newer; 1.20.1 has only the block reach attribute to check against. */
public final class PortInteract {
    private PortInteract() {}

    public static boolean canInteractWithBlock(Player player, BlockPos pos, double buffer) {
        double reach = player.getAttributeValue(ForgeMod.BLOCK_REACH.get()) + buffer;
        return player.distanceToSqr(Vec3.atCenterOf(pos)) <= reach * reach;
    }

    /** 1.21's {@code LivingEntity.getSlotForHand}: a hand is the main or off hand slot. */
    public static net.minecraft.world.entity.EquipmentSlot slotForHand(net.minecraft.world.InteractionHand hand) {
        return hand == net.minecraft.world.InteractionHand.MAIN_HAND
                ? net.minecraft.world.entity.EquipmentSlot.MAINHAND
                : net.minecraft.world.entity.EquipmentSlot.OFFHAND;
    }
}
