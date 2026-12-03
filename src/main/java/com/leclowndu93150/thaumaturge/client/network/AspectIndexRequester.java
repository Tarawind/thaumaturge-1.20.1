package com.leclowndu93150.thaumaturge.client.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.network.ServerboundAspectIndexRequestPayload;
import com.leclowndu93150.thaumaturge.port.PacketDistributor;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Asks the server for the aspect index on the first client tick that has both a level and a player, i.e. once the
 * connection is past login. Asking here instead of having the server push at login keeps every payload in the play
 * phase.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class AspectIndexRequester {
    private static boolean requested;

    private AspectIndexRequester() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            requested = false;
            return;
        }
        if (requested) {
            return;
        }
        requested = true;
        PacketDistributor.sendToServer(new ServerboundAspectIndexRequestPayload());
    }
}
