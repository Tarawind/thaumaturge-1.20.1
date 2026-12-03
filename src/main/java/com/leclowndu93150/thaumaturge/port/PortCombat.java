package com.leclowndu93150.thaumaturge.port;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** 1.21 applies post-attack enchantment effects from the damage source; 1.20.1 takes the attacker. */
public final class PortCombat {
    private PortCombat() {}

    public static void postAttackEffects(DamageSource source, Entity target) {
        if (source.getEntity() instanceof LivingEntity attacker) {
            EnchantmentHelper.doPostDamageEffects(attacker, target);
        }
    }
}
