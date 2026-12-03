package com.leclowndu93150.thaumaturge.content.device.mirror;
import com.leclowndu93150.thaumaturge.port.PortUtil;

import com.leclowndu93150.thaumaturge.content.world.LoadedChunks;
import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import com.leclowndu93150.thaumaturge.serialization.TTNbt;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jspecify.annotations.Nullable;

public final class BlockEntityMirror extends BlockEntityMirrorBase {
    public static final int TRANSPORT_EVENT = 1;

    private static final int INSTABILITY_THRESHOLD = 128;
    private static final int EJECT_WARMUP = 20;
    private static final float EJECT_SPEED = 0.15F;
    private static final int ITEM_PORTAL_COOLDOWN = 40;
    private static final String EJECTED_TAG = "thaumaturge:mirror_ejected";
    private static final double EJECT_OFFSET = 1.15;
    private static final int SWEEP_INTERVAL = 4;
    private static final double SWEEP_REACH = 0.45;
    private static final double SWEEP_WIDTH = 0.3;
    private static final String INBOX_KEY = "Inbox";
    private static final int INBOX_SLOT = 0;
    private static final int MAX_STORED_STACKS = 64;

    private List<ItemStack> outputStacks = new ArrayList<>();
    private final MirrorInbox inbox = new MirrorInbox();

    public BlockEntityMirror(BlockPos pos, BlockState state) {
        super(TTBlockEntities.MIRROR.get(), pos, state);
    }

    BlockEntityMirror(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected int instabilityThreshold() {
        return INSTABILITY_THRESHOLD;
    }

    @Override
    protected boolean isSameKind(BlockEntity target) {
        return target instanceof BlockEntityMirror;
    }

    public IItemHandler inbox() {
        return inbox;
    }

    public void serverTick(Level level, BlockPos pos) {
        forwardInbox();
        eject();
        tickLink();
        sweepFront();
    }

    /**
     * Items thrown at a mirror land against its pane rather than inside the block: a face-up mirror in a floor is a
     * full block tall, so the item rests at y+1 and {@code Block#entityInside} never fires. This looks at the thin
     * volume in front of the pane and feeds those items to {@link #transport(ItemEntity)}; the entityInside path
     * still covers items that do pass through the block.
     */
    private void sweepFront() {
        // A pure read: a link whose partner chunk is merely unloaded must survive until it loads again, so this
        // cannot use the mutating isLinkValid().
        if (level == null || !linked || count % SWEEP_INTERVAL != 0 || !isLinkValidSimple()) {
            return;
        }
        Direction face = getBlockState().getValue(BlockMirror.FACING);
        AABB volume = new AABB(worldPosition)
                .inflate(SWEEP_WIDTH)
                .expandTowards(
                        face.getStepX() * SWEEP_REACH,
                        face.getStepY() * SWEEP_REACH,
                        face.getStepZ() * SWEEP_REACH);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, volume)) {
            if (item.isAlive() && !item.isOnPortalCooldown() && !wasEjected(item)) {
                transport(item);
            }
        }
    }

    /** What this mirror is holding for the destination, for the self test. */
    public List<ItemStack> storedStacks() {
        return List.copyOf(outputStacks);
    }

    private void forwardInbox() {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        ItemStack stack = inbox.takeForForwarding();
        if (stack.isEmpty()) {
            return;
        }

        BlockEntityMirror target = linkedMirror();
        if (target == null) {
            if (!spawnItem(stack)) {
                inbox.restore(stack);
            } else {
                level.blockEvent(worldPosition, getBlockState().getBlock(), TRANSPORT_EVENT, 0);
            }
            return;
        }

        if (!target.addStack(stack)) {
            inbox.restore(stack);
            return;
        }
        addInstability(1);
        target.setChanged();
        server.blockEvent(worldPosition, getBlockState().getBlock(), TRANSPORT_EVENT, 0);
    }

    public boolean transport(ItemEntity itemEntity) {
        if (wasEjected(itemEntity) || !linked || !isLinkValidSimple() || level == null) {
            return false;
        }
        BlockEntityMirror target = (BlockEntityMirror) target();
        if (target == null) {
            return false;
        }
        if (!target.addStack(itemEntity.getItem())) {
            return false;
        }
        addInstability(itemEntity.getItem().getCount());
        itemEntity.discard();
        setChanged();
        target.setChanged();
        level.blockEvent(worldPosition, getBlockState().getBlock(), TRANSPORT_EVENT, 0);
        return true;
    }

    public boolean transportDirect(ItemStack items) {
        if (items.isEmpty()) {
            return false;
        }
        return addStack(items.copy());
    }

    /** Stores a whole stack, merging into a matching partial one; a full output refuses it instead of growing. */
    public boolean addStack(ItemStack stack) {
        for (ItemStack existing : outputStacks) {
            if (ItemStack.isSameItemSameTags(existing, stack)
                    && existing.getCount() + stack.getCount() <= existing.getMaxStackSize()) {
                existing.grow(stack.getCount());
                setChanged();
                return true;
            }
        }
        if (outputStacks.size() >= MAX_STORED_STACKS) {
            return false;
        }
        outputStacks.add(stack);
        setChanged();
        return true;
    }

    private void eject() {
        if (level == null || outputStacks.isEmpty() || count <= EJECT_WARMUP) {
            return;
        }
        int i = level.getRandom().nextInt(outputStacks.size());
        ItemStack stored = outputStacks.get(i);
        if (stored.isEmpty()) {
            outputStacks.remove(i);
            setChanged();
            return;
        }
        ItemStack out = stored.copyWithCount(1);
        if (spawnItem(out)) {
            stored.shrink(1);
            addInstability(1);
            level.blockEvent(worldPosition, getBlockState().getBlock(), TRANSPORT_EVENT, 0);
            if (stored.isEmpty()) {
                outputStacks.remove(i);
            }
        }
        setChanged();
    }

    private boolean spawnItem(ItemStack stack) {
        if (level == null) {
            return false;
        }
        Direction face = getBlockState().getValue(BlockMirror.FACING);
        // Eject clear of the pane and its sweep volume, and tag the entity: an item that lands back on a floor
        // mirror must stay there instead of being swallowed and spat out again forever.
        ItemEntity entity = new ItemEntity(
                level,
                worldPosition.getX() + 0.5 + face.getStepX() * EJECT_OFFSET,
                worldPosition.getY() + 0.5 + face.getStepY() * EJECT_OFFSET,
                worldPosition.getZ() + 0.5 + face.getStepZ() * EJECT_OFFSET,
                stack);
        entity.setDeltaMovement(
                face.getStepX() * EJECT_SPEED, face.getStepY() * EJECT_SPEED, face.getStepZ() * EJECT_SPEED);
        entity.setPortalCooldown(ITEM_PORTAL_COOLDOWN);
        entity.getPersistentData().putLong(EJECTED_TAG, worldPosition.asLong());
        return level.addFreshEntity(entity);
    }

    /** An item this mirror just spat out: it must not be transported again by either pickup path. */
    private static boolean wasEjected(ItemEntity item) {
        // Presence, not the value: the tag stores the ejecting position for diagnostics, and getBoolean() would
        // read the low byte of that long (zero for any Y divisible by 256).
        return item.getPersistentData().contains(EJECTED_TAG);
    }
    @Override
    public void load(CompoundTag input) {
        HolderLookup.Provider registries = PortUtil.registries();
        super.load(input);
        outputStacks = new ArrayList<>(
                TTNbt.read(input, "Items", ItemStack.CODEC.listOf(), registries).orElse(List.of()));
        if (input.contains(INBOX_KEY)) {
            inbox.deserializeNBT(input.getCompound(INBOX_KEY));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag output) {
        HolderLookup.Provider registries = PortUtil.registries();
        super.saveAdditional(output);
        List<ItemStack> filtered =
                outputStacks.stream().filter(stack -> !stack.isEmpty()).toList();
        TTNbt.store(output, "Items", ItemStack.CODEC.listOf(), registries, filtered);
        output.put(INBOX_KEY, inbox.serializeNBT());
    }

    private boolean acceptsInboxItems() {
        return level != null && !level.isClientSide() && linkedMirror() != null;
    }

    private @Nullable BlockEntityMirror linkedMirror() {
        if (link == null) {
            return null;
        }
        ServerLevel targetLevel = targetLevel();
        if (targetLevel == null || !LoadedChunks.contains(targetLevel, link.pos()) || !isLinkValidSimple()) {
            return null;
        }
        return target() instanceof BlockEntityMirror mirror ? mirror : null;
    }

    private final class MirrorInbox extends ItemStackHandler {
        private MirrorInbox() {
            super(1);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INBOX_SLOT && !stack.isEmpty() && acceptsInboxItems();
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        private ItemStack takeForForwarding() {
            return super.extractItem(INBOX_SLOT, Integer.MAX_VALUE, false);
        }

        private void restore(ItemStack stack) {
            super.setStackInSlot(INBOX_SLOT, stack);
        }
    }
}
