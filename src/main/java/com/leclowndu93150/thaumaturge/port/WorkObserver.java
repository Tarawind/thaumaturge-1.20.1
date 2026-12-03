package com.leclowndu93150.thaumaturge.port;

import net.minecraft.resources.ResourceLocation;

/**
 * A tap for the debug tooling around the client-side body a payload handler enqueues.
 *
 * <p>Decoding a payload only proves the codec; the handler's work is what changes the client, and it runs later, on the
 * client thread. This seam reports each such body so a test can tell "the handler ran and did not throw" apart from
 * "the payload was merely decoded". The release jar never installs a sink, so a packet costs one volatile read.
 */
public final class WorkObserver {

    public interface Sink {
        void start(ResourceLocation id);

        void end(ResourceLocation id, Throwable error);
    }

    private static volatile Sink sink;

    private WorkObserver() {}

    public static void install(Sink value) {
        sink = value;
    }

    static Sink sink() {
        return sink;
    }
}
