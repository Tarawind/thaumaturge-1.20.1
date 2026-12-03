package com.leclowndu93150.thaumaturge.port;

public interface StreamEncoder<B, V> {
    void encode(B buf, V value);
}
