package com.leclowndu93150.thaumaturge.port;

public interface StreamDecoder<B, V> {
    V decode(B buf);
}
