package com.leclowndu93150.thaumaturge.port.attachment;

import com.leclowndu93150.thaumaturge.TTIds;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraft.nbt.CompoundTag;
import java.util.List;
import java.util.Objects;

/**
 * 1.20.1 replacement for NeoForge data attachments: values live in an {@link AttachmentBag}
 * capability on players, entities, chunks and levels, and fall back to an in-memory map for
 * holders that cannot carry capabilities (for example client-side chunks).
 */
public final class PortAttachments {

    public static final Capability<AttachmentBag> BAG =
            CapabilityManager.get(new CapabilityToken<AttachmentBag>() {});

    private static final ResourceLocation BAG_ID =
            ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "attachments");

    private static final Map<String, AttachmentType<?>> BY_NAME = Collections.synchronizedMap(new LinkedHashMap<>());

    /** Fallback for holders without capability support. */
    private static final Map<Object, AttachmentBag> LOCAL =
            Collections.synchronizedMap(new WeakHashMap<>());

    private PortAttachments() {
    }

    public static void register(AttachmentType<?> type) {
        BY_NAME.put(type.name(), type);
    }

    public static AttachmentType<?> byName(String name) {
        return BY_NAME.get(name);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(AttachmentBag.class);
    }

    public static void attach(AttachCapabilitiesEvent<?> event) {
        Object holder = event.getObject();
        if (holder instanceof Entity || holder instanceof LevelChunk || holder instanceof Level) {
            event.addCapability(BAG_ID, new Provider());
        }
    }

    private static final class Provider implements ICapabilitySerializable<CompoundTag> {

        private final AttachmentBag bag = new AttachmentBag();
        private final LazyOptional<AttachmentBag> optional = LazyOptional.of(() -> bag);

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
            return capability == BAG ? optional.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            return bag.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            bag.deserializeNBT(tag);
        }
    }

    private static AttachmentBag bag(Object holder, boolean create) {
        if (holder instanceof ICapabilityProvider provider) {
            LazyOptional<AttachmentBag> optional = provider.getCapability(BAG, null);
            if (optional.isPresent()) {
                return optional.orElse(null);
            }
        }
        if (!create) {
            return LOCAL.get(holder);
        }
        return LOCAL.computeIfAbsent(holder, key -> new AttachmentBag());
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(Object holder, AttachmentType<T> type) {
        AttachmentBag bag = bag(holder, true);
        T value = bag.get(type);
        if (value == null) {
            value = type.defaultValue();
            bag.set(type, value);
        }
        return value;
    }

    /** The 1.21 "existing data or null" read: nothing is created, an absent value stays absent. */
    public static <T> T getIfPresent(Object holder, AttachmentType<T> type) {
        AttachmentBag bag = bag(holder, false);
        return bag == null ? null : bag.get(type);
    }

    public static <T> void set(Object holder, AttachmentType<T> type, T value) {
        AttachmentBag bag = bag(holder, true);
        if (Objects.equals(bag.get(type), value)) {
            return;
        }
        bag.set(type, value);
        // NeoForge pushes synced attachments to clients on its own; this bag has to do it here.
        if (holder instanceof Entity entity && type.syncCodec() != null && !entity.level().isClientSide()) {
            AttachmentSync.broadcast(entity, type, value);
        }
    }

    /** The set used by the client sync handler, where the type is only known as a wildcard. */
    @SuppressWarnings("unchecked")
    public static void setRaw(Object holder, AttachmentType<?> type, Object value) {
        set(holder, (AttachmentType<Object>) type, value);
    }

    /** Types that carry a stream codec, i.e. the ones a client can hold a copy of. */
    public static List<AttachmentType<?>> syncableTypes() {
        synchronized (BY_NAME) {
            return BY_NAME.values().stream()
                    .filter(type -> type.syncCodec() != null)
                    .toList();
        }
    }

    public static <T> boolean has(Object holder, AttachmentType<T> type) {
        AttachmentBag bag = bag(holder, false);
        return bag != null && bag.has(type);
    }

    public static <T> void remove(Object holder, AttachmentType<T> type) {
        AttachmentBag bag = bag(holder, false);
        if (bag != null) {
            bag.remove(type);
        }
    }

    /** Copies the copy-on-death types from one holder to another (used on respawn). */
    public static void copyOnDeath(Object from, Object to) {
        AttachmentBag source = bag(from, false);
        if (source == null) {
            return;
        }
        source.copyOnDeathInto(bag(to, true));
    }

}
