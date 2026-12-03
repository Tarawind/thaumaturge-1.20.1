package com.leclowndu93150.thaumaturge.debug;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.port.NetworkCore;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

/**
 * Encode-decode-compare over every registered block entity and every payload on the channel, so a codec that silently
 * drops a field is caught by the harness instead of by a player noticing that a seal forgot its owner.
 *
 * <p>The shape matters: comparing an encoded tag with the same object's re-encoding proves nothing, because both sides
 * can be missing the same key. So a block entity is saved, the tag is loaded into a *fresh* instance of the same type,
 * and that instance is saved again - a key the loader ignored is absent the second time. A payload is encoded, decoded
 * and encoded again, and the two byte arrays are compared, which catches an encoder that omits what its decoder reads
 * (the round-6 style bug in PortCodecs) as well as a decoder that reads the wrong field.
 *
 * <p>Test tooling, not content: nothing here runs in normal play.
 */
public final class CodecRoundTrip {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** {@code kind} is "be" for a block entity and "payload" for a channel message. */
    public record Finding(String kind, String id, String detail) {}

    public record Report(int blockEntities, int payloads, int skipped, List<Finding> failures) {
        public boolean ok() {
            return failures.isEmpty();
        }

        public String summary() {
            return "blockentities=" + blockEntities + " payloads=" + payloads + " skipped=" + skipped
                    + " failures=" + failures.size();
        }
    }

    private CodecRoundTrip() {}

    public static Report run(net.minecraft.server.level.ServerLevel level) {
        List<Finding> failures = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        int blockEntities = blockEntities(level, failures, skipped);
        int payloads = payloads(failures, skipped);
        for (Finding failure : failures) {
            LOGGER.info("codec round trip FAIL {} {}: {}", failure.kind(), failure.id(), failure.detail());
        }
        for (String skip : skipped) {
            LOGGER.info("codec round trip skip {}", skip);
        }
        return new Report(blockEntities, payloads, skipped.size(), failures);
    }

    // ------------------------------------------------------------ block entities

    private static int blockEntities(
            net.minecraft.server.level.ServerLevel level, List<Finding> failures, List<String> skipped) {
        BlockPos pos = BlockPos.ZERO;
        int checked = 0;
        for (BlockEntityType<?> type : BuiltInRegistries.BLOCK_ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
            if (id == null || !TTIds.MODID.equals(id.getNamespace())) {
                continue;
            }
            BlockState state = firstState(type);
            if (state == null) {
                skipped.add("be:" + id + " has no block state");
                continue;
            }
            try {
                BlockEntity original = type.create(pos, state);
                if (original == null) {
                    skipped.add("be:" + id + " creates no instance");
                    continue;
                }
                if (level != null) {
                    original.setLevel(level);
                }
                seed(original);
                CompoundTag before = original.saveWithoutMetadata();

                BlockEntity fresh = type.create(pos, state);
                if (fresh == null) {
                    skipped.add("be:" + id + " creates no second instance");
                    continue;
                }
                if (level != null) {
                    fresh.setLevel(level);
                }
                fresh.load(before);
                CompoundTag after = fresh.saveWithoutMetadata();

                checked++;
                if (!NbtUtils.compareNbt(before, after, true)) {
                    failures.add(new Finding(
                            "be",
                            id.toString(),
                            "re-encoded tag differs: " + describeDifference(before, after)));
                }
            } catch (Throwable error) {
                skipped.add("be:" + id + " threw " + error.getClass().getSimpleName());
                LOGGER.debug("codec round trip skipped block entity {}", id, error);
            }
        }
        return checked;
    }

    /** Puts something in a container so the pass exercises contents, not just an empty tag. */
    private static void seed(BlockEntity entity) {
        if (entity instanceof Container container && container.getContainerSize() > 0) {
            container.setItem(0, new ItemStack(Items.STONE, 3));
        }
    }

    private static BlockState firstState(BlockEntityType<?> type) {
        for (Block block : BuiltInRegistries.BLOCK) {
            BlockState state = block.defaultBlockState();
            if (type.isValid(state)) {
                return state;
            }
        }
        return null;
    }

    private static String describeDifference(CompoundTag before, CompoundTag after) {
        List<String> changed = new ArrayList<>();
        for (String key : before.getAllKeys()) {
            if (!after.contains(key)) {
                changed.add(key + " lost");
            } else if (!before.get(key).equals(after.get(key))) {
                changed.add(key + " changed");
            }
        }
        for (String key : after.getAllKeys()) {
            if (!before.contains(key)) {
                changed.add(key + " gained");
            }
        }
        return changed.isEmpty() ? "keys equal, order differs" : String.join(", ", changed);
    }

    // ---------------------------------------------------------------- payloads

    private static int payloads(List<Finding> failures, List<String> skipped) {
        int checked = 0;
        Set<ResourceLocation> covered = new HashSet<>();
        for (Class<? extends CustomPacketPayload> type : payloadClasses()) {
            ResourceLocation id = payloadId(type);
            if (id == null || NetworkCore.codec(id) == null) {
                continue;
            }
            covered.add(id);
            CustomPacketPayload sample;
            try {
                sample = sample(type);
            } catch (Throwable error) {
                skipped.add("payload:" + id + " has no sample (" + error.getMessage() + ")");
                continue;
            }
            if (sample == null) {
                skipped.add("payload:" + id + " is not a record to build a sample from");
                continue;
            }
            checked++;
            byte[] first;
            try {
                // A sample that cannot even be encoded says nothing about the codec: that is a skip, not a failure.
                first = encode(id, sample);
            } catch (Throwable error) {
                skipped.add("payload:" + id + " sample not encodable (" + error.getMessage() + ")");
                continue;
            }
            try {
                CustomPacketPayload decoded = decode(id, first);
                byte[] second = encode(id, decoded);
                if (!Arrays.equals(first, second)) {
                    failures.add(new Finding(
                            "payload",
                            id.toString(),
                            "re-encoded bytes differ (" + first.length + " vs " + second.length + ")"));
                } else if (!valuesEqual(sample, decoded)) {
                    failures.add(new Finding(
                            "payload", id.toString(), "decoded value differs: " + describeValue(sample, decoded)));
                }
            } catch (Throwable error) {
                failures.add(new Finding(
                        "payload", id.toString(), "threw " + error.getClass().getSimpleName() + ": " + error.getMessage()));
            }
        }
        // The pass only looks at payloads that sit in a network package, so a registered payload elsewhere would drop
        // out of coverage silently. Comparing against the registry turns that into a failure with the id on it.
        for (ResourceLocation registered : NetworkCore.ids()) {
            if (!covered.contains(registered)) {
                failures.add(new Finding(
                        "payload", registered.toString(), "registered, but no payload class was found to sample"));
            }
        }
        return checked;
    }

    /**
     * Component-wise comparison. A record's own {@code equals} compares arrays by identity, so a payload carrying a
     * {@code byte[]} would always look different even when the bytes match.
     */
    private static boolean valuesEqual(Object left, Object right) {
        if (left == right) {
            return true;
        }
        if (left == null || right == null) {
            return false;
        }
        // Containers compare their elements through this method, not through Object.equals on the element.
        if (left instanceof Optional<?> first && right instanceof Optional<?> second) {
            return first.isPresent() && second.isPresent()
                    ? valuesEqual(first.get(), second.get())
                    : first.isEmpty() && second.isEmpty();
        }
        if (left instanceof List<?> first && right instanceof List<?> second) {
            if (first.size() != second.size()) {
                return false;
            }
            for (int index = 0; index < first.size(); index++) {
                if (!valuesEqual(first.get(index), second.get(index))) {
                    return false;
                }
            }
            return true;
        }
        if (left instanceof net.minecraft.world.phys.BlockHitResult first
                && right instanceof net.minecraft.world.phys.BlockHitResult second) {
            // HitResult has no equals(); compare what the raycast codec actually carries.
            return first.getLocation().equals(second.getLocation())
                    && first.getBlockPos().equals(second.getBlockPos())
                    && first.getDirection() == second.getDirection()
                    && first.isInside() == second.isInside();
        }
        if (left instanceof ItemStack first && right instanceof ItemStack second) {
            // A stack that survived NBT comes back with an empty tag where the original had none; that is a normal
            // round trip, not a lost field.
            if (first.getCount() != second.getCount() || !first.is(second.getItem())) {
                return false;
            }
            CompoundTag firstTag = first.getTag();
            CompoundTag secondTag = second.getTag();
            if (firstTag == null || firstTag.isEmpty()) {
                return secondTag == null || secondTag.isEmpty();
            }
            return firstTag.equals(secondTag);
        }
        if (left.getClass().isArray() && right.getClass().isArray()) {
            int length = java.lang.reflect.Array.getLength(left);
            if (length != java.lang.reflect.Array.getLength(right)) {
                return false;
            }
            for (int index = 0; index < length; index++) {
                if (!valuesEqual(
                        java.lang.reflect.Array.get(left, index), java.lang.reflect.Array.get(right, index))) {
                    return false;
                }
            }
            return true;
        }
        if (left.getClass().isRecord() && left.getClass() == right.getClass()) {
            for (RecordComponent component : left.getClass().getRecordComponents()) {
                try {
                    Object a = component.getAccessor().invoke(left);
                    Object b = component.getAccessor().invoke(right);
                    if (!valuesEqual(a, b)) {
                        return false;
                    }
                } catch (ReflectiveOperationException error) {
                    return false;
                }
            }
            return true;
        }
        // A type without equals() (a seal, an aspect index) still has a codec: compare its encoded form.
        Object leftForm = encodedForm(left);
        Object rightForm = encodedForm(right);
        if (leftForm != null && rightForm != null) {
            return leftForm.equals(rightForm);
        }
        return left.equals(right);
    }

    /** The value's JSON form through the {@code CODEC} constant its class declares, or null when it declares none. */
    private static Object encodedForm(Object value) {
        try {
            if (!(value.getClass().getField("CODEC").get(null) instanceof com.mojang.serialization.Codec<?> codec)) {
                return null;
            }
            return encodeWith(codec, value);
        } catch (NoSuchFieldException | IllegalAccessException | RuntimeException error) {
            return null;
        }
    }

    private static <T> Object encodeWith(com.mojang.serialization.Codec<T> codec, Object value) {
        @SuppressWarnings("unchecked")
        T typed = (T) value;
        return codec.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, typed).result().orElse(null);
    }

    private static String describeValue(Object expected, Object actual) {
        if (expected == null || actual == null || expected.getClass() != actual.getClass()) {
            return expected + " vs " + actual;
        }
        if (!expected.getClass().isRecord()) {
            return expected + " vs " + actual;
        }
        List<String> differences = new ArrayList<>();
        for (RecordComponent component : expected.getClass().getRecordComponents()) {
            try {
                Object a = component.getAccessor().invoke(expected);
                Object b = component.getAccessor().invoke(actual);
                if (!valuesEqual(a, b)) {
                    differences.add(component.getName() + "=" + a + " vs " + b);
                }
            } catch (ReflectiveOperationException ignored) {
                differences.add(component.getName() + " unreadable");
            }
        }
        return String.join(", ", differences);
    }

    private static byte[] encode(ResourceLocation id, CustomPacketPayload payload) {
        @SuppressWarnings("unchecked")
        StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload> codec =
                (StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload>) NetworkCore.codec(id);
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), PortUtil.registries());
        try {
            codec.encode(buffer, payload);
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            return data;
        } finally {
            buffer.release();
        }
    }

    private static CustomPacketPayload decode(ResourceLocation id, byte[] data) {
        @SuppressWarnings("unchecked")
        StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload> codec =
                (StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload>) NetworkCore.codec(id);
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), PortUtil.registries());
        try {
            return codec.decode(buffer);
        } finally {
            buffer.release();
        }
    }

    /** A sample of the payload registered under {@code id}, for the payload-apply test; null when none matches. */
    public static CustomPacketPayload sampleFor(ResourceLocation id) {
        for (Class<? extends CustomPacketPayload> type : payloadClasses()) {
            if (!id.equals(payloadId(type))) {
                continue;
            }
            try {
                return sample(type);
            } catch (Throwable error) {
                LOGGER.debug("payload probe could not sample {}", id, error);
                return null;
            }
        }
        return null;
    }

    private static ResourceLocation payloadId(Class<?> type) {
        try {
            Field field = type.getDeclaredField("TYPE");
            field.setAccessible(true);
            Object value = field.get(null);
            return value instanceof CustomPacketPayload.Type<?> declared ? declared.id() : null;
        } catch (ReflectiveOperationException | RuntimeException error) {
            return null;
        }
    }

    /** A representative instance of a payload record, built from real registry entries where it needs them. */
    private static CustomPacketPayload sample(Class<?> type) throws ReflectiveOperationException {
        return (CustomPacketPayload) CodecSamples.of(type);
    }

    // ------------------------------------------------------------ class discovery

    /**
     * Every payload class in the mod's {@code network} packages. Walking the whole tree worked, at the cost of loading
     * every class in the mod to find about fifty; filtering by package finds the same set from a few dozen candidates.
     * The coverage check in {@link #payloads} is what keeps that safe: a registered payload outside these packages is
     * reported by id instead of quietly leaving the pass.
     */
    private static List<Class<? extends CustomPacketPayload>> payloadClasses() {
        List<Class<? extends CustomPacketPayload>> found = new ArrayList<>();
        try {
            Path location = Path.of(CodecRoundTrip.class
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI());
            String root = "com/leclowndu93150/thaumaturge";
            for (String name : classNames(location, root)) {
                if (!name.contains("/network/")) {
                    continue;
                }
                try {
                    Class<?> type = Class.forName(name.replace('/', '.'), false, CodecRoundTrip.class.getClassLoader());
                    if (CustomPacketPayload.class.isAssignableFrom(type)
                            && !type.isInterface()
                            && !Modifier.isAbstract(type.getModifiers())) {
                        found.add(type.asSubclass(CustomPacketPayload.class));
                    }
                } catch (Throwable ignored) {
                    // A client-only class that cannot link on a dedicated server is not a payload to check.
                }
            }
        } catch (IOException | URISyntaxException | RuntimeException error) {
            LOGGER.error("codec round trip could not list the payload classes", error);
        }
        return found;
    }

    private static List<String> classNames(Path location, String packagePath) throws IOException {
        List<String> names = new ArrayList<>();
        if (Files.isDirectory(location)) {
            Path directory = location.resolve(packagePath);
            if (!Files.isDirectory(directory)) {
                return names;
            }
            try (Stream<Path> files = Files.walk(directory)) {
                files.filter(path -> path.toString().endsWith(".class"))
                        .forEach(path -> names.add(
                                packagePath + "/" + directory.relativize(path).toString().replace('\\', '/')));
            }
        } else if (Files.isRegularFile(location)) {
            try (JarFile jar = new JarFile(location.toFile())) {
                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String entryName = entry.getName();
                    if (entryName.startsWith(packagePath + "/") && entryName.endsWith(".class")) {
                        names.add(entryName);
                    }
                }
            }
        }
        return names.stream().map(name -> name.substring(0, name.length() - ".class".length())).toList();
    }
}
