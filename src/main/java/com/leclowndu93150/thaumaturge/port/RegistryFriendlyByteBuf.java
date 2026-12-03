package com.leclowndu93150.thaumaturge.port;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;

public class RegistryFriendlyByteBuf extends FriendlyByteBuf {

    private final RegistryAccess registryAccess;

    public RegistryFriendlyByteBuf(ByteBuf buf, RegistryAccess registryAccess) {
        super(buf);
        this.registryAccess = registryAccess;
    }

    public RegistryAccess registryAccess() {
        return registryAccess;
    }

    public static FriendlyByteBuf friendly(ByteBuf buf) {
        return buf instanceof FriendlyByteBuf fbb ? fbb : new FriendlyByteBuf(buf);
    }
}
