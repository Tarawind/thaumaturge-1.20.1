package com.leclowndu93150.thaumaturge.content.wands;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.aspect.EntityAspects;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

@EventBusSubscriber(modid = TTIds.MODID)
public final class WandChargingEvents {
    // Parked: Forge 1.20.1 has no mutable block-drops event, so magical plants no longer drop a bonus
    // aspect orb when broken.



    private WandChargingEvents() {}

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity living = event.getEntity();
        if (!(living.level() instanceof ServerLevel level) || !event.isRecentlyHit()) {
            return;
        }
        AspectList aspects = EntityAspects.of(living);
        if (aspects.isEmpty()) {
            return;
        }
        Map<ResourceKey<IAspect>, Integer> primals = reduceToPrimals(aspects);
        RandomSource random = level.getRandom();
        for (Map.Entry<ResourceKey<IAspect>, Integer> entry : primals.entrySet()) {
            if (random.nextBoolean()) {
                level.addFreshEntity(new EntityAspectOrb(
                        level,
                        living.getX(),
                        living.getY(),
                        living.getZ(),
                        entry.getKey(),
                        1 + random.nextInt(entry.getValue())));
            }
        }
    }

            public static Map<ResourceKey<IAspect>, Integer> reduceToPrimals(AspectList aspects) {
        Map<ResourceKey<IAspect>, Integer> out = new LinkedHashMap<>();
        for (AspectInstance instance : aspects.entries()) {
            reduce(instance.aspect(), instance.amount(), out);
        }
        return out;
    }

    private static void reduce(Holder<IAspect> aspect, int amount, Map<ResourceKey<IAspect>, Integer> out) {
        if (aspect.value().isPrimal()) {
            ResourceKey<IAspect> key = aspect.unwrapKey().orElseThrow();
            out.merge(key, amount, Integer::sum);
        } else {
            for (Holder<IAspect> component : aspect.value().components()) {
                reduce(component, amount, out);
            }
        }
    }
}
