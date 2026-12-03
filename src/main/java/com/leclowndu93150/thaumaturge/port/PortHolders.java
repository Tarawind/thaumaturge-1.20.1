package com.leclowndu93150.thaumaturge.port;

import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/**
 * 1.20.1 fills modded registries one {@code RegisterEvent} at a time and orders them by name, so a registry entry
 * cannot read a holder from another registry of the same mod while it is being registered. This holder looks its
 * delegate up on first use, by which time every registry has been filled.
 */
public final class PortHolders {

    private PortHolders() {}

    public static <T> Holder<T> lazy(Supplier<Holder<T>> source) {
        return new Holder<T>() {
            private Holder<T> delegate;

            private Holder<T> delegate() {
                if (delegate == null) {
                    delegate = source.get();
                }
                return delegate;
            }

            @Override
            public T value() {
                return delegate().value();
            }

            @Override
            public boolean isBound() {
                return delegate().isBound();
            }

            @Override
            public boolean is(ResourceLocation id) {
                return delegate().is(id);
            }

            @Override
            public boolean is(ResourceKey<T> key) {
                return delegate().is(key);
            }

            @Override
            public boolean is(Predicate<ResourceKey<T>> predicate) {
                return delegate().is(predicate);
            }

            @Override
            public boolean is(TagKey<T> tag) {
                return delegate().is(tag);
            }

            @Override
            public Stream<TagKey<T>> tags() {
                return delegate().tags();
            }

            @Override
            public Either<ResourceKey<T>, T> unwrap() {
                return delegate().unwrap();
            }

            @Override
            public Optional<ResourceKey<T>> unwrapKey() {
                return delegate().unwrapKey();
            }

            @Override
            public Holder.Kind kind() {
                return delegate().kind();
            }

            @Override
            public boolean canSerializeIn(HolderOwner<T> owner) {
                return delegate().canSerializeIn(owner);
            }

            @Override
            public boolean containsTag(TagKey<T> tag) {
                return delegate().containsTag(tag);
            }

            @Override
            public Stream<TagKey<T>> getTagKeys() {
                return delegate().getTagKeys();
            }

            @Override
            public String toString() {
                return delegate().toString();
            }
        };
    }
}
