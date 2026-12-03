package com.leclowndu93150.thaumaturge.debug;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearch;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess;
import com.leclowndu93150.thaumaturge.api.golems.GolemTrait;
import com.leclowndu93150.thaumaturge.api.golems.parts.GolemMaterial;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.leclowndu93150.thaumaturge.content.manabean.BlockEntityManaPod;
import com.leclowndu93150.thaumaturge.content.manabean.BlockManaPod;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.registry.TTGolemParts;
import com.leclowndu93150.thaumaturge.registry.TTGolemTraits;
import java.util.List;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.essentia.bellows.BlockBellows;
import com.leclowndu93150.thaumaturge.content.research.table.BlockResearchTable;
import com.leclowndu93150.thaumaturge.content.research.table.ResearchTablePart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import com.leclowndu93150.thaumaturge.content.entity.WispEntity;
import com.leclowndu93150.thaumaturge.registry.TTEntities;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import com.leclowndu93150.thaumaturge.content.taint.block.BlockTaintFibre;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The stage the client UI tour photographs: a stone platform in open sky, one block per screen, and where the player
 * stands to look at each of them.
 *
 * <p>This lives in common code because the staging belongs to the server. A dedicated server owns the level and the
 * real {@code ServerPlayer}; the client only owns a camera, so it asks for staging instead of building it (see
 * {@code ServerboundUiTourPayload}).
 */
public final class UiTourLayout {
    private static final Logger LOGGER = LoggerFactory.getLogger(UiTourLayout.class);

    public static final String PROPERTY = "thaumaturge.uitour";

    /** Research each staged block checks before it will open its screen; a fresh player knows none of it. */
    private static final List<ResourceLocation> GATE_RESEARCH = List.of(
            TTIds.rl("essentia_smelter"), TTIds.rl("unlock_auromancy"), TTIds.rl("mind_clockwork"));

    /** Well above any generated terrain, so the platform never touches the world. */
    public static final int BASE_Y = 180;

    public static final Vec3 START = new Vec3(0.5D, BASE_Y + 1, 4.5D);

    /** One entry per screen-bearing block, in tour order: smelter, focal manipulator, golem builder, altar. */
    public static final List<BlockPos> TARGETS = List.of(
            new BlockPos(2, BASE_Y + 1, 0),
            new BlockPos(4, BASE_Y + 1, 0),
            new BlockPos(6, BASE_Y + 1, 0),
            new BlockPos(8, BASE_Y + 1, 0));

    /** The block wall: one of every registered block, two apart so neighbours cannot hide each other. */
    public static final BlockPos BLOCK_WALL_ORIGIN = new BlockPos(40, BASE_Y + 1, 0);
    public static final int WALL_COLUMNS = 20;
    public static final int WALL_SPACING = 2;
    /** The item wall: one item display per registered item, north of the block wall. */
    public static final BlockPos ITEM_WALL_ORIGIN = new BlockPos(40, BASE_Y + 1, 16);
    public static final int ITEM_COLUMNS = 24;

    /** Camera posts for the exhibit, indexed from {@link #RENDER_STAND_OFFSET}. */
    public static final int RENDER_STAND_OFFSET = 100;

    public static final List<Vec3> RENDER_STANDS = List.of(
            new Vec3(BLOCK_WALL_ORIGIN.getX() + 19.5, BASE_Y + 18, BLOCK_WALL_ORIGIN.getZ() - 56.5),
            new Vec3(ITEM_WALL_ORIGIN.getX() + 11.5, BASE_Y + 12, ITEM_WALL_ORIGIN.getZ() + 40.5),
            new Vec3(BLOCK_WALL_ORIGIN.getX() + 19.5, BASE_Y + 34, BLOCK_WALL_ORIGIN.getZ() - 62.5));

    /**
     * A walkable park west of the platform: one station per multiblock, each assembled with every part it has, spaced
     * three aisles apart so a player can walk between them and look at each one. The block and item walls show that a
     * texture exists; this shows that the machines are whole and that their parts connect.
     */
    public static final BlockPos PARK_ORIGIN = new BlockPos(-64, BASE_Y, -32);

    /** Camera posts for the park, indexed from {@link #PARK_STAND_OFFSET}. */
    public static final int PARK_STAND_OFFSET = 200;

    /**
     * The wisp glow station. It is the only station built as a sealed room and the only one that exists to judge a
     * render layer rather than a block: the wisp aura is an additive premultiplied atlas, and a straight-alpha atlas
     * shows up as a rectangular halo only against pure black.
     */
    public static final int WISP_STATION = 19;

    public static final java.util.List<String> PARK_STATIONS = java.util.List.of(
            "crucible",
            "research table (2 parts) + deconstruction table",
            "infusion altar: matrix, pillars, pedestals",
            "thaumatorium + top + alembics",
            "smelter, advanced smelter, alembics, bellows",
            "advanced alchemical furnace (17 parts)",
            "essentia plumbing: tubes, valve, reservoir, mirror, jar",
            "wards: glass, levitator, pressure plate, fetter, arcane door",
            "devices: workbench, charger, centrifuge, battery, lamp, urn, chest",
            "golem press: builder, reservoir, pedestal",
            "eldritch altar: altar, obelisk, capstone",
            "crimson cultist armour sets on stands",
            "vis crystals: aer, ignis, aqua, terra, ordo, perditio, vitium",
            "vis crystals in a sealed dark room: light pool",
            "one vis crystal in a pitch-black cave",
            "pillars: arcane, ancient, eldritch (mesh base + floating ring)",
            "banner, wall, taint fibre, flux goo (no baked quads by design)",
            "mana beans: planted under and beside oak logs, pods at every age",
            "aura node, bare-handed: hidden until revealed",
            "wisps: four aspects, frozen in a sealed dark room (glow atlas)");

    static {
        // The station's identity lives in the constant and in its place in the list; a station inserted above it would
        // silently point the label, the camera and the spawns at a different block, so fail at load instead. This has to
        // sit after PARK_STATIONS: a static initialiser runs in textual order, and above it the list is still null.
        if (!PARK_STATIONS.get(WISP_STATION).startsWith("wisps")) {
            throw new IllegalStateException("WISP_STATION " + WISP_STATION + " is " + PARK_STATIONS.get(WISP_STATION));
        }
    }

    private UiTourLayout() {}

    /** The block a park station is built around. Stations stand one block above the park floor. */
    public static BlockPos parkStation(int index) {
        int column = index % 3;
        int row = index / 3;
        return PARK_ORIGIN.offset(8 + column * 14, 1, 8 + row * 14);
    }

    public static Vec3 parkStand(int index) {
        BlockPos station = parkStation(index);
        return new Vec3(station.getX() + 0.5D, BASE_Y + 1, station.getZ() + 8.5D);
    }

    /** Where the player stands to look north at {@code index}'s block, or at an exhibit post. */
    public static Vec3 standPoint(int index) {
        if (index >= 1000) {
            // close-up camera (ServerboundUiTourPayload.CLOSEUP_BASE): the eye point, not the aisle in front of the park
            return closeUpEye(index - 1000);
        }
        if (index >= PARK_STAND_OFFSET) {
            return parkStand(index - PARK_STAND_OFFSET);
        }
        if (index >= RENDER_STAND_OFFSET) {
            return RENDER_STANDS.get(index - RENDER_STAND_OFFSET);
        }
        BlockPos target = TARGETS.get(index);
        return new Vec3(target.getX() + 0.5D, BASE_Y + 1, target.getZ() + 3.5D);
    }

    /** Builds the platform and puts the player on its south edge. */
    public static void stage(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        // Blocks placed into an unloaded chunk are dropped silently, and the platform is in open sky.
        for (int chunkX = -1; chunkX <= 1; chunkX++) {
            for (int chunkZ = -1; chunkZ <= 1; chunkZ++) {
                level.getChunk(chunkX, chunkZ);
            }
        }
        BlockState floor = Blocks.SMOOTH_STONE.defaultBlockState();
        for (int x = -4; x <= 12; x++) {
            for (int z = -4; z <= 6; z++) {
                level.setBlockAndUpdate(new BlockPos(x, BASE_Y, z), floor);
            }
        }
        level.setBlockAndUpdate(TARGETS.get(0), TTBlocks.SMELTER_BASIC.get().defaultBlockState());
        level.setBlockAndUpdate(TARGETS.get(1), TTBlocks.FOCAL_MANIPULATOR.get().defaultBlockState());
        level.setBlockAndUpdate(TARGETS.get(2), TTBlocks.GOLEM_BUILDER.get().defaultBlockState());
        level.setBlockAndUpdate(TARGETS.get(3), TTBlocks.ELDRITCH_ALTAR.get().defaultBlockState());
        stageRenderWalls(level);
        stagePark(level, player);
        player.teleportTo(level, START.x, START.y, START.z, 180.0F, 0.0F);
        unlockGates(player);
        unlockAspects(player);
        LOGGER.info(
                "uitour staged platform at y={} for {}, smelter={}, focal={}, golem={}, altar={}",
                BASE_Y,
                player.getGameProfile().getName(),
                level.getBlockState(TARGETS.get(0)).getBlock(),
                level.getBlockState(TARGETS.get(1)).getBlock(),
                level.getBlockState(TARGETS.get(2)).getBlock(),
                level.getBlockState(TARGETS.get(3)).getBlock());
    }

    /**
     * Discovers every aspect for the test player. An aspect's symbol is only drawn once the player has discovered it, so
     * an exhibit that is meant to show every aspect needs them discovered, exactly as a player who has scanned
     * everything would have them.
     */
    private static void unlockAspects(ServerPlayer player) {
        int discovered = 0;
        int total = 0;
        for (var holder : com.leclowndu93150.thaumaturge.port.PortUtil.registries()
                .lookupOrThrow(com.leclowndu93150.thaumaturge.api.aspect.IAspect.REGISTRY_KEY)
                .listElements()
                .toList()) {
            total++;
            if (!com.leclowndu93150.thaumaturge.content.research.pool.AspectPools.isDiscovered(player, holder)) {
                com.leclowndu93150.thaumaturge.content.research.pool.AspectPools.grant(player, holder, 1);
            }
            if (com.leclowndu93150.thaumaturge.content.research.pool.AspectPools.isDiscovered(player, holder)) {
                discovered++;
            }
        }
        LOGGER.info(
                "uitour aspects: {} of {} discovered for {}",
                discovered,
                total,
                player.getGameProfile().getName());
    }

    /** The blocks refuse to open their menu until the player has understood them (see {@code DeviceGate}). */
    private static void unlockGates(ServerPlayer player) {
        PlayerResearch knowledge = PlayerResearchAccess.of(player);
        for (ResourceLocation research : GATE_RESEARCH) {
            if (!knowledge.hasCompleted(research)) {
                ResearchManager.complete(player, research);
            }
        }
        LOGGER.info(
                "uitour gates: {} smelter={}, auromancy={}, golem={}",
                player.getGameProfile().getName(),
                knowledge.hasCompleted(GATE_RESEARCH.get(0)),
                knowledge.hasCompleted(GATE_RESEARCH.get(1)),
                knowledge.hasCompleted(GATE_RESEARCH.get(2)));
    }

    /**
     * Reports whether the golem trait registry resolves on this side and whether every golem material can read its
     * traits. The creative item index builds golem-placer tooltips, which walk the same path, so an empty registry there
     * takes the whole client down.
     */
    public static void logGolemTraitState(String side) {
        try {
            Registry<GolemTrait> traits = TTGolemTraits.registry();
            LOGGER.info("uitour {}: golem_trait registry={}", side, traits == null ? "absent" : traits.size());
            for (RegistryObject<GolemMaterial> material : TTGolemParts.MATERIALS.getEntries()) {
                try {
                    for (Holder<GolemTrait> trait : material.get().traits()) {
                        trait.value();
                    }
                } catch (Throwable error) {
                    LOGGER.error(
                            "uitour {}: material {} cannot resolve its traits: {}",
                            side,
                            material.getId(),
                            error.toString());
                    return;
                }
            }
            LOGGER.info("uitour {}: every golem material resolves its traits", side);
        } catch (Throwable error) {
            LOGGER.error("uitour {} cannot read golem traits: {}", side, error.toString());
        }
    }

    /**
     * Builds the walkable machine park. Every station is assembled with each part the real structure uses, so a missing
     * half (the research table's extension, the thaumatorium's top, an alembic, an infusion pillar) is visible from the
     * ground instead of only failing an assertion. Labels are invisible armour stands with a visible name, which needs
     * no sign block entity text API.
     */
    public static void stagePark(ServerLevel level, ServerPlayer player) {
        int minX = PARK_ORIGIN.getX() - 4;
        int maxX = PARK_ORIGIN.getX() + 92;
        int minZ = PARK_ORIGIN.getZ() - 4;
        int maxZ = PARK_ORIGIN.getZ() + 92;
        for (int chunkX = minX >> 4; chunkX <= maxX >> 4; chunkX++) {
            for (int chunkZ = minZ >> 4; chunkZ <= maxZ >> 4; chunkZ++) {
                level.getChunk(chunkX, chunkZ);
            }
        }
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                level.setBlock(new BlockPos(x, BASE_Y, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }
        }
        for (int index = 0; index < PARK_STATIONS.size(); index++) {
            stageParkStation(level, index, player);
        }
        level.setDayTime(6000L);
        level.setWeatherParameters(6000, 0, false, false);
        LOGGER.info("uitour park: {} stations staged at {}", PARK_STATIONS.size(), PARK_ORIGIN);
    }

    /** Three cultist sets on stands, in the order the station label lists them. */
    private static void stageArmorStand(ServerLevel level, BlockPos pos, int set) {
        var stand = net.minecraft.world.entity.EntityType.ARMOR_STAND.create(level);
        if (stand == null) {
            return;
        }
        stand.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 200.0F, 0.0F);
        stand.setNoGravity(true);
        String[][] pieces = {
            {"crimson_praetor_helm", "crimson_praetor_chest", "crimson_praetor_legs"},
            {"crimson_plate_helm", "crimson_plate_chest", "crimson_plate_legs"},
            {"crimson_robe_helm", "crimson_robe_chest", "crimson_robe_legs"}
        };
        net.minecraft.world.entity.EquipmentSlot[] slots = {
            net.minecraft.world.entity.EquipmentSlot.HEAD,
            net.minecraft.world.entity.EquipmentSlot.CHEST,
            net.minecraft.world.entity.EquipmentSlot.LEGS
        };
        for (int i = 0; i < slots.length; i++) {
            var item = net.minecraftforge.registries.ForgeRegistries.ITEMS
                    .getValue(TTIds.rl(pieces[set][i]));
            if (item != null) {
                stand.setItemSlot(slots[i], new ItemStack(item));
            }
        }
        level.addFreshEntity(stand);
    }

    private static void stageParkStation(ServerLevel level, int index, ServerPlayer player) {
        BlockPos base = parkStation(index);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    level.setBlock(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        switch (index) {
            case 0 -> level.setBlock(base, TTBlocks.CRUCIBLE.get().defaultBlockState(), 3);
            case 1 -> {
                // Both halves of the research table, plus the deconstruction table that stands beside it.
                BlockResearchTable table = TTBlocks.RESEARCH_TABLE.get();
                BlockState state = table.defaultBlockState()
                        .setValue(BlockResearchTable.FACING, Direction.NORTH)
                        .setValue(BlockResearchTable.PART, ResearchTablePart.MAIN);
                level.setBlock(base, state, 3);
                table.setPlacedBy(level, base, state, null, new ItemStack(table));
                level.setBlock(base.offset(3, 0, 0), TTBlocks.DECONSTRUCTION_TABLE.get().defaultBlockState(), 3);
            }
            case 2 -> {
                // MatrixEnvironment.validLocation wants a pedestal two blocks under the matrix and a pillar at each
                // corner one block out; anything else leaves the matrix dark however it is clicked.
                level.setBlock(base, TTBlocks.PEDESTAL_ARCANE.get().defaultBlockState(), 3);
                level.setBlock(base.above(2), TTBlocks.INFUSION_MATRIX.get().defaultBlockState(), 3);
                for (int[] corner : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
                    level.setBlock(
                            base.offset(corner[0], 0, corner[1]),
                            TTBlocks.PILLAR_ARCANE.get().defaultBlockState(),
                            3);
                }
                for (int[] ring : new int[][] {{-3, 0}, {3, 0}, {0, 3}, {0, -3}}) {
                    level.setBlock(
                            base.offset(ring[0], 0, ring[1]),
                            TTBlocks.PEDESTAL_ARCANE.get().defaultBlockState(),
                            3);
                }
                // A caster click is what turns the altar on in play; without it the close-up photographs a dark, still
                // matrix and cannot show whether the glyph glow reads.
                if (level.getBlockEntity(base.above(2))
                        instanceof com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix matrix) {
                    ItemStack held = player.getMainHandItem();
                    player.setItemInHand(
                            net.minecraft.world.InteractionHand.MAIN_HAND,
                            new ItemStack(com.leclowndu93150.thaumaturge.registry.TTItems.WAND.get()));
                    matrix.onRightClick(level, player);
                    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
                    LOGGER.info("uitour park station 2: matrix active={}", matrix.isActive());
                }
            }
            case 3 -> {
                level.setBlock(base, TTBlocks.THAUMATORIUM.get().defaultBlockState(), 3);
                level.setBlock(base.above(), TTBlocks.THAUMATORIUM_TOP.get().defaultBlockState(), 3);
                level.setBlock(base.above(2), TTBlocks.ALEMBIC.get().defaultBlockState(), 3);
                level.setBlock(base.above(2).east(), TTBlocks.ALEMBIC.get().defaultBlockState(), 3);
            }
            case 4 -> {
                level.setBlock(base, TTBlocks.SMELTER_BASIC.get().defaultBlockState(), 3);
                level.setBlock(base.above(), TTBlocks.ALEMBIC.get().defaultBlockState(), 3);
                level.setBlock(base.above().east(), TTBlocks.ALEMBIC.get().defaultBlockState(), 3);
                level.setBlock(
                        base.north(),
                        TTBlocks.BELLOWS.get()
                                .defaultBlockState()
                                .setValue(BlockBellows.FACING, Direction.SOUTH),
                        3);
                level.setBlock(base.offset(3, 0, 0), TTBlocks.SMELTER_THAUMIUM.get().defaultBlockState(), 3);
                level.setBlock(base.offset(3, 1, 0), TTBlocks.ALEMBIC.get().defaultBlockState(), 3);
            }
            case 5 -> {
                level.setBlock(base, TTBlocks.ADVANCED_ALCHEMICAL_FURNACE.get().defaultBlockState(), 3);
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    BlockPos sidePos = base.relative(side);
                    level.setBlock(sidePos, TTBlocks.ADVANCED_ALCHEMICAL_FURNACE_NOZZLE.get().defaultBlockState(), 3);
                    level.setBlock(
                            sidePos.above(),
                            TTBlocks.ADVANCED_ALCHEMICAL_FURNACE_CONSTRUCT_PLACEHOLDER
                                    .get()
                                    .defaultBlockState(),
                            3);
                }
                for (int dx = -1; dx <= 1; dx += 2) {
                    for (int dz = -1; dz <= 1; dz += 2) {
                        BlockPos corner = base.offset(dx, 0, dz);
                        level.setBlock(
                                corner,
                                TTBlocks.ADVANCED_ALCHEMICAL_FURNACE_ADVANCED_CONSTRUCT_PLACEHOLDER
                                        .get()
                                        .defaultBlockState(),
                                3);
                        level.setBlock(
                                corner.above(),
                                TTBlocks.ADVANCED_ALCHEMICAL_FURNACE_ALEMBIC_PLACEHOLDER
                                        .get()
                                        .defaultBlockState(),
                                3);
                    }
                }
            }
            case 6 -> {
                level.setBlock(base, TTBlocks.TUBE.get().defaultBlockState(), 3);
                level.setBlock(base.east(), TTBlocks.TUBE_VALVE.get().defaultBlockState(), 3);
                level.setBlock(base.east(2), TTBlocks.TUBE_FILTER.get().defaultBlockState(), 3);
                level.setBlock(base.east(3), TTBlocks.ESSENTIA_RESERVOIR.get().defaultBlockState(), 3);
                level.setBlock(base.north(), TTBlocks.MIRROR_ESSENTIA.get().defaultBlockState(), 3);
                level.setBlock(base.west(), TTBlocks.TABLE_WOOD.get().defaultBlockState(), 3);
                level.setBlock(base.west().above(), TTBlocks.JAR_NORMAL.get().defaultBlockState(), 3);
            }
            case 7 -> {
                level.setBlock(base, TTBlocks.WARDED_GLASS.get().defaultBlockState(), 3);
                level.setBlock(base.east(2), TTBlocks.LEVITATOR.get().defaultBlockState(), 3);
                level.setBlock(base.west(2), TTBlocks.ARCANE_PRESSURE_PLATE.get().defaultBlockState(), 3);
                level.setBlock(base.north(2), TTBlocks.GOLEM_FETTER.get().defaultBlockState(), 3);
                level.setBlock(base.north(2).east(2), TTBlocks.ARCANE_DOOR.get().defaultBlockState(), 3);
            }
            case 8 -> {
                level.setBlock(base, TTBlocks.ARCANE_WORKBENCH.get().defaultBlockState(), 3);
                level.setBlock(base.east(2), TTBlocks.ARCANE_WORKBENCH_CHARGER.get().defaultBlockState(), 3);
                level.setBlock(base.west(2), TTBlocks.CENTRIFUGE.get().defaultBlockState(), 3);
                level.setBlock(base.north(2), TTBlocks.VIS_BATTERY.get().defaultBlockState(), 3);
                level.setBlock(base.south(2), TTBlocks.LAMP_ARCANE.get().defaultBlockState(), 3);
                level.setBlock(base.east(2).north(2), TTBlocks.EVERFULL_URN.get().defaultBlockState(), 3);
                level.setBlock(base.west(2).north(2), TTBlocks.HUNGRY_CHEST.get().defaultBlockState(), 3);
                level.setBlock(base.east(2).south(2), TTBlocks.ARCANE_GRINDSTONE.get().defaultBlockState(), 3);
            }
            case 9 -> {
                // The golem press is the two-by-two blueprint, not a lone builder: anvil, cauldron, stone table and the
                // iron bars above the builder. Placed alone the builder has nothing to press against and its renderer
                // draws an empty frame, which is what a player reads as a missing texture.
                level.setBlock(base, Blocks.CAULDRON.defaultBlockState(), 3);
                level.setBlock(base.east(), Blocks.ANVIL.defaultBlockState(), 3);
                level.setBlock(base.above(), TTBlocks.GOLEM_BUILDER.get().defaultBlockState(), 3);
                level.setBlock(base.east().above(), TTBlocks.TABLE_STONE.get().defaultBlockState(), 3);
                level.setBlock(base.above(2), Blocks.IRON_BARS.defaultBlockState(), 3);
                level.setBlock(base.east(3), TTBlocks.ESSENTIA_RESERVOIR.get().defaultBlockState(), 3);
            }
            case 11 -> {
                // Worn armour only shows in game, and an armour stand goes through the same HumanoidArmorLayer as a
                // player, so the sets are what the custom armour models and cloth tint have to render on.
                stageArmorStand(level, base, 0);
                stageArmorStand(level, base.offset(2, 0, 0), 1);
                stageArmorStand(level, base.offset(4, 0, 0), 2);
            }
            case 12 -> {
                // One placed crystal cluster per aspect: the block colour comes from CrystalBlockColors, which only shows
                // if the registered BlockColor is actually reached, so the row is the proof that each variant is tinted.
                net.minecraft.world.level.block.Block[] crystals = {
                    TTBlocks.CRYSTAL_AER.get(),
                    TTBlocks.CRYSTAL_IGNIS.get(),
                    TTBlocks.CRYSTAL_AQUA.get(),
                    TTBlocks.CRYSTAL_TERRA.get(),
                    TTBlocks.CRYSTAL_ORDO.get(),
                    TTBlocks.CRYSTAL_PERDITIO.get(),
                    TTBlocks.CRYSTAL_VITIUM.get()
                };
                for (int i = 0; i < crystals.length; i++) {
                    // centred on the camera axis three blocks either side, so all seven fit in one close-up
                    level.setBlock(base.offset(i - 3, 0, 0), crystals[i].defaultBlockState(), 3);
                }
            }
            case 13 -> {
                // A sealed room with no sky and no other light: the park floor is the only thing inside lit by anything
                // but the shards, so the picture proves the block light level reaches the cave floor around them.
                net.minecraft.world.level.block.Block[] glow = {
                    TTBlocks.CRYSTAL_AER.get(),
                    TTBlocks.CRYSTAL_IGNIS.get(),
                    TTBlocks.CRYSTAL_AQUA.get(),
                    TTBlocks.CRYSTAL_TERRA.get(),
                    TTBlocks.CRYSTAL_ORDO.get(),
                    TTBlocks.CRYSTAL_PERDITIO.get(),
                    TTBlocks.CRYSTAL_VITIUM.get()
                };
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dz = -4; dz <= 4; dz++) {
                        for (int dy = 0; dy <= 5; dy++) {
                            boolean wall = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                            boolean ceiling = dy == 5;
                            if (wall || ceiling) {
                                level.setBlock(base.offset(dx, dy, dz), Blocks.STONE.defaultBlockState(), 3);
                            }
                        }
                    }
                }
                for (int i = 0; i < glow.length; i++) {
                    level.setBlock(base.offset(i - 3, 0, 0), glow[i].defaultBlockState(), 3);
                }
                LOGGER.info(
                        "uitour dark room: seven shards at {}, each emitting {}",
                        base,
                        glow[0].defaultBlockState().getLightEmission());
            }
            case 17 -> {
                // Four oak logs with a pod under each, one per growth stage, then a fifth pod mounted on a log's side.
                for (int stage = 0; stage <= BlockEntityManaPod.MAX_AGE; stage++) {
                    BlockPos log = base.offset(stage - 3, 3, 0);
                    level.setBlock(
                            log,
                            Blocks.OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X),
                            3);
                    BlockPos podPos = log.below();
                    level.setBlock(
                            podPos,
                            TTBlocks.MANA_POD
                                    .get()
                                    .defaultBlockState()
                                    .setValue(BlockManaPod.AGE, stage),
                            3);
                    if (level.getBlockEntity(podPos) instanceof BlockEntityManaPod pod) {
                        pod.setShowcase();
                        pod.setAspect(stage % 2 == 0 ? TTAspects.IGNIS : TTAspects.AER);
                    }
                }
                BlockPos sideLog = base.offset(1, 3, 0);
                level.setBlock(sideLog, Blocks.OAK_LOG.defaultBlockState(), 3);
                BlockPos sidePod = sideLog.south();
                level.setBlock(
                        sidePod,
                        TTBlocks.MANA_POD
                                .get()
                                .defaultBlockState()
                                .setValue(BlockManaPod.AGE, BlockEntityManaPod.MAX_AGE)
                                .setValue(BlockManaPod.MOUNT, Direction.NORTH),
                        3);
                if (level.getBlockEntity(sidePod) instanceof BlockEntityManaPod pod) {
                    pod.setShowcase();
                    pod.setAspect(TTAspects.IGNIS);
                }
            }
            case 16 -> {
                // These blocks report no baked quads and still draw: the banner is a block entity renderer, the wall is a
                // multipart post, the fibre connects in six directions and the goo is a fluid. A quad count cannot judge
                // them, so the closeup pass photographs them.
                level.setBlock(base, TTBlocks.BANNERS.get(DyeColor.RED).get().defaultBlockState(), 3);
                level.setBlock(base.east(2), TTBlocks.WALL_ELDRITCH_STONE.get().defaultBlockState(), 3);
                level.setBlock(
                        base.east(4),
                        TTBlocks.TAINT_FIBRE
                                .get()
                                .defaultBlockState()
                                .setValue(BlockTaintFibre.NORTH, true)
                                .setValue(BlockTaintFibre.UP, true),
                        3);
                level.setBlock(base.east(6), TTBlocks.FLUX_GOO.get().defaultBlockState(), 3);
            }
            case 15 -> {
                // The three pillar meshes side by side. The mesh is a base with a floating ring and cap, so the camera
                // frames the arcane one up close; the other two still prove their own models bake in a chunk.
                level.setBlock(base, TTBlocks.PILLAR_ARCANE.get().defaultBlockState(), 3);
                level.setBlock(base.east(2), TTBlocks.PILLAR_ANCIENT.get().defaultBlockState(), 3);
                level.setBlock(base.east(4), TTBlocks.PILLAR_ELDRITCH.get().defaultBlockState(), 3);
            }
            case 14 -> {
                // One shard, alone, in a cave with no opening: nothing but the crystal can be lighting the frame.
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        for (int dy = 0; dy <= 4; dy++) {
                            boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                            if (wall || dy == 4) {
                                level.setBlock(base.offset(dx, dy, dz), Blocks.DEEPSLATE.defaultBlockState(), 3);
                            }
                        }
                    }
                }
                level.setBlock(base, TTBlocks.CRYSTAL_IGNIS.get().defaultBlockState(), 3);
                LOGGER.info(
                        "uitour cave: lone shard at {}, emitting {}",
                        base,
                        TTBlocks.CRYSTAL_IGNIS.get().defaultBlockState().getLightEmission());
            }
            case 18 -> {
                level.setBlock(base.above(2), TTBlocks.NODE.get().defaultBlockState(), 3);
                if (level.getBlockEntity(base.above(2))
                        instanceof com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode node) {
                    var aspects = com.leclowndu93150.thaumaturge.api.aspect.AspectList.EMPTY;
                    int filled = 0;
                    for (var key : java.util.List.of(
                            com.leclowndu93150.thaumaturge.api.aspect.TTAspects.AER,
                            com.leclowndu93150.thaumaturge.api.aspect.TTAspects.IGNIS,
                            com.leclowndu93150.thaumaturge.api.aspect.TTAspects.TERRA)) {
                        var holder = com.leclowndu93150.thaumaturge.api.aspect.Aspects.resolve(level, key);
                        if (holder != null) {
                            aspects = aspects.add(holder, 45);
                            filled++;
                        }
                    }
                    node.setAspects(aspects);
                    node.setChanged();
                    LOGGER.info("uitour park station 18: node aspects={}", filled);
                }
            }
            case WISP_STATION -> {
                // A sealed deepslate room with four frozen wisps, each a different primal. The floor is rebuilt as well
                // because the last park row stands on the park's edge, where the shared floor run stops.
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dz = -4; dz <= 4; dz++) {
                        level.setBlock(base.offset(dx, -1, dz), Blocks.DEEPSLATE.defaultBlockState(), 3);
                        for (int dy = 0; dy <= 4; dy++) {
                            if (Math.abs(dx) == 4 || Math.abs(dz) == 4 || dy == 4) {
                                level.setBlock(base.offset(dx, dy, dz), Blocks.DEEPSLATE.defaultBlockState(), 3);
                            }
                        }
                    }
                }
                // Staging rebuilds blocks but not entities, so a second run would photograph eight glows: clear the
                // room's previous population first.
                level.getEntitiesOfClass(
                                WispEntity.class,
                                new AABB(
                                        base.getX() - 4.0D,
                                        base.getY() - 1.0D,
                                        base.getZ() - 4.0D,
                                        base.getX() + 5.0D,
                                        base.getY() + 5.0D,
                                        base.getZ() + 5.0D))
                        .forEach(Entity::discard);
                var wispAspects = java.util.List.of(
                        com.leclowndu93150.thaumaturge.api.aspect.TTAspects.AER,
                        com.leclowndu93150.thaumaturge.api.aspect.TTAspects.IGNIS,
                        com.leclowndu93150.thaumaturge.api.aspect.TTAspects.AQUA,
                        com.leclowndu93150.thaumaturge.api.aspect.TTAspects.TERRA);
                int spawned = 0;
                for (int i = 0; i < wispAspects.size(); i++) {
                    var wisp = TTEntities.WISP.get().create(level);
                    if (wisp == null) {
                        continue;
                    }
                    // A wisp's aura and core quads centre 0.45 above its position, so 1.15 above the base puts the
                    // four glows level with the close-up camera's eyes at BASE_Y + 2.62.
                    wisp.moveTo(
                            base.getX() + 0.5D + (i - 1.5D) * 1.1D,
                            base.getY() + 1.15D,
                            base.getZ() + 0.5D,
                            0.0F,
                            0.0F);
                    wisp.setAspect(wispAspects.get(i).location());
                    // Frozen, or a wandering wisp leaves the frame mid-shot. Peaceful discards a Monster outright, so
                    // the close-up round sets the server to normal difficulty.
                    wisp.setNoAi(true);
                    wisp.setNoGravity(true);
                    wisp.setInvulnerable(true);
                    wisp.setPersistenceRequired();
                    level.addFreshEntity(wisp);
                    spawned++;
                }
                LOGGER.info(
                        "uitour park station 19: {} wisps in the dark room at {}, difficulty={}",
                        spawned,
                        base,
                        level.getDifficulty());
            }
            default -> {
                level.setBlock(base, TTBlocks.ELDRITCH_ALTAR.get().defaultBlockState(), 3);
                level.setBlock(base.east(3), TTBlocks.ELDRITCH_OBELISK.get().defaultBlockState(), 3);
                level.setBlock(base.east(3).above(), TTBlocks.ELDRITCH_CAPSTONE.get().defaultBlockState(), 3);
                level.setBlock(base.west(3), TTBlocks.ELDRITCH_PILLAR.get().defaultBlockState(), 3);
            }
        }
        // The wisp room is sealed, so its label would hang inside the photograph as floating text; it goes on the roof.
        double labelY = index == WISP_STATION ? base.getY() + 8.0D : base.getY() + 3.0D;
        ArmorStand label = new ArmorStand(level, base.getX() + 0.5D, labelY, base.getZ() + 1.5D);
        label.setInvisible(true);
        label.setCustomName(Component.literal(PARK_STATIONS.get(index)));
        label.setCustomNameVisible(true);
        level.addFreshEntity(label);
    }

    /**
     * Builds the render exhibit: every registered block on one wall and every registered item as an item display on
     * another. Nothing here is a screenshot yet; the client photographs it, so a model, a texture or a block-entity
     * renderer that only breaks on the graphics side shows up as a picture instead of as a passing server test.
     */
    public static void stageRenderWalls(ServerLevel level) {
        List<net.minecraft.world.level.block.Block> blocks = new java.util.ArrayList<>();
        for (var entry : net.minecraftforge.registries.ForgeRegistries.BLOCKS.getEntries()) {
            if (entry.getKey().location().getNamespace().equals(TTIds.MODID)) {
                blocks.add(entry.getValue());
            }
        }
        blocks.sort(java.util.Comparator.comparing(
                block -> net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(block).toString()));
        // A block placed into an unloaded chunk is dropped without a word, and the exhibit sits five chunks east of the
        // platform, so its chunks are loaded first. Without this the camera photographs empty sky and every pixel check
        // reads "flat frame".
        int lastBlockX = BLOCK_WALL_ORIGIN.getX() + WALL_SPACING * WALL_COLUMNS;
        for (int chunkX = (BLOCK_WALL_ORIGIN.getX() - 4) >> 4; chunkX <= (lastBlockX + 4) >> 4; chunkX++) {
            for (int chunkZ = (BLOCK_WALL_ORIGIN.getZ() - 4) >> 4; chunkZ <= (ITEM_WALL_ORIGIN.getZ() + 4) >> 4; chunkZ++) {
                level.getChunk(chunkX, chunkZ);
            }
        }
        // Flag 2: place without neighbour updates, so blocks that need support stay where they are put and can be looked
        // at rather than popping off the wall during staging.
        for (int index = 0; index < blocks.size(); index++) {
            BlockPos pos = BLOCK_WALL_ORIGIN.offset(
                    WALL_SPACING * (index % WALL_COLUMNS), WALL_SPACING * (index / WALL_COLUMNS), 0);
            // A fluid placed as a plain source spreads on the next update and floods the whole exhibit, so fluids are
            // sealed in a stone cell with a glass window facing the camera.
            SealedPlacement.place(level, pos, blocks.get(index).defaultBlockState());
        }

        List<net.minecraft.world.item.Item> items = new java.util.ArrayList<>();
        for (var entry : net.minecraftforge.registries.ForgeRegistries.ITEMS.getEntries()) {
            if (entry.getKey().location().getNamespace().equals(TTIds.MODID)) {
                items.add(entry.getValue());
            }
        }
        items.sort(java.util.Comparator.comparing(
                item -> net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).toString()));
        // Item frames rather than display entities: an item frame holds exactly one item and renders it with the same
        // item renderer the creative menu uses, and its API has not moved between the two versions.
        for (int index = 0; index < items.size(); index++) {
            BlockPos framePos = ITEM_WALL_ORIGIN.offset(index % ITEM_COLUMNS, index / ITEM_COLUMNS, 0);
            // The backing wall sits one block north of the frames, which is what they hang on.
            level.setBlock(framePos.north(), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            net.minecraft.world.entity.decoration.ItemFrame frame = new net.minecraft.world.entity.decoration.ItemFrame(
                    level, framePos, net.minecraft.core.Direction.SOUTH);
            frame.setItem(new net.minecraft.world.item.ItemStack(items.get(index)));
            level.addFreshEntity(frame);
        }
        int standing = 0;
        List<String> missing = new java.util.ArrayList<>();
        for (int index = 0; index < blocks.size(); index++) {
            BlockPos pos = BLOCK_WALL_ORIGIN.offset(
                    WALL_SPACING * (index % WALL_COLUMNS), WALL_SPACING * (index / WALL_COLUMNS), 0);
            if (!level.getBlockState(pos).isAir()) {
                standing++;
            } else {
                missing.add(net.minecraftforge.registries.ForgeRegistries.BLOCKS
                        .getKey(blocks.get(index))
                        .toString());
            }
        }
        // Every camera post needs a floor: without one the player free-falls the moment the teleport lands and the shot
        // is taken mid-air, looking at nothing.
        for (Vec3 stand : RENDER_STANDS) {
            BlockPos floor = BlockPos.containing(stand.x, stand.y, stand.z).below();
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    level.setBlock(floor.offset(dx, 0, dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                }
            }
            for (int dy = 0; dy < 4; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        level.setBlock(floor.offset(dx, 1 + dy, dz), Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }

        // A screenshot at night or in rain is unreadable for texture comparison, whatever the pixel counters say.
        level.setDayTime(6000L);
        level.setWeatherParameters(6000, 0, false, false);
        LOGGER.info(
                "uitour exhibit: {} blocks and {} framed items staged, {} blocks standing at {}",
                blocks.size(),
                items.size(),
                standing,
                BLOCK_WALL_ORIGIN);
        if (!missing.isEmpty()) {
            LOGGER.warn("uitour exhibit: did not stay placed: {}", missing);
        }
    }

    /**
     * Gives the player a Thaumonomicon and uses it exactly as a player would, so the tour opens the book the same way
     * the game does. The ordinary book grants {@code gotthaumonomicon}, which every first-page entry hangs off; the
     * cheat book grants every research entry, which is how the creative book is meant to behave.
     */
    public static void useBook(ServerPlayer player, boolean cheat) {
        net.minecraft.world.item.Item book = cheat
                ? com.leclowndu93150.thaumaturge.registry.TTItems.THAUMONOMICON_CHEAT.get()
                : com.leclowndu93150.thaumaturge.registry.TTItems.THAUMONOMICON.get();
        net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(book);
        player.getInventory().add(stack);
        stack.use(player.level(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
        PlayerResearch knowledge = PlayerResearchAccess.of(player);
        boolean flagDirect = com.leclowndu93150.thaumaturge.content.research.ResearchManager.complete(
                player, TTIds.rl("gotthaumonomicon"));
        boolean firstSteps = com.leclowndu93150.thaumaturge.content.research.ResearchManager.complete(
                player, TTIds.rl("first_steps"));
        int granted = com.leclowndu93150.thaumaturge.content.research.ResearchGrants.grantAll(player);
        LOGGER.info(
                "uitour book: direct flag={} first_steps={} grantAll={}",
                flagDirect,
                firstSteps,
                granted);
        int completed = 0;
        for (var entry : com.leclowndu93150.thaumaturge.port.PortUtil.registries()
                .lookupOrThrow(com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY)
                .listElements()
                .toList()) {
            if (knowledge.hasCompleted(entry.key().location())) {
                completed++;
            }
        }
        LOGGER.info(
                "uitour book: {} used, cheat={} gotthaumonomicon={} completed={}",
                net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(book),
                cheat,
                knowledge.hasCompleted(TTIds.rl("gotthaumonomicon")),
                completed);
    }

    /** Puts the player in front of {@code index}'s block, looking at it. */
    /**
     * Stands the player close enough to a park station that a screenshot shows the block itself rather than the park:
     * the wide tour shots hid missing faces, wrong textures and hitboxes that do not cover the model.
     */
    public static void standCloseAt(ServerPlayer player, int station) {
        CloseUp shot = closeUp(station);
        Vec3 eye = shot.eye();
        // eye.y sits on the park floor's top face, so subtracting the eye height puts the feet half a block inside the
        // floor block; vanilla then ejects the player downwards and the camera falls out of the park. Land them on top.
        player.teleportTo((ServerLevel) player.level(), eye.x, eye.y + 1.0D - 1.62D, eye.z, shot.yaw(), shot.pitch());
        // Whatever the tester was holding covers the bottom right of every close-up, so the hands are emptied.
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        LOGGER.info("uitour closeup at park station {} at {}", station, eye);
    }

    /** A camera post: where it stands and which way it looks. */
    private record CloseUp(Vec3 eye, float yaw, float pitch) {}

    /** Where the close-up camera stands: two and a bit blocks from the station, looking slightly down at it. */
    private static Vec3 closeUpEye(int station) {
        return closeUp(station).eye();
    }

    private static CloseUp closeUp(int station) {
        BlockPos base = parkStation(station);
        double x = base.getX() + 0.5D;
        double z = base.getZ() + 0.5D;
        double eyeY = BASE_Y + 2.05D;
        return switch (station) {
            // The bellows is mounted on the smelter's north face, so the usual south camera sees the smelter's back.
            case 4 -> new CloseUp(new Vec3(x, BASE_Y + 2.05D, z - 1.9D), 0.0F, 6.0F);
            // The matrix floats above the pillars, so the camera looks up a little to put the glyph faces in frame.
            case 2 -> new CloseUp(new Vec3(x, BASE_Y + 2.85D, z + 4.0D), 180.0F, -4.0F);
            // Centred on the three stands rather than the first one, and level with them: the sets are two blocks tall.
            case 11 -> new CloseUp(new Vec3(base.getX() + 2.5D, eyeY, z + 2.9D), 180.0F, 8.0F);
            // Inside the seven-crystal room, clear of the far wall.
            case 13 -> new CloseUp(new Vec3(x, eyeY, z + 2.6D), 180.0F, 14.0F);
            // Low and close to the lone shard, which sits on the floor of a seven-block room.
            case 14 -> new CloseUp(new Vec3(x, BASE_Y + 1.75D, z + 2.0D), 180.0F, 26.0F);
            // All three pillars from the north, sky behind them: the meshes are two blocks tall, so a distant shot reads as
            // a flat cap and a close one cuts the row off.
            case 15 -> new CloseUp(new Vec3(base.getX() + 2.0D, BASE_Y + 2.62D, z - 5.5D), 0.0F, 6.0F);
            // A seven-block row, so the camera stands further back to keep all four exhibits in frame.
            case 16 -> new CloseUp(new Vec3(base.getX() + 3.0D, BASE_Y + 2.62D, z + 7.5D), 180.0F, 10.0F);
            // Four hanging pods and one side-mounted pod: back off far enough to keep the row in frame.
            case 17 -> new CloseUp(new Vec3(x, BASE_Y + 2.35D, z + 5.0D), 180.0F, 6.0F);
            // Station 18 is the last row of the park, so its south side is past the floor: stand north of it. Six
            // blocks back keeps the whole node and its shells in frame instead of filling the shot with one aspect.
            case 18 -> new CloseUp(new Vec3(x, BASE_Y + 2.55D, z - 6.0D), 0.0F, 10.0F);
            // Inside the sealed wisp room, level with the frozen wisps: the picture is the unlit wall except for the
            // four glows, which is the backdrop that makes a rectangular halo visible. The back wall is 6.6 blocks out,
            // past block reach, so the shot comes from the camera's own timeout escape - and the glow check reads the
            // frame back, so a shot taken before the room arrived fails loudly instead of passing as evidence.
            case WISP_STATION -> new CloseUp(new Vec3(x, BASE_Y + 2.05D, z - 2.6D), 0.0F, 0.0F);
            default -> new CloseUp(new Vec3(x, eyeY, z + 2.75D), 180.0F, 14.0F);
        };
    }

    public static void standAt(ServerPlayer player, int index) {
        if (index >= PARK_STAND_OFFSET) {
            Vec3 point = standPoint(index);
            player.teleportTo((ServerLevel) player.level(), point.x, point.y, point.z, 180.0F, 28.0F);
            LOGGER.info("uitour stand at park station {} at {}", index - PARK_STAND_OFFSET, point);
            return;
        }
        if (index >= RENDER_STAND_OFFSET) {
            Vec3 point = standPoint(index);
            player.teleportTo((ServerLevel) player.level(), point.x, point.y, point.z, 0.0F, 0.0F);
            LOGGER.info("uitour stand at exhibit post {} at {}", index, point);
            return;
        }
        if (index < 0 || index >= TARGETS.size()) {
            return;
        }
        Vec3 point = standPoint(index);
        player.teleportTo((ServerLevel) player.level(), point.x, point.y, point.z, 180.0F, 15.0F);
        LOGGER.info("uitour stand {} at {} for {}", index, point, player.getGameProfile().getName());
    }
}
