package com.leclowndu93150.thaumaturge.port;

import net.minecraftforge.network.NetworkDirection;

public final class PayloadRegistrar {

    private final String version;
    private boolean optional;

    public PayloadRegistrar(String version) {
        this.version = version;
    }

    public PayloadRegistrar optional() {
        this.optional = true;
        return this;
    }

    public String version() {
        return version;
    }

    public boolean isOptional() {
        return optional;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(
            CustomPacketPayload.Type<T> type,
            StreamCodec<?, T> codec,
            IPayloadHandler<T> handler) {
        NetworkCore.register(NetworkDirection.PLAY_TO_CLIENT, type, (StreamCodec) codec, handler::handle);
        return this;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(
            CustomPacketPayload.Type<T> type,
            StreamCodec<?, T> codec,
            IPayloadHandler<T> handler) {
        NetworkCore.register(NetworkDirection.PLAY_TO_SERVER, type, (StreamCodec) codec, handler::handle);
        return this;
    }

    @FunctionalInterface
    public interface IPayloadHandler<T extends CustomPacketPayload> {
        void handle(T payload, IPayloadContext context);
    }
}
