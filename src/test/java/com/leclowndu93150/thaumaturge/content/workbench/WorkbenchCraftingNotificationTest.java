package com.leclowndu93150.thaumaturge.content.workbench;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.recipe.IArcaneCraftingStore;
import com.leclowndu93150.thaumaturge.api.transaction.Transaction;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

class WorkbenchCraftingNotificationTest {
    @Test
    void abortRestoresGridAndWandWithoutPublishingOverflowOrChanges() {
        TrackedInventory inventory = new TrackedInventory();
        inventory.setItem(0, new ItemStack(Items.STONE, 2));
        inventory.setItem(InventoryArcaneWorkbench.WAND_SLOT, new ItemStack(Items.STICK));
        inventory.dirtyCalls = 0;
        List<ItemStack> overflow = new ArrayList<>();
        List<Integer> changes = new ArrayList<>();
        inventory.addChangedListener(() -> changes.add(1));
        WorkbenchCraftingStore store = store(inventory, overflow);

        try (Transaction transaction = Transaction.openRoot()) {
            assertTrue(store.consume(consumption(), transaction));
            assertEquals(1, inventory.getItem(0).getCount());
            assertEquals(Items.DIAMOND, inventory.wandStack().getItem());
            assertTrue(overflow.isEmpty());
            assertTrue(changes.isEmpty());
        }

        assertEquals(2, inventory.getItem(0).getCount());
        assertEquals(Items.STICK, inventory.wandStack().getItem());
        assertTrue(overflow.isEmpty());
        assertTrue(changes.isEmpty());
        assertEquals(0, inventory.dirtyCalls);
    }

    @Test
    void nestedCommitPublishesOnlyAfterRootCommitAndChangedStoreRefusesWithoutMutation() {
        TrackedInventory inventory = new TrackedInventory();
        inventory.setItem(0, new ItemStack(Items.STONE, 2));
        inventory.setItem(InventoryArcaneWorkbench.WAND_SLOT, new ItemStack(Items.STICK));
        inventory.dirtyCalls = 0;
        List<ItemStack> overflow = new ArrayList<>();
        List<Integer> changes = new ArrayList<>();
        inventory.addChangedListener(() -> changes.add(1));
        WorkbenchCraftingStore store = store(inventory, overflow);

        try (Transaction outer = Transaction.openRoot()) {
            try (Transaction child = Transaction.open(outer)) {
                assertTrue(store.consume(consumption(), child));
                child.commit();
            }
            assertTrue(overflow.isEmpty());
            assertTrue(changes.isEmpty());
            outer.commit();
        }
        assertEquals(1, changes.size());
        assertEquals(1, inventory.dirtyCalls);
        assertEquals(1, overflow.size());
        assertEquals(Items.DIRT, overflow.get(0).getItem());

        IArcaneCraftingStore.Consumption stale = new IArcaneCraftingStore.Consumption(
                List.of(new ItemStack(Items.STONE, 9)),
                List.of(ItemStack.EMPTY),
                AspectList.EMPTY,
                inventory.wandStack());
        try (Transaction transaction = Transaction.openRoot()) {
            assertFalse(store.consume(stale, transaction));
            transaction.commit();
        }
        assertEquals(1, inventory.getItem(0).getCount());
        assertEquals(1, changes.size());
        assertEquals(1, inventory.dirtyCalls);
        assertEquals(1, overflow.size());
    }

    @Test
    void itemsViewIsLiveAndDirectWritesDoNotNotify() {
        InventoryArcaneWorkbench inventory = new InventoryArcaneWorkbench();
        List<Integer> changes = new ArrayList<>();
        inventory.addChangedListener(() -> changes.add(1));

        inventory.getItems().set(0, new ItemStack(Items.STONE));

        assertEquals(Items.STONE, inventory.getItem(0).getItem());
        assertTrue(changes.isEmpty());

        inventory.setItem(1, new ItemStack(Items.DIRT));

        assertEquals(1, changes.size());
    }

    private static WorkbenchCraftingStore store(InventoryArcaneWorkbench inventory, List<ItemStack> overflow) {
        return new WorkbenchCraftingStore(inventory, null, 0, 0, 1, 1, overflow::add);
    }

    private static IArcaneCraftingStore.Consumption consumption() {
        return new IArcaneCraftingStore.Consumption(
                List.of(new ItemStack(Items.STONE, 2)),
                List.of(new ItemStack(Items.DIRT)),
                AspectList.EMPTY,
                new ItemStack(Items.DIAMOND));
    }

    private static final class TrackedInventory extends InventoryArcaneWorkbench {
        private int dirtyCalls;

        @Override
        public void setChanged() {
            dirtyCalls++;
            super.setChanged();
        }
    }
}
