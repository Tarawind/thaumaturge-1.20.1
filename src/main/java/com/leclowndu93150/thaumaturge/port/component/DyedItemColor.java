package com.leclowndu93150.thaumaturge.port.component;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public record DyedItemColor(int rgb, boolean showInTooltip) {

    public static final Codec<DyedItemColor> CODEC =
            Codec.INT.xmap(rgb -> new DyedItemColor(rgb, true), DyedItemColor::rgb);

    public static int getOrDefault(ItemStack stack, int fallback) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("display") && tag.getCompound("display").contains("color")) {
            return tag.getCompound("display").getInt("color");
        }
        return fallback;
    }
}
