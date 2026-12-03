package com.leclowndu93150.thaumaturge.port.fluid;

import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraftforge.fluids.FluidType;

/**
 * 1.20.1 stand-in for NeoForge's {@code BaseFlowingFluid}: vanilla {@code FlowingFluid} carries no
 * {@code Properties}, so this shim holds the type/source/flowing suppliers and the block, bucket and
 * spread knobs, then answers the state queries from them.
 *
 * <p>Runtime note: 1.20.1 has no per-fluid block/bucket registration, so {@link Properties#block} and
 * {@link Properties#bucket} are recorded but never consulted by vanilla — the bucket and block are
 * ordinary registry entries here.
 *
 * <p>A fluid with no bucket answers {@link Items#AIR}, the way Forge's {@code ForgeFlowingFluid#getBucket}
 * does. Other mods treat that answer as a bucket item without checking it: Thermal's fluid encapsulator
 * runs {@code new ItemStack(still.getBucket())} over every flowing fluid, so a null here throws out of
 * {@code BottlerRecipeManager.refresh} and stops a world from loading.
 */
public abstract class BaseFlowingFluid extends FlowingFluid {

    private final Properties properties;

    protected BaseFlowingFluid(Properties properties) {
        this.properties = properties;
    }

    /** 1.20.1 still asks the fluid for its spread knobs, which the shim already records. */
    @Override
    protected int getDropOff(net.minecraft.world.level.LevelReader level) {
        return properties.getLevelDecreasePerBlock();
    }

    @Override
    protected int getSlopeFindDistance(net.minecraft.world.level.LevelReader level) {
        return properties.getSlopeFindDistance();
    }

    /** 1.20.1 has no default here; water drops the block's resources before washing it away. */
    @Override
    protected void beforeDestroyingBlock(net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        net.minecraft.world.level.block.entity.BlockEntity blockEntity =
                state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        net.minecraft.world.level.block.Block.dropResources(state, level, pos, blockEntity);
    }

    @Override
    protected boolean canConvertToSource(net.minecraft.world.level.Level level) {
        return false;
    }

    @Override
    public int getTickDelay(net.minecraft.world.level.LevelReader level) {
        return properties.getTickRate();
    }

    @Override
    public net.minecraft.world.item.Item getBucket() {
        return properties.getBucket();
    }

    /** Same fluid from above, as water allows. */
    @Override
    protected boolean canBeReplacedWith(
            net.minecraft.world.level.material.FluidState state,
            net.minecraft.world.level.BlockGetter level,
            net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.material.Fluid fluid,
            net.minecraft.core.Direction direction) {
        return direction == net.minecraft.core.Direction.UP && fluid.getFluidType() == getFluidType();
    }

    @Override
    protected float getExplosionResistance() {
        return properties.getExplosionResistance();
    }

    /** The block the fluid places; the shim already records it. */
    @Override
    protected net.minecraft.world.level.block.state.BlockState createLegacyBlock(net.minecraft.world.level.material.FluidState state) {
        net.minecraft.world.level.block.LiquidBlock block = properties.getBlock();
        return block == null
                ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()
                : block.defaultBlockState();
    }

    /**
     * Forge asks the fluid, not the registry, for its type, and vanilla's {@code Fluid#getFluidType} throws
     * "Mod fluids must override getFluidType" for anything modded. Forge's fluid interactions run this the moment a
     * fluid block is placed, so without this override placing flux goo or liquid death fails outright.
     */
    @Override
    public FluidType getFluidType() {
        return properties.getFluidType().get();
    }

    public Properties properties() {
        return properties;
    }

    @Override
    public Fluid getSource() {
        return properties.getSource();
    }

    @Override
    public Fluid getFlowing() {
        return properties.getFlowing();
    }

    @Override
    public FluidState getSource(boolean falling) {
        return defaultFluidState().setValue(FALLING, falling);
    }

    @Override
    public FluidState getFlowing(int level, boolean falling) {
        // Only the flowing half declares a level property, so the state comes from there.
        return properties.getFlowing().defaultFluidState().setValue(LEVEL, level).setValue(FALLING, falling);
    }

    public static class Properties {

        private final Supplier<? extends FluidType> fluidType;
        private final Supplier<? extends Fluid> source;
        private final Supplier<? extends Fluid> flowing;
        private Supplier<? extends LiquidBlock> block;
        private Supplier<? extends Item> bucket;
        private int slopeFindDistance = 4;
        private int levelDecreasePerBlock = 1;
        private float explosionResistance = 100.0F;
        private int tickRate = 5;

        public Properties(Supplier<? extends FluidType> fluidType,
                Supplier<? extends Fluid> source,
                Supplier<? extends Fluid> flowing) {
            this.fluidType = fluidType;
            this.source = source;
            this.flowing = flowing;
        }

        public Properties block(Supplier<? extends LiquidBlock> block) {
            this.block = block;
            return this;
        }

        public Properties bucket(Supplier<? extends Item> bucket) {
            this.bucket = bucket;
            return this;
        }

        public Properties slopeFindDistance(int slopeFindDistance) {
            this.slopeFindDistance = slopeFindDistance;
            return this;
        }

        public Properties levelDecreasePerBlock(int levelDecreasePerBlock) {
            this.levelDecreasePerBlock = levelDecreasePerBlock;
            return this;
        }

        public Properties explosionResistance(float explosionResistance) {
            this.explosionResistance = explosionResistance;
            return this;
        }

        public Properties tickRate(int tickRate) {
            this.tickRate = tickRate;
            return this;
        }

        public Supplier<? extends FluidType> getFluidType() {
            return fluidType;
        }

        public Fluid getSource() {
            return source.get();
        }

        public Fluid getFlowing() {
            return flowing.get();
        }

        /**
         * Null when the fluid has no block, unlike {@link #getBucket()}: {@link #createLegacyBlock} is the only
         * reader and it tests for null, and there is no sentinel block that would mean "no block".
         */
        public LiquidBlock getBlock() {
            return block == null ? null : block.get();
        }

        /**
         * The bucket item, or {@link Items#AIR} when these properties never got a bucket supplier (or that supplier
         * answers null). Never null: see the class note.
         *
         * <p>{@code thaumaturge:flux_goo} is the one fluid here left without a supplier, even though the mod ships
         * {@code thaumaturge:flux_goo_bucket}; upstream 1.21.1 has the same gap. Wiring that bucket in would change
         * gameplay (Thermal would gain bucket recipes for it), so the fluid answers AIR instead.
         */
        public Item getBucket() {
            Item item = bucket == null ? null : bucket.get();
            return item == null ? Items.AIR : item;
        }

        public int getSlopeFindDistance() {
            return slopeFindDistance;
        }

        public int getLevelDecreasePerBlock() {
            return levelDecreasePerBlock;
        }

        public float getExplosionResistance() {
            return explosionResistance;
        }

        public int getTickRate() {
            return tickRate;
        }
    }
}
