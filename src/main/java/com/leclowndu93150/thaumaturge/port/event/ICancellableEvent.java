package com.leclowndu93150.thaumaturge.port.event;

import net.minecraftforge.eventbus.api.Event;

/** 1.20.1 stand-in for NeoForge's cancellable-event marker. */
public interface ICancellableEvent {

    default boolean isCanceled() {
        return ((Event) this).isCanceled();
    }

    default void setCanceled(boolean canceled) {
        ((Event) this).setCanceled(canceled);
    }
}
