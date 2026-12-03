package com.leclowndu93150.thaumaturge.port;

import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

public final class ByteBufCodecs {

    public static final StreamCodec<ByteBuf, Boolean> BOOL = StreamCodec.of(ByteBuf::writeBoolean, ByteBuf::readBoolean);
    public static final StreamCodec<ByteBuf, Byte> BYTE =
            StreamCodec.of((buf, v) -> buf.writeByte(v), ByteBuf::readByte);
    public static final StreamCodec<ByteBuf, Short> SHORT =
            StreamCodec.of((buf, v) -> buf.writeShort(v), ByteBuf::readShort);
    public static final StreamCodec<ByteBuf, Integer> INT = StreamCodec.of(ByteBuf::writeInt, ByteBuf::readInt);
    public static final StreamCodec<ByteBuf, Integer> VAR_INT = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeVarInt(v),
            buf -> RegistryFriendlyByteBuf.friendly(buf).readVarInt());
    public static final StreamCodec<ByteBuf, Long> LONG = StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong);
    public static final StreamCodec<ByteBuf, Long> VAR_LONG = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeVarLong(v),
            buf -> RegistryFriendlyByteBuf.friendly(buf).readVarLong());
    public static final StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of(ByteBuf::writeFloat, ByteBuf::readFloat);
    public static final StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of(ByteBuf::writeDouble, ByteBuf::readDouble);
    public static final StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeByteArray(v),
            buf -> RegistryFriendlyByteBuf.friendly(buf).readByteArray());
    public static final StreamCodec<ByteBuf, String> STRING_UTF8 = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeUtf(v),
            buf -> RegistryFriendlyByteBuf.friendly(buf).readUtf());
    public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeNbt(v),
            buf -> RegistryFriendlyByteBuf.friendly(buf).readNbt());
    public static final StreamCodec<ByteBuf, Optional<CompoundTag>> OPTIONAL_COMPOUND_TAG = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeNbt(v.orElse(null)),
            buf -> Optional.ofNullable(RegistryFriendlyByteBuf.friendly(buf).readNbt()));

    private ByteBufCodecs() {
    }

    public static StreamCodec<ByteBuf, String> stringUtf8(int maxLength) {
        return StreamCodec.of(
                (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeUtf(v, maxLength),
                buf -> RegistryFriendlyByteBuf.friendly(buf).readUtf(maxLength));
    }

    public static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(final StreamCodec<? super B, V> codec) {
        return new StreamCodec<B, Optional<V>>() {
            @Override
            public Optional<V> decode(B buf) {
                return buf.readBoolean() ? Optional.of(codec.decode(buf)) : Optional.empty();
            }

            @Override
            public void encode(B buf, Optional<V> value) {
                buf.writeBoolean(value.isPresent());
                value.ifPresent(v -> codec.encode(buf, v));
            }
        };
    }

    public static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(
            IntFunction<C> factory, StreamCodec<? super B, V> codec) {
        return collection(factory, codec, Integer.MAX_VALUE);
    }

    public static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(
            final IntFunction<C> factory, final StreamCodec<? super B, V> codec, final int maxSize) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                int size = RegistryFriendlyByteBuf.friendly(buf).readVarInt();
                if (size > maxSize) {
                    throw new IllegalStateException("collection too big: " + size);
                }
                C out = factory.apply(Math.min(size, 65536));
                for (int i = 0; i < size; i++) {
                    out.add(codec.decode(buf));
                }
                return out;
            }

            @Override
            public void encode(B buf, C value) {
                RegistryFriendlyByteBuf.friendly(buf).writeVarInt(value.size());
                for (V v : value) {
                    codec.encode(buf, v);
                }
            }
        };
    }

    public static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> collection(
            IntFunction<C> factory) {
        return codec -> collection(factory, codec);
    }

    public static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return codec -> collection(ArrayList::new, codec);
    }

    public static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(int maxSize) {
        return codec -> collection(ArrayList::new, codec, maxSize);
    }

    /** 1.21's size-capped map codec; the cap rejects oversized payloads on both ends. */
    public static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(
            final IntFunction<? extends M> factory,
            final StreamCodec<? super B, K> keyCodec,
            final StreamCodec<? super B, V> valueCodec,
            final int maxSize) {
        StreamCodec<B, M> unbounded = map(factory, keyCodec, valueCodec);
        return new StreamCodec<B, M>() {
            @Override
            public M decode(B buf) {
                int size = RegistryFriendlyByteBuf.friendly(buf).readVarInt();
                if (size < 0 || size > maxSize) {
                    throw new io.netty.handler.codec.DecoderException("Map size " + size + " outside 0.." + maxSize);
                }
                M out = factory.apply(size);
                for (int i = 0; i < size; i++) {
                    out.put(keyCodec.decode(buf), valueCodec.decode(buf));
                }
                return out;
            }

            @Override
            public void encode(B buf, M value) {
                if (value.size() > maxSize) {
                    throw new io.netty.handler.codec.EncoderException("Map size " + value.size() + " over " + maxSize);
                }
                unbounded.encode(buf, value);
            }
        };
    }

    /** 1.21's {@code writeCount}/{@code readCount}: a VarInt count that must stay inside its cap. */
    public static void writeCount(ByteBuf buf, int count, int max) {
        if (count < 0 || count > max) {
            throw new io.netty.handler.codec.EncoderException("Count " + count + " outside 0.." + max);
        }
        RegistryFriendlyByteBuf.friendly(buf).writeVarInt(count);
    }

    public static int readCount(ByteBuf buf, int max) {
        int count = RegistryFriendlyByteBuf.friendly(buf).readVarInt();
        if (count < 0 || count > max) {
            throw new io.netty.handler.codec.DecoderException("Count " + count + " outside 0.." + max);
        }
        return count;
    }

    public static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(
            final IntFunction<? extends M> factory,
            final StreamCodec<? super B, K> keyCodec,
            final StreamCodec<? super B, V> valueCodec) {
        return new StreamCodec<B, M>() {
            @Override
            public M decode(B buf) {
                int size = RegistryFriendlyByteBuf.friendly(buf).readVarInt();
                M out = factory.apply(Math.min(size, 65536));
                for (int i = 0; i < size; i++) {
                    out.put(keyCodec.decode(buf), valueCodec.decode(buf));
                }
                return out;
            }

            @Override
            public void encode(B buf, M value) {
                RegistryFriendlyByteBuf.friendly(buf).writeVarInt(value.size());
                value.forEach((k, v) -> {
                    keyCodec.encode(buf, k);
                    valueCodec.encode(buf, v);
                });
            }
        };
    }

    public static <B extends ByteBuf, L, R> StreamCodec<B, Either<L, R>> either(
            final StreamCodec<? super B, L> left, final StreamCodec<? super B, R> right) {
        return new StreamCodec<B, Either<L, R>>() {
            @Override
            public Either<L, R> decode(B buf) {
                return buf.readBoolean() ? Either.left(left.decode(buf)) : Either.right(right.decode(buf));
            }

            @Override
            public void encode(B buf, Either<L, R> value) {
                value.ifLeft(l -> {
                    buf.writeBoolean(true);
                    left.encode(buf, l);
                }).ifRight(r -> {
                    buf.writeBoolean(false);
                    right.encode(buf, r);
                });
            }
        };
    }

    public static <T> StreamCodec<ByteBuf, T> idMapper(IntFunction<T> byId, ToIntFunction<T> toId) {
        return StreamCodec.of(
                (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeVarInt(toId.applyAsInt(v)),
                buf -> byId.apply(RegistryFriendlyByteBuf.friendly(buf).readVarInt()));
    }

    public static <B extends ByteBuf, T> StreamCodec<B, T> fromCodec(Codec<T> codec) {
        return StreamCodec.of(
                (buf, v) -> RegistryFriendlyByteBuf.friendly(buf)
                        .writeNbt((CompoundTag) wrap(codec.encodeStart(NbtOps.INSTANCE, v)
                                .getOrThrow(false, s -> {
                                }))),
                buf -> {
                    Tag tag = unwrap(RegistryFriendlyByteBuf.friendly(buf).readNbt());
                    if (tag == null) {
                        // A compound without the wrapper key used to hand null to the codec and fail with a bare NPE.
                        throw new io.netty.handler.codec.DecoderException(
                                "Missing value for a codec-backed payload");
                    }
                    return codec.parse(NbtOps.INSTANCE, tag).getOrThrow(false, s -> {
                    });
                });
    }

    public static <B extends ByteBuf, T> StreamCodec<B, T> fromCodecWithRegistries(Codec<T> codec) {
        return fromCodec(codec);
    }


    /** 1.21's {@code ResourceKey.streamCodec}: writes the registry id and reads a key back. */
    public static <B extends ByteBuf, T> StreamCodec<B, net.minecraft.resources.ResourceKey<T>> resourceKey(
            final net.minecraft.resources.ResourceKey<Registry<T>> registryKey) {
        return StreamCodec.of(
                (buf, value) -> RegistryFriendlyByteBuf.friendly(buf).writeResourceLocation(value.location()),
                buf -> net.minecraft.resources.ResourceKey.create(
                        registryKey, RegistryFriendlyByteBuf.friendly(buf).readResourceLocation()));
    }


    /** Same as {@link #resourceKey}, for callers that compose on the network buffer directly. */
    
    /** Writes a holder by registry id and resolves it against the buffer's registry access. */
    public static <B extends ByteBuf, T> StreamCodec<B, net.minecraft.core.Holder<T>> holderRegistry(
            final net.minecraft.resources.ResourceKey<? extends Registry<T>> registryKey) {
        return StreamCodec.of(
                (buf, holder) -> RegistryFriendlyByteBuf.friendly(buf)
                        .writeResourceLocation(holder.unwrapKey()
                                .orElseThrow(() -> new IllegalArgumentException("Holder has no registry id"))
                                .location()),
                buf -> {
                    net.minecraft.resources.ResourceLocation id =
                            RegistryFriendlyByteBuf.friendly(buf).readResourceLocation();
                    net.minecraft.core.RegistryAccess access = buf instanceof RegistryFriendlyByteBuf registryBuf
                            ? registryBuf.registryAccess()
                            : com.leclowndu93150.thaumaturge.port.PortUtil.registries();
                    // A play packet can be decoded before the client's registry access carries the mod's datapack
                    // registries; PortCodecs.holder keeps the id in that case instead of failing the packet.
                    return com.leclowndu93150.thaumaturge.port.PortCodecs.holder(access, registryKey, id);
                });
    }

    /** Writes a value as its registry id, the way 1.21's {@code ByteBufCodecs.registry} does. */
    public static <B extends ByteBuf, T> StreamCodec<B, T> registry(final net.minecraft.resources.ResourceKey<Registry<T>> registryKey) {
        return StreamCodec.of(
                (buf, value) -> {
                    net.minecraft.resources.ResourceLocation id = lookup(registryKey).getKey(value);
                    if (id == null) {
                        throw new IllegalArgumentException(
                                "Unregistered value " + value + " for " + registryKey.location());
                    }
                    RegistryFriendlyByteBuf.friendly(buf).writeResourceLocation(id);
                },
                buf -> {
                    net.minecraft.resources.ResourceLocation id =
                            RegistryFriendlyByteBuf.friendly(buf).readResourceLocation();
                    T value = lookup(registryKey).get(id);
                    if (value == null) {
                        throw new IllegalArgumentException("Unknown id " + id + " in " + registryKey.location());
                    }
                    return value;
                });
    }

    @SuppressWarnings("unchecked")
    private static <T> Registry<T> lookup(net.minecraft.resources.ResourceKey<? extends Registry<T>> registryKey) {
        // The mod's aspect, spell and seal registries are datapack/Forge registries, not built-in ones.
        try {
            return com.leclowndu93150.thaumaturge.port.PortRegistryAccess.registry(registryKey);
        } catch (RuntimeException notLoadedYet) {
            Registry<?> registry = BuiltInRegistries.REGISTRY.get(registryKey.location());
            if (registry == null) {
                throw new IllegalStateException("Unknown registry " + registryKey.location(), notLoadedYet);
            }
            return (Registry<T>) registry;
        }
    }

    private static Tag wrap(Tag tag) {
        CompoundTag out = new CompoundTag();
        out.put("v", tag);
        return out;
    }

    private static Tag unwrap(CompoundTag tag) {
        return tag == null ? new CompoundTag() : tag.get("v");
    }
}
