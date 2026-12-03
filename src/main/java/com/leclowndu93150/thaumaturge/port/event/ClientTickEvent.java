package com.leclowndu93150.thaumaturge.port.event;

import net.minecraftforge.eventbus.api.Event;

public class ClientTickEvent extends Event {

    public static class Pre extends ClientTickEvent {
    }

    public static class Post extends ClientTickEvent {
    }
}
