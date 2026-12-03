package com.leclowndu93150.thaumaturge.port;

import net.minecraft.resources.ResourceLocation;

/**
 * A tap for the packet counters that live in the debug tooling. The release jar ships without that package, so the sink
 * stays null there and counting costs one volatile read per packet.
 */
public final class PacketStats {

    public interface Sink {
        void sent(ResourceLocation id);

        void received(ResourceLocation id);
    }

    private static volatile Sink sink;

    private PacketStats() {}

    public static void install(Sink value) {
        sink = value;
    }

    public static void sent(ResourceLocation id) {
        Sink current = sink;
        if (current != null) {
            current.sent(id);
        }
    }

    public static void received(ResourceLocation id) {
        Sink current = sink;
        if (current != null) {
            current.received(id);
        }
    }
}
