package com.leclowndu93150.thaumaturge.content.manabean;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.compat.dynamictrees.DynamicTreesPlacement;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fml.ModList;
import org.jspecify.annotations.Nullable;

public final class BlockManaPod extends BaseEntityBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public static final IntegerProperty DYNAMIC_TREE_LIFT = IntegerProperty.create("dynamic_tree_lift", 0, 4);

    /** Direction from the pod to the log or branch holding it. */
    public static final EnumProperty<Direction> MOUNT = EnumProperty.create(
            "mount", Direction.class, Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);

    private static final int GROWTH_CHANCE = 30;
    private static final int MAX_HARDNESS_STEPS = BlockEntityManaPod.MAX_AGE + 1;
    public static final List<Integer> DYNAMIC_TREE_LIFT_PIXELS = List.of(0, 4, 5, 6, 8);
    private static final double PIXELS_PER_BLOCK = 16.0;
    private static final VoxelShape SMALL_STEM = Shapes.or(box(5, 10, 7.5, 11, 16, 8.5), box(7.5, 10, 5, 8.5, 16, 11));
    private static final VoxelShape MATURE_STEM = Shapes.or(box(0, 10, 7.5, 16, 16, 8.5), box(7.5, 10, 0, 8.5, 16, 16));
    private static final VoxelShape SEED = box(7, 12, 7, 9, 14, 9);
    private static final VoxelShape BUD = box(6, 6, 6, 10, 10, 10);
    private static final VoxelShape POD =
            Shapes.or(box(4, 3.2, 4, 12, 11.2, 12), box(5, 2.2, 5, 11, 4.2, 11), box(5, 10.2, 5, 11, 12.2, 11));
    private static final VoxelShape MATURE = Shapes.or(MATURE_STEM, POD);
    private static final VoxelShape[][] BODIES =
            lifted(new VoxelShape[] {SEED, BUD, POD, POD});
    private static final VoxelShape[][] SHAPES = lifted(new VoxelShape[] {
        Shapes.or(SMALL_STEM, SEED), Shapes.or(SMALL_STEM, BUD), MATURE, MATURE
    });
    private static final Map<Direction, VoxelShape[][]> MOUNTED_BODIES = mounted(BODIES);
    private static final Map<Direction, VoxelShape[][]> MOUNTED_SHAPES = mounted(SHAPES);

    public BlockManaPod(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(AGE, 0)
                .setValue(DYNAMIC_TREE_LIFT, 0)
                .setValue(MOUNT, Direction.UP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, DYNAMIC_TREE_LIFT, MOUNT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape(MOUNTED_SHAPES, state);
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape(MOUNTED_BODIES, state);
    }

    private static VoxelShape shape(Map<Direction, VoxelShape[][]> shapes, BlockState state) {
        Direction mount = state.getValue(MOUNT);
        int lift = mount == Direction.UP ? state.getValue(DYNAMIC_TREE_LIFT) : 0;
        return shapes.get(mount)[lift][state.getValue(AGE)];
    }

    private static VoxelShape[][] lifted(VoxelShape[] shapes) {
        VoxelShape[][] lifted = new VoxelShape[DYNAMIC_TREE_LIFT_PIXELS.size()][];
        for (int lift = 0; lift < lifted.length; lift++) {
            double offset = DYNAMIC_TREE_LIFT_PIXELS.get(lift) / PIXELS_PER_BLOCK;
            lifted[lift] = Arrays.stream(shapes)
                    .map(shape -> shape.move(0.0, offset, 0.0))
                    .toArray(VoxelShape[]::new);
        }
        return lifted;
    }

    /**
     * Rotates the hanging shape onto each side of a block. The model is rotated around the block centre by the
     * blockstate, so the same rotation keeps the outline and collision box on the visible pods.
     */
    private static Map<Direction, VoxelShape[][]> mounted(VoxelShape[][] vertical) {
        Map<Direction, VoxelShape[][]> mounted = new EnumMap<>(Direction.class);
        mounted.put(Direction.UP, vertical);
        for (Direction mount : Direction.Plane.HORIZONTAL) {
            VoxelShape[] rotated = new VoxelShape[vertical[0].length];
            for (int age = 0; age < rotated.length; age++) {
                rotated[age] = rotate(vertical[0][age], mount);
            }
            VoxelShape[][] byLift = new VoxelShape[vertical.length][];
            Arrays.fill(byLift, rotated);
            mounted.put(mount, byLift);
        }
        return mounted;
    }

    private static VoxelShape rotate(VoxelShape shape, Direction mount) {
        VoxelShape rotated = Shapes.empty();
        for (AABB box : shape.toAabbs()) {
            rotated = Shapes.or(rotated, Shapes.create(rotate(box, mount)));
        }
        return rotated;
    }

    private static AABB rotate(AABB box, Direction mount) {
        return switch (mount) {
            case NORTH -> new AABB(box.minX, box.minZ, 1.0 - box.maxY, box.maxX, box.maxZ, 1.0 - box.minY);
            case SOUTH -> new AABB(1.0 - box.maxX, box.minZ, box.minY, 1.0 - box.minX, box.maxZ, box.maxY);
            case EAST -> new AABB(box.minY, box.minZ, box.minX, box.maxY, box.maxZ, box.maxX);
            case WEST -> new AABB(1.0 - box.maxY, box.minZ, 1.0 - box.maxX, 1.0 - box.minY, box.maxZ, 1.0 - box.minX);
            default -> box;
        };
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /**
     * Whether this block can hold a mana pod: any log, or a Dynamic Trees branch when that mod is present. The
     * magical-biome requirement only governs natural worldgen, never planting.
     */
    public static boolean isPodSupport(LevelReader level, BlockPos supportPos) {
        if (level.getBlockState(supportPos).is(BlockTags.LOGS)) {
            return true;
        }
        return ModList.get().isLoaded(TTIds.DYNAMIC_TREES)
                && DynamicTreesPlacement.supportsManaPod(level, supportPos);
    }

    /** Whether the block at {@code pos} has a log in the direction it is mounted against. */
    public static boolean canGrowAt(LevelReader level, BlockPos pos, Direction mount) {
        return isPodSupport(level, pos.relative(mount));
    }

    public static boolean canGrowAt(LevelReader level, BlockPos pos) {
        return canGrowAt(level, pos, Direction.UP);
    }

    /**
     * Whether a bean can be planted from a click on {@code logPos}'s {@code face}: the pod goes beside the log for a
     * side click and under it for a top or bottom click, and the destination must be air.
     */
    public static boolean canPlantAt(LevelReader level, BlockPos logPos, Direction face) {
        BlockPos podPos;
        Direction mount;
        if (face.getAxis().isHorizontal()) {
            podPos = logPos.relative(face);
            mount = face.getOpposite();
        } else {
            podPos = logPos.below();
            mount = Direction.UP;
        }
        return level.getBlockState(podPos).isAir() && canGrowAt(level, podPos, mount);
    }

    /** Whether a bean can be planted under this log, the original hanging placement. */
    public static boolean canPlantAt(LevelReader level, BlockPos logPos) {
        return canPlantAt(level, logPos, Direction.DOWN);
    }

    public static BlockState placementState(LevelReader level, BlockPos pos, Direction mount) {
        BlockPos support = pos.relative(mount);
        int dynamicTreeLift = mount == Direction.UP
                        && ModList.get().isLoaded(TTIds.DYNAMIC_TREES)
                        && DynamicTreesPlacement.supportsManaPod(level, support)
                ? DynamicTreesPlacement.manaPodLift(level, support)
                : 0;
        return TTBlocks.MANA_POD
                .get()
                .defaultBlockState()
                .setValue(MOUNT, mount)
                .setValue(DYNAMIC_TREE_LIFT, dynamicTreeLift);
    }

    public static BlockState placementState(LevelReader level, BlockPos pos) {
        return placementState(level, pos, Direction.UP);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction mount = state.getValue(MOUNT);
        if (level.getBlockEntity(pos) instanceof BlockEntityManaPod pod && pod.isShowcase()) {
            return level.getBlockState(pos.relative(mount)).is(BlockTags.LOGS);
        }
        return canGrowAt(level, pos, mount);
    }

    @Override
    public BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        if (direction == state.getValue(MOUNT) && !neighborState.is(BlockTags.LOGS)) {
            level.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canSurvive(state, level, pos)) {
            level.destroyBlock(pos, true);
            return;
        }
        if (level.getBlockEntity(pos) instanceof BlockEntityManaPod pod
                && !pod.isShowcase()
                && random.nextInt(GROWTH_CHANCE) == 0) {
            pod.checkGrowth();
        }
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return super.getDestroyProgress(state, player, level, pos) * (MAX_HARDNESS_STEPS - state.getValue(AGE));
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        ItemStack stack = new ItemStack(TTItems.MANA_BEAN.get());
        if (level.getBlockEntity(pos) instanceof BlockEntityManaPod pod) {
            Holder<IAspect> aspect = pod.aspect();
            if (aspect != null) {
                TTDataComponents.CRYSTAL_ASPECT.get().set(stack, new AspectInstance(aspect, 1));
            }
        }
        return stack;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlockEntityManaPod(pos, state);
    }
}
