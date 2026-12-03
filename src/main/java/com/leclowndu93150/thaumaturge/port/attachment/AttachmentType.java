package com.leclowndu93150.thaumaturge.port.attachment;

import com.mojang.serialization.Codec;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;

/**
 * 1.20.1 stand-in for NeoForge's data attachment types. Values live in an {@link AttachmentBag}
 * capability on the holder (player, entity, chunk or level) and are written with the type's codec.
 */
public final class AttachmentType<T> implements Supplier<AttachmentType<T>> {

    private final Supplier<T> defaultValue;
    @Nullable
    private final Object codec;
    @Nullable
    private final Predicate<T> serializeWhen;
    private final boolean copyOnDeath;
    @Nullable
    private final Object syncCodec;
    @Nullable
    private final SyncHandler syncHandler;

    private String name = "unnamed";

    private AttachmentType(Supplier<T> defaultValue, @Nullable Object codec, @Nullable Predicate<T> serializeWhen,
            boolean copyOnDeath, @Nullable Object syncCodec, @Nullable SyncHandler syncHandler) {
        this.defaultValue = defaultValue;
        this.codec = codec;
        this.serializeWhen = serializeWhen;
        this.copyOnDeath = copyOnDeath;
        this.syncCodec = syncCodec;
        this.syncHandler = syncHandler;
    }

    @Override
    public AttachmentType<T> get() {
        return this;
    }

    public T defaultValue() {
        return defaultValue.get();
    }

    public boolean copyOnDeath() {
        return copyOnDeath;
    }

    public boolean isSerializable() {
        return codec instanceof Codec<?>;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public Codec<T> codec() {
        return codec instanceof Codec<?> c ? (Codec<T>) c : null;
    }

    public boolean shouldSerialize(T value) {
        return serializeWhen == null || serializeWhen.test(value);
    }

    public String name() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Nullable
    public Object syncCodec() {
        return syncCodec;
    }

    /** Which receivers a synced value goes to; null means every client tracking the holder (and the holder itself). */
    @Nullable
    public SyncHandler syncHandler() {
        return syncHandler;
    }

    /** 1.21's sync predicate: which holder the attachment is sent to. */
    @FunctionalInterface
    public interface SyncHandler {
        boolean test(Object holder, net.minecraft.world.entity.player.Player player);
    }

    public static <T> Builder<T> builder(Supplier<T> defaultValue) {
        return new Builder<>(defaultValue);
    }

    public static final class Builder<T> {

        private final Supplier<T> defaultValue;
        private Object codec;
        private Predicate<T> serializeWhen;
        private boolean copyOnDeath;
        private Object syncCodec;
        private SyncHandler syncHandler;

        private Builder(Supplier<T> defaultValue) {
            this.defaultValue = defaultValue;
        }

        /** Accepts both Mojang codecs and the port's map-codec stand-ins. */
        public Builder<T> serialize(Object codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> serialize(Object codec, Predicate<T> when) {
            this.codec = codec;
            this.serializeWhen = when;
            return this;
        }

        public Builder<T> sync(Object streamCodec) {
            this.syncCodec = streamCodec;
            return this;
        }

        public Builder<T> sync(SyncHandler predicate, Object streamCodec) {
            this.syncCodec = streamCodec;
            this.syncHandler = predicate;
            return this;
        }

        public Builder<T> copyOnDeath() {
            this.copyOnDeath = true;
            return this;
        }

        public AttachmentType<T> build() {
            return new AttachmentType<>(defaultValue, codec, serializeWhen, copyOnDeath, syncCodec, syncHandler);
        }
    }
}
