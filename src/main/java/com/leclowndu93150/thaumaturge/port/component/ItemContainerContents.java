package com.leclowndu93150.thaumaturge.port.component;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public final class ItemContainerContents {

    public static final ItemContainerContents EMPTY = new ItemContainerContents(List.of());

    public static final Codec<ItemContainerContents> CODEC =
            CompoundTag.CODEC.xmap(ItemContainerContents::fromTag, ItemContainerContents::toTag);

    private final List<ItemStack> items;

    private ItemContainerContents(List<ItemStack> items) {
        this.items = List.copyOf(items);
    }

    public static ItemContainerContents fromItems(NonNullList<ItemStack> items) {
        List<ItemStack> copy = new ArrayList<>();
        for (ItemStack stack : items) {
            copy.add(stack.copy());
        }
        return new ItemContainerContents(copy);
    }

    public Stream<ItemStack> nonEmptyItems() {
        return items.stream().filter(stack -> !stack.isEmpty());
    }

    /** 1.21's {@code ItemContainerContents#copyInto}: fill as many target slots as both sides have. */
    public void copyInto(net.minecraft.core.NonNullList<ItemStack> target) {
        int count = Math.min(items.size(), target.size());
        for (int i = 0; i < count; i++) {
            target.set(i, items.get(i));
        }
    }

    public List<ItemStack> items() {
        return items;
    }

    private static ItemContainerContents fromTag(CompoundTag tag) {
        ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
        List<ItemStack> placed = new ArrayList<>();
        List<Integer> slots = new ArrayList<>();
        int highestSlot = -1;
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            ItemStack stack = ItemStack.of(entry);
            int slot = entry.contains("Slot") ? entry.getByte("Slot") : i;
            slots.add(slot);
            placed.add(stack);
            highestSlot = Math.max(highestSlot, slot);
        }
        List<ItemStack> result = new ArrayList<>(Collections.nCopies(highestSlot + 1, ItemStack.EMPTY));
        for (int i = 0; i < placed.size(); i++) {
            result.set(slots.get(i), placed.get(i));
        }
        return new ItemContainerContents(result);
    }

    private static CompoundTag toTag(ItemContainerContents contents) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (int slot = 0; slot < contents.items.size(); slot++) {
            ItemStack stack = contents.items.get(slot);
            if (stack.isEmpty()) {
                continue;
            }
            CompoundTag entry = stack.save(new CompoundTag());
            entry.putByte("Slot", (byte) slot);
            list.add(entry);
        }
        tag.put("Items", list);
        return tag;
    }
}
