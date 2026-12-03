package com.leclowndu93150.thaumaturge.client;

import com.leclowndu93150.thaumaturge.client.donator.DonatorCapeClient;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Client-only wiring, run from the common mod class on the client side. */
public final class ThaumaturgeClient {
    private ThaumaturgeClient() {}

    public static void init() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(DonatorCapeClient::onConfigReloading);
        // Sable compatibility is parked: the mod artifact is not available as a dependency.
    }
}
