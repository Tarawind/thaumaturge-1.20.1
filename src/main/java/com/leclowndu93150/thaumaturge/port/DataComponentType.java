package com.leclowndu93150.thaumaturge.port;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

/**
 * 1.20.1 stand-in for {@code net.minecraft.core.component.DataComponentType}: a codec keyed into the item's tag.
 */
public class DataComponentType<T> implements Supplier<DataComponentType<T>> {

    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    public final String key;
    public final Codec<T> codec;

    public DataComponentType(String key, Codec<T> codec) {
        this.key = key;
        this.codec = codec;
    }

    @Override
    public DataComponentType<T> get() {
        return this;
    }

    public T get(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(key)) {
            return com.leclowndu93150.thaumaturge.port.PortItemDefaults.component(stack.getItem(), this);
        }
        return codec.parse(NbtOps.INSTANCE, tag.get(key)).result().orElse(null);
    }

    public void set(ItemStack stack, T value) {
        if (stack == ItemStack.EMPTY) {
            // ItemStack.EMPTY is a shared singleton in 1.20.1: writing a tag onto it would leak the value into every
            // empty stack in the game. Only the singleton is refused - a count-0 stack of a real item is still a
            // normal object and keeps its components.
            return;
        }
        if (value == null) {
            remove(stack);
            return;
        }
        codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresentOrElse(
                tag -> stack.getOrCreateTag().put(key, tag),
                // Dropping the write silently used to leave the old value in place with no trace; report it instead.
                () -> LOG.error("Could not encode component {} for {}", key, stack.getItem()));
    }

    public T getOrDefault(ItemStack stack, T fallback) {
        T value = get(stack);
        return value == null ? fallback : value;
    }

    public boolean has(ItemStack stack) {
        // Defined by what a reader can actually get, not by the raw tag: a present-but-unreadable tag used to make this
        // true while get() returned null, so a caller that checked has() before unboxing could still NPE.
        return get(stack) != null;
    }

    public void remove(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(key);
            if (tag.isEmpty()) {
                stack.setTag(null);
            }
        }
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public static class Builder<T> {
        private Codec<T> codec;

        public Builder<T> persistent(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> networkSynchronized(Object codec) {
            return this;
        }

        public Builder<T> cacheEncoding() {
            return this;
        }

        public DataComponentType<T> build(String key) {
            return new DataComponentType<>(key, codec);
        }
    }
}
