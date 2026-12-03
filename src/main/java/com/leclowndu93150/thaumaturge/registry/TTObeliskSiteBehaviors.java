package com.leclowndu93150.thaumaturge.registry;

import net.minecraftforge.registries.RegistryBuilder;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.labyrinth.ObeliskSiteBehaviorType;
import com.leclowndu93150.thaumaturge.content.eldritch.site.behavior.CultRitualBehavior;
import com.leclowndu93150.thaumaturge.content.eldritch.site.behavior.DormantBehavior;
import com.leclowndu93150.thaumaturge.content.eldritch.site.behavior.GuardianWatchBehavior;
import net.minecraft.core.Registry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class TTObeliskSiteBehaviors {
    public static final DeferredRegister<ObeliskSiteBehaviorType<?>> BEHAVIORS =
            DeferredRegister.create(ObeliskSiteBehaviorType.REGISTRY_KEY, TTIds.MODID);
    static {
        BEHAVIORS.makeRegistry(RegistryBuilder::new);
    }

    public static final RegistryObject<ObeliskSiteBehaviorType<CultRitualBehavior>>
            CULT_RITUAL =
                    BEHAVIORS.register("cult_ritual", () -> new ObeliskSiteBehaviorType<>(CultRitualBehavior.CODEC));
    public static final RegistryObject<ObeliskSiteBehaviorType<GuardianWatchBehavior>>
            GUARDIAN_WATCH = BEHAVIORS.register(
                    "guardian_watch", () -> new ObeliskSiteBehaviorType<>(GuardianWatchBehavior.CODEC));
    public static final RegistryObject<ObeliskSiteBehaviorType<DormantBehavior>> DORMANT =
            BEHAVIORS.register("dormant", () -> new ObeliskSiteBehaviorType<>(DormantBehavior.CODEC));

    private TTObeliskSiteBehaviors() {}

    public static Registry<ObeliskSiteBehaviorType<?>> registry() {
        return com.leclowndu93150.thaumaturge.port.PortRegistryAccess.registry(ObeliskSiteBehaviorType.REGISTRY_KEY);
    }

    public static void register(IEventBus modBus) {
        BEHAVIORS.register(modBus);
    }
}
