package com.leclowndu93150.thaumaturge.port;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Map keyed by object identity that does not keep its keys alive.
 *
 * <p>Use it for lookups attached to objects the game replaces wholesale — recipes after a datapack reload, registry
 * views handed out per level — where a plain map would grow for the lifetime of the process and an equality-keyed weak
 * map would merge equal-but-distinct objects.
 */
public final class WeakIdentityCache<K, V> {
    private final Map<Key<K>, V> entries = new HashMap<>();
    private final ReferenceQueue<K> collected = new ReferenceQueue<>();

    public synchronized V get(K key) {
        purge();
        return entries.get(new Key<>(key));
    }

    public synchronized V computeIfAbsent(K key, Function<? super K, ? extends V> factory) {
        purge();
        V existing = entries.get(new Key<>(key));
        if (existing != null) {
            return existing;
        }
        V value = factory.apply(key);
        entries.put(new Key<>(key, collected), value);
        return value;
    }

    private void purge() {
        Object stale;
        while ((stale = collected.poll()) != null) {
            entries.remove(stale);
        }
    }

    private static final class Key<K> extends WeakReference<K> {
        private final int hash;

        private Key(K key) {
            super(key);
            this.hash = System.identityHashCode(key);
        }

        private Key(K key, ReferenceQueue<K> queue) {
            super(key, queue);
            this.hash = System.identityHashCode(key);
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Key<?> key)) {
                return false;
            }
            Object referent = get();
            return referent != null && referent == key.get();
        }
    }
}
