package com.leclowndu93150.thaumaturge.port;

public record TypedDataComponent<T>(DataComponentType<T> type, T value) {
}
