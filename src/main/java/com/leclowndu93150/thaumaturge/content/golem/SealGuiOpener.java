package com.leclowndu93150.thaumaturge.content.golem;
import net.minecraftforge.network.NetworkHooks;

import com.leclowndu93150.thaumaturge.api.golems.seals.ISealEntity;
import com.leclowndu93150.thaumaturge.content.golem.seals.MenuSealBase;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;

public final class SealGuiOpener {
    private SealGuiOpener() {}

    public static void open(Player player, ISealEntity seal) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                        (containerId, inventory, menuPlayer) -> new MenuSealBase(containerId, inventory, seal),
                        Component.translatable("gui.thaumaturge.seal")), buf -> {
                    buf.writeBlockPos(seal.pos().pos());
                    buf.writeEnum(seal.pos().face());
                });
    }
}
