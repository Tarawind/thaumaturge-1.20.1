package com.leclowndu93150.thaumaturge.debug;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealPos;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealType;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndex;
import com.leclowndu93150.thaumaturge.content.golem.GolemProperties;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealEntity;
import com.leclowndu93150.thaumaturge.content.particle.SparkleParticleOptions;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import java.lang.reflect.Constructor;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Builds a representative instance of a payload record for the codec round trip.
 *
 * <p>Plain fields get fixed non-zero values, so a codec that drops one shows up as a difference instead of
 * zero-before-zero-after. Fields that carry registry data are <em>not</em> left null: a {@code Holder} or a
 * {@code ResourceKey} is taken from its live registry (an aspect, a spell part, a spell effect style, a seal type),
 * and the domains that are not records - particle options, golem properties, an aspect index, a seal, a hit result -
 * are built from real content. That is what turns the payloads the pass used to skip into payloads it checks.
 */
final class CodecSamples {

    /** How deep a nested record may go before the builder gives up rather than recursing forever. */
    private static final int MAX_DEPTH = 4;

    private CodecSamples() {}

    /** A sample of {@code type}, or null when it is not a record and therefore has no component list to build from. */
    static Object of(Class<?> type) {
        if (!type.isRecord()) {
            return null;
        }
        try {
            return record(type, 0);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(error.toString(), error);
        }
    }

    private static Object record(Class<?> type, int depth) throws ReflectiveOperationException {
        // Lists stop at the cap below; this bounds the other way a record can nest in itself, an optional of itself.
        if (depth > MAX_DEPTH) {
            throw new IllegalStateException("record nesting deeper than " + MAX_DEPTH + " at " + type.getName());
        }
        RecordComponent[] components = type.getRecordComponents();
        Object[] arguments = new Object[components.length];
        Class<?>[] parameterTypes = new Class<?>[components.length];
        for (int index = 0; index < components.length; index++) {
            parameterTypes[index] = components[index].getType();
            arguments[index] = value(components[index].getGenericType(), components[index].getName(), depth);
        }
        Constructor<?> constructor = type.getDeclaredConstructor(parameterTypes);
        constructor.setAccessible(true);
        return constructor.newInstance(arguments);
    }

    private static Object value(Type type, String name, int depth) {
        if (type instanceof ParameterizedType parameterized && parameterized.getRawType() instanceof Class<?> raw) {
            Type element = parameterized.getActualTypeArguments()[0];
            if (raw == Holder.class) {
                return firstHolder(rawClass(element));
            }
            if (raw == ResourceKey.class) {
                return firstKey(rawClass(element));
            }
            // Neither container falls back to empty when its element cannot be built: that used to turn a payload into
            // a pass on a container whose element codec never ran. An unbuildable element skips the payload by name.
            if (raw == Optional.class) {
                return Optional.of(value(element, name, depth + 1));
            }
            if (raw == List.class) {
                // A record that holds its own kind (a spell node holds child nodes) needs a base case; at the depth
                // cap the list stays empty on purpose, and everything above it is still built.
                return depth >= MAX_DEPTH ? List.of() : List.of(value(element, name, depth + 1));
            }
            if (raw == Map.class) {
                Type[] alternatives = parameterized.getActualTypeArguments();
                if (alternatives.length < 2) {
                    // A raw map names no key or value type to build an entry from.
                    return Map.of();
                }
                // One real entry, so the entry codec runs instead of only the empty-map shape.
                return Map.of(
                        value(alternatives[0], name + "_key", depth + 1),
                        value(alternatives[1], name + "_value", depth + 1));
            }
            throw new IllegalStateException("no sample for " + type.getTypeName());
        }
        if (!(type instanceof Class<?> cls)) {
            throw new IllegalStateException("no sample for " + type.getTypeName());
        }
        // A container carries its element type boxed, so the two that occur beside a generic are paired with their
        // primitive: a ward group's List<Integer> and an aspect map's Float. Any other boxed type a payload gains
        // later surfaces as a skip naming it, which is the honest failure mode.
        if (cls == int.class || cls == Integer.class) {
            return 7;
        }
        if (cls == long.class) {
            return 60_000L;
        }
        if (cls == short.class) {
            return (short) 7;
        }
        if (cls == byte.class) {
            return (byte) 7;
        }
        if (cls == boolean.class) {
            return true;
        }
        if (cls == float.class || cls == Float.class) {
            return 1.5F;
        }
        if (cls == double.class) {
            return 1.5D;
        }
        if (cls == String.class) {
            return "probe";
        }
        if (cls == ResourceLocation.class) {
            return TTIds.rl("probe_" + name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_"));
        }
        if (cls == BlockPos.class) {
            return new BlockPos(3, 4, 5);
        }
        if (cls == ChunkPos.class) {
            return new ChunkPos(3, 4);
        }
        if (cls == Vec3.class) {
            return new Vec3(1.0D, 2.0D, 3.0D);
        }
        if (cls == UUID.class) {
            return new UUID(1L, 2L);
        }
        if (cls == ItemStack.class) {
            return new ItemStack(Items.STONE, 3);
        }
        if (cls == byte[].class) {
            return new byte[] {1, 2};
        }
        if (cls.isEnum()) {
            return cls.getEnumConstants()[0];
        }
        if (ParticleOptions.class.isAssignableFrom(cls)) {
            // A registered Thaumaturge particle, with its real option values.
            return new SparkleParticleOptions(0xFFFFFF, 1.0F, 1, 0.9F, 0.0F, 20, true);
        }
        if (HitResult.class.isAssignableFrom(cls)) {
            return new BlockHitResult(new Vec3(1.0D, 2.0D, 3.0D), Direction.UP, new BlockPos(3, 4, 5), false);
        }
        if (cls == GolemProperties.class) {
            return GolemProperties.createDefault();
        }
        if (cls == AspectList.class) {
            return aspectList();
        }
        if (cls == AspectIndex.class) {
            return aspectIndex();
        }
        if (cls == SealEntity.class) {
            return sealEntity();
        }
        if (cls.isRecord()) {
            try {
                return record(cls, depth + 1);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("cannot build " + cls.getSimpleName() + ": " + error, error);
            }
        }
        throw new IllegalStateException("no sample for " + cls.getName());
    }

    /** The first holder of the registry that owns {@code type}. */
    private static <T> Holder<T> firstHolder(Class<T> type) {
        Optional<Holder.Reference<T>> first = registryFor(type).holders().findFirst();
        if (first.isEmpty()) {
            throw new IllegalStateException("registry for " + type.getSimpleName() + " has no entries");
        }
        return first.get();
    }

    /** The first key of the registry that owns {@code type}; used for {@code ResourceKey} components. */
    private static ResourceKey<?> firstKey(Class<?> type) {
        for (Map.Entry<?, ?> entry : registryFor(type).entrySet()) {
            return (ResourceKey<?>) entry.getKey();
        }
        throw new IllegalStateException("registry for " + type.getSimpleName() + " has no entries");
    }

    /** The live registry of {@code type}, named by the type's public {@code REGISTRY_KEY} constant. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> Registry<T> registryFor(Class<T> type) {
        ResourceKey<? extends Registry<?>> key;
        try {
            key = (ResourceKey<? extends Registry<?>>) type.getField("REGISTRY_KEY").get(null);
        } catch (NoSuchFieldException | IllegalAccessException | ClassCastException error) {
            throw new IllegalStateException(type.getSimpleName() + " declares no REGISTRY_KEY", error);
        }
        Optional<? extends Registry<?>> found = PortUtil.registries().registry((ResourceKey) key);
        if (found.isEmpty()) {
            throw new IllegalStateException("registry " + key.location() + " is not available to the server");
        }
        return (Registry<T>) found.get();
    }

    /** A list over a real aspect, so its contents are not empty. */
    private static AspectList aspectList() {
        return AspectList.of(new AspectInstance(firstHolder(IAspect.class), 12));
    }

    /** An index built from that list. */
    private static Object aspectIndex() {
        return AspectIndex.of(Map.of(Items.STONE, aspectList()));
    }

    /** A seal placed from the first registered seal type, so the payload carries a real entity. */
    private static Object sealEntity() {
        Registry<SealType> registry = registryFor(SealType.class);
        Optional<Holder.Reference<SealType>> first = registry.holders().findFirst();
        if (first.isEmpty()) {
            throw new IllegalStateException("seal registry has no entries");
        }
        SealType type = first.get().value();
        return SealEntity.place(
                new SealPos(new BlockPos(3, 4, 5), Direction.UP), registry.getKey(type), type, new UUID(1L, 2L));
    }

    private static Class<?> rawClass(Type type) {
        if (type instanceof Class<?> cls) {
            return cls;
        }
        if (type instanceof ParameterizedType parameterized && parameterized.getRawType() instanceof Class<?> raw) {
            return raw;
        }
        throw new IllegalStateException("cannot resolve " + type.getTypeName());
    }
}
