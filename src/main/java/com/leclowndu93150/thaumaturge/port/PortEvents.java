package com.leclowndu93150.thaumaturge.port;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;

/** Forge posts return whether the event was cancelled; every caller here wants the event itself. */
public final class PortEvents {
    private PortEvents() {}

    public static <T extends Event> T post(T event) {
        MinecraftForge.EVENT_BUS.post(event);
        return event;
    }
}
