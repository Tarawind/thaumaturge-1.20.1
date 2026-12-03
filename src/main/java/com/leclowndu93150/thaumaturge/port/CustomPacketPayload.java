package com.leclowndu93150.thaumaturge.port;

import net.minecraft.resources.ResourceLocation;

public interface CustomPacketPayload {

    Type<? extends CustomPacketPayload> type();

    record Type<T extends CustomPacketPayload>(ResourceLocation id) {
    }
}
