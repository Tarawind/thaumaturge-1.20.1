package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Attributes every entity starts with. 1.20.1 posts {@link EntityAttributeModificationEvent} on the mod bus, while
 * {@link TTAttributes} keeps the game-bus item modifier listener, so the two live in separate classes.
 */
@EventBusSubscriber(modid = TTIds.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class TTAttributeDefaults {
    private static final double DEFAULT_ATTACK_DAMAGE = 2.0;

    private TTAttributeDefaults() {}

    @SubscribeEvent
    public static void onAttributesCreated(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, TTAttributes.VIS_DISCOUNT.get());
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            if (type != EntityType.PLAYER) {
                if (!event.has(type, Attributes.ATTACK_DAMAGE)) {
                    event.add(type, Attributes.ATTACK_DAMAGE, DEFAULT_ATTACK_DAMAGE);
                }
            }
        }
    }
}
