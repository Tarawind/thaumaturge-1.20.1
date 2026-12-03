package com.leclowndu93150.thaumaturge.port;

public interface StreamMemberEncoder<B, V> {
    void encode(V value, B buf);
}
