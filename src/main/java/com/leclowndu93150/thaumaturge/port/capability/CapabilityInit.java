package com.leclowndu93150.thaumaturge.port.capability;

import net.minecraftforge.common.MinecraftForge;

public final class CapabilityInit {

    private static boolean installed;

    private CapabilityInit() {
    }

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        MinecraftForge.EVENT_BUS.post(new RegisterCapabilitiesEvent());
    }
}
