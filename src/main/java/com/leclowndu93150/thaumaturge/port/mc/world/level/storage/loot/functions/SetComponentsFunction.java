package com.leclowndu93150.thaumaturge.port.mc.world.level.storage.loot.functions;

import com.leclowndu93150.thaumaturge.port.DataComponentType;
import com.leclowndu93150.thaumaturge.port.loot.NoopItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

/**
 * 1.21 shape kept for the ported loot tables. 1.20.1 has no data components on item stacks, so this records nothing
 * and the resulting function is a no-op ({@link NoopItemFunction}).
 */
public final class SetComponentsFunction {

    private SetComponentsFunction() {}

    public static <T> LootItemFunction.Builder setComponent(DataComponentType<T> type, T value) {
        return NoopItemFunction.BUILDER;
    }
}
