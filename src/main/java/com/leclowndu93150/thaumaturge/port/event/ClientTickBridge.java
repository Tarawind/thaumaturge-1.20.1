package com.leclowndu93150.thaumaturge.port.event;

import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

public final class ClientTickBridge {

    private static boolean installed;

    private ClientTickBridge() {
    }

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        MinecraftForge.EVENT_BUS.addListener(ClientTickBridge::onClientTick);
    }

    private static void onClientTick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
        if (event.phase == net.minecraftforge.event.TickEvent.Phase.START) {
            MinecraftForge.EVENT_BUS.post(new com.leclowndu93150.thaumaturge.port.event.ClientTickEvent.Pre());
        } else {
            MinecraftForge.EVENT_BUS.post(new com.leclowndu93150.thaumaturge.port.event.ClientTickEvent.Post());
        }
    }
}
