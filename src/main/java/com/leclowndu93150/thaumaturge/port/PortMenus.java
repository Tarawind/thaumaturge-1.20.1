package com.leclowndu93150.thaumaturge.port;

import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkHooks;

/** Forge 1.20.1 opens menus from a server player; this keeps call sites free of the cast. */
public final class PortMenus {
    private PortMenus() {}

    public static void openScreen(Player player, MenuProvider provider, Consumer<FriendlyByteBuf> data) {
        if (player instanceof ServerPlayer server) {
            NetworkHooks.openScreen(server, provider, data);
        }
    }
}
