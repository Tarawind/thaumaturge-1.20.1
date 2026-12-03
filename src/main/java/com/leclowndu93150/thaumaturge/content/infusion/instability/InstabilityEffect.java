package com.leclowndu93150.thaumaturge.content.infusion.instability;

import com.leclowndu93150.thaumaturge.port.PortCodecs;
import com.leclowndu93150.thaumaturge.port.PortRegistryAccess;
import com.mojang.serialization.Codec;

public interface InstabilityEffect {
    Codec<InstabilityEffect> CODEC = PortCodecs.lazy(() -> PortRegistryAccess
            .staticCodec(InstabilityEffectType.REGISTRY_KEY)
            .dispatch("type", InstabilityEffect::type, type -> type.codec().codec()));

    InstabilityEffectType<?> type();

    void apply(InstabilityContext context);
}
