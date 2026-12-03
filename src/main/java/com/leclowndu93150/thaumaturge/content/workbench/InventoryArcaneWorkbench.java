package com.leclowndu93150.thaumaturge.content.workbench;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.recipe.IArcaneWorkbench;
import com.leclowndu93150.thaumaturge.api.transaction.SnapshotJournal;
import com.leclowndu93150.thaumaturge.api.transaction.TransactionContext;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingInput;
import com.leclowndu93150.thaumaturge.content.taint.item.ItemEssentiaCrystal;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import com.leclowndu93150.thaumaturge.port.mc.world.item.crafting.CraftingInput;

public class InventoryArcaneWorkbench implements IArcaneWorkbench, CraftingContainer {
    public static final int CRAFTING_SLOTS = 9;
    public static final int CRYSTAL_SLOTS = 6;
    public static final int WAND_SLOT = CRAFTING_SLOTS + CRYSTAL_SLOTS;
    public static final int SIZE = WAND_SLOT + 1;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);

    private final SnapshotJournal<List<ItemStack>> craftJournal = new SnapshotJournal<>() {
        @Override
        protected List<ItemStack> createSnapshot() {
            return snapshotItems().stream().map(ItemStack::copy).toList();
        }

        @Override
        protected void revertToSnapshot(List<ItemStack> snapshot) {
            replaceItems(snapshot);
        }

        @Override
        protected void onRootCommit(List<ItemStack> original) {
            setChanged();
        }
    };

    private final List<Runnable> changeListeners = new ArrayList<>();

    public InventoryArcaneWorkbench() {}

    @Override
    public ItemStack wandStack() {
        return getItem(WAND_SLOT);
    }

    @Override
    public AspectList availableCrystals() {
        AspectList crystals = AspectList.EMPTY;
        for (int slot = CRAFTING_SLOTS; slot < WAND_SLOT; slot++) {
            ItemStack stack = getItem(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof ItemEssentiaCrystal)) {
                continue;
            }
            Holder<IAspect> aspect = ItemEssentiaCrystal.aspectOf(stack);
            if (aspect != null) {
                crystals = crystals.add(aspect, stack.getCount());
            }
        }
        return crystals;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == WAND_SLOT) {
            return SlotWorkbenchWand.isUsableWand(stack);
        }
        return true;
    }

    public void addChangedListener(Runnable listener) {
        changeListeners.add(listener);
    }

    public void removeChangedListener(Runnable listener) {
        changeListeners.remove(listener);
    }

    @Override
    public void setChanged() {
        for (Runnable listener : changeListeners) {
            listener.run();
        }
    }

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 3;
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < SIZE ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < SIZE) {
            items.set(slot, stack);
            setChanged();
        }
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot < 0 || slot >= SIZE || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack current = items.get(slot);
        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed;
        if (current.getCount() <= amount) {
            removed = current;
            items.set(slot, ItemStack.EMPTY);
        } else {
            removed = current.split(amount);
        }
        setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot < 0 || slot >= SIZE) {
            return ItemStack.EMPTY;
        }
        ItemStack current = items.get(slot);
        items.set(slot, ItemStack.EMPTY);
        return current;
    }

    @Override
    public void clearContent() {
        for (int slot = 0; slot < SIZE; slot++) {
            items.set(slot, ItemStack.EMPTY);
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void fillStackedContents(StackedContents contents) {
        for (ItemStack stack : items) {
            contents.accountSimpleStack(stack);
        }
    }

    /**
     * The live backing list required by {@link CraftingContainer}. Writes made through this list
     * do not notify listeners; call {@link #setChanged()} when a change must be published.
     */
    @Override
    public List<ItemStack> getItems() {
        return items;
    }

    public CraftingInput.Positioned asPositionedCraftInput() {
        return CraftingInput.ofPositioned(3, 3, snapshotItems().subList(0, CRAFTING_SLOTS));
    }

    void applyCraft(List<ItemStack> items, TransactionContext transaction) {
        craftJournal.updateSnapshots(transaction);
        replaceItems(items);
    }

    private void replaceItems(List<ItemStack> items) {
        for (int i = 0; i < SIZE; i++) {
            this.items.set(i, items.get(i).copy());
        }
    }

    private List<ItemStack> snapshotItems() {
        return new ArrayList<>(items);
    }

    public ArcaneCraftingInput asArcaneCraftInput() {
        return ArcaneCraftingInput.of(3, 3, snapshotItems());
    }

    public ArcaneCraftingInput.Positioned asPositionedArcaneCraftInput() {
        return ArcaneCraftingInput.ofPositioned(3, 3, snapshotItems());
    }
}
