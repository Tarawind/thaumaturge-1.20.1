package com.leclowndu93150.thaumaturge.content.equipment.runic;
import com.leclowndu93150.thaumaturge.port.PortUtil;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ShieldRescan {
    private static final int NONE = 0;
    private static final float NO_ABSORPTION = 0.0F;

    private ShieldRescan() {}

    public static void run(ServerPlayer player, RunicShieldState state) {
        int newMax = RunicShielding.worn(player);
        int previousMax = state.maxCharge;
        state.maxCharge = newMax;
        clampAbsorption(player, previousMax - newMax);
        syncModifier(player, newMax);
    }

    private static void clampAbsorption(ServerPlayer player, int lost) {
        if (lost <= NONE) {
            return;
        }
        player.setAbsorptionAmount(Math.max(NO_ABSORPTION, player.getAbsorptionAmount() - lost));
    }

    private static void syncModifier(ServerPlayer player, int max) {
        // Parked: 1.20.1 has no absorbed-health attribute, so there is no cap to keep in step.
    }
}
