package com.leclowndu93150.thaumaturge.port.event;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

public final class TickBridge {

    private static boolean installed;

    private TickBridge() {
    }

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        MinecraftForge.EVENT_BUS.addListener(TickBridge::onLevelTick);
        MinecraftForge.EVENT_BUS.addListener(TickBridge::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(TickBridge::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(TickBridge::onLivingTick);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            ClientTickBridge.install();
        }
    }

    private static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            MinecraftForge.EVENT_BUS.post(new LevelTickEvent.Pre(event.level));
        } else {
            MinecraftForge.EVENT_BUS.post(new LevelTickEvent.Post(event.level));
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            MinecraftForge.EVENT_BUS.post(new PlayerTickEvent.Pre(event.player));
        } else {
            MinecraftForge.EVENT_BUS.post(new PlayerTickEvent.Post(event.player));
        }
    }

    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            MinecraftForge.EVENT_BUS.post(new ServerTickEvent.Pre(event.getServer()));
        } else {
            MinecraftForge.EVENT_BUS.post(new ServerTickEvent.Post(event.getServer()));
        }
    }

    private static void onLivingTick(LivingEvent.LivingTickEvent event) {
        MinecraftForge.EVENT_BUS.post(new EntityTickEvent.Pre(event.getEntity()));
        MinecraftForge.EVENT_BUS.post(new EntityTickEvent.Post(event.getEntity()));
    }
}
