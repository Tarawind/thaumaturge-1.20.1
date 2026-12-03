package com.leclowndu93150.thaumaturge.client.input;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Key mappings are registered on the mod bus; {@link TTKeybinds} keeps the game-bus tick handler that reads them.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class TTKeyMappings {
    private TTKeyMappings() {}

    @SubscribeEvent
    public static void onRegisterMappings(RegisterKeyMappingsEvent event) {
        event.register(TTKeybinds.OPEN_THAUMONOMICON);
        event.register(TTKeybinds.CHANGE_FOCUS);
        event.register(TTKeybinds.TOGGLE_HOVER);
        event.register(TTKeybinds.MISC_TOGGLE);
    }
}
