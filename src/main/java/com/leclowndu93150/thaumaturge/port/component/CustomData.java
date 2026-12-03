package com.leclowndu93150.thaumaturge.port.component;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;

public record CustomData(CompoundTag tag) {

    public static final CustomData EMPTY = new CustomData(new CompoundTag());

    public static final Codec<CustomData> CODEC = CompoundTag.CODEC.xmap(CustomData::new, CustomData::tag);

    public static CustomData of(CompoundTag tag) {
        return new CustomData(tag.copy());
    }

    public CompoundTag copyTag() {
        return tag.copy();
    }

    public boolean matchedBy(CompoundTag expected) {
        return NbtUtils.compareNbt(expected, tag, true);
    }
}
