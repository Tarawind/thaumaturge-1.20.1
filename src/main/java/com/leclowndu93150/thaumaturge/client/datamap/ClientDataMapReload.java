package com.leclowndu93150.thaumaturge.client.datamap;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.datamap.DataMapInit;
import com.leclowndu93150.thaumaturge.port.datamap.DataMapLoader;
import net.minecraft.core.RegistryAccess;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Loads the data maps the mod ships on the client as well as the server.
 *
 * <p>A dedicated server never sends datapack data to its clients, so every client reader - the JEI categories, item
 * tooltips, the goggles readouts - saw empty maps even though the data ships inside the jar. The client already has the
 * mod's own {@code data_maps} files in its resource manager, so parsing them locally is enough for everything the mod
 * itself defines; server packs that add or override entries still only affect server-side gameplay.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientDataMapReload {
    private ClientDataMapReload() {}

    @SubscribeEvent
    public static void onRegister(RegisterClientReloadListenersEvent event) {
        DataMapInit.ensureTypesRegistered();
        // Parsed from the jar right here, before anything can read an empty map: the reload listener below has been
        // seen to run with no files at all, and every client reader then saw empty maps.
        DataMapLoader.loadBundled();
        // RegistryAccess.EMPTY is safe here: the loader only resolves keys it cannot find in the builtin registries
        // during the server reload, and that path is never taken from client resources.
        event.registerReloadListener(new DataMapLoader(RegistryAccess.EMPTY, false));
    }
}
