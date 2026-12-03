package com.leclowndu93150.thaumaturge.port;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

/**
 * Covers the component stand-in the whole port reads item data through. These paths had no test at all, and both
 * defects found in review (writing to the shared empty stack, silently dropping a value whose codec fails) live here.
 */
class DataComponentTypeTest {

    private static final DataComponentType<Integer> COUNTER =
            new DataComponentType<>("test_counter", Codec.INT);

    @Test
    void valueRoundTripsThroughTheItemTag() {
        ItemStack stack = new ItemStack(Items.STICK);
        assertNull(COUNTER.get(stack));
        assertFalse(COUNTER.has(stack));

        COUNTER.set(stack, 7);

        assertEquals(7, COUNTER.get(stack));
        assertTrue(COUNTER.has(stack));

        COUNTER.remove(stack);

        assertNull(COUNTER.get(stack));
        assertFalse(COUNTER.has(stack));
    }

    @Test
    void writingTheSharedEmptyStackIsRefused() {
        COUNTER.set(ItemStack.EMPTY, 3);

        assertNull(ItemStack.EMPTY.getTag());
        assertNull(COUNTER.get(ItemStack.EMPTY));
    }

    @Test
    void aCountZeroStackStillKeepsItsComponents() {
        ItemStack stack = new ItemStack(Items.STICK);
        stack.setCount(0);

        COUNTER.set(stack, 5);

        // A count-0 stack is a normal object, not the shared singleton, so the write is legitimate.
        assertEquals(5, COUNTER.get(stack));
    }

    @Test
    void settingNullClearsTheValue() {
        ItemStack stack = new ItemStack(Items.STICK);
        COUNTER.set(stack, 1);

        COUNTER.set(stack, null);

        assertNull(COUNTER.get(stack));
        assertFalse(COUNTER.has(stack));
    }

    @Test
    void anUnreadableTagReadsAsAbsent() {
        ItemStack stack = new ItemStack(Items.STICK);
        stack.getOrCreateTag().putString("test_counter", "not-an-int");

        // get() cannot parse it, so has() must not claim the value is there either.
        assertNull(COUNTER.get(stack));
        assertFalse(COUNTER.has(stack));
    }

    @Test
    void theStoredTagIsNotSharedWithACopy() {
        ItemStack stack = new ItemStack(Items.STICK);
        COUNTER.set(stack, 2);

        ItemStack copy = stack.copy();

        assertEquals(2, COUNTER.get(copy));
        COUNTER.set(copy, 4);
        assertEquals(2, COUNTER.get(stack));
        assertEquals(4, COUNTER.get(copy));
    }
}
