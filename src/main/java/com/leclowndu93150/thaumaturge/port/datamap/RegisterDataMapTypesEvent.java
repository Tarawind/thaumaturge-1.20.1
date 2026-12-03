package com.leclowndu93150.thaumaturge.port.datamap;

import net.minecraftforge.eventbus.api.Event;

public class RegisterDataMapTypesEvent extends Event {

    public void register(DataMapType<?, ?> type) {
        DataMapRegistry.register(type);
    }
}
