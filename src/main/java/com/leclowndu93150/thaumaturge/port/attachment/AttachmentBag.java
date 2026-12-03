package com.leclowndu93150.thaumaturge.port.attachment;

import com.mojang.serialization.Codec;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraftforge.common.util.INBTSerializable;

/** Attachment values belonging to one holder (player, entity, chunk or level). */
public final class AttachmentBag implements INBTSerializable<CompoundTag> {

    private final Map<AttachmentType<?>, Object> values = new IdentityHashMap<>();

    @SuppressWarnings("unchecked")
    public <T> T get(AttachmentType<T> type) {
        return (T) values.get(type);
    }

    public boolean has(AttachmentType<?> type) {
        return values.containsKey(type);
    }

    public <T> void set(AttachmentType<T> type, T value) {
        if (value == null) {
            values.remove(type);
        } else {
            values.put(type, value);
        }
    }

    public void remove(AttachmentType<?> type) {
        values.remove(type);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<AttachmentType<?>, Object> entry : values.entrySet()) {
            serializeRaw(tag, entry.getKey(), entry.getValue());
        }
        return tag;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void serializeRaw(CompoundTag tag, AttachmentType type, Object value) {
        serializeInto(tag, type, value);
    }

    private static <T> void serializeInto(CompoundTag tag, AttachmentType<T> type, T value) {
        Codec<T> codec = type.codec();
        if (codec == null || !type.shouldSerialize(value)) {
            return;
        }
        codec.encodeStart(NbtOps.INSTANCE, value)
                .result()
                .ifPresent(encoded -> tag.put(type.name(), encoded));
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        for (String key : tag.getAllKeys()) {
            AttachmentType<?> type = PortAttachments.byName(key);
            if (type == null) {
                continue;
            }
            readInto(tag, type, key);
        }
    }

    private <T> void readInto(CompoundTag tag, AttachmentType<T> type, String key) {
        Codec<T> codec = type.codec();
        if (codec == null) {
            return;
        }
        Tag encoded = tag.get(key);
        if (encoded == null) {
            return;
        }
        codec.parse(NbtOps.INSTANCE, encoded)
                .result()
                .ifPresent(value -> values.put(type, value));
    }

    public void copyOnDeathInto(AttachmentBag target) {
        for (Map.Entry<AttachmentType<?>, Object> entry : values.entrySet()) {
            if (entry.getKey().copyOnDeath()) {
                target.values.put(entry.getKey(), entry.getValue());
            }
        }
    }
}
