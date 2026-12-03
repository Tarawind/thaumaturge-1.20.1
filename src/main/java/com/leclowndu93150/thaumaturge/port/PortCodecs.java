package com.leclowndu93150.thaumaturge.port;

import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.PortCodecs;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

public final class PortCodecs {

    /** 1.20.1 ships DataFixerUpper 6, which has no {@code Codec.lazyInitialized}. */
    public static <A> Codec<A> lazy(java.util.function.Supplier<Codec<A>> factory) {
        return new Codec<A>() {
            private Codec<A> delegate() {
                return factory.get();
            }

            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                return delegate().decode(ops, input);
            }

            @Override
            public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
                return delegate().encode(input, ops, prefix);
            }
        };
    }

    /** 1.21's {@code Codec#recursive}: a codec that may refer to itself while it is being built. */
    public static <A> Codec<A> recursive(String name, java.util.function.Function<Codec<A>, Codec<A>> factory) {
        java.util.concurrent.atomic.AtomicReference<Codec<A>> self = new java.util.concurrent.atomic.AtomicReference<>();
        Codec<A> lazy = lazy(() -> self.get());
        self.set(factory.apply(lazy));
        return lazy;
    }

    /** 1.21's {@code Codec#withAlternative}: decode with the first codec that accepts the input. */
    public static <A> Codec<A> withAlternative(Codec<A> primary, Codec<? extends A> alternative) {
        return Codec.either(primary, alternative)
                .xmap(either -> either.map(a -> a, a -> a), a -> com.mojang.datafixers.util.Either.left(a));
    }

    /** 1.21's {@code Codec#validate}: rejects values the predicate turns down, in both directions. */
    /** 1.21's {@code Codec#validate(Function)}: the check runs on both decode and encode. */
    public static <A> Codec<A> validate(Codec<A> codec, java.util.function.Function<A, DataResult<A>> validator) {
        return codec.flatXmap(validator, validator);
    }

    /** The same check for a map codec, which 1.20.1 cannot lift through {@code flatXmap}. */
    public static <A> com.mojang.serialization.MapCodec<A> validateCodec(
            com.mojang.serialization.MapCodec<A> mapCodec, java.util.function.Function<A, DataResult<A>> validator) {
        return new com.mojang.serialization.MapCodec<A>() {
            @Override
            public <T> java.util.stream.Stream<T> keys(DynamicOps<T> ops) {
                return mapCodec.keys(ops);
            }

            @Override
            public <T> DataResult<A> decode(DynamicOps<T> ops, com.mojang.serialization.MapLike<T> input) {
                return mapCodec.decode(ops, input).flatMap(validator);
            }

            @Override
            public <T> com.mojang.serialization.RecordBuilder<T> encode(
                    A input, DynamicOps<T> ops, com.mojang.serialization.RecordBuilder<T> prefix) {
                DataResult<A> checked = validator.apply(input);
                return checked.error().isPresent() ? prefix.withErrorsFrom(checked) : mapCodec.encode(input, ops, prefix);
            }
        };
    }

    public static <A> Codec<A> validate(Codec<A> codec, java.util.function.Predicate<A> test, String message) {
        return codec.flatXmap(
                value -> test.test(value) ? DataResult.success(value) : DataResult.error(() -> message),
                value -> test.test(value) ? DataResult.success(value) : DataResult.error(() -> message));
    }

    /** 1.21's {@code Codec.string(min, max)}: string codec with a length window. */
    public static Codec<String> string(int min, int max) {
        return Codec.STRING.flatXmap(
                value -> value.length() >= min && value.length() <= max
                        ? DataResult.success(value)
                        : DataResult.error(() -> "String length must be " + min + " to " + max),
                value -> value.length() >= min && value.length() <= max
                        ? DataResult.success(value)
                        : DataResult.error(() -> "String length must be " + min + " to " + max));
    }

    /** 1.20.1's {@code UUIDUtil} has no codec field; UUIDs travel as their string form. */
    public static final Codec<UUID> UUID_VALUE =
            Codec.STRING.xmap(java.util.UUID::fromString, java.util.UUID::toString);

    /** 1.21's {@code Codec#partialDispatch}: the key decides the shape, but encoding may report a failure. */
    @SuppressWarnings("unchecked")
    public static <B, A> Codec<A> partialDispatch(
            Codec<B> keyCodec,
            String name,
            java.util.function.Function<A, DataResult<B>> type,
            java.util.function.Function<B, DataResult<com.mojang.serialization.MapCodec<A>>> shape) {
        return new Codec<A>() {
            @Override
            public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
                // 1.21 reads the key from the field of that name; the key codec never sees the whole map.
                return ops.get(input, name)
                        .flatMap(keyTag -> keyCodec.parse(ops, keyTag))
                        .flatMap(shape)
                        .flatMap(shapeCodec -> ((Codec<A>) shapeCodec.codec()).parse(ops, input))
                        .map(value -> Pair.of(value, input));
            }

            @Override
            public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
                return type.apply(input)
                        .flatMap(key -> shape
                                .apply(key)
                                .flatMap(shapeCodec -> ((Codec<A>) shapeCodec.codec()).encode(input, ops, prefix))
                                // the key has to be written too, or decode cannot rediscover the shape
                                .flatMap(encoded -> keyCodec
                                        .encodeStart(ops, key)
                                        .flatMap(keyTag -> ops.mergeToMap(encoded, ops.createString(name), keyTag))));
            }
        };
    }

    /** 1.21 allows {@code codec.listOf(min, max)}; this DFU only has the unbounded {@code listOf()}. */
    public static <E> Codec<List<E>> sizedList(Codec<E> codec, int min, int max) {
        return codec.listOf().flatXmap(
                list -> checkSize(list, min, max), list -> checkSize(list, min, max));
    }

    private static <E> DataResult<List<E>> checkSize(List<E> list, int min, int max) {
        if (list.size() < min || list.size() > max) {
            return DataResult.error(() -> "Expected " + min + " to " + max + " entries, got " + list.size());
        }
        return DataResult.success(list);
    }


    /**
     * 1.20.1 has no {@code ComponentSerialization.CODEC} (1.20.5+); components still travel as their Gson tree here,
     * so this adapts {@link Component.Serializer} into a codec for datapack/packet payload records.
     */
    public static final Codec<Component> COMPONENT = Codec.PASSTHROUGH.comapFlatMap(
            json -> {
                try {
                    return DataResult.success(
                            Component.Serializer.fromJson((JsonElement) json.getValue()));
                } catch (RuntimeException exception) {
                    return DataResult.error(exception::getMessage);
                }
            },
            component -> new Dynamic<>(JsonOps.INSTANCE, Component.Serializer.toJsonTree(component)));

    /**
     * 1.20.1 has no {@code Ingredient.CODEC} (1.20.5+); the JSON the recipe serializers already read and write is the
     * only form, so this adapts {@link Ingredient#fromJson} / {@link Ingredient#toJson} into a codec.
     */
    public static final Codec<Ingredient> INGREDIENT = Codec.PASSTHROUGH.comapFlatMap(
            json -> {
                try {
                    return DataResult.success(Ingredient.fromJson((JsonElement) json.getValue()));
                } catch (RuntimeException exception) {
                    return DataResult.error(exception::getMessage);
                }
            },
            ingredient -> new Dynamic<>(JsonOps.INSTANCE, ingredient.toJson()));

    /** 1.20.1 ingredients only know how to write themselves to a buffer ({@code toNetwork}/{@code fromNetwork}). */
    public static final StreamCodec<ByteBuf, Ingredient> INGREDIENT_STREAM = StreamCodec.of(
            (buf, v) -> v.toNetwork(RegistryFriendlyByteBuf.friendly(buf)),
            buf -> Ingredient.fromNetwork(RegistryFriendlyByteBuf.friendly(buf)));

    public static final StreamCodec<ByteBuf, ResourceLocation> RESOURCE_LOCATION = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeResourceLocation(v),
            buf -> RegistryFriendlyByteBuf.friendly(buf).readResourceLocation());

    public static final StreamCodec<ByteBuf, BlockPos> BLOCK_POS = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeBlockPos(v),
            buf -> RegistryFriendlyByteBuf.friendly(buf).readBlockPos());

    // The stack travels as its own saved NBT. writeItemStack had no reader in 1.20.1, and pairing it with readItem
    // kept only the item id, so counts and NBT were silently dropped on every stack that crossed the channel.
    public static final StreamCodec<ByteBuf, ItemStack> ITEM_STACK = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf)
                    .writeNbt(v.isEmpty() ? new CompoundTag() : v.save(new CompoundTag())),
            buf -> {
                CompoundTag tag = RegistryFriendlyByteBuf.friendly(buf).readNbt();
                return tag == null || tag.isEmpty() ? ItemStack.EMPTY : ItemStack.of(tag);
            });

    public static final StreamCodec<ByteBuf, List<ItemStack>> ITEM_STACK_LIST = ITEM_STACK.apply(ByteBufCodecs.list());

    public static final StreamCodec<ByteBuf, UUID> UUID = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeUUID(v),
            buf -> RegistryFriendlyByteBuf.friendly(buf).readUUID());

    public static final StreamCodec<ByteBuf, GlobalPos> GLOBAL_POS = StreamCodec.composite(
            RESOURCE_LOCATION,
            pos -> pos.dimension().location(),
            BLOCK_POS,
            GlobalPos::pos,
            (dimension, pos) -> GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dimension), pos));

    public static final StreamCodec<ByteBuf, ResourceKey<Level>> DIMENSION = StreamCodec.of(
            (buf, v) -> RegistryFriendlyByteBuf.friendly(buf).writeResourceLocation(v.location()),
            buf -> ResourceKey.create(
                    Registries.DIMENSION, RegistryFriendlyByteBuf.friendly(buf).readResourceLocation()));

    /** 1.20.1 has no item-stack codec; this stores the stack's own NBT, empty stacks as an empty tag. */
    public static final Codec<ItemStack> OPTIONAL_ITEM_STACK = net.minecraft.nbt.CompoundTag.CODEC.xmap(
            tag -> tag.isEmpty() ? ItemStack.EMPTY : ItemStack.of(tag),
            stack -> stack.isEmpty() ? new net.minecraft.nbt.CompoundTag() : stack.save(new net.minecraft.nbt.CompoundTag()));

    /** Effects are stored by their saved form; an unreadable entry falls back to a harmless effect. */
    public static final Codec<net.minecraft.world.effect.MobEffectInstance> MOB_EFFECT_INSTANCE =
            net.minecraft.nbt.CompoundTag.CODEC.xmap(
                    tag -> {
                        net.minecraft.world.effect.MobEffectInstance read =
                                net.minecraft.world.effect.MobEffectInstance.load(tag);
                        return read != null
                                ? read
                                : new net.minecraft.world.effect.MobEffectInstance(
                                        net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 0);
                    },
                    effect -> effect.save(new net.minecraft.nbt.CompoundTag()));

    /**
     * Holder codec for a registry reference, written as the entry id.
     *
     * <p>Vanilla's {@code RegistryFixedCodec} refuses to run unless the ops can answer for the registry, and the login
     * registry sync encodes the mod's {@code thaumaturge:aspect} and {@code thaumaturge:research_category} entries with
     * an ops that cannot. Writing the id directly keeps both directions working there, while a datapack reload (which
     * does pass {@code RegistryOps}) still resolves through the registry being loaded.
     */
    public static <T> Codec<net.minecraft.core.Holder<T>> registryHolder(
            ResourceKey<? extends Registry<T>> registryKey) {
        return new Codec<>() {
            @Override
            public <A> com.mojang.serialization.DataResult<
                            com.mojang.datafixers.util.Pair<net.minecraft.core.Holder<T>, A>>
                    decode(DynamicOps<A> ops, A input) {
                return ResourceLocation.CODEC.decode(ops, input)
                        .map(pair -> com.mojang.datafixers.util.Pair.of(
                                resolveHolder(ops, registryKey, pair.getFirst()), pair.getSecond()));
            }

            @Override
            public <A> com.mojang.serialization.DataResult<A> encode(
                    net.minecraft.core.Holder<T> input, DynamicOps<A> ops, A prefix) {
                // Only entry holders can be written as an id; a direct holder has nothing to name. Ownership is not
                // checked here: holders handed to these codecs are not always registry references, and rejecting a
                // keyed one would fail the whole payload.
                return input.unwrapKey()
                        .map(key -> ResourceLocation.CODEC.encode(key.location(), ops, prefix))
                        .orElseGet(() -> com.mojang.serialization.DataResult.error(
                                () -> "Unkeyed holder in " + registryKey.location()));
            }
        };
    }

    /**
     * Holder-set codec for data that is also synced to clients: written as the resolved entry ids, never as a tag name.
     *
     * <p>A tag name is only meaningful where tags are bound, and the registry sync decodes entries on the network
     * thread before the client's tag packet has been applied, which made {@code HolderSetCodec} throw
     * {@code Missing tag} and drop the client on join. A hand-written {@code {"tag": ...}} datapack entry is still
     * accepted; it resolves against the tags the ops can see and falls back to an empty set when they cannot.
     */
    public static <T> Codec<net.minecraft.core.HolderSet<T>> holderSet(
            ResourceKey<? extends Registry<T>> registryKey) {
        Codec<net.minecraft.core.HolderSet<T>> explicit =
                registryHolder(registryKey).listOf().xmap(net.minecraft.core.HolderSet::direct, set -> set.stream().toList());
        Codec<net.minecraft.core.HolderSet<T>> tagged = new Codec<>() {
            @Override
            public <A> DataResult<Pair<net.minecraft.core.HolderSet<T>, A>> decode(DynamicOps<A> ops, A input) {
                return net.minecraft.tags.TagKey.codec(registryKey).decode(ops, input).map(pair -> {
                    java.util.Optional<net.minecraft.core.HolderSet.Named<T>> named =
                            resolveTagSet(ops, registryKey, pair.getFirst());
                    net.minecraft.core.HolderSet<T> set = named.isPresent()
                            ? named.get()
                            : net.minecraft.core.HolderSet.direct(java.util.Collections.<net.minecraft.core.Holder<T>>emptyList());
                    return Pair.of(set, pair.getSecond());
                });
            }

            @Override
            public <A> DataResult<A> encode(
                    net.minecraft.core.HolderSet<T> input, DynamicOps<A> ops, A prefix) {
                return com.mojang.serialization.DataResult.error(
                        () -> "Holder sets are written as entries, not as a tag name");
            }
        };
        return Codec.either(explicit, tagged).xmap(
                either -> either.map(set -> set, set -> set),
                set -> com.mojang.datafixers.util.Either.left(set));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> Optional<net.minecraft.core.HolderSet.Named<T>> resolveTagSet(
            DynamicOps<?> ops, ResourceKey<? extends Registry<T>> registryKey, net.minecraft.tags.TagKey<T> tag) {
        if (ops instanceof net.minecraft.resources.RegistryOps<?> registryOps) {
            Optional<net.minecraft.core.HolderGetter<Object>> getter =
                    ((net.minecraft.resources.RegistryOps<Object>) registryOps).getter((ResourceKey) registryKey);
            if (getter.isEmpty()) {
                return Optional.empty();
            }
            return ((net.minecraft.core.HolderGetter) getter.get())
                    .get(tag)
                    .map(set -> (net.minecraft.core.HolderSet.Named<T>) set);
        }
        try {
            return PortRegistryAccess.registry(registryKey).getTag(tag);
        } catch (RuntimeException missing) {
            return Optional.empty();
        }
    }

    /**
     * The holder for an entry id, resolved against {@code access} when it can answer, then against the live mod
     * registries, and otherwise kept as an id that resolves on first use.
     *
     * <p>The last step matters on join: the registry payload is read before every registry entry it names is in
     * place, so an id that cannot be resolved yet must still produce a usable holder instead of failing the payload.
     */
    public static <T> net.minecraft.core.Holder<T> holder(
            net.minecraft.core.RegistryAccess access,
            ResourceKey<? extends Registry<T>> registryKey,
            ResourceLocation id) {
        ResourceKey<T> key = ResourceKey.create(registryKey, id);
        if (access != null) {
            net.minecraft.core.Holder<T> known = access.registry(registryKey)
                    .flatMap(registry -> registry.getHolder(key))
                    .orElse(null);
            if (known != null) {
                return known;
            }
        }
        try {
            net.minecraft.core.Holder<T> live = PortRegistryAccess.registry(registryKey)
                    .getHolder(key)
                    .orElse(null);
            if (live != null) {
                return live;
            }
        } catch (RuntimeException notLoadedYet) {
            // the registry is not built yet, but the id is still meaningful
        }
        return new LazyHolder<>(registryKey, key);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> net.minecraft.core.Holder<T> resolveHolder(
            DynamicOps<?> ops, ResourceKey<? extends Registry<T>> registryKey, ResourceLocation id) {
        if (ops instanceof net.minecraft.resources.RegistryOps<?> registryOps) {
            // A datapack reload resolves against the registry being loaded, not the live one.
            Optional<net.minecraft.core.HolderGetter<Object>> getter =
                    ((net.minecraft.resources.RegistryOps<Object>) registryOps).getter((ResourceKey) registryKey);
            if (getter.isPresent()) {
                Optional<net.minecraft.core.Holder<T>> loaded = ((net.minecraft.core.HolderGetter) getter.get())
                        .get(ResourceKey.create(registryKey, id))
                        .map(holder -> (net.minecraft.core.Holder<T>) holder);
                if (loaded.isPresent()) {
                    return loaded.get();
                }
            }
        }
        return holder(null, registryKey, id);
    }

    private static final class LazyHolder<T> implements net.minecraft.core.Holder<T> {
        private final ResourceKey<? extends Registry<T>> registry;
        private final ResourceKey<T> key;
        private net.minecraft.core.Holder<T> resolved;

        private LazyHolder(ResourceKey<? extends Registry<T>> registry, ResourceKey<T> key) {
            this.registry = registry;
            this.key = key;
        }

        private net.minecraft.core.Holder<T> resolve() {
            net.minecraft.core.Holder<T> holder = resolved;
            if (holder == null) {
                holder = PortRegistryAccess.registry(registry)
                        .getHolder(key)
                        .orElseThrow(() -> new IllegalStateException(
                                "Unknown " + key.location() + " in " + registry.location()));
                resolved = holder;
            }
            return holder;
        }

        @Override
        public T value() {
            return resolve().value();
        }

        @Override
        public boolean isBound() {
            return true;
        }

        @Override
        public boolean is(ResourceLocation id) {
            return key.location().equals(id);
        }

        @Override
        public boolean is(ResourceKey<T> other) {
            return key.equals(other);
        }

        @Override
        public boolean is(java.util.function.Predicate<ResourceKey<T>> predicate) {
            return predicate.test(key);
        }

        @Override
        public boolean is(net.minecraft.tags.TagKey<T> tag) {
            return resolve().is(tag);
        }

        @Override
        public java.util.stream.Stream<net.minecraft.tags.TagKey<T>> tags() {
            return resolve().tags();
        }

        @Override
        public com.mojang.datafixers.util.Either<ResourceKey<T>, T> unwrap() {
            return com.mojang.datafixers.util.Either.left(key);
        }

        @Override
        public Optional<ResourceKey<T>> unwrapKey() {
            return Optional.of(key);
        }

        @Override
        public Kind kind() {
            return Kind.REFERENCE;
        }

        @Override
        public boolean canSerializeIn(net.minecraft.core.HolderOwner<T> owner) {
            return true;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof LazyHolder<?> holder && key.equals(holder.key);
        }

        @Override
        public int hashCode() {
            return key.hashCode();
        }
    }

    private PortCodecs() {
    }
}
