package com.leclowndu93150.thaumaturge.content.entity.boss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * The rage effects are paid out of damage that is itself capped at 35, so the tier needs its own ceiling: before the
 * clamp a 250-damage hit asked for Regeneration XVII (one heal per tick), which handed the boss more health than the
 * hit took away.
 */
final class BossRageTest {

    private static final float[] DIVISORS = {15.0F, 10.0F, 40.0F};

    @Test
    void aHitOfAnySizeStaysAtOrBelowTierThree() {
        for (float divisor : DIVISORS) {
            for (float damage :
                    new float[] {35.0F, 36.0F, 100.0F, 250.0F, 1_000.0F, 10_000.0F, Float.MAX_VALUE}) {
                int amplifier = BossRage.amplifier(damage, divisor);
                assertTrue(
                        amplifier >= 0 && amplifier <= 2,
                        damage + " / " + divisor + " gave amplifier " + amplifier + " (tier " + (amplifier + 1) + ")");
            }
        }
    }

    @Test
    void tiersStillScaleBelowTheCeiling() {
        assertEquals(0, BossRage.amplifier(0.0F, 15.0F));
        assertEquals(1, BossRage.amplifier(15.0F, 15.0F));
        assertEquals(2, BossRage.amplifier(30.0F, 15.0F));
        assertEquals(2, BossRage.amplifier(35.0F, 10.0F));
        assertEquals(0, BossRage.amplifier(35.0F, 40.0F));
        assertEquals(1, BossRage.amplifier(45.0F, 40.0F));
    }
}
