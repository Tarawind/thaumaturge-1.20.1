package com.leclowndu93150.thaumaturge.content.workbench;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.leclowndu93150.thaumaturge.port.PortItemStacks;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

class WorkbenchInventoryPersistenceTest {
    @Test
    void savedInventoryRoundTripsThroughTheContainerHelpers() {
        InventoryArcaneWorkbench source = new InventoryArcaneWorkbench();
        source.setItem(0, new ItemStack(Items.STONE, 3));
        source.setItem(InventoryArcaneWorkbench.WAND_SLOT, new ItemStack(Items.STICK));

        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, PortItemStacks.asSlots(source.getItems()));

        InventoryArcaneWorkbench loaded = new InventoryArcaneWorkbench();
        for (int slot = 0; slot < loaded.getContainerSize(); slot++) {
            loaded.getItems().set(slot, ItemStack.EMPTY);
        }
        NonNullList<ItemStack> stacks = NonNullList.withSize(loaded.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, stacks);
        for (int slot = 0; slot < stacks.size(); slot++) {
            loaded.getItems().set(slot, stacks.get(slot));
        }
        loaded.setChanged();

        assertEquals(Items.STONE, loaded.getItem(0).getItem());
        assertEquals(3, loaded.getItem(0).getCount());
        assertEquals(Items.STICK, loaded.getItem(InventoryArcaneWorkbench.WAND_SLOT).getItem());
    }
}
