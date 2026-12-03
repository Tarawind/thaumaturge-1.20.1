package com.leclowndu93150.thaumaturge.client.color;
import com.leclowndu93150.thaumaturge.port.PortColors;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.item.ItemStack;

public final class AspectColorTint implements ItemColor {
    private static final int FALLBACK = 0xFFFFFF;
    private static final int WHITE = 0xFFFFFFFF;

    @Override
    public int getColor(ItemStack stack, int tintIndex) {
        if (tintIndex == 0) {
            return WHITE;
        }
        AspectList list = TTDataComponents.ASPECTS.get().get(stack);
        if (list == null || list.isEmpty()) {
            return PortColors.opaque(FALLBACK);
        }
        AspectInstance first = list.entries().get(0);
        return PortColors.opaque(first.aspect().value().color());
    }
}
