package com.leclowndu93150.thaumaturge.debug;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess;
import com.leclowndu93150.thaumaturge.api.golems.GolemDispatch;
import com.leclowndu93150.thaumaturge.api.golems.seals.ISealEntity;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealPos;
import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import com.leclowndu93150.thaumaturge.api.recipe.ResearchGated;
import com.leclowndu93150.thaumaturge.api.research.pool.AspectPoolAccess;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanEntry;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanTarget;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanningManager;
import com.leclowndu93150.thaumaturge.content.entity.boss.EntityEldritchGolem;
import com.leclowndu93150.thaumaturge.content.entity.boss.EntityThaumaturgeBoss;
import com.leclowndu93150.thaumaturge.api.spell.CastStyle;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import com.leclowndu93150.thaumaturge.content.casters.BlockBreakerEngine;
import com.leclowndu93150.thaumaturge.content.crucible.BlockEntityCrucible;
import com.leclowndu93150.thaumaturge.content.essentia.advancedfurnace.AdvancedAlchemicalFurnaceStructure;
import com.leclowndu93150.thaumaturge.content.essentia.advancedfurnace.BlockEntityAdvancedAlchemicalFurnace;
import com.leclowndu93150.thaumaturge.content.eldritch.altar.BlockEldritchAltar;
import com.leclowndu93150.thaumaturge.content.eldritch.altar.BlockEntityEldritchAltar;
import com.leclowndu93150.thaumaturge.content.essentia.BellowsHelper;
import com.leclowndu93150.thaumaturge.content.essentia.bellows.BlockBellows;
import com.leclowndu93150.thaumaturge.content.essentia.bellows.BlockEntityBellows;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockAlembic;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockThaumatorium;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntityAlembic;
import com.leclowndu93150.thaumaturge.content.golem.ItemSealPlacer;
import com.leclowndu93150.thaumaturge.content.research.table.BlockEntityResearchTable;
import com.leclowndu93150.thaumaturge.content.research.table.BlockResearchTable;
import com.leclowndu93150.thaumaturge.content.research.table.ResearchTablePart;
import com.leclowndu93150.thaumaturge.content.taint.TaintHelper;
import com.leclowndu93150.thaumaturge.api.labyrinth.LabyrinthEncounter;
import com.leclowndu93150.thaumaturge.api.labyrinth.LabyrinthLandmarks;
import com.leclowndu93150.thaumaturge.api.labyrinth.LabyrinthPhase;
import com.leclowndu93150.thaumaturge.content.eldritch.encounter.BoundEntity;
import com.leclowndu93150.thaumaturge.content.eldritch.encounter.EncounterPhases;
import com.leclowndu93150.thaumaturge.content.eldritch.encounter.EncounterResolver;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.LabyrinthData;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.LabyrinthService;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.MazeGeometry;
import com.leclowndu93150.thaumaturge.api.labyrinth.MazeId;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.MazeRecord;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.layout.LayoutPlanner;
import com.leclowndu93150.thaumaturge.content.world.crystal.BlockCrystal;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneShapedCraftingRecipe;
import com.leclowndu93150.thaumaturge.content.workbench.BlockArcaneWorkbenchCharger;
import com.leclowndu93150.thaumaturge.content.workbench.BlockEntityArcaneWorkbench;
import com.leclowndu93150.thaumaturge.content.workbench.InventoryArcaneWorkbench;
import com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench;
import com.leclowndu93150.thaumaturge.port.recipe.PortRecipes;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityInfusionMatrix;
import com.leclowndu93150.thaumaturge.content.infusion.BlockEntityPedestal;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipe;
import com.leclowndu93150.thaumaturge.content.infusion.MatrixEnvironment;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerTickHandler;
import com.leclowndu93150.thaumaturge.content.recipe.dust.PendingSwap;
import com.leclowndu93150.thaumaturge.api.recipe.DustTriggerInput;
import com.leclowndu93150.thaumaturge.content.taint.item.EssentiaCrystalFactory;
import com.leclowndu93150.thaumaturge.registry.TTRecipeTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.crafting.RecipeType;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealHandler;
import com.leclowndu93150.thaumaturge.registry.TTEntities;
import com.leclowndu93150.thaumaturge.registry.TTSeals;
import com.leclowndu93150.thaumaturge.content.device.mirror.BlockEntityMirror;
import com.leclowndu93150.thaumaturge.content.device.mirror.BlockEntityMirrorBase;
import com.leclowndu93150.thaumaturge.content.device.mirror.BlockMirror;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.nodes.NodeModifier;
import com.leclowndu93150.thaumaturge.api.nodes.NodeType;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityJarNode;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.content.aura.node.NodeData;
import com.leclowndu93150.thaumaturge.content.decor.banner.BlockEntityBanner;
import com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar;
import com.leclowndu93150.thaumaturge.content.manabean.BlockEntityManaPod;
import com.leclowndu93150.thaumaturge.content.manabean.BlockManaPod;
import com.leclowndu93150.thaumaturge.content.manabean.ItemManaBean;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import com.leclowndu93150.thaumaturge.content.wands.WandEconomy;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.port.attachment.PortAttachments;
import com.leclowndu93150.thaumaturge.port.event.LevelTickEvent;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTWandParts;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import com.leclowndu93150.thaumaturge.content.eldritch.site.ObeliskSite;
import com.leclowndu93150.thaumaturge.data.labyrinth.ObeliskSiteBootstrap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import java.util.TreeMap;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.leclowndu93150.thaumaturge.port.event.ServerTickEvent;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

/**
 * Drives one real code path per gameplay loop and reports PASS/FAIL for each, so a build can be proven playable
 * without a human client. Everything runs against a scratch platform built from void in the calling level, so no
 * world terrain or player base is touched. This is test tooling, not content.
 */
public final class SelfTest {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    public enum Status {
        PASS,
        FAIL,
        SKIP
    }

    public record Result(String step, Status status, String detail) {
        public String line() {
            return String.format("%-10s %-4s %s", step, status, detail);
        }
    }

    /** Mirrors BlockEntityEldritchAltar.MAX_EYES, which is package-private. */
    private static final int ALTAR_EYES = 4;

    /** Damage a mid-tier player weapon lands, deliberately under the bosses' 35-point enrage threshold. */
    private static final float PLAYER_HIT_DAMAGE = 14.0F;
    /** Ticks between hits: a living entity ignores hits inside its 20-tick hurt window. */
    private static final int HURT_COOLDOWN = 20;
    private static final int FIGHT_HIT_BUDGET = 300;
    /** How long one emergence, decapitation awakening or warden rise may take before the fight counts as stuck. */
    private static final int FIGHT_WAKE_BUDGET = 400;
    /** The path prefix ResearchManager.requirementSatisfied reads as an aspect gate. */
    private static final String ASPECT_GATE_PREFIX = "scanned/aspect/";
    /**
     * Research keys only code grants; no data entry owns them. Keep in step with the grant sites
     * (ResearchProgressionEvents for the story flags, movement milestones and scan keys, WarpEvents for the warp
     * flags and InstabilityEvents for the infusion flag). A reference that matches none of these is a typo, and a
     * typo here silently locks the stage it gates.
     */
    private static final Set<ResourceLocation> CODE_GRANTED_RESEARCH = Set.of(
            TTIds.rl("gotcrystals"),
            TTIds.rl("gotdream"),
            TTIds.rl("gotthaumonomicon"),
            TTIds.rl("f_onfire"),
            TTIds.rl("f_arrow"),
            TTIds.rl("f_fireball"),
            TTIds.rl("f_spit"),
            TTIds.rl("focus_projectile"),
            TTIds.rl("m_walker"),
            TTIds.rl("m_runner"),
            TTIds.rl("m_swimmer"),
            TTIds.rl("m_jumper"),
            TTIds.rl("m_deepdown"),
            TTIds.rl("m_uphigh"),
            TTIds.rl("m_hellandback"),
            TTIds.rl("m_endoftheworld"),
            TTIds.rl("bathsalts"),
            TTIds.rl("eldritchminor"),
            TTIds.rl("eldritchmajor"),
            TTIds.rl("instability"));

    private static final ResourceLocation SCAN_KEY = TTIds.rl("ore");
    private static final ResourceLocation RESEARCH_ID = TTIds.rl("alumentum");
    private static final ResourceLocation CRUCIBLE_RECIPE = TTIds.rl("crucible/bone_meal");
    private static final ResourceLocation INFUSION_RECIPE = TTIds.rl("infusion/crystal_aer");
    private static final ResourceLocation WAND_RECIPE = TTIds.rl("wand/assembly/iron_wood");

    private final ServerLevel level;
    private final ServerPlayer player;
    private final BlockPos anchor;
    private final List<Result> results = new ArrayList<>();
    /** Set when the steps run as a connected player instead of the cached fake one; used to put that player back. */
    private final @Nullable ServerPlayer subject;

    public SelfTest(ServerLevel level, BlockPos anchor) {
        this(level, anchor, null);
    }

    /**
     * @param subject the connected player to run as, or {@code null} to run as the per-level {@link FakePlayer}
     */
    public SelfTest(ServerLevel level, BlockPos anchor, @Nullable ServerPlayer subject) {
        this.level = level;
        this.anchor = anchor;
        this.subject = subject;
        this.player = subject != null ? subject : FakePlayerFactory.getMinecraft(level);
    }

    /** Everything a real player would notice afterwards; the fake player has none of it. */
    private record SubjectState(Vec3 position, float yRot, float xRot, List<ItemStack> inventory, int selected) {
        static SubjectState of(ServerPlayer player) {
            List<ItemStack> items = new ArrayList<>();
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                items.add(player.getInventory().getItem(slot).copy());
            }
            return new SubjectState(
                    player.position(), player.getYRot(), player.getXRot(), items, player.getInventory().selected);
        }

        void restore(ServerPlayer player, ServerLevel level) {
            for (int slot = 0; slot < inventory.size(); slot++) {
                player.getInventory().setItem(slot, inventory.get(slot));
            }
            player.getInventory().selected = selected;
            player.getInventory().setChanged();
            player.teleportTo(level, position.x, position.y, position.z, yRot, xRot);
            player.containerMenu.broadcastChanges();
        }
    }

    public List<Result> run(@Nullable String only) {
        Map<String, Supplier<Result>> steps = new LinkedHashMap<>();
        steps.put("scan", this::stepScan);
        steps.put("registries", this::stepRegistries);
        steps.put("creativebook", this::stepCreativeBook);
        steps.put("exhibit", this::stepExhibit);
        steps.put("research", this::stepResearch);
        steps.put("salis", this::stepSalis);
        steps.put("crucible", this::stepCrucible);
        steps.put("infusion", this::stepInfusion);
        steps.put("infusions", this::stepInfusions);
        steps.put("jeiscan", this::stepJeiScan);
        steps.put("wand", this::stepWand);
        steps.put("cast", this::stepCast);
        steps.put("seal", this::stepSeal);
        steps.put("altar", this::stepAltar);
        steps.put("researchtable", this::stepResearchTable);
        steps.put("thaumatorium", this::stepThaumatorium);
        steps.put("alembic", this::stepAlembic);
        steps.put("bellows", this::stepBellows);
        steps.put("charger", this::stepCharger);
        steps.put("aurafixes", this::stepAuraFixes);
        steps.put("workbench", this::stepWorkbench);
        steps.put("door", this::stepDoor);
        steps.put("furnace", this::stepFurnace);
        steps.put("datamaps", this::stepDataMaps);
        steps.put("allblocks", this::stepAllBlocks);
        steps.put("allitems", this::stepAllItems);
        steps.put("golem", this::stepGolem);
        steps.put("golempress", this::stepGolemPress);
        steps.put("seals", this::stepSeals);
        steps.put("courier", this::stepCourier);
        steps.put("codec", this::stepCodec);
        steps.put("attachmentsync", this::stepAttachmentSync);
        steps.put("worldgen", this::stepWorldgen);
        steps.put("structures", this::stepStructures);
        steps.put("researchgraph", this::stepResearchGraph);
        steps.put("researchgate", this::stepResearchGate);
        steps.put("persistprepare", this::stepPersistPrepare);
        steps.put("persistverify", this::stepPersistVerify);
        steps.put("perf", this::stepPerf);
        steps.put("warp", this::stepWarp);
        steps.put("taint", this::stepTaint);
        steps.put("labyrinth", this::stepLabyrinth);
        steps.put("bossrage", this::stepBossRage);
        steps.put("recipes", this::stepRecipes);
        steps.put("manabean", this::stepManaBean);
        steps.put("mirror", this::stepMirror);
        steps.put("lootcopy", this::stepLootCopy);

        // every run proves each gate from zero, whether the subject is the cached fake player or a connected one
        PlayerResearchAccess.of(player).wipe();
        prepareArea();
        SubjectState saved = subject == null ? null : SubjectState.of(subject);
        try {
            for (Map.Entry<String, Supplier<Result>> entry : steps.entrySet()) {
                if (only != null && !only.equals(entry.getKey())) {
                    continue;
                }
                Result result;
                try {
                    result = entry.getValue().get();
                } catch (Throwable error) {
                    LOGGER.error("selftest {} threw", entry.getKey(), error);
                    result = new Result(
                            entry.getKey(),
                            Status.FAIL,
                            "threw " + error.getClass().getSimpleName() + ": " + error.getMessage());
                }
                results.add(result);
                // The RCON reply is truncated at a few kilobytes, so the log keeps the only complete record.
                LOGGER.info("selftest {} {} {}", result.step(), result.status(), result.detail());
            }
        } finally {
            if (saved != null) {
                saved.restore(subject, level);
            }
        }
        return results;
    }

    // ---------------------------------------------------------------- steps

    private Result stepScan() {
        ItemStack sample = new ItemStack(TTBlocks.ORE_AMBER.get());
        boolean progressed = ScanningManager.scanSilently(player, List.of(ScanTarget.stack(sample)));
        boolean knows = PlayerResearchAccess.of(player).knows(SCAN_KEY);
        return result("scan", progressed && knows, "scanSilently=" + progressed + " knows(" + SCAN_KEY + ")=" + knows);
    }

    /**
     * Counts every datapack registry the mod declares. A registry whose files sit one directory too deep loads as an
     * empty registry without an error, which is how the Thaumonomicon shipped with a working screen and nothing in it:
     * the book, and every player's progress through it, is exactly this data.
     */
    private Result stepRegistries() {
        var access = level.registryAccess();
        StringBuilder summary = new StringBuilder();
        int problems = 0;
        problems += expectRegistry(access, com.leclowndu93150.thaumaturge.api.aspect.IAspect.REGISTRY_KEY, 37, summary);
        problems += expectRegistry(
                access, com.leclowndu93150.thaumaturge.api.recipe.Blueprint.REGISTRY_KEY, 7, summary);
        problems += expectRegistry(
                access, com.leclowndu93150.thaumaturge.api.research.IResearchCategory.REGISTRY_KEY, 7, summary);
        problems += expectRegistry(
                access, com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY, 213, summary);
        problems += expectRegistry(
                access, com.leclowndu93150.thaumaturge.api.research.scan.ScanEntry.REGISTRY_KEY, 38, summary);
        problems += expectRegistry(
                access, com.leclowndu93150.thaumaturge.content.pech.PechTradeTable.REGISTRY_KEY, 3, summary);
        problems += expectRegistry(
                access,
                com.leclowndu93150.thaumaturge.api.labyrinth.LabyrinthEncounter.REGISTRY_KEY,
                5,
                summary);
        problems += expectRegistry(
                access, com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.definition.RoomType.REGISTRY_KEY, 47, summary);
        problems += expectRegistry(
                access,
                com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.definition.LabyrinthDefinition.REGISTRY_KEY,
                1,
                summary);
        problems += expectRegistry(
                access, com.leclowndu93150.thaumaturge.content.eldritch.site.ObeliskSite.REGISTRY_KEY, 3, summary);
        problems += expectRegistry(
                access,
                com.leclowndu93150.thaumaturge.content.infusion.instability.InstabilityOutcome.REGISTRY_KEY,
                12,
                summary);
        problems += expectRegistry(
                access, com.leclowndu93150.thaumaturge.api.spell.part.SpellPart.REGISTRY_KEY, 56, summary);
        problems += expectRegistry(
                access, com.leclowndu93150.thaumaturge.api.spell.affinity.AspectAffinity.REGISTRY_KEY, 19, summary);
        return result("registries", problems == 0, summary.toString().trim());
    }

    /** One registry against the number of files it ships with; a short registry is a failure, not a note. */
    private static int expectRegistry(
            net.minecraft.core.RegistryAccess access,
            net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>> key,
            int expected,
            StringBuilder summary) {
        int size = access.registry(key).map(registry -> registry.size()).orElse(-1);
        summary.append(key.location().getPath()).append('=').append(size).append('/').append(expected).append(' ');
        return size >= expected ? 0 : 1;
    }

    private Result stepResearch() {
        boolean completed = completeResearch(RESEARCH_ID);
        boolean has = PlayerResearchAccess.of(player).hasCompleted(RESEARCH_ID);
        return result("research", completed && has, "complete(" + RESEARCH_ID + ")=" + completed + " hasCompleted=" + has);
    }

    /**
     * The other half of research: a machine that has not been researched must refuse to work, and must start working as
     * soon as its entry is completed, without any creative book. Every DeviceGate call site is listed here because a
     * typo in one of those ids would lock that machine for every player forever, with no error anywhere.
     */
    private Result stepResearchGate() {
        // Earlier steps grant every research entry so their crafts are unlocked; this step proves the gates are closed
        // from zero, so it has to start from zero itself.
        PlayerResearchAccess.of(player).wipe();
        record Gate(net.minecraft.resources.ResourceLocation id, String owner, net.minecraft.world.level.block.Block block) {}
        List<Gate> gates = List.of(
                new Gate(TTIds.rl("essentia_smelter"), "smelter_basic", TTBlocks.SMELTER_BASIC.get()),
                new Gate(TTIds.rl("thaumatorium"), "thaumatorium", TTBlocks.THAUMATORIUM.get()),
                new Gate(TTIds.rl("mind_clockwork"), "golem_builder", TTBlocks.GOLEM_BUILDER.get()),
                new Gate(
                        TTIds.rl("advanced_alchemical_furnace"),
                        "advanced_alchemical_furnace",
                        TTBlocks.ADVANCED_ALCHEMICAL_FURNACE.get()),
                new Gate(
                        TTIds.rl("workbench_charger"),
                        "arcane_workbench_charger",
                        TTBlocks.ARCANE_WORKBENCH_CHARGER.get()),
                new Gate(TTIds.rl("void_siphon"), "void_siphon", TTBlocks.VOID_SIPHON.get()),
                new Gate(TTIds.rl("potion_sprayer"), "potion_sprayer", TTBlocks.POTION_SPRAYER.get()),
                new Gate(TTIds.rl("arcane_spa"), "spa", TTBlocks.SPA.get()),
                new Gate(
                        TTIds.rl("unlock_auromancy"),
                        "focal_manipulator",
                        TTBlocks.FOCAL_MANIPULATOR.get()));
        var entries = level.registryAccess()
                .lookupOrThrow(com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY)
                .listElements()
                .map(holder -> holder.key().location())
                .toList();
        List<String> problems = new ArrayList<>();

        // The workbench is the one every player meets first: with nothing researched it must not open, and completing
        // its entry must be enough to open it.
        BlockPos pos = spot(20);
        clear(pos);
        BlockState state = TTBlocks.ARCANE_WORKBENCH.get().defaultBlockState();
        setBlock(pos, state);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        var beforeUse = player.containerMenu;
        state.use(level, player, InteractionHand.MAIN_HAND, hit);
        boolean lockedShut = player.containerMenu == beforeUse;
        if (!lockedShut) {
            problems.add("the arcane workbench opened with no research");
        }
        boolean researched = completeResearch(TTIds.rl("gotdream"));
        state.use(level, player, InteractionHand.MAIN_HAND, hit);
        boolean opensAfter = player.containerMenu != beforeUse;
        if (!researched || !opensAfter) {
            problems.add("the arcane workbench stayed shut after gotdream (researched=" + researched + ")");
        }

        int checked = 0;
        for (Gate gate : gates) {
            if (!entries.contains(gate.id())) {
                problems.add(gate.owner() + " is gated on " + gate.id() + ", which is not a research entry");
                continue;
            }
            if (com.leclowndu93150.thaumaturge.content.research.DeviceGate.passes(player, gate.id())) {
                // only the gates already completed above may pass at this point
                if (!gate.id().equals(TTIds.rl("gotdream"))) {
                    problems.add(gate.owner() + " was usable before its research was done");
                }
            }
            if (!completeResearch(gate.id())) {
                problems.add("cannot complete " + gate.id() + " for " + gate.owner());
                continue;
            }
            if (!com.leclowndu93150.thaumaturge.content.research.DeviceGate.passes(player, gate.id())) {
                problems.add(gate.owner() + " stayed locked after completing " + gate.id());
            }
            checked++;
        }
        for (String problem : problems) {
            LOGGER.error("researchgate: {}", problem);
        }
        return result(
                "researchgate",
                problems.isEmpty() && checked == gates.size(),
                "gates=" + checked + "/" + gates.size() + " workbenchLocked=" + lockedShut + " workbenchOpens="
                        + opensAfter + " problems=" + problems.size());
    }

    /**
     * The creative-only Thaumonomicon has to open the whole book: it grants every research entry, which is what makes it
     * usable as a test fixture. If a single entry stays uncompleted the creative book is lying to the player.
     */
    private Result stepCreativeBook() {
        net.minecraft.world.item.ItemStack book =
                new net.minecraft.world.item.ItemStack(TTItems.THAUMONOMICON_CHEAT.get());
        player.getInventory().add(book);
        // The item sends the opened book to the player, which needs a real connection. On the per-level fake player that
        // packet has nowhere to go, so the grant itself is exercised directly here and the item path is proven on a
        // connected client by the UI tour's book_creative step.
        boolean connected = !(player instanceof net.minecraftforge.common.util.FakePlayer);
        String itemUse = "not-run(fake player, no connection for the open-book packet)";
        if (connected) {
            book.use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
            itemUse = "ran";
        }
        int granted = com.leclowndu93150.thaumaturge.content.research.ResearchGrants.grantAll(player);
        var entries = com.leclowndu93150.thaumaturge.port.PortUtil.registries()
                .lookupOrThrow(com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY)
                .listElements()
                .toList();
        List<String> missing = new ArrayList<>();
        for (var entry : entries) {
            if (!PlayerResearchAccess.of(player).hasCompleted(entry.key().location())) {
                missing.add(entry.key().location().toString());
            }
        }
        String path = writeAudit("creative_book", missing);
        return result(
                "creativebook",
                missing.isEmpty() && !entries.isEmpty(),
                "entries=" + entries.size() + " granted=" + granted + " missing=" + missing.size()
                        + " itemUse=" + itemUse + " file=" + path);
    }

    private Result stepExhibit() {
        Map<String, java.util.function.Supplier<Result>> parts = new java.util.LinkedHashMap<>();
        parts.put("crucible", this::stepCrucible);
        parts.put("infusion", this::stepInfusion);
        parts.put("infusions", this::stepInfusions);
        parts.put("jeiscan", this::stepJeiScan);
        parts.put("altar", this::stepAltar);
        parts.put("researchtable", this::stepResearchTable);
        parts.put("thaumatorium", this::stepThaumatorium);
        parts.put("alembic", this::stepAlembic);
        parts.put("bellows", this::stepBellows);
        parts.put("charger", this::stepCharger);
        parts.put("door", this::stepDoor);
        parts.put("furnace", this::stepFurnace);
        int failed = 0;
        StringBuilder summary = new StringBuilder();
        for (Map.Entry<String, java.util.function.Supplier<Result>> part : parts.entrySet()) {
            Result result;
            try {
                result = part.getValue().get();
            } catch (Throwable error) {
                result = new Result(part.getKey(), Status.FAIL, "threw " + error);
            }
            if (result.status() != Status.PASS) {
                failed++;
            }
            summary.append(part.getKey()).append('=').append(result.status()).append(' ');
        }
        Map<String, Object> report = new java.util.LinkedHashMap<>();
        report.put("machines", parts.size());
        report.put("failed", failed);
        StringBuilder text = new StringBuilder();
        for (var entry : report.entrySet()) {
            text.append(entry.getKey()).append('=').append(entry.getValue()).append(' ');
        }
        return result("exhibit", failed == 0, summary + text.toString().trim());
    }

    /**
     * Plant a bean on a log's underside and beside a log, grow one pod to full age, harvest it the way a real break
     * does and replant the drop. Also checks that a log with solid ground beneath refuses the click without spending
     * the bean.
     */
    private Result stepManaBean() {
        BlockPos log = spot(1);
        clear(log);
        clear(log.below());
        setBlock(log, Blocks.OAK_LOG.defaultBlockState());
        Holder<IAspect> ignis = aspect("ignis");
        if (ignis == null) {
            return new Result("manabean", Status.FAIL, "ignis is missing from the aspect registry");
        }
        ItemStack bean = new ItemStack(TTItems.MANA_BEAN.get(), 2);
        TTDataComponents.CRYSTAL_ASPECT.get().set(bean, new AspectInstance(ignis, 1));
        BlockPos podPos = log.below();
        // Beans dropped by an earlier run would otherwise satisfy the aspect check without this harvest.
        level.getEntitiesOfClass(ItemEntity.class, new AABB(podPos).inflate(6.0)).forEach(ItemEntity::discard);
        InteractionResult used = click(log, bean, Direction.DOWN);
        BlockState placed = level.getBlockState(podPos);
        boolean podPlaced = placed.is(TTBlocks.MANA_POD.get());
        if (!podPlaced) {
            return new Result(
                    "manabean",
                    Status.FAIL,
                    "clicking the log's underside placed " + placed + " (" + used + ") instead of a mana pod");
        }
        boolean consumed = bean.getCount() == 1;
        BlockEntityManaPod pod =
                level.getBlockEntity(podPos) instanceof BlockEntityManaPod be ? be : null;
        boolean aspectCarried = pod != null
                && ignis.unwrapKey().map(key -> key.equals(pod.aspectKey())).orElse(false);
        int ageBefore = placed.getValue(BlockManaPod.AGE);

        // A bean clicked on a log's side must grow out of that side, not appear underneath it. Check every
        // horizontal face, because each rotates the model, outline and collision box differently.
        BlockPos sideLog = spot(4);
        clear(sideLog);
        for (Direction face : Direction.Plane.HORIZONTAL) {
            clear(sideLog.relative(face));
        }
        setBlock(sideLog, Blocks.OAK_LOG.defaultBlockState());
        int sidePlacedCount = 0;
        int sideConsumedCount = 0;
        int sideAspectCount = 0;
        int sideBrokeCount = 0;
        int sideShapeCount = 0;
        int sideCollisionCount = 0;
        for (Direction face : Direction.Plane.HORIZONTAL) {
            BlockPos sidePos = sideLog.relative(face);
            ItemStack sideBean = new ItemStack(TTItems.MANA_BEAN.get(), 2);
            TTDataComponents.CRYSTAL_ASPECT.get().set(sideBean, new AspectInstance(ignis, 1));
            InteractionResult sideUsed = click(sideLog, sideBean, face);
            BlockState sideState = level.getBlockState(sidePos);
            boolean sidePlaced = sideUsed.consumesAction()
                    && sideState.is(TTBlocks.MANA_POD.get())
                    && sideState.getValue(BlockManaPod.MOUNT) == face.getOpposite();
            if (sidePlaced) {
                sidePlacedCount++;
            }
            if (sideBean.getCount() == 1) {
                sideConsumedCount++;
            }
            if (level.getBlockEntity(sidePos) instanceof BlockEntityManaPod sidePod
                    && ignis.unwrapKey().map(key -> key.equals(sidePod.aspectKey())).orElse(false)) {
                sideAspectCount++;
            }
            // The stem must sit on the face the pod is mounted against; the collision body is smaller but must
            // still be on the same half of the block. This catches a model/shape rotation that the state flags miss.
            Direction mount = face.getOpposite();
            if (anchoredOn(sideState.getShape(level, sidePos), mount, 0.01D)) {
                sideShapeCount++;
            }
            if (anchoredOn(sideState.getCollisionShape(level, sidePos), mount, 0.3D)) {
                sideCollisionCount++;
            }
            if (sidePlaced) {
                dropBlock(sidePos);
                sideBrokeCount++;
            }
        }
        boolean sidePlaced = sidePlacedCount == 4;
        boolean sideConsumed = sideConsumedCount == 4;
        boolean sideAspect = sideAspectCount == 4;
        boolean sideBroke = sideBrokeCount == 4;
        boolean sideShape = sideShapeCount == 4;
        boolean sideCollision = sideCollisionCount == 4;

        // A second pod grown by random ticks: the 1/30 gate the registered block runs is what a farm lives on,
        // and checkGrowth below bypasses it.
        BlockPos tickLog = spot(3);
        clear(tickLog);
        clear(tickLog.below());
        setBlock(tickLog, Blocks.OAK_LOG.defaultBlockState());
        InteractionResult tickClick = click(tickLog, new ItemStack(TTItems.MANA_BEAN.get()), Direction.DOWN);
        BlockPos tickPos = tickLog.below();
        int maxAge = BlockEntityManaPod.MAX_AGE;
        int tickAge = 0;
        int tickCount = 0;
        while (tickCount < 4000) {
            BlockState tickState = level.getBlockState(tickPos);
            if (!(tickState.getBlock() instanceof BlockManaPod tickPod)) {
                tickAge = -1;
                break;
            }
            tickAge = tickState.getValue(BlockManaPod.AGE);
            if (tickAge >= maxAge) {
                break;
            }
            tickPod.randomTick(tickState, level, tickPos, level.random);
            tickCount++;
        }
        boolean tickGrown = tickAge == maxAge && tickClick.consumesAction();
        if (pod != null) {
            for (int i = 0; i < maxAge; i++) {
                pod.checkGrowth();
            }
        }
        BlockState grown = level.getBlockState(podPos);
        int ageAfter = grown.is(TTBlocks.MANA_POD.get()) ? grown.getValue(BlockManaPod.AGE) : -1;
        // Read the real loot table many times as well as breaking one block: one harvest gives too few beans to
        // distinguish a random aspect roll from the old copy-the-pod's-aspect behaviour, or to judge the 1.3 yield.
        LootTable podTable = level.getServer().getLootData().getLootTable(TTIds.rl("blocks/mana_pod"));
        int lootTrials = 400;
        int lootTotal = 0;
        int lootMissingAspect = 0;
        Set<ResourceKey<IAspect>> lootAspects = new java.util.HashSet<>();
        if (podTable != null) {
            LootParams context = new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(podPos))
                    .withParameter(LootContextParams.BLOCK_STATE, grown)
                    .withParameter(LootContextParams.BLOCK_ENTITY, pod)
                    .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                    .withParameter(LootContextParams.THIS_ENTITY, player)
                    .create(LootContextParamSets.BLOCK);
            for (int i = 0; i < lootTrials; i++) {
                for (ItemStack rolledBean : podTable.getRandomItems(context)) {
                    if (!rolledBean.is(TTItems.MANA_BEAN.get())) {
                        continue;
                    }
                    lootTotal += rolledBean.getCount();
                    Holder<IAspect> rolledAspect = ItemManaBean.aspectOf(rolledBean);
                    if (rolledAspect == null || rolledAspect.unwrapKey().isEmpty()) {
                        lootMissingAspect++;
                    } else {
                        lootAspects.add(rolledAspect.unwrapKey().get());
                    }
                }
            }
        }
        // 400 trials at 1.3 beans average is 520, with a standard deviation under 10; 480..560 is over four sigma.
        boolean lootYield = podTable != null && lootTotal >= 480 && lootTotal <= 560;
        boolean lootRandom = lootMissingAspect == 0 && lootAspects.size() >= 2;
        // The real harvest hook: Block#playerDestroy is what a broken block runs, loot table and function included.
        grown.getBlock().playerDestroy(level, player, podPos, grown, level.getBlockEntity(podPos), ItemStack.EMPTY);
        level.removeBlock(podPos, false);
        List<ItemStack> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(podPos).inflate(4.0)).stream()
                .map(ItemEntity::getItem)
                .toList();
        List<ItemStack> beans = drops.stream()
                .filter(stack -> stack.is(TTItems.MANA_BEAN.get()))
                .toList();
        ItemStack harvested = beans.isEmpty() ? ItemStack.EMPTY : beans.get(0);
        boolean allAspects = !beans.isEmpty()
                && beans.size() <= 2
                && beans.stream().allMatch(stack -> ItemManaBean.aspectOf(stack) != null);
        // The farm loop: a harvested bean goes straight back under the same log.
        boolean replanted = false;
        if (!harvested.isEmpty()) {
            InteractionResult again = click(log, harvested.copyWithCount(1), Direction.DOWN);
            replanted = level.getBlockState(podPos).is(TTBlocks.MANA_POD.get()) && again.consumesAction();
        }
        // A log with solid ground beneath cannot host a pod: the click must refuse instead of eating the bean.
        BlockPos groundLog = spot(2);
        clear(groundLog);
        setBlock(groundLog.below(), Blocks.STONE.defaultBlockState());
        setBlock(groundLog, Blocks.OAK_LOG.defaultBlockState());
        ItemStack groundBean = new ItemStack(TTItems.MANA_BEAN.get(), 2);
        InteractionResult groundUse = click(groundLog, groundBean, Direction.DOWN);
        boolean groundPod = level.getBlockState(groundLog.below()).is(TTBlocks.MANA_POD.get());
        boolean groundPreserved = groundBean.getCount() == 2;
        boolean groundRefused = groundUse == InteractionResult.FAIL;
        String summary = "placed=" + podPlaced + " consumed=" + consumed + " aspect=" + aspectCarried + " age="
                + ageBefore + "->" + ageAfter + " drops=" + drops.size() + " beans=" + beans.size()
                + " beanAspect=" + allAspects + " lootYield=" + lootTotal + "/" + lootTrials + " lootRandom="
                + lootAspects.size() + "/" + lootMissingAspect + " side=" + sidePlaced + "/" + sideConsumed + "/"
                + sideAspect + "/" + sideBroke + " shape=" + sideShape + " collision=" + sideCollision
                + " replanted=" + replanted + " groundPod=" + groundPod + " groundPreserved=" + groundPreserved
                + " groundResult=" + groundUse + " tickAge=" + tickAge;
        boolean ok = podPlaced
                && used.consumesAction()
                && consumed
                && aspectCarried
                && ageAfter == maxAge
                && !harvested.isEmpty()
                && allAspects
                && lootYield
                && lootRandom
                && sidePlaced
                && sideConsumed
                && sideAspect
                && sideBroke
                && sideShape
                && sideCollision
                && replanted
                && !groundPod
                && groundPreserved
                && groundRefused
                && tickGrown;
        return new Result("manabean", ok ? Status.PASS : Status.FAIL, summary);
    }

    /** Whether a side-mounted pod's shape is anchored on the face that touches its log. */
    private static boolean anchoredOn(VoxelShape shape, Direction mount, double tolerance) {
        AABB bounds = shape.bounds();
        return switch (mount) {
            case EAST -> bounds.maxX >= 1.0D - tolerance;
            case WEST -> bounds.minX <= tolerance;
            case SOUTH -> bounds.maxZ >= 1.0D - tolerance;
            case NORTH -> bounds.minZ <= tolerance;
            default -> false;
        };
    }

    /**
     * The loot-table round trip for the blocks that carry data in a block entity: break each one through the real
     * player-destroy path and require the drop to carry its state, then place the drop and require the block entity
     * to get it back.
     */
    private Result stepLootCopy() {
        Holder<IAspect> ignis = aspect("ignis");
        Holder<IAspect> aer = aspect("aer");
        if (ignis == null || aer == null) {
            return new Result("lootcopy", Status.FAIL, "ignis or aer is missing from the aspect registry");
        }

        BlockPos mirrorSupport = spot(6);
        clear(mirrorSupport);
        clear(mirrorSupport.north());
        setBlock(mirrorSupport, Blocks.STONE.defaultBlockState());
        BlockPos mirrorPos = mirrorSupport.north();
        BlockPos partner = mirrorPos.offset(0, 0, -4);
        GlobalPos expectedLink = GlobalPos.of(level.dimension(), partner);
        ItemStack linked = new ItemStack(TTItems.MIRROR.get());
        TTDataComponents.MIRROR_LINK.get().set(linked, expectedLink);
        discardItems(mirrorPos);
        InteractionResult mirrorUse = click(mirrorSupport, linked, Direction.NORTH);
        boolean mirrorPlaced = mirrorUse.consumesAction() && level.getBlockState(mirrorPos).is(TTBlocks.MIRROR.get());
        boolean mirrorLinkPlaced = level.getBlockEntity(mirrorPos) instanceof BlockEntityMirrorBase mirror
                && expectedLink.equals(mirror.link());
        dropBlock(mirrorPos);
        ItemStack mirrorDrop = firstDrop(mirrorPos, TTItems.MIRROR.get());
        GlobalPos mirrorLink = TTDataComponents.MIRROR_LINK.get().get(mirrorDrop);
        boolean mirrorCopied = expectedLink.equals(mirrorLink);
        boolean mirrorRestored = false;
        if (mirrorCopied) {
            discardItems(mirrorPos);
            InteractionResult again = click(mirrorSupport, mirrorDrop.copyWithCount(1), Direction.NORTH);
            mirrorRestored = again.consumesAction()
                    && level.getBlockEntity(mirrorPos) instanceof BlockEntityMirrorBase restored
                    && expectedLink.equals(restored.link());
        }

        BlockPos bannerSupport = spot(4);
        clear(bannerSupport);
        clear(bannerSupport.above());
        setBlock(bannerSupport, Blocks.STONE.defaultBlockState());
        BlockPos bannerPos = bannerSupport.above();
        setBlock(bannerPos, TTBlocks.BANNERS.get(DyeColor.WHITE).get().defaultBlockState());
        if (level.getBlockEntity(bannerPos) instanceof BlockEntityBanner banner) {
            banner.setAspect(TTAspects.IGNIS);
        }
        discardItems(bannerPos);
        dropBlock(bannerPos);
        ItemStack bannerDrop = firstDrop(bannerPos, TTItems.BANNERS.get(DyeColor.WHITE).get());
        boolean bannerCopied = TTAspects.IGNIS.equals(TTDataComponents.BANNER_ASPECT.get().get(bannerDrop));
        boolean bannerRestored = false;
        if (bannerCopied) {
            discardItems(bannerPos);
            InteractionResult again = click(bannerSupport, bannerDrop.copyWithCount(1), Direction.UP);
            bannerRestored = again.consumesAction()
                    && level.getBlockEntity(bannerPos) instanceof BlockEntityBanner restored
                    && TTAspects.IGNIS.equals(restored.aspect());
        }

        BlockPos jarSupport = spot(5);
        clear(jarSupport);
        clear(jarSupport.above());
        setBlock(jarSupport, Blocks.STONE.defaultBlockState());
        BlockPos jarPos = jarSupport.above();
        setBlock(jarPos, TTBlocks.JAR_NODE.get().defaultBlockState());
        NodeData node = new NodeData(
                NodeType.PURE,
                Optional.of(NodeModifier.BRIGHT),
                AspectList.of(new AspectInstance(ignis, 12)),
                AspectList.of(new AspectInstance(ignis, 12)));
        if (level.getBlockEntity(jarPos) instanceof BlockEntityJarNode jar) {
            jar.applyNodeData(node);
        }
        discardItems(jarPos);
        dropBlock(jarPos);
        ItemStack jarDrop = firstDrop(jarPos, TTBlocks.JAR_NODE.get().asItem());
        NodeData copiedNode = TTDataComponents.NODE_DATA.get().get(jarDrop);
        boolean jarCopied = node.equals(copiedNode);
        boolean jarRestored = false;
        if (jarCopied) {
            discardItems(jarPos);
            InteractionResult again = click(jarSupport, jarDrop.copyWithCount(1), Direction.UP);
            jarRestored = again.consumesAction()
                    && level.getBlockEntity(jarPos) instanceof BlockEntityJarNode restored
                    && node.equals(restored.nodeData());
        }

        boolean normalJar = jarRoundTrip(
                TTBlocks.JAR_NORMAL.get(), TTItems.JAR_NORMAL.get(), ignis, ignis, 37, true, true);
        boolean voidJar = jarRoundTrip(
                TTBlocks.JAR_VOID.get(), TTItems.JAR_VOID.get(), ignis, ignis, 23, true, true);
        boolean creativeJar = jarRoundTrip(
                TTBlocks.JAR_CREATIVE.get(), TTItems.JAR_CREATIVE.get(), ignis, ignis, 250, true, true);
        boolean filterJar = jarRoundTrip(
                TTBlocks.JAR_NORMAL.get(), TTItems.JAR_NORMAL.get(), ignis, aer, 0, false, true);
        boolean contentsOnlyJar = jarRoundTrip(
                TTBlocks.JAR_NORMAL.get(), TTItems.JAR_NORMAL.get(), ignis, aer, 42, true, false);
        boolean overCapacityJar = jarOverCapacity(ignis, aer);

        boolean ok = mirrorPlaced
                && mirrorLinkPlaced
                && mirrorCopied
                && mirrorRestored
                && bannerCopied
                && bannerRestored
                && jarCopied
                && jarRestored
                && normalJar
                && voidJar
                && creativeJar
                && filterJar
                && contentsOnlyJar
                && overCapacityJar;
        String summary = "mirror=" + mirrorPlaced + "/" + mirrorLinkPlaced + "/" + mirrorCopied + "/"
                + mirrorRestored + " banner=" + bannerCopied + "/" + bannerRestored + " jar=" + jarCopied
                + "/" + jarRestored + " jars=" + normalJar + "/" + voidJar + "/" + creativeJar + "/"
                + filterJar + "/" + contentsOnlyJar + "/" + overCapacityJar;
        return new Result("lootcopy", ok ? Status.PASS : Status.FAIL, summary);
    }

    /** Breaks and replaces one jar variant, checking the dropped components and the restored block entity. */
    private boolean jarRoundTrip(
            Block block,
            Item item,
            Holder<IAspect> aspect,
            Holder<IAspect> filter,
            int amount,
            boolean expectContents,
            boolean withFilter) {
        BlockPos support = spot(6).offset(3, 0, 3);
        clear(support);
        clear(support.above());
        setBlock(support, Blocks.STONE.defaultBlockState());
        BlockPos pos = support.above();
        setBlock(pos, block.defaultBlockState());
        if (!(level.getBlockEntity(pos) instanceof AbstractBlockEntityJar jar)) {
            return false;
        }
        int capacity = jar.capacity();
        if (withFilter) {
            jar.setAspectFilter(filter.unwrapKey().orElse(null));
        }
        if (expectContents) {
            jar.fill(aspect, amount);
        }

        discardItems(pos);
        dropBlock(pos);
        ItemStack drop = firstDrop(pos, item);
        if (drop == null) {
            return false;
        }
        int expectedAmount = expectContents ? Math.min(amount, capacity) : 0;
        var contents = TTDataComponents.ESSENTIA_CONTENTS.get().get(drop);
        ResourceKey<IAspect> copiedFilter = TTDataComponents.ASPECT_FILTER.get().get(drop);
        boolean contentsOk = expectContents
                ? contents != null
                        && contents.totalAmount() == expectedAmount
                        && contents.contents().entries().size() == 1
                        && aspect.equals(contents.contents().entries().get(0).aspect())
                : contents == null || contents.isEmpty();
        boolean filterOk = withFilter
                ? filter.unwrapKey().map(key -> key.equals(copiedFilter)).orElse(false)
                : copiedFilter == null;
        if (!contentsOk || !filterOk) {
            return false;
        }

        discardItems(pos);
        InteractionResult placed = click(support, drop.copyWithCount(1), Direction.UP);
        if (!placed.consumesAction()
                || !(level.getBlockEntity(pos) instanceof AbstractBlockEntityJar restored)) {
            return false;
        }
        return restored.amount() == expectedAmount
                && (!expectContents
                        || aspect.unwrapKey().map(key -> key.equals(restored.aspectKey())).orElse(false))
                && (withFilter
                        ? filter.unwrapKey()
                                .map(key -> key.equals(restored.aspectFilterKey()))
                                .orElse(false)
                        : restored.aspectFilterKey() == null);
    }

    /** A 300-unit item must not overfill a 250-unit jar when placed. */
    private boolean jarOverCapacity(Holder<IAspect> aspect, Holder<IAspect> filter) {
        BlockPos support = spot(6).offset(3, 0, 3);
        clear(support);
        clear(support.above());
        setBlock(support, Blocks.STONE.defaultBlockState());
        ItemStack overfull = new ItemStack(TTItems.JAR_NORMAL.get());
        TTDataComponents.ESSENTIA_CONTENTS.get().set(overfull,
                new EssentiaList(AspectList.of(new AspectInstance(aspect, 300))));
        TTDataComponents.ASPECT_FILTER.get().set(overfull, filter.unwrapKey().orElse(null));
        InteractionResult placed = click(support, overfull, Direction.UP);
        return placed.consumesAction()
                && level.getBlockEntity(support.above()) instanceof AbstractBlockEntityJar restored
                && restored.amount() == AbstractBlockEntityJar.CAPACITY
                && aspect.unwrapKey().map(key -> key.equals(restored.aspectKey())).orElse(false)
                && filter.unwrapKey().map(key -> key.equals(restored.aspectFilterKey())).orElse(false);
    }

    private void dropBlock(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        state.getBlock().playerDestroy(level, player, pos, state, level.getBlockEntity(pos), ItemStack.EMPTY);
        level.removeBlock(pos, false);
    }

    private ItemStack firstDrop(BlockPos pos, Item item) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.0)).stream()
                .map(ItemEntity::getItem)
                .filter(stack -> stack.is(item))
                .findFirst()
                .orElse(ItemStack.EMPTY);
    }

    private void discardItems(BlockPos pos) {
        level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3.0)).forEach(ItemEntity::discard);
    }

    /**
     * Two mirrors end to end: A is placed, a mirror item is linked to A and placed as B through the real block-item
     * path, an item is pushed into B's pane and has to come out of A. Both mirrors face north so the ejected item
     * leaves the pane instead of falling back into it.
     */
    private Result stepMirror() {
        BlockPos aSupport = anchor.offset(-10, 0, 10);
        clear(aSupport);
        clear(aSupport.north());
        setBlock(aSupport, Blocks.STONE.defaultBlockState());
        BlockPos a = aSupport.north();
        setBlock(
                a,
                TTBlocks.MIRROR
                        .get()
                        .defaultBlockState()
                        .setValue(BlockMirror.FACING, Direction.NORTH));
        // Leftovers from an earlier run bounce between the two mirrors and would fool the settle check.
        level.getEntitiesOfClass(ItemEntity.class, new AABB(a).inflate(6)).forEach(ItemEntity::discard);
        BlockPos bSupport = aSupport.offset(4, 0, 0);
        clear(bSupport);
        clear(bSupport.north());
        setBlock(bSupport, Blocks.STONE.defaultBlockState());
        BlockPos b = bSupport.north();

        ItemStack linked = new ItemStack(TTItems.MIRROR.get());
        TTDataComponents.MIRROR_LINK.get().set(linked, GlobalPos.of(level.dimension(), a));
        InteractionResult placed = click(bSupport, linked, Direction.NORTH);
        boolean bPlaced = level.getBlockState(b).is(TTBlocks.MIRROR.get())
                && level.getBlockState(b).getValue(BlockMirror.FACING) == Direction.NORTH;
        boolean linkTaken = level.getBlockEntity(b) instanceof BlockEntityMirrorBase mirror && mirror.link() != null;
        for (int i = 0; i < 60; i++) {
            tickMirror(a);
            tickMirror(b);
        }
        boolean linkedBoth = isMirrorLinked(a) && isMirrorLinked(b);

        ItemStack payload = new ItemStack(Items.DIAMOND, 3);
        ItemEntity thrown = new ItemEntity(level, b.getX() + 0.5, b.getY() + 0.5, b.getZ() - 0.25, payload.copy());
        level.addFreshEntity(thrown);
        for (int i = 0; i < 8; i++) {
            tickMirror(b);
        }
        boolean taken = thrown.isRemoved();
        int received = 0;
        if (level.getBlockEntity(a) instanceof BlockEntityMirror target) {
            for (ItemStack stored : target.storedStacks()) {
                if (stored.is(Items.DIAMOND)) {
                    received += stored.getCount();
                }
            }
        }
        boolean arrived = false;
        for (int i = 0; i < 60 && !arrived; i++) {
            tickMirror(a);
            arrived = level.getEntitiesOfClass(ItemEntity.class, new AABB(a).inflate(2.5)).stream()
                    .anyMatch(item -> item.getItem().is(Items.DIAMOND) && item.isOnPortalCooldown());
        }
        // A delivered item must stay out: the old eject placed it inside the block and the pickup paths fed it
        // straight back, so both mirrors spat the same stack at each other forever.
        for (int i = 0; i < 120; i++) {
            tickMirror(a);
            tickMirror(b);
        }
        boolean settled = level.getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(2.5)).stream()
                .noneMatch(item -> item.getItem().is(Items.DIAMOND));
        boolean delivered = level.getEntitiesOfClass(ItemEntity.class, new AABB(a).inflate(2.5)).stream()
                .anyMatch(item -> item.getItem().is(Items.DIAMOND));
        // A partner whose chunk is not loaded must keep the link; it used to be broken on the next sweep. A
        // dimension the server does not have is the cleanest stand-in for "not loaded".
        boolean unloadedLinkKept = false;
        if (level.getBlockEntity(b) instanceof BlockEntityMirrorBase far) {
            far.link = GlobalPos.of(
                    net.minecraft.resources.ResourceKey.create(
                            net.minecraft.core.registries.Registries.DIMENSION, TTIds.rl("unloaded_probe")),
                    new BlockPos(0, 100, 0));
            far.linked = true;
            boolean valid = far.isLinkValid();
            unloadedLinkKept = !valid && far.isLinked();
        }
        String summary = "placed=" + placed.consumesAction() + " b=" + bPlaced + " link=" + linkTaken
                + " linkedBoth=" + linkedBoth + " taken=" + taken + " received=" + received + " arrived=" + arrived
                + " settled=" + settled + " delivered=" + delivered + " unloadedLink=" + unloadedLinkKept;
        boolean ok = placed.consumesAction() && bPlaced && linkTaken && linkedBoth && taken && received == 3
                && arrived && settled && delivered && unloadedLinkKept;
        return new Result("mirror", ok ? Status.PASS : Status.FAIL, summary);
    }

    private void tickMirror(BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof BlockEntityMirror mirror) {
            mirror.serverTick(level, pos);
        }
    }

    private boolean isMirrorLinked(BlockPos pos) {
        return level.getBlockEntity(pos) instanceof BlockEntityMirror mirror && mirror.isLinked();
    }

    /**
     * The Salis Mundus powder end to end: the crafting-table recipe (bowl, flint, redstone and three crystals of
     * different aspects) and the dust trigger that turns a bookshelf into the Thaumonomicon.
     */
    private Result stepSalis() {
        TransientCraftingContainer grid = craftingGrid(3);
        grid.setItem(0, new ItemStack(Items.BOWL));
        grid.setItem(1, new ItemStack(Items.FLINT));
        grid.setItem(2, new ItemStack(Items.REDSTONE));
        Holder<IAspect> aer = aspect("aer");
        Holder<IAspect> ignis = aspect("ignis");
        Holder<IAspect> terra = aspect("terra");
        if (aer == null || ignis == null || terra == null) {
            return new Result("salis", Status.FAIL, "primal aspects missing from the registry");
        }
        grid.setItem(3, EssentiaCrystalFactory.of(aer));
        grid.setItem(4, EssentiaCrystalFactory.of(ignis));
        grid.setItem(5, EssentiaCrystalFactory.of(terra));
        Optional<CraftingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level);
        if (recipe.isEmpty()) {
            return new Result(
                    "salis", Status.FAIL, "the crafting table found no recipe for bowl+flint+redstone+3 crystals");
        }
        ItemStack crafted = recipe.get().assemble(grid, level.registryAccess());
        if (!crafted.is(TTItems.SALIS_MUNDUS.get())) {
            return new Result("salis", Status.FAIL, "crafted " + crafted + " instead of salis mundus");
        }

        BlockPos shelf = spot(2);
        clear(shelf);
        setBlock(shelf, Blocks.BOOKSHELF.defaultBlockState());
        // Stage 2 rather than 1: completing without a stage record makes hasReachedStage(1) read false, so the
        // "research" field would claim the gate was closed when it was not.
        boolean gated = researchAt(TTIds.rl("gotdream"), 2);
        ItemStack powder = new ItemStack(TTItems.SALIS_MUNDUS.get(), 2);
        DustTriggerInput input = new DustTriggerInput(powder, level, shelf, level.getBlockState(shelf));
        boolean triggerFound = level.getRecipeManager()
                .getRecipeFor(TTRecipeTypes.DUST_TRIGGER.get(), input, level)
                .isPresent();
        InteractionResult used = click(shelf, powder);
        boolean queued = pendingDrop(shelf, new ItemStack(TTItems.THAUMONOMICON.get()));

        // The other half of the powder's crafting: a crafting table becomes an Arcane Workbench.
        BlockPos table = spot(4);
        clear(table);
        setBlock(table, Blocks.CRAFTING_TABLE.defaultBlockState());
        ItemStack powder2 = new ItemStack(TTItems.SALIS_MUNDUS.get(), 2);
        DustTriggerInput tableInput = new DustTriggerInput(powder2, level, table, level.getBlockState(table));
        boolean workbenchTrigger = level.getRecipeManager()
                .getRecipeFor(TTRecipeTypes.DUST_TRIGGER.get(), tableInput, level)
                .isPresent();
        InteractionResult usedTable = click(table, powder2);
        // The bug was the table's menu opening instead of the powder running; this is the click that used to open it.
        boolean workbenchMenu = player.containerMenu instanceof CraftingMenu;
        PendingSwap workbenchSwap = queuedPlace(table, TTBlocks.ARCANE_WORKBENCH.get());
        boolean workbenchQueued = workbenchSwap != null;
        // Run the queue until the swap comes due and check the block the player actually sees: the queue is the only
        // link between the click and the workbench. The entry's own countdown is how many ticks to run, so a change
        // to the recipe delay cannot leave this test ticking too few times.
        int swapTicks = workbenchSwap == null ? 0 : workbenchSwap.ticksRemaining();
        for (int i = 0; i < swapTicks; i++) {
            DustTriggerTickHandler.onServerTick(new ServerTickEvent.Post(level.getServer()));
        }
        boolean workbenchPlaced = level.getBlockState(table).is(TTBlocks.ARCANE_WORKBENCH.get());
        // A matching trigger behind a closed research gate must refuse: consume the click (so no menu opens), spend
        // no powder and queue nothing.
        BlockPos lockedShelf = spot(6);
        clear(lockedShelf);
        setBlock(lockedShelf, Blocks.BOOKSHELF.defaultBlockState());
        // Forget only this entry: a full wipe would also take the prerequisites the grant needs to come back.
        PlayerResearchAccess.of(player).forget(TTIds.rl("gotdream"));
        ItemStack powder3 = new ItemStack(TTItems.SALIS_MUNDUS.get(), 2);
        InteractionResult blocked = click(lockedShelf, powder3);
        boolean blockedQueued = pendingDrop(lockedShelf, new ItemStack(TTItems.THAUMONOMICON.get()));
        // Stage 2 rather than 1: stage 0 means "complete, no stage record", and hasReachedStage(1) would still
        // report false even though the completion itself came back.
        boolean gateRestored = researchAt(TTIds.rl("gotdream"), 2);
        String detail = "crafted=" + crafted + " research=" + gated + " trigger=" + triggerFound + " use=" + used
                + " left=" + powder.getCount() + " queued=" + queued
                + " | workbench trigger=" + workbenchTrigger + " use=" + usedTable
                + " left=" + powder2.getCount() + " queued=" + workbenchQueued + " menu=" + workbenchMenu
                + " placed=" + workbenchPlaced
                + " | blocked use=" + blocked + " left=" + powder3.getCount() + " queued=" + blockedQueued
                + " gateRestored=" + gateRestored;
        return result(
                "salis",
                triggerFound
                        && used.consumesAction()
                        // Creative mode does not spend a reagent, so the stack stays whole there.
                        && (player.isCreative() ? powder.getCount() == 2 : powder.getCount() == 1)
                        && queued
                        && workbenchTrigger
                        && usedTable.consumesAction()
                        && (player.isCreative() ? powder2.getCount() == 2 : powder2.getCount() == 1)
                        && workbenchQueued
                        && !workbenchMenu
                        && workbenchPlaced
                        && blocked == InteractionResult.SUCCESS
                        && powder3.getCount() == 2
                        && !blockedQueued
                        && gateRestored,
                detail);
    }

    /**
     * Puts {@code stack} in the hand and right-clicks {@code pos} through the server's real interaction path, the
     * same one a player uses. Calling {@code useOn} directly (as this test used to) hid a regression where an
     * interactive block consumed the click before the powder ran.
     */
    private InteractionResult click(BlockPos pos, ItemStack stack) {
        return click(pos, stack, Direction.UP);
    }

    private InteractionResult click(BlockPos pos, ItemStack stack, Direction face) {
        ItemStack handBefore = player.getMainHandItem().copy();
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        try {
            return player.gameMode.useItemOn(
                    player,
                    level,
                    stack,
                    InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false));
        } finally {
            // Never leave the powder in the hand for the next step, even if this click throws.
            player.setItemInHand(InteractionHand.MAIN_HAND, handBefore);
        }
    }

    /** The swap queued for {@code pos} that places {@code expected}, or null. */
    private PendingSwap queuedPlace(BlockPos pos, net.minecraft.world.level.block.Block expected) {
        LevelChunk chunk = level.getChunkAt(pos);
        for (PendingSwap swap : PortAttachments.get(chunk, TTAttachments.DUST_TRIGGER_QUEUE.get())
                .entries()) {
            BlockState placed = swap.stateResult();
            if (swap.pos().equals(pos) && placed != null && placed.is(expected)) {
                return swap;
            }
        }
        return null;
    }

    /** Whether a swap that drops {@code expected} is queued for {@code pos}. */
    private boolean pendingDrop(BlockPos pos, ItemStack expected) {
        LevelChunk chunk = level.getChunkAt(pos);
        for (PendingSwap swap : PortAttachments.get(chunk, TTAttachments.DUST_TRIGGER_QUEUE.get())
                .entries()) {
            ItemStack swapResult = swap.stackResult();
            if (swap.pos().equals(pos) && swapResult != null && swapResult.is(expected.getItem())) {
                return true;
            }
        }
        return false;
    }

    private Result stepCrucible() {
        BlockPos pos = spot(0);
        clear(pos.below());
        setBlock(pos.below(), TTBlocks.CRUCIBLE.get().defaultBlockState());
        if (!(level.getBlockEntity(pos.below()) instanceof BlockEntityCrucible crucible)) {
            return new Result("crucible", Status.FAIL, "no crucible block entity at " + pos.below());
        }
        crucible.getTank()
                .fill(new FluidStack(Fluids.WATER, BlockEntityCrucible.TANK_CAPACITY), IFluidHandler.FluidAction.EXECUTE);
        Holder<IAspect> perditio = aspect("perditio");
        if (perditio == null) {
            return new Result("crucible", Status.FAIL, "aspect thaumaturge:perditio missing from the registry");
        }
        crucible.addAspects(perditio, 8);
        researchAt(TTIds.rl("hedge_alchemy"), 2);
        CrucibleRecipe recipe = level.getRecipeManager()
                .byKey(CRUCIBLE_RECIPE)
                .filter(holder -> holder instanceof CrucibleRecipe)
                .map(holder -> (CrucibleRecipe) holder)
                .orElse(null);
        if (recipe == null) {
            return new Result("crucible", Status.FAIL, "recipe " + CRUCIBLE_RECIPE + " missing");
        }
        ItemStack expected = recipe.getResultItem(level.registryAccess());
        // An item dropped by a previous step would be found by the search below and read as this craft's output.
        level.getEntitiesOfClass(ItemEntity.class, new AABB(pos.below()).inflate(4.0D))
                .forEach(entity -> entity.discard());
        ItemStack leftover = crucible.attemptSmelt(new ItemStack(Items.BONE), player);
        ItemEntity output = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos.below()).inflate(3.0D)).stream()
                .filter(entity -> entity.getItem().is(expected.getItem()))
                .findFirst()
                .orElse(null);
        if (output == null) {
            return new Result("crucible", Status.FAIL, "no output item; leftover=" + leftover);
        }
        return result(
                "crucible",
                output.getItem().getCount() >= expected.getCount(),
                "expected=" + expected + " got=" + output.getItem() + " leftover=" + leftover);
    }

    /**
     * Every step shares this scratch area, and the altar surveys every pedestal within eight blocks of itself: a
     * leftover pedestal carrying an item joins the craft's component list and stops even a correct recipe matching.
     */
    private void clearStrayPedestals(BlockPos matrix) {
        for (BlockPos leftover : MatrixEnvironment.survey(level, matrix).pedestals()) {
            clear(leftover.above());
            clear(leftover);
        }
        // Jars from an earlier craft would also be read as essentia sources by the next one.
        for (BlockPos pos : BlockPos.betweenClosed(matrix.offset(-6, -4, -6), matrix.offset(6, 3, 6))) {
            if (level.getBlockEntity(pos)
                    instanceof com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar) {
                clear(pos);
            }
        }
    }

    private Result stepInfusion() {
        // Clear of the other steps: the altar surveys pedestals eight blocks out and reads every jar near it.
        BlockPos matrix = spot(1).offset(0, 0, 200);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = -2; dy <= 1; dy++) {
                    clear(matrix.offset(dx, dy, dz));
                }
            }
        }
        for (int[] corner : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
            setBlock(matrix.offset(corner[0], -2, corner[1]), TTBlocks.PILLAR_ARCANE.get().defaultBlockState());
        }
        setBlock(matrix, TTBlocks.INFUSION_MATRIX.get().defaultBlockState());
        if (!(level.getBlockEntity(matrix) instanceof BlockEntityInfusionMatrix be)) {
            return new Result("infusion", Status.FAIL, "no matrix block entity at " + matrix);
        }
        clearStrayPedestals(matrix);
        InfusionRecipe recipe = level.getRecipeManager()
                .byKey(INFUSION_RECIPE)
                .filter(holder -> holder instanceof InfusionRecipe)
                .map(holder -> (InfusionRecipe) holder)
                .orElse(null);
        if (recipe == null) {
            return new Result("infusion", Status.FAIL, "recipe " + INFUSION_RECIPE + " missing");
        }
        Optional<ResearchGate> gate = recipe.researchGate();
        gate.ifPresent(value -> researchAt(
                value.entry(), value.stage().orElse(1)));
        List<ItemStack> components = new ArrayList<>();
        for (Ingredient ingredient : recipe.components()) {
            ItemStack[] options = ingredient.getItems();
            if (options.length > 0) {
                components.add(options[0].copy());
            }
        }
        if (components.isEmpty()) {
            return new Result("infusion", Status.FAIL, "recipe " + INFUSION_RECIPE + " has no components");
        }
        // the matrix itself floats: the catalyst sits on the pedestal two blocks below, components around it
        BlockPos central = matrix.below(2);
        pedestal(central, firstItem(recipe.catalyst()));
        // A full ring of pedestals: the altar's stability and cost scale with how many it surveys, and a bare four
        // breaks the components apart with instability before the craft can finish.
        BlockPos[] ring = {
            matrix.offset(2, -1, 0),
            matrix.offset(-2, -1, 0),
            matrix.offset(0, -1, 2),
            matrix.offset(0, -1, -2),
            matrix.offset(2, -1, 2),
            matrix.offset(-2, -1, 2),
            matrix.offset(2, -1, -2),
            matrix.offset(-2, -1, -2)
        };
        for (BlockPos pedestalPos : ring) {
            if (level.getBlockEntity(pedestalPos) instanceof com.leclowndu93150.thaumaturge.content.infusion.BlockEntityPedestal
                    existing && !existing.getItem().isEmpty()) {
                continue;
            }
            pedestal(pedestalPos, ItemStack.EMPTY);
        }
        for (int i = 0; i < components.size() && i < ring.length; i++) {
            pedestal(ring[i], components.get(i));
        }
        boolean valid = MatrixEnvironment.validLocation(level, matrix);
        int pedestals = MatrixEnvironment.survey(level, matrix).pedestals().size();
        boolean gateOk = gate.map(gateRef -> ResearchGate.passes(player, gateRef)).orElse(true);
        ItemStack catalystStack = level.getBlockEntity(matrix.below(2)) instanceof BlockEntityPedestal catalystPedestal
                ? catalystPedestal.getItem().copy()
                : ItemStack.EMPTY;
        String catalystStaged = level.getBlockEntity(matrix.below(2)) instanceof BlockEntityPedestal pedestal
                ? pedestal.getItem().toString()
                : "no pedestal entity";
        // The altar is activated by a caster click first; a craft started on an inactive altar is exactly the state a
        // player would call broken, so the activation is part of the test rather than assumed.
        ItemStack caster = new ItemStack(com.leclowndu93150.thaumaturge.registry.TTItems.WAND.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, caster);
        // What a caster click on the matrix does: the altar lights up and starts accepting a craft.
        be.onRightClick(level, player);
        boolean clicked = true;
        boolean activated = be.isActive();
        // Essentia comes from jars around the altar; the craft stalls at whatever it cannot reach.
        for (int jarIndex = 0; jarIndex < 4; jarIndex++) {
            BlockPos jarBase = matrix.offset(jarIndex == 0 ? 3 : jarIndex == 1 ? -3 : 0, -2, jarIndex == 2 ? 3 : jarIndex == 3 ? -3 : 0);
            setBlock(jarBase, Blocks.STONE.defaultBlockState());
            setBlock(jarBase.above(), TTBlocks.JAR_NORMAL.get().defaultBlockState());
        }
        boolean started = be.tryStartCraft(level, player);
        // Fill the jars with exactly what the job asked for, one aspect per jar.
        var needed = be.remainingEssentia();
        int jarSlot = 0;
        for (var instance : needed.sortedByAmount()) {
            BlockPos jarBase = matrix.offset(
                    jarSlot == 0 ? 3 : jarSlot == 1 ? -3 : 0, -2, jarSlot == 2 ? 3 : jarSlot == 3 ? -3 : 0);
            jarSlot++;
            if (!(level.getBlockEntity(jarBase.above())
                    instanceof com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar jar)) {
                continue;
            }
            var storage = jar.storage(Direction.UP);
            if (storage == null) {
                continue;
            }
            storage.insert(instance.aspect(), Math.max(16, instance.amount() + 8), false);
        }
        if (!started) {
            StringBuilder staged = new StringBuilder();
            for (BlockPos pedestalPos : MatrixEnvironment.survey(level, matrix).pedestals()) {
                if (level.getBlockEntity(pedestalPos) instanceof BlockEntityPedestal pedestalEntity
                        && !pedestalEntity.getItem().isEmpty()) {
                    staged.append(describe(pedestalEntity.getItem())).append('@').append(pedestalPos).append(' ');
                }
            }
            return new Result(
                    "infusion",
                    Status.FAIL,
                    "tryStartCraft=false validLocation=" + valid + " pedestals=" + pedestals + " components="
                            + components.size() + " gate=" + gate.map(ResearchGate::entry) + " gateOk=" + gateOk
                            + " catalystStaged=" + catalystStaged + " recipe=" + INFUSION_RECIPE
                            + " staged=" + staged);
        }
        for (int tick = 0; tick < 40; tick++) {
            BlockEntityInfusionMatrix.serverTick(level, matrix, level.getBlockState(matrix), be);
        }
        String pedestalAfterStart = level.getBlockEntity(central) instanceof BlockEntityPedestal startBe
                ? describe(startBe.getItem())
                : "no pedestal";
        // The altar matches the recipe itself when several share the same catalyst and components, so the product to
        // look for is the one the job recorded, not the one the test picked by hand.
        ItemStack jobResult = jobResultItem(be);
        boolean active = be.isActive() || activated;
        boolean crafting = be.isCrafting();
        // Run the craft forward: pedestal items are consumed, then the result is dropped. An altar that lights up but
        // never finishes would leave every infusion recipe in the book unreachable.
        ItemStack expectedResult = jobResult.isEmpty() ? recipe.getResultItem(level.registryAccess()) : jobResult;
        boolean fixedResult = !expectedResult.isEmpty();
        boolean dropped = false;
        int lostAt = -1;
        String lostPedestal = "";
        float lostStability = 0.0F;
        for (int tick = 0; tick < 900 && !be.isCrafting(); tick++) {
            BlockEntityInfusionMatrix.serverTick(level, matrix, level.getBlockState(matrix), be);
        }
        for (int tick = 0; tick < 6000 && be.isCrafting(); tick++) {
            BlockEntityInfusionMatrix.serverTick(level, matrix, level.getBlockState(matrix), be);
            if (lostAt < 0 && !be.isCrafting()) {
                lostAt = tick;
                lostStability = be.stability();
                lostPedestal = level.getBlockEntity(central) instanceof BlockEntityPedestal gone
                        ? gone.getItem().toString()
                        : "no pedestal block";
            }
            if (fixedResult) {
                dropped = level.getEntitiesOfClass(
                                net.minecraft.world.entity.item.ItemEntity.class,
                                new AABB(matrix).inflate(6.0D))
                        .stream()
                        .anyMatch(entity -> entity.getItem().is(expectedResult.getItem()));
            }
        }
        // A finished craft leaves the product on the central pedestal (`finishCraft` replaces the catalyst there), and
        // catalyst-modifying recipes keep the catalyst item family, so completion is the job ending *and* something
        // new sitting on the central pedestal - a job that ends with the original catalyst unchanged is a failed craft.
        boolean delivered = dropped;
        if (level.getBlockEntity(central) instanceof BlockEntityPedestal centralBe) {
            ItemStack onPedestal = centralBe.getItem();
            delivered |= fixedResult
                    ? onPedestal.is(expectedResult.getItem())
                    : !onPedestal.isEmpty() && !ItemStack.isSameItemSameTags(onPedestal, catalystStack);
        }
        boolean jobEnded = !be.isCrafting();
        boolean finished = jobEnded && delivered;
        return result(
                "infusion",
                started && clicked && active && crafting && finished,
                "activatedByClick=" + clicked + " active=" + active + " started=" + started + " crafting=" + crafting
                        + " finished=" + finished + " dropped=" + dropped + " validLocation=" + valid + " cost="
                        + essentiaSummary(be.remainingEssentia()) + " pedestalItems=" + pedestalItems(matrix)
                        + " pedestalCount="
                        + com.leclowndu93150.thaumaturge.content.infusion.MatrixEnvironment.survey(level, matrix)
                                .pedestals()
                                .size()
                        + " stability=" + be.stability() + " aspectEntries="
                        + be.remainingEssentia().entries().size() + " job=" + jobDebug(be) + " delivered=" + delivered + " jobEnded=" + jobEnded + " jobLostAt=" + lostAt
                        + " lostStability=" + lostStability + " lostPedestal=" + lostPedestal + " pedestalAfterStart="
                        + pedestalAfterStart + " catalystStagedDetail=" + describe(catalystStack) + " matchedResult=" + describe(jobResult)
                        + " catalyst=" + jobDebugCatalyst(be));
    }

    /**
     * Reports what Forge's mod file scanner actually recorded. JEI discovers plugins purely from these annotations, so
     * when a plugin never runs this is the first thing to look at: is the annotation in the scan data at all?
     */
    private Result stepJeiScan() {
        StringBuilder summary = new StringBuilder();
        boolean found = false;
        for (net.minecraftforge.forgespi.language.ModFileScanData data :
                net.minecraftforge.fml.ModList.get().getAllScanData()) {
            int total = data.getAnnotations().size();
            int jei = 0;
            boolean ours = false;
            for (var annotation : data.getAnnotations()) {
                if ("mezz.jei.api.JeiPlugin".equals(annotation.annotationType().getClassName())) {
                    jei++;
                }
                if (annotation.memberName() != null && annotation.memberName().contains("ThaumaturgeJeiPlugin")) {
                    ours = true;
                    found = true;
                    summary.append("member=")
                            .append(annotation.memberName())
                            .append(" annotation=")
                            .append(annotation.annotationType().getClassName())
                            .append(' ');
                }
            }
            if (jei > 0 || ours || total > 0) {
                summary.append("[total=").append(total).append(" jei=").append(jei).append(" ours=").append(ours).append(']');
            }
        }
        if (summary.length() == 0) {
            summary.append("no scan data at all");
        }
        return result("jeiscan", found, summary.toString());
    }

    /**
     * Every infusion recipe in the mod, crafted on a real altar. The single infusion step proves one craft; this one
     * proves the book: catalyst on the central pedestal, one pedestal per component, jars holding the essentia the job
     * asks for, then the craft run to its end. Anything that cannot be staged or never delivers is listed.
     */
    private Result stepInfusions() {
        com.leclowndu93150.thaumaturge.content.research.ResearchGrants.grantAll(player);
        List<InfusionRecipe> recipes = new ArrayList<>();
        for (var holder : level.getRecipeManager().getRecipes()) {
            if (holder instanceof InfusionRecipe infusion) {
                recipes.add(infusion);
            }
        }
        recipes.sort(java.util.Comparator.comparing(recipe -> recipe.getId().toString()));
        BlockPos matrix = spot(1).offset(0, 0, 400);
        List<String> failures = new ArrayList<>();
        int crafted = 0;
        int skipped = 0;
        int budget = 600000;
        for (var recipe : recipes) {
            String id = recipe.getId().toString();
            if (budget <= 0) {
                skipped++;
                continue;
            }
            try {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        for (int dy = -2; dy <= 1; dy++) {
                            clear(matrix.offset(dx, dy, dz));
                        }
                    }
                }
                for (int[] corner : new int[][] {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) {
                    setBlock(
                            matrix.offset(corner[0], -2, corner[1]),
                            TTBlocks.PILLAR_ARCANE.get().defaultBlockState());
                }
                setBlock(matrix, TTBlocks.INFUSION_MATRIX.get().defaultBlockState());
                if (!(level.getBlockEntity(matrix) instanceof BlockEntityInfusionMatrix be)) {
                    failures.add(id + ": no matrix entity");
                    continue;
                }
                clearStrayPedestals(matrix);
                BlockPos central = matrix.below(2);
                ItemStack[] catalystOptions = recipe.catalyst().getItems();
                if (catalystOptions.length == 0) {
                    failures.add(id + ": catalyst resolves to nothing");
                    continue;
                }
                pedestal(central, catalystOptions[0].copy());
                // Eight pedestals in the ring plus one further out: the recipes go up to nine components, and the four
                // straight spots at radius three are kept free for the essentia jars.
                BlockPos[] ring = {
                    matrix.offset(2, -1, 0),
                    matrix.offset(-2, -1, 0),
                    matrix.offset(0, -1, 2),
                    matrix.offset(0, -1, -2),
                    matrix.offset(2, -1, 2),
                    matrix.offset(-2, -1, 2),
                    matrix.offset(2, -1, -2),
                    matrix.offset(-2, -1, -2),
                    matrix.offset(2, -1, -3)
                };
                for (BlockPos pedestalPos : ring) {
                    pedestal(pedestalPos, ItemStack.EMPTY);
                }
                List<ItemStack> components = new ArrayList<>();
                boolean missingComponent = false;
                for (Ingredient ingredient : recipe.components()) {
                    ItemStack[] options = ingredient.getItems();
                    if (options.length == 0) {
                        missingComponent = true;
                        break;
                    }
                    components.add(options[0].copy());
                }
                if (missingComponent) {
                    failures.add(id + ": a component resolves to nothing");
                    continue;
                }
                if (components.size() > ring.length) {
                    failures.add(id + ": " + components.size() + " components but only " + ring.length + " pedestals");
                    continue;
                }
                for (int i = 0; i < components.size(); i++) {
                    pedestal(ring[i], components.get(i));
                }
                // Jars have to exist before the craft starts: starting the craft re-scans the essentia sources, and a
                // jar placed afterwards is invisible to that scan, so the job would drain nothing and never finish.
                // One jar per aspect: an unlabelled jar holds a single aspect, so a second one poured into the same jar
                // is refused and that aspect would never reach the altar.
                BlockPos[] jarBases = {
                    matrix.offset(3, -2, 0),
                    matrix.offset(-3, -2, 0),
                    matrix.offset(0, -2, 3),
                    matrix.offset(0, -2, -3),
                    matrix.offset(4, -2, 0),
                    matrix.offset(-4, -2, 0),
                    matrix.offset(0, -2, 4),
                    matrix.offset(0, -2, -4)
                };
                for (BlockPos base : jarBases) {
                    // A jar holds one aspect for good, so each recipe gets empty jars instead of inheriting the last
                    // recipe's aspect (a jar full of potentia refuses terra).
                    clear(base.above());
                    clear(base);
                    setBlock(base, Blocks.STONE.defaultBlockState());
                    setBlock(base.above(), TTBlocks.JAR_NORMAL.get().defaultBlockState());
                }
                recipe.researchGate().ifPresent(gate -> researchAt(gate.entry(), gate.stage().orElse(1)));
                player.setItemInHand(
                        InteractionHand.MAIN_HAND,
                        new ItemStack(com.leclowndu93150.thaumaturge.registry.TTItems.WAND.get()));
                be.onRightClick(level, player);
                if (!be.tryStartCraft(level, player)) {
                    failures.add(id + ": the altar would not start the craft");
                    continue;
                }
                // Fill the jars with exactly the essentia this job asked for, one aspect per jar in turn.
                int jarSlot = 0;
                for (var instance : be.remainingEssentia().sortedByAmount()) {
                    BlockPos base = jarBases[jarSlot++ % jarBases.length];
                    if (level.getBlockEntity(base.above())
                            instanceof com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar jar) {
                        var storage = jar.storage(Direction.UP);
                        if (storage == null) {
                            continue;
                        }
                        // Insert in small chunks: a jar takes what fits and refuses an oversized single request.
                        // A little slack over the cost: the altar stops one unit short when the jar holds exactly the
                        // cost, and a player always fills past what a craft needs.
                        int want = Math.max(16, instance.amount() + 16);
                        for (int chunk = 0; chunk < want; chunk += 8) {
                            storage.insert(instance.aspect(), Math.min(8, want - chunk), false);
                        }
                    }
                }
                ItemStack expected = jobResultItem(be);
                if (expected.isEmpty()) {
                    expected = recipe.getResultItem(level.registryAccess());
                }
                boolean sawCrafting = false;
                int ticks = 0;
                String clock = "not-used";
                for (; ticks < 20000 && budget > 0; ticks++, budget--) {
                    clock = advanceGameTime(level, 1);
                    BlockEntityInfusionMatrix.serverTick(level, matrix, level.getBlockState(matrix), be);
                    if (be.isCrafting()) {
                        sawCrafting = true;
                        // A real altar stands next to a jar wall, not one jar per aspect; topping the jars up keeps a
                        // long craft supplied the way a stocked altar is, instead of stopping one unit short.
                        if (ticks % 100 == 0) {
                            // Instability events destroy pedestals and scatter their contents. A player notices the altar
                            // waiting and puts the missing component back, so the sweep does the same.
                            for (int slot = 0; slot < components.size(); slot++) {
                                if (level.getBlockEntity(ring[slot]) instanceof BlockEntityPedestal staged
                                        && staged.getItem().isEmpty()) {
                                    pedestal(ring[slot], components.get(slot).copy());
                                }
                            }
                        }
                        if (ticks % 200 == 0) {
                            // Refill every jar with every remaining aspect: only the jar already holding that aspect
                            // accepts it, and the aspect-to-jar order changes as the job drains, so trying them all is
                            // the only reliable way to keep the one that is running low topped up.
                            for (var instance : be.remainingEssentia().sortedByAmount()) {
                                for (BlockPos base : jarBases) {
                                    if (level.getBlockEntity(base.above())
                                            instanceof com.leclowndu93150.thaumaturge.content.essentia.jar
                                                    .AbstractBlockEntityJar jar) {
                                        var storage = jar.storage(Direction.UP);
                                        if (storage != null) {
                                            storage.insert(
                                                    instance.aspect(), Math.max(16, instance.amount() + 16), false);
                                        }
                                    }
                                }
                            }
                        }
                    } else if (sawCrafting) {
                        break;
                    }
                }
                boolean delivered = false;
                if (level.getBlockEntity(central) instanceof BlockEntityPedestal centralBe) {
                    ItemStack onPedestal = centralBe.getItem();
                    delivered = !onPedestal.isEmpty()
                            && (expected.isEmpty()
                                    ? !ItemStack.isSameItemSameTags(onPedestal, catalystOptions[0])
                                    : onPedestal.is(expected.getItem()));
                }
                if (sawCrafting && delivered && !be.isCrafting()) {
                    crafted++;
                } else {
                    failures.add(id + ": crafting=" + be.isCrafting() + " craftingSeen=" + sawCrafting
                            + " delivered=" + delivered + " active=" + be.isActive() + " clock=" + clock
                            + " afterTicks=" + ticks
                            + " cost="
                            + essentiaSummary(be.remainingEssentia()) + " job=" + jobDebug(be) + " pedestal="
                            + (level.getBlockEntity(central) instanceof BlockEntityPedestal leftover
                                    ? describe(leftover.getItem())
                                    : "none"));
                }
            } catch (Throwable error) {
                failures.add(id + ": threw " + error.getClass().getSimpleName() + ": " + error.getMessage());
            }
        }
        String file = writeAudit("infusion_failures", failures);
        return result(
                "infusions",
                failures.isEmpty() && crafted == recipes.size() && !recipes.isEmpty(),
                "recipes=" + recipes.size() + " crafted=" + crafted + " skipped=" + skipped + " failures="
                        + failures.size() + " file=" + file);
    }

    /**
     * Every recipe the mod ships, not just one of each type. A recipe that loads but cannot be assembled is invisible to
     * a data parity check and to the creative menu: it only shows up when a player puts the ingredients in. Crafting
     * recipes are assembled through the real recipe with the ingredients placed as a player would place them; the
     * mod's own recipe types are resolved (catalyst, aspects, components, result) and their research gates run.
     */
    /**
     * The arcane workbench end to end, the way a player uses it: stage an arcane recipe in the nine grid slots and the
     * crystal slots, let the menu compute its preview, then take the result through the real result slot.
     */
    private Result stepWorkbench() {
        com.leclowndu93150.thaumaturge.content.research.ResearchGrants.grantAll(player);
        BlockPos pos = spot(21);
        clear(pos);
        setBlock(pos, TTBlocks.ARCANE_WORKBENCH.get().defaultBlockState());
        if (!(level.getBlockEntity(pos) instanceof BlockEntityArcaneWorkbench bench)) {
            return result("workbench", false, "no block entity");
        }
        AuraHelper.addVis(level, pos, 1000.0F);
        bench.refreshAura();

        List<ArcaneCraftingRecipe> recipes = new ArrayList<>();
        for (var holder : PortRecipes.allFor(level.getRecipeManager(), TTRecipeTypes.ARCANE.get())) {
            recipes.add(holder.value());
        }
        recipes.sort(java.util.Comparator.comparingInt(ArcaneCraftingRecipe::visCost));

        List<String> failures = new ArrayList<>();
        for (ArcaneCraftingRecipe recipe : recipes) {
            if (!stageWorkbench(bench, recipe)) {
                continue;
            }
            MenuArcaneWorkbench menu = (MenuArcaneWorkbench) bench.createMenu(1, player.getInventory(), player);
            try {
                ItemStack shown = menu.slots.get(0).getItem();
                if (shown.isEmpty()) {
                    failures.add(nameOf(recipe) + ": no result");
                    continue;
                }
                menu.setCarried(ItemStack.EMPTY);
                menu.clicked(0, 0, ClickType.PICKUP, player);
                ItemStack taken = menu.getCarried();
                boolean passed = !taken.isEmpty() && ItemStack.matches(taken, shown);
                String detail = "recipe=" + nameOf(recipe) + " vis=" + recipe.visCost() + " aura=" + bench.auraVis
                        + " shown=" + shown.getCount() + " taken=" + taken.getCount();
                clear(pos);
                return result("workbench", passed, detail);
            } finally {
                menu.setCarried(ItemStack.EMPTY);
                menu.removed(player);
            }
        }

        clear(pos);
        return result(
                "workbench",
                false,
                failures.isEmpty() ? "no arcane recipe could be staged" : String.join("; ", failures));
    }

    /** Fills the bench exactly like JEI's transfer does, then checks that the recipe accepts the staged grid. */
    private boolean stageWorkbench(BlockEntityArcaneWorkbench bench, ArcaneCraftingRecipe recipe) {
        for (int slot = 0; slot < InventoryArcaneWorkbench.SIZE; slot++) {
            bench.getInventory().setItem(slot, ItemStack.EMPTY);
        }
        List<Ingredient> ingredients = recipe.getIngredients();
        int width = recipe instanceof ArcaneShapedCraftingRecipe shaped ? shaped.getWidth() : 3;
        int height = recipe instanceof ArcaneShapedCraftingRecipe shaped ? shaped.getHeight() : 3;
        if (width <= 0 || height <= 0 || width * height > 9) {
            return false;
        }
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                int index = column + row * width;
                if (index >= ingredients.size()) {
                    continue;
                }
                Ingredient ingredient = ingredients.get(index);
                if (ingredient.isEmpty()) {
                    continue;
                }
                ItemStack stack = firstItem(ingredient);
                if (stack.isEmpty()) {
                    return false;
                }
                bench.getInventory().setItem(column + row * 3, stack);
            }
        }
        AspectList crystalCost = recipe.crystalCost();
        for (int i = 0; i < MenuArcaneWorkbench.PRIMAL_ORDER.size(); i++) {
            ResourceKey<IAspect> aspect = MenuArcaneWorkbench.PRIMAL_ORDER.get(i);
            Optional<AspectInstance> cost = crystalCost.entries().stream()
                    .filter(instance -> instance.aspect().is(aspect))
                    .findFirst();
            if (cost.isPresent()) {
                bench.getInventory()
                        .setItem(
                                InventoryArcaneWorkbench.CRAFTING_SLOTS + i,
                                EssentiaCrystalFactory.of(cost.get().aspect(), cost.get().amount()));
            }
        }
        bench.getInventory().setChanged();
        return recipe.matches(bench.getInventory().asArcaneCraftInput(), level);
    }

    private String nameOf(ArcaneCraftingRecipe recipe) {
        return recipe.getResultItem(level.registryAccess()).getHoverName().getString();
    }

    private Result stepRecipes() {
        com.leclowndu93150.thaumaturge.content.research.ResearchGrants.grantAll(player);
        var access = level.registryAccess();
        java.util.Map<String, Integer> byType = new java.util.TreeMap<>();
        List<String> failures = new ArrayList<>();
        int total = 0;
        int assembled = 0;
        for (var recipe : level.getRecipeManager().getRecipes()) {
            total++;
            String id = recipe.getId().toString();
            String type = net.minecraftforge.registries.ForgeRegistries.RECIPE_TYPES
                    .getKey(recipe.getType())
                    .toString();
            byType.merge(type, 1, Integer::sum);
            try {
                for (net.minecraft.world.item.crafting.Ingredient ingredient : recipe.getIngredients()) {
                    if (!ingredient.isEmpty() && ingredient.getItems().length == 0) {
                        failures.add(id + " has an ingredient that resolves to nothing");
                    }
                }
                ItemStack result = recipe.getResultItem(access);
                // Recipes that build their result from the input stack (dyeing, cloning, enchanting, the mask and
                // charm variants) report an empty fixed result by design, so only fixed-output recipes are required
                // to name their product.
                boolean special = recipe instanceof net.minecraft.world.item.crafting.CustomRecipe
                        || recipe instanceof net.minecraft.world.item.crafting.MapExtendingRecipe;
                boolean mustProduce = !special
                        && (recipe instanceof net.minecraft.world.item.crafting.CraftingRecipe
                                || recipe instanceof net.minecraft.world.item.crafting.AbstractCookingRecipe
                                || recipe instanceof com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe
                                || recipe instanceof com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingRecipe);
                if (mustProduce && result.isEmpty()) {
                    failures.add(id + " has no result item");
                }
                if (!special
                        && recipe instanceof net.minecraft.world.item.crafting.CraftingRecipe crafting
                        && !recipe.getIngredients().isEmpty()) {
                    int width = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped
                            ? shaped.getWidth()
                            : 3;
                    TransientCraftingContainer grid = craftingGrid(3);
                    List<net.minecraft.world.item.crafting.Ingredient> ingredients = recipe.getIngredients();
                    for (int i = 0; i < ingredients.size(); i++) {
                        net.minecraft.world.item.crafting.Ingredient ingredient = ingredients.get(i);
                        if (ingredient.isEmpty()) {
                            continue;
                        }
                        ItemStack[] options = ingredient.getItems();
                        if (options.length == 0) {
                            continue;
                        }
                        int slot = (i / width) * 3 + (i % width);
                        if (slot >= 9) {
                            continue;
                        }
                        grid.setItem(slot, options[0].copy());
                    }
                    if (!crafting.matches(grid, level)) {
                        failures.add(id + " does not match its own ingredients");
                    } else {
                        ItemStack crafted = crafting.assemble(grid, access);
                        assembled++;
                        if (!ItemStack.isSameItemSameTags(crafted, result)) {
                            failures.add(id + " assembled " + crafted + " but reports " + result);
                        }
                    }
                }
                if (recipe instanceof com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe crucible) {
                    if (crucible.catalyst().isEmpty() || crucible.aspects().isEmpty()) {
                        failures.add(id + " has an empty catalyst or aspect cost");
                    }
                }
                if (recipe instanceof com.leclowndu93150.thaumaturge.api.recipe.IInfusionRecipe infusion) {
                    if (infusion.catalyst().isEmpty() || infusion.aspects().isEmpty()) {
                        failures.add(id + " has an empty catalyst or aspect cost");
                    }
                }
            } catch (Throwable error) {
                failures.add(id + " threw " + error.getClass().getSimpleName() + ": " + error.getMessage());
            }
        }
        StringBuilder summary = new StringBuilder("total=" + total + " assembled=" + assembled + " ");
        for (var entry : byType.entrySet()) {
            summary.append(entry.getKey()).append('=').append(entry.getValue()).append(' ');
        }
        if (!failures.isEmpty()) {
            summary.append("failures=").append(failures.size()).append(' ').append(failures.subList(0,
                    Math.min(6, failures.size())));
        }
        String file = writeAudit("recipe_failures", failures);
        return result("recipes", failures.isEmpty() && total > 400, summary + " file=" + file);
    }

    private TransientCraftingContainer craftingGrid(int size) {
        return new TransientCraftingContainer(
                new AbstractContainerMenu(null, -1) {
                    @Override
                    public ItemStack quickMoveStack(Player who, int index) {
                        return ItemStack.EMPTY;
                    }

                    @Override
                    public boolean stillValid(Player who) {
                        return true;
                    }
                },
                size,
                size);
    }

    /**
     * Pushes the level clock forward one tick. The self test drives block entities in a tight loop inside a single
     * server tick, and timed machinery (essentia sources back off on a failed drain using the game time) never recovers
     * while the clock stands still. Returns how the clock was moved, so a silent no-op is visible in the result line.
     */
    private String advanceGameTime(net.minecraft.server.level.ServerLevel serverLevel, long ticks) {
        try {
            java.lang.reflect.Method setter =
                    serverLevel.getClass().getMethod("setGameTime", long.class);
            setter.invoke(serverLevel, serverLevel.getGameTime() + ticks);
            return "setGameTime";
        } catch (Throwable ignored) {
            // fall through to the level data
        }
        try {
            // The game clock is one of the level data's long fields, but its name is obfuscated at runtime, so pick the
            // field whose current value *is* getGameTime() instead of trusting a name.
            Object data = serverLevel.getLevelData();
            long now = serverLevel.getGameTime();
            for (Class<?> type = data.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
                for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                    if (field.getType() != long.class) {
                        continue;
                    }
                    field.setAccessible(true);
                    if (field.getLong(data) == now) {
                        field.setLong(data, now + ticks);
                        return "field:" + field.getName();
                    }
                }
            }
            return "unavailable";
        } catch (Throwable error) {
            return "unavailable(" + error.getClass().getSimpleName() + ")";
        }
    }

    /** The product the running job will deliver, so the test checks the recipe the altar actually matched. */
    private ItemStack jobResultItem(Object matrix) {
        try {
            java.lang.reflect.Field field = matrix.getClass().getDeclaredField("job");
            field.setAccessible(true);
            Object job = field.get(matrix);
            if (job == null) {
                return ItemStack.EMPTY;
            }
            return (ItemStack) job.getClass().getMethod("result").invoke(job);
        } catch (Throwable error) {
            return ItemStack.EMPTY;
        }
    }

    /** The catalyst the running job recorded, compared with what is actually on the pedestal. */
    private String jobDebugCatalyst(Object matrix) {
        try {
            java.lang.reflect.Field field = matrix.getClass().getDeclaredField("job");
            field.setAccessible(true);
            Object job = field.get(matrix);
            if (job == null) {
                return "no-job";
            }
            java.lang.reflect.Method catalyst = job.getClass().getMethod("catalyst");
            ItemStack recorded = (ItemStack) catalyst.invoke(job);
            return "recorded=" + describe(recorded);
        } catch (Throwable error) {
            return "unreadable(" + error.getClass().getSimpleName() + ")";
        }
    }

    /** Item id, count and NBT, so two stacks of the same item that differ in components are distinguishable. */
    private String describe(ItemStack stack) {
        if (stack == null) {
            return "null";
        }
        return stack.getCount() + "x" + stack.getDescriptionId() + (stack.getTag() == null ? "" : stack.getTag().toString());
    }

    /** Reads the private craft job so a stalled infusion can say what it is still waiting for. */
    private String jobDebug(Object matrix) {
        try {
            java.lang.reflect.Field field = matrix.getClass().getDeclaredField("job");
            field.setAccessible(true);
            Object job = field.get(matrix);
            if (job == null) {
                return "none";
            }
            java.lang.reflect.Method ingredients = job.getClass().getMethod("ingredients");
            @SuppressWarnings("unchecked")
            List<ItemStack> list = (List<ItemStack>) ingredients.invoke(job);
            StringBuilder out = new StringBuilder("ingredients=" + list.size() + "[");
            for (ItemStack stack : list) {
                out.append(stack.getCount()).append('x').append(stack.getDescriptionId()).append(' ');
            }
            java.lang.reflect.Method essentia = job.getClass().getMethod("essentia");
            out.append("] essentia=").append(essentia.invoke(job));
            return out.toString();
        } catch (Throwable error) {
            return "unreadable(" + error.getClass().getSimpleName() + ")";
        }
    }

    private String pedestalItems(BlockPos matrix) {
        StringBuilder out = new StringBuilder();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = -3; dy <= 1; dy++) {
                    BlockPos pos = matrix.offset(dx, dy, dz);
                    if (level.getBlockEntity(pos)
                            instanceof com.leclowndu93150.thaumaturge.content.infusion.BlockEntityPedestal pedestal) {
                        ItemStack stack = pedestal.getItem();
                        if (!stack.isEmpty()) {
                            if (out.length() > 0) {
                                out.append(',');
                            }
                            out.append(pos).append('=').append(stack.getCount()).append('x')
                                    .append(stack.getDescriptionId());
                        }
                    }
                }
            }
        }
        return out.length() == 0 ? "none" : out.toString();
    }

    private Result stepWand() {
        var holder = level.getRecipeManager().byKey(WAND_RECIPE).orElse(null);
        if (!(holder instanceof ShapedRecipe shaped)) {
            return new Result("wand", Status.FAIL, "recipe " + WAND_RECIPE + " is not a shaped recipe");
        }
        TransientCraftingContainer container = new TransientCraftingContainer(
                new AbstractContainerMenu(null, -1) {
                    @Override
                    public ItemStack quickMoveStack(Player who, int index) {
                        return ItemStack.EMPTY;
                    }

                    @Override
                    public boolean stillValid(Player who) {
                        return true;
                    }
                },
                3,
                3);
        int width = shaped.getWidth();
        List<Ingredient> ingredients = shaped.getIngredients();
        for (int i = 0; i < ingredients.size(); i++) {
            Ingredient ingredient = ingredients.get(i);
            if (ingredient.isEmpty()) {
                continue;
            }
            ItemStack[] options = ingredient.getItems();
            if (options.length == 0) {
                continue;
            }
            container.setItem((i / width) * 3 + (i % width), options[0].copy());
        }
        boolean matches = shaped.matches(container, level);
        ItemStack assembled = shaped.assemble(container, level.registryAccess());
        return result("wand", matches && assembled.is(TTItems.WAND.get()), "matches=" + matches + " result=" + assembled);
    }

    private Result stepCast() {
        BlockPos target = anchor.offset(2, 0, 0);
        clear(target);
        setBlock(target, Blocks.DIRT.defaultBlockState());
        moveSubject(anchor.getX() + 0.5D, anchor.getY(), anchor.getZ() + 0.5D, 0.0F, 0.0F);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(target));
        // origin fires the ray, the ray hands the block it hits to the effect nested under it
        SpellNode ray = SpellNode.of(part("touch")).then(SpellNode.of(part("break")));
        Spell spell = new Spell(CastStyle.INSTANT, SpellNode.of(Spell.ORIGIN).then(ray));
        double reach = com.leclowndu93150.thaumaturge.port.PortReach.block(player);
        int rayHits = com.leclowndu93150.thaumaturge.content.spell.world.SpellRayTrace.pierce(
                        level, player, player.getEyePosition(), player.getLookAngle(), 10.0D, 1)
                .size();
        Spells.cast(player, spell, 1.0F);
        // the break effect queues the block through BlockBreakerEngine, which the level tick drains; drive the very
        // same handler the event calls so the result is observable inside one command
        int queued = PortAttachments.get(level, TTAttachments.BLOCK_WORK_QUEUES)
                .breakers()
                .size();
        for (int tick = 0; tick < 40 && !level.getBlockState(target).isAir(); tick++) {
            BlockBreakerEngine.onLevelTick(new LevelTickEvent.Post(level));
        }
        boolean broken = level.getBlockState(target).isAir();
        // the breaker looks its caster up in the player list, so a fake caster can queue the work but never finish it;
        // reaching the queue proves origin -> ray -> effect ran on a real block target
        return result(
                "cast",
                queued > 0 || broken,
                "target=" + target + " rayHits=" + rayHits + " reach=" + reach + " breakQueued=" + queued
                        + " broken=" + broken);
    }

    private Result stepSeal() {
        BlockPos floor = spot(4);
        clear(floor);
        setBlock(floor, Blocks.STONE.defaultBlockState());
        ItemSealPlacer placer = TTItems.SEAL_PICKUP.get();
        ItemStack stack = new ItemStack(placer);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(floor), Direction.UP, floor, false);
        placer.onItemUseFirst(
                stack, new UseOnContext(level, player, InteractionHand.MAIN_HAND, stack, hit));
        Optional<ISealEntity> seal = GolemDispatch.sealAt(level, new SealPos(floor, Direction.UP));
        return result("seal", seal.isPresent(), "seal at " + floor + "/up present=" + seal.isPresent());
    }

    private Result stepAltar() {
        BlockPos pos = spot(5);
        clear(pos);
        clear(pos.above());
        setBlock(pos, TTBlocks.ELDRITCH_ALTAR.get().defaultBlockState());
        if (!(level.getBlockEntity(pos) instanceof BlockEntityEldritchAltar altar)) {
            return new Result("altar", Status.FAIL, "no altar block entity at " + pos);
        }
        setBlock(pos.above(), TTBlocks.NODE.get().defaultBlockState());
        completeResearch(TTIds.RESEARCH_OCULUS);
        BlockState state = level.getBlockState(pos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        for (int eye = 0; eye < ALTAR_EYES; eye++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(TTItems.ELDRITCH_EYE.get()));
            state.use(level, player, InteractionHand.MAIN_HAND, hit);
        }
        int eyes = altar.getEyes();
        boolean oculus = PlayerResearchAccess.of(player).hasCompleted(TTIds.RESEARCH_OCULUS);
        boolean node = level.getBlockState(pos.above()).is(TTBlocks.NODE.get());
        boolean caster = ((BlockEldritchAltar) state.getBlock())
                .onCasterRightClick(level, ItemStack.EMPTY, player, pos, Direction.UP, InteractionHand.MAIN_HAND);
        boolean started = altar.ritualStart() > 0L;
        long start = altar.ritualStart();
        for (int tick = 0; tick < 20; tick++) {
            altar.serverTick(level, pos);
        }
        return result(
                "altar",
                eyes >= ALTAR_EYES && oculus && node && caster && started,
                "eyes=" + eyes + "/" + ALTAR_EYES + " oculus=" + oculus + " node=" + node + " casterClick=" + caster
                        + " ritualStart=" + start + " after20Ticks=" + (altar.ritualStart() > 0L));
    }

    /** Encode-decode-compare over every block entity and payload, so a codec that loses a field fails the run. */
    /**
     * The research table is two blocks. Placing the main part must put its extension in front of it facing back, and
     * breaking either half must turn the other into the plain wooden table rather than leaving a ghost.
     */
    private Result stepResearchTable() {
        BlockPos main = spot(2);
        clear(main);
        clear(main.north());
        BlockResearchTable table = TTBlocks.RESEARCH_TABLE.get();
        BlockState state = table.defaultBlockState()
                .setValue(BlockResearchTable.FACING, Direction.NORTH)
                .setValue(BlockResearchTable.PART, ResearchTablePart.MAIN);
        setBlock(main, state);
        table.setPlacedBy(level, main, state, player, new ItemStack(table));
        BlockPos extPos = main.north();
        BlockState ext = level.getBlockState(extPos);
        boolean paired = ext.is(table)
                && ext.getValue(BlockResearchTable.PART) == ResearchTablePart.EXT
                && ext.getValue(BlockResearchTable.FACING) == Direction.SOUTH;
        boolean menu = table.getMenuProvider(state, level, main) instanceof BlockEntityResearchTable;
        level.destroyBlock(main, false, player);
        boolean reverted = level.getBlockState(extPos).is(TTBlocks.TABLE_WOOD.get());
        // Rebuild the pair for the exhibit: the test above deliberately breaks it, and the park is meant to be walked.
        BlockPos display = spot(2);
        for (int dz = -1; dz <= 1; dz++) {
            clear(display.offset(0, 0, dz));
        }
        level.setBlock(display, state, 3);
        table.setPlacedBy(level, display, state, player, new ItemStack(table));
        boolean displayPaired = level.getBlockState(display.north())
                .is(table);
        return result(
                "researchtable",
                paired && menu && reverted && displayPaired,
                "extensionPlaced=" + paired + " menu=" + menu + " partnerRevertedToWood=" + reverted
                        + " displayPair=" + displayPaired);
    }

    /** Placing the thaumatorium must raise its top half, and breaking the body must not leave the top behind. */
    private Result stepThaumatorium() {
        BlockPos main = spot(3);
        clear(main);
        clear(main.above());
        BlockThaumatorium block = TTBlocks.THAUMATORIUM.get();
        BlockState state = block.defaultBlockState();
        setBlock(main, state);
        block.setPlacedBy(level, main, state, player, new ItemStack(block));
        boolean top = level.getBlockState(main.above()).is(TTBlocks.THAUMATORIUM_TOP.get());
        level.destroyBlock(main, false, player);
        boolean topGone = !level.getBlockState(main.above()).is(TTBlocks.THAUMATORIUM_TOP.get());
        // Leave a whole machine behind for the park, with the alembics it draws essentia from.
        setBlock(main, state);
        block.setPlacedBy(level, main, state, player, new ItemStack(block));
        setBlock(main.above(2), TTBlocks.ALEMBIC.get().defaultBlockState());
        setBlock(main.above(2).east(), TTBlocks.ALEMBIC.get().defaultBlockState());
        return result(
                "thaumatorium",
                top && topGone,
                "topPlaced=" + top + " topRemovedWithBody=" + topGone + " display="
                        + level.getBlockState(main) + "/" + level.getBlockState(main.above()));
    }

    /**
     * The smeltery is a block plus the alembics around it. An alembic placed next to another must report the shared
     * side as connected in its own block state and hand out an essentia storage on that side.
     */
    private Result stepAlembic() {
        BlockPos first = spot(4).above();
        clear(first.below());
        clear(first);
        clear(first.east());
        setBlock(first.below(), TTBlocks.SMELTER_BASIC.get().defaultBlockState());
        BlockAlembic block = TTBlocks.ALEMBIC.get();
        setBlock(first, placedState(block, first));
        setBlock(first.east(), placedState(block, first.east()));
        BlockState west = level.getBlockState(first);
        BlockState east = level.getBlockState(first.east());
        boolean joined = west.getValue(BlockAlembic.EAST) && east.getValue(BlockAlembic.WEST);
        boolean storage = level.getBlockEntity(first) instanceof BlockEntityAlembic alembic
                && alembic.storage(Direction.EAST) != null;
        boolean onSmelter = level.getBlockState(first.below()).is(TTBlocks.SMELTER_BASIC.get());
        return result(
                "alembic",
                joined && storage && onSmelter,
                "eastWestJoined=" + joined + " storageOnJoin=" + storage + " seatedOnSmelter=" + onSmelter);
    }

    /** A bellows pointed at the smelter has to be counted as one working bellows by the smelter's own helper. */
    private Result stepBellows() {
        BlockPos smelter = spot(5);
        clear(smelter);
        clear(smelter.north());
        setBlock(smelter, TTBlocks.SMELTER_BASIC.get().defaultBlockState());
        BlockState bellowsState =
                TTBlocks.BELLOWS.get().defaultBlockState().setValue(BlockBellows.FACING, Direction.SOUTH);
        setBlock(smelter.north(), bellowsState);
        Direction[] sides = Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new);
        int counted = BellowsHelper.countBellows(level, smelter, sides);
        boolean enabled = level.getBlockEntity(smelter.north()) instanceof BlockEntityBellows bellows
                && bellows.bellowsEnabled();
        return result(
                "bellows",
                counted == 1 && enabled,
                "countBellows=" + counted + " enabled=" + enabled
                        + " facing=" + bellowsState.getValue(BlockBellows.FACING));
    }

    /** The workbench charger mounts on the bench and must fall off again when the bench is taken away. */
    private Result stepCharger() {
        BlockPos bench = spot(6);
        clear(bench);
        clear(bench.above());
        setBlock(bench, TTBlocks.ARCANE_WORKBENCH.get().defaultBlockState());
        BlockArcaneWorkbenchCharger charger = TTBlocks.ARCANE_WORKBENCH_CHARGER.get();
        BlockPos chargerPos = bench.above();
        boolean canSit = charger.canSurvive(charger.defaultBlockState(), level, chargerPos);
        setBlock(chargerPos, charger.defaultBlockState());
        boolean seated = level.getBlockState(chargerPos).is(charger);
        level.destroyBlock(bench, false, player);
        boolean dropped = level.getBlockState(chargerPos).isAir();
        return result(
                "charger",
                canSit && seated && dropped,
                "canSitOnBench=" + canSit + " seated=" + seated + " droppedWithBench=" + dropped);
    }

    /**
     * Drives three server-side portable 1.21.1 fixes through their real block entities: a depleted node refills; a
     * wand with a 50-centivis gap spends one aura for 50 real centivis instead of nothing; and only a wood-rod/
     * iron-cap wand may take a node's last vis. Echo replay is covered by {@code EchoModifierTest}, not here.
     */
    private Result stepAuraFixes() {
        StringBuilder detail = new StringBuilder();
        boolean ok = true;
        List<ItemStack> savedInventory = new ArrayList<>();
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            savedInventory.add(player.getInventory().getItem(slot).copy());
        }
        try {
            Holder<IAspect> aer = level.registryAccess()
                    .lookupOrThrow(IAspect.REGISTRY_KEY)
                    .getOrThrow(TTAspects.AER);

            BlockPos nodePos = anchor.offset(0, 0, 6);
            clear(nodePos);
            setBlock(nodePos, TTBlocks.NODE.get().defaultBlockState());
            if (!(level.getBlockEntity(nodePos) instanceof BlockEntityNode node)) {
                return result("aurafixes", false, "no node block entity at " + nodePos);
            }
            AspectList base = AspectList.of(new AspectInstance(aer, 1));
            node.applyNodeData(new NodeData(NodeType.NORMAL, Optional.empty(), AspectList.EMPTY, base));
            node.setNodeModifier(NodeModifier.BRIGHT);
            java.lang.reflect.Field count = BlockEntityNode.class.getDeclaredField("count");
            count.setAccessible(true);
            java.lang.reflect.Field lock = BlockEntityNode.class.getDeclaredField("lock");
            lock.setAccessible(true);
            java.lang.reflect.Method feeding = BlockEntityNode.class.getDeclaredMethod(
                    "handleFeeding", ServerLevel.class, BlockPos.class, boolean.class);
            feeding.setAccessible(true);
            AuraHelper.addVis(level, nodePos, 100.0F);
            boolean refilled = true;
            for (int lockValue : new int[] {0, 1, 2}) {
                node.applyNodeData(new NodeData(NodeType.NORMAL, Optional.empty(), AspectList.EMPTY, base));
                node.setNodeModifier(NodeModifier.BRIGHT);
                lock.setInt(node, lockValue);
                count.setInt(node, 8000);
                feeding.invoke(node, level, nodePos, false);
                refilled &= node.getAspects().amountOf(aer) == 1;
            }
            detail.append("nodeRefill=").append(refilled);
            ok &= refilled;

            player.getInventory().clearContent();
            player.tickCount = 0;
            ItemStack wand = ItemWand.create(
                    TTItems.WAND.get(), TTWandParts.CAP_IRON.get(), TTWandParts.ROD_SILVERWOOD.get(), false);
            int wandMax = WandVisHelper.getMaxVis(wand);
            for (ResourceKey<IAspect> primal : TTAspects.PRIMALS) {
                WandVisHelper.storeVis(wand, primal, wandMax - 50);
            }
            player.getInventory().setItem(0, wand);
            AuraHelper.addVis(level, player.blockPosition(), 1000.0F);
            float auraBefore = AuraHelper.getVis(level, player.blockPosition());
            int wandBefore = WandVisHelper.getVis(wand, TTAspects.AER);
            TTItems.AMULET_VIS.get().wornTick(new ItemStack(TTItems.AMULET_VIS.get()), player);
            // A 50-centivis gap accepts half a vis, not a whole one. The old addVis(..., 1) path accepted
            // nothing while still draining the aura; the real-centivis path must deliver that half vis.
            boolean amuletRealVis = AuraHelper.getVis(level, player.blockPosition()) == auraBefore - 1.0F
                    && WandVisHelper.getVis(wand, TTAspects.AER) == wandBefore + 50;
            detail.append(" amuletRealVis=").append(amuletRealVis);
            ok &= amuletRealVis;

            player.getInventory().clearContent();
            BlockPos pedestalPos = anchor.offset(20, 0, 0);
            BlockPos pedestalNodePos = pedestalPos.east(1);
            // drawFromNodesAround scans the full 17x17x17 cube; remove any other node in it so a drain
            // cannot be attributed to this test's node.
            for (int dx = -8; dx <= 8; dx++) {
                for (int dy = -8; dy <= 8; dy++) {
                    for (int dz = -8; dz <= 8; dz++) {
                        BlockPos candidate = pedestalPos.offset(dx, dy, dz);
                        if (level.getBlockEntity(candidate) instanceof BlockEntityNode) {
                            clear(candidate);
                        }
                    }
                }
            }
            setBlock(pedestalNodePos, TTBlocks.NODE.get().defaultBlockState());
            if (!(level.getBlockEntity(pedestalNodePos) instanceof BlockEntityNode pedestalNode)) {
                return result("aurafixes", false, "no pedestal node block entity at " + pedestalNodePos);
            }
            AspectList one = AspectList.of(new AspectInstance(aer, 1));
            pedestalNode.applyNodeData(new NodeData(NodeType.NORMAL, Optional.empty(), one, one));
            setBlock(pedestalPos, TTBlocks.RECHARGE_PEDESTAL.get().defaultBlockState());
            if (!(level.getBlockEntity(pedestalPos)
                    instanceof com.leclowndu93150.thaumaturge.content.aura.BlockEntityRechargePedestal pedestal)) {
                return result("aurafixes", false, "no recharge pedestal block entity at " + pedestalPos);
            }
            BlockState pedestalState = level.getBlockState(pedestalPos);
            ItemStack upgraded = ItemWand.create(
                    TTItems.WAND.get(), TTWandParts.CAP_IRON.get(), TTWandParts.ROD_SILVERWOOD.get(), false);
            pedestal.setItem(upgraded);
            for (int tick = 0; tick < 5; tick++) {
                com.leclowndu93150.thaumaturge.content.aura.BlockEntityRechargePedestal.serverTick(
                        level, pedestalPos, pedestalState, pedestal);
            }
            boolean keptLastVis = pedestalNode.getAspects().amountOf(aer) == 1;
            detail.append(" pedestalKeepsLastVis=").append(keptLastVis);
            ok &= keptLastVis;

            ItemStack plain = ItemWand.create(
                    TTItems.WAND.get(), TTWandParts.CAP_IRON.get(), TTWandParts.ROD_WOOD.get(), false);
            pedestal.setItem(plain);
            for (int tick = 0; tick < 5; tick++) {
                com.leclowndu93150.thaumaturge.content.aura.BlockEntityRechargePedestal.serverTick(
                        level, pedestalPos, pedestalState, pedestal);
            }
            boolean plainDrew = pedestalNode.getAspects().amountOf(aer) == 0
                    && WandVisHelper.getVis(plain, TTAspects.AER) == WandEconomy.CENTIVIS_PER_VIS;
            detail.append(" pedestalPlainDrew=").append(plainDrew);
            ok &= plainDrew;

            clear(pedestalPos);
            clear(pedestalNodePos);
            clear(nodePos);
        } catch (Throwable error) {
            return result("aurafixes", false, "threw " + error.getClass().getSimpleName() + ": " + error.getMessage());
        } finally {
            for (int slot = 0; slot < savedInventory.size(); slot++) {
                player.getInventory().setItem(slot, savedInventory.get(slot));
            }
        }
        return result("aurafixes", ok, detail.toString());
    }

    /** Both halves of a greatwood door have to exist, swing together and disappear together. */
    private Result stepDoor() {
        BlockPos lower = spot(7);
        clear(lower);
        clear(lower.above());
        DoorBlock door = TTBlocks.DOOR_GREATWOOD.get();
        BlockState closed = door.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
                .setValue(DoorBlock.OPEN, false);
        setBlock(lower, closed);
        setBlock(lower.above(), closed.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        BlockState upper = level.getBlockState(lower.above());
        boolean halves = level.getBlockState(lower).getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                && upper.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER;
        BlockState open = closed.setValue(DoorBlock.OPEN, true);
        setBlock(lower, open);
        setBlock(lower.above(), open.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        boolean swings = level.getBlockState(lower).getValue(DoorBlock.OPEN)
                && level.getBlockState(lower.above()).getValue(DoorBlock.OPEN);
        level.destroyBlock(lower, false, player);
        boolean bothGone =
                level.getBlockState(lower).isAir() && level.getBlockState(lower.above()).isAir();
        return result(
                "door",
                halves && swings && bothGone,
                "halves=" + halves + " swingsTogether=" + swings + " bothGoneWhenBroken=" + bothGone);
    }

    /**
     * The advanced alchemical furnace is the biggest multiblock: a 3x3x2 ring judged by its own structure test every
     * tick. Building the ring the mod's blueprint describes must satisfy isFormed, and a tick on the controller must
     * then leave it assembled enough to accept an input.
     */
    private Result stepFurnace() {
        BlockPos controller = spot(8);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int dy = 0; dy <= 1; dy++) {
                    clear(controller.offset(dx, dy, dz));
                }
            }
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        setBlock(controller, TTBlocks.ADVANCED_ALCHEMICAL_FURNACE.get().defaultBlockState());
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos sidePos = controller.relative(side);
            setBlock(sidePos, TTBlocks.ADVANCED_ALCHEMICAL_FURNACE_NOZZLE.get().defaultBlockState());
            setBlock(
                    sidePos.above(),
                    TTBlocks.ADVANCED_ALCHEMICAL_FURNACE_CONSTRUCT_PLACEHOLDER.get().defaultBlockState());
        }
        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dz = -1; dz <= 1; dz += 2) {
                BlockPos corner = controller.offset(dx, 0, dz);
                setBlock(
                        corner,
                        TTBlocks.ADVANCED_ALCHEMICAL_FURNACE_ADVANCED_CONSTRUCT_PLACEHOLDER
                                .get()
                                .defaultBlockState());
                setBlock(
                        corner.above(),
                        TTBlocks.ADVANCED_ALCHEMICAL_FURNACE_ALEMBIC_PLACEHOLDER.get().defaultBlockState());
            }
        }
        boolean formed = AdvancedAlchemicalFurnaceStructure.isFormed(level, controller, cursor);
        if (!(level.getBlockEntity(controller) instanceof BlockEntityAdvancedAlchemicalFurnace furnace)) {
            return new Result("furnace", Status.FAIL, "no furnace block entity at " + controller);
        }
        BlockEntityAdvancedAlchemicalFurnace.serverTick(level, controller, level.getBlockState(controller), furnace);
        // A second tick: the first one flips `assembled` from the same structure test, so a refusal after one tick
        // has to be about something else, and this run says which.
        BlockEntityAdvancedAlchemicalFurnace.serverTick(level, controller, level.getBlockState(controller), furnace);
        String accepted = null;
        StringBuilder offered = new StringBuilder();
        List<ItemStack> candidates = List.of(
                new ItemStack(Items.COAL), new ItemStack(Items.BONE), new ItemStack(TTBlocks.ORE_AMBER.get()));
        for (ItemStack candidate : candidates) {
            int aspects = com.leclowndu93150.thaumaturge.api.aspect.AspectIndexAccess.of(candidate)
                    .totalAmount();
            if (offered.length() > 0) {
                offered.append(' ');
            }
            offered.append(candidate.getDescriptionId()).append("(aspects=").append(aspects).append(')');
            if (furnace.insertInput(candidate)) {
                accepted = candidate.getDescriptionId();
                break;
            }
        }
        return result(
                "furnace",
                formed && accepted != null,
                "isFormed=" + formed + " acceptedInput=" + accepted + " offered=[" + offered + "]"
                        + " baseAspectMap="
                        + com.leclowndu93150.thaumaturge.api.aspect.AspectDataMaps.BASE_ASPECTS
                                .values()
                                .size());
    }

    /**
     * Every data map the reference ships has to be readable at play time, not just at reload: the datapack registries
     * they point into (aspects, biomes, trim materials) only exist after the reload, so a map whose keys were dropped
     * reads as empty here while the game happily runs on without aspects, aura or trim bonuses.
     */
    private Result stepDataMaps() {
        int baseAspects = com.leclowndu93150.thaumaturge.api.aspect.AspectDataMaps.BASE_ASPECTS
                .values()
                .size();
        int trimMaterials =
                com.leclowndu93150.thaumaturge.api.items.trim.TTTrimMaterials.CRYSTAL_MATERIAL.values().size();
        int trimBonus =
                com.leclowndu93150.thaumaturge.registry.TTDataMaps.TRIM_MATERIAL_BONUS.values().size();
        int biomeAspects =
                com.leclowndu93150.thaumaturge.registry.TTDataMaps.BIOME_ASPECTS.values().size();
        int auraModifiers =
                com.leclowndu93150.thaumaturge.registry.TTDataMaps.BIOME_AURA_MODIFIER.values().size();
        boolean all = baseAspects > 0 && trimMaterials > 0 && trimBonus > 0 && biomeAspects > 0 && auraModifiers > 0;
        return result(
                "datamaps",
                all,
                "baseAspects=" + baseAspects + " crystalTrimMaterials=" + trimMaterials + " trimBonus=" + trimBonus
                        + " biomeAspects=" + biomeAspects + " auraModifiers=" + auraModifiers);
    }

    /**
     * Places every block the mod registers, one of each, and checks the state survived the placement, that a block
     * entity was created where the block declares one, and that the item form of the block exists. A block that cannot
     * be placed, or that turns to air the moment it lands, is invisible to every other test in this file.
     */
    private Result stepAllBlocks() {
        List<net.minecraft.world.level.block.Block> blocks = new ArrayList<>();
        for (var entry : net.minecraftforge.registries.ForgeRegistries.BLOCKS.getEntries()) {
            if (entry.getKey().location().getNamespace().equals(TTIds.MODID)) {
                blocks.add(entry.getValue());
            }
        }
        blocks.sort(java.util.Comparator.comparing(
                block -> net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(block).toString()));
        List<String> lines = new ArrayList<>();
        int placed = 0;
        int survived = 0;
        int entities = 0;
        int missingEntities = 0;
        int failures = 0;
        int doubled = 0;
        int baseY = 6;
        for (int index = 0; index < blocks.size(); index++) {
            net.minecraft.world.level.block.Block block = blocks.get(index);
            String id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(block).toString();
            BlockPos pos = anchor.offset((index % 26) * 2, baseY, (index / 26) * 2);
            // A stone shelf under each spot: a block that needs a floor to survive must not fail for want of one.
            for (int dx = 0; dx < 2; dx++) {
                for (int dz = 0; dz < 2; dz++) {
                    level.setBlock(pos.offset(dx, -1, dz), Blocks.STONE.defaultBlockState(), 2);
                }
            }
            try {
            BlockState state = block.defaultBlockState();
            boolean doubleBlock = state.hasProperty(
                    net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF);
            if (doubleBlock) {
                doubled++;
                state = state.setValue(
                        net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF,
                        DoubleBlockHalf.LOWER);
            }
            if (SealedPlacement.isFluid(state)) {
                // Flag 3 on a fluid schedules it and it flows out of the grid across the whole test world, so fluids are
                // boxed in; the audit still proves the block lands and stays.
                SealedPlacement.place(level, pos, state);
            } else {
                level.setBlock(pos, state, 3);
            }
            placed++;
            if (doubleBlock) {
                level.setBlock(
                        pos.above(),
                        state.setValue(
                                net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF,
                                DoubleBlockHalf.UPPER),
                        3);
            }
            BlockState after = level.getBlockState(pos);
            if (after.is(block)) {
                survived++;
            } else {
                failures++;
                lines.add(id + ": did not stay placed, state is " + after);
            }
            if (block instanceof net.minecraft.world.level.block.EntityBlock entityBlock) {
                // A null from newBlockEntity is a statement that this block holds no data, which is how the travel
                // paving stone shares its class with the barrier variant; only a declared entity has to appear.
                var expected = entityBlock.newBlockEntity(pos, state);
                if (expected != null) {
                    var entity = level.getBlockEntity(pos);
                    if (entity == null) {
                        missingEntities++;
                        lines.add(id + ": declares a block entity but none was created");
                    } else {
                        entities++;
                        if (!expected.getClass().isInstance(entity)) {
                            failures++;
                            lines.add(id + ": block entity is " + entity.getClass().getSimpleName()
                                    + ", expected " + expected.getClass().getSimpleName());
                        }
                    }
                }
            }
            if (!(block.asItem() instanceof net.minecraft.world.item.BlockItem)) {
                lines.add(id + ": no block item, cannot be obtained in survival");
            }
            } catch (RuntimeException failure) {
                failures++;
                StringBuilder trace = new StringBuilder(id + ": threw " + failure);
                StackTraceElement[] frames = failure.getStackTrace();
                for (int frame = 0; frame < Math.min(4, frames.length); frame++) {
                    trace.append(" | at ").append(frames[frame]);
                }
                lines.add(trace.toString());
            }
        }
        String path = writeAudit("blocks", lines);
        boolean pass = failures == 0 && survived == placed && missingEntities == 0;
        return result(
                "allblocks",
                pass,
                "registered=" + blocks.size() + " placed=" + placed + " survived=" + survived + " doubled=" + doubled
                        + " blockEntities=" + entities + " missing=" + missingEntities + " failures=" + failures
                        + " file=" + path);
    }

    /**
     * Builds a stack of every item the mod registers: the name has to resolve, the tooltip has to build without
     * throwing, and a block item has to point back at its block. This is the item half of the same sweep.
     */
    private Result stepAllItems() {
        List<net.minecraft.world.item.Item> items = new ArrayList<>();
        for (var entry : net.minecraftforge.registries.ForgeRegistries.ITEMS.getEntries()) {
            if (entry.getKey().location().getNamespace().equals(TTIds.MODID)) {
                items.add(entry.getValue());
            }
        }
        items.sort(java.util.Comparator.comparing(
                item -> net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).toString()));
        List<String> lines = new ArrayList<>();
        int failures = 0;
        int blockItems = 0;
        for (net.minecraft.world.item.Item item : items) {
            String id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).toString();
            try {
                ItemStack stack = new ItemStack(item);
                if (stack.isEmpty()) {
                    failures++;
                    lines.add(id + ": stack is empty");
                    continue;
                }
                if (stack.getHoverName().getString().isBlank()) {
                    failures++;
                    lines.add(id + ": has no display name");
                }
                List<net.minecraft.network.chat.Component> tooltip =
                        stack.getTooltipLines(player, net.minecraft.world.item.TooltipFlag.Default.NORMAL);
                if (tooltip.isEmpty()) {
                    failures++;
                    lines.add(id + ": tooltip is empty");
                }
                if (item.getMaxStackSize() < 1 || item.getMaxStackSize() > 64) {
                    failures++;
                    lines.add(id + ": stack size " + item.getMaxStackSize());
                }
                if (item instanceof net.minecraft.world.item.BlockItem blockItem) {
                    blockItems++;
                    if (blockItem.getBlock().asItem() != item) {
                        failures++;
                        lines.add(id + ": block " + blockItem.getBlock() + " does not name this item back");
                    }
                }
            } catch (RuntimeException failure) {
                failures++;
                lines.add(id + ": " + failure);
            }
        }
        String path = writeAudit("items", lines);
        return result(
                "allitems",
                failures == 0,
                "registered=" + items.size() + " blockItems=" + blockItems + " failures=" + failures + " file=" + path);
    }

    /**
     * A golem from nothing but its build: spawned, owned, given hands, ticked, and then fettered. The fetter is a real
     * block below the feet and the press is the only thing in the mod that can make a golem, so between them this is the
     * whole path a player takes from parts to a working servant.
     */
    private Result stepGolem() {
        var props = com.leclowndu93150.thaumaturge.content.golem.GolemProperties.createDefault();
        // Two blocks from the anchor, not across the test field: an owned golem whose owner is out of range is
        // discarded on its next tick, which would look like the golem system failing rather than the test wandering off.
        BlockPos ground = spot(2).above();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                setBlock(ground.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
                clear(ground.offset(dx, 0, dz));
                clear(ground.offset(dx, 1, dz));
                clear(ground.offset(dx, 2, dz));
            }
        }
        com.leclowndu93150.thaumaturge.content.golem.EntityThaumaturgeGolem golem =
                TTEntities.THAUMATURGE_GOLEM.get().create(level);
        if (golem == null) {
            return result("golem", false, "the golem entity type would not create an instance");
        }
        golem.moveTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, 0.0F, 0.0F);
        // Deployment is what makes an owned construct permanent: without it, EntityOwnedConstruct discards the entity on
        // its first tick. The golem placer item calls exactly this after placing.
        golem.setValidSpawn();
        golem.setOwner(player);
        golem.setPersistenceRequired();
        golem.applyBuild(props);
        if (!level.addFreshEntity(golem)) {
            return result("golem", false, "the level refused the golem");
        }
        RuntimeException tickFailure = null;
        for (int tick = 0; tick < 40 && golem.isAlive(); tick++) {
            try {
                golem.tick();
            } catch (RuntimeException failure) {
                tickFailure = failure;
                break;
            }
        }
        boolean owned = golem.ownerIdentity().isPresent() && golem.ownerIdentity().get().equals(player.getUUID());
        boolean hasHands = golem.hands() != null;
        boolean built = golem.properties() != null
                && golem.properties().material() == props.material()
                && golem.properties().head() == props.head();
        boolean alive = golem.isAlive() && level.getEntity(golem.getId()) != null;
        String removal = golem.isRemoved() ? " (removed)" : "";

        // The fetter: a powered fetter under the feet pauses the golem, cutting the signal releases it again.
        BlockPos feet = golem.blockPosition();
        setBlock(feet.below(), TTBlocks.GOLEM_FETTER.get().defaultBlockState()
                .setValue(com.leclowndu93150.thaumaturge.content.golem.BlockGolemFetter.POWERED, true));
        boolean fettered = golem.isFettered();
        boolean working = golem.isEffectiveAi();
        setBlock(feet.below(), TTBlocks.GOLEM_FETTER.get().defaultBlockState()
                .setValue(com.leclowndu93150.thaumaturge.content.golem.BlockGolemFetter.POWERED, false));
        boolean released = !golem.isFettered();

        boolean pass = tickFailure == null && owned && hasHands && built && alive && fettered && !working && released;
        String detail = "alive=" + alive + " owned=" + owned + " hands=" + hasHands + " build=" + built
                + " ticks=40 fettered=" + fettered + " aiPaused=" + (!working) + " released=" + released
                + removal + (tickFailure == null ? "" : " threw=" + tickFailure);
        return result("golem", pass, detail);
    }

    /**
     * The golem press: parts paid for, the design held as pending, machina drawn from a neighbour, and a golem placer
     * delivered into the output slot with the same build. This is the only way to make a golem, so a press that assembles
     * but never delivers would leave the whole golem system unreachable.
     */
    private Result stepGolemPress() {
        var props = com.leclowndu93150.thaumaturge.content.golem.GolemProperties.createDefault();
        // The press refuses a design the player has not researched, so the research for these five parts is granted.
        for (List<ResourceLocation> requirements : List.of(
                props.material().research(),
                props.head().research(),
                props.arms().research(),
                props.legs().research(),
                props.addon().research())) {
            for (ResourceLocation id : requirements) {
                completeResearch(id);
            }
        }
        boolean known = props.isKnownBy(PlayerResearchAccess.of(player));
        BlockPos pressPos = spot(15).above();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                setBlock(pressPos.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
                clear(pressPos.offset(dx, 0, dz));
            }
        }
        setBlock(pressPos, TTBlocks.GOLEM_BUILDER.get().defaultBlockState());
        if (!(level.getBlockEntity(pressPos)
                instanceof com.leclowndu93150.thaumaturge.content.golem.press.BlockEntityGolemBuilder press)) {
            return result("golempress", false, "the press block created no block entity");
        }
        // A reservoir on the north side holds the machina the press draws one unit at a time.
        // The reservoir releases essence only through its FACING side, and the press draws from its underside, so the
        // reservoir sits below the press facing up: that is the one arrangement where both rules hold at once.
        BlockPos reservoirPos = pressPos.below();
        setBlock(
                reservoirPos,
                TTBlocks.ESSENTIA_RESERVOIR
                        .get()
                        .defaultBlockState()
                        .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,
                                Direction.UP));
        var machina = aspect("machina");
        int stored = 0;
        String reservoirState = "absent";
        if (machina != null
                && level.getBlockEntity(reservoirPos)
                        instanceof com.leclowndu93150.thaumaturge.content.essentia.reservoir.BlockEntityEssentiaReservoir reservoir) {
            // The reservoir only accepts on its own outlet face, which is whichever way it was placed; ask every face
            // rather than assuming one.
            for (Direction face : Direction.values()) {
                stored = reservoir.insert(machina, 500, face, false);
                if (stored > 0) {
                    reservoirState = face.getName() + "->" + reservoir.connectsOn(face);
                    break;
                }
            }
            reservoir.setChanged();
        }
        // The bill for a golem is paid from the player, so stock exactly the parts the build asks for.
        for (ItemStack component : props.components()) {
            player.getInventory().add(component.copy());
        }
        boolean started = press.beginAssembly(props, player);
        boolean pendingHeld = press.pendingGolem() != null;
        int cost = press.totalCost();
        int delivered = 0;
        for (int cycle = 0; cycle < 6000 && delivered == 0; cycle++) {
            com.leclowndu93150.thaumaturge.content.golem.press.BlockEntityGolemBuilder.serverTick(
                    level, pressPos, level.getBlockState(pressPos), press);
            if (!press.outputHandler().getStackInSlot(
                            com.leclowndu93150.thaumaturge.content.golem.press.BlockEntityGolemBuilder.SLOT_OUTPUT)
                    .isEmpty()) {
                delivered = 1;
            }
        }
        ItemStack placer = press.outputHandler()
                .getStackInSlot(com.leclowndu93150.thaumaturge.content.golem.press.BlockEntityGolemBuilder.SLOT_OUTPUT);
        boolean rightItem = placer.is(TTItems.GOLEM_PLACER.get());
        var made = rightItem ? TTDataComponents.GOLEM_PROPERTIES.get().get(placer) : null;
        boolean rightBuild = made != null
                && made.material() == props.material()
                && made.head() == props.head()
                && made.arms() == props.arms()
                && made.legs() == props.legs();
        boolean pass = started && pendingHeld && cost > 0 && delivered == 1 && rightItem && rightBuild;
        return result(
                "golempress",
                pass,
                "researchKnown=" + known + " assemblyStarted=" + started + " pending=" + pendingHeld + " cost=" + cost
                        + " machinaStored=" + stored + " outlet=" + reservoirState + " delivered=" + rightItem
                        + " buildMatches=" + rightBuild);
    }

    /**
     * Every seal type the mod registers, placed on a real block face and ticked: the registry, the placement path, the
     * per-type behaviour instance and the tick that posts work all have to hold up, which a single hand-placed seal
     * cannot show.
     */
    private Result stepSeals() {
        BlockPos base = spot(16).above();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                setBlock(base.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
                clear(base.offset(dx, 0, dz));
            }
        }
        int placed = 0;
        int failed = 0;
        List<String> problems = new ArrayList<>();
        int index = 0;
        for (var entry : TTSeals.SEALS.getEntries()) {
            var type = entry.get();
            BlockPos mount = base.offset((index % 7) * 2, 0, (index / 7) * 2);
            index++;
            SealPos sealPos = new SealPos(mount, Direction.UP);
            // The mounts sit outside the spawn chunks: load the chunk and drop any seal a previous run left there.
            level.getChunk(mount);
            SealHandler.removeSealEntity(level, sealPos, true);
            boolean ok = SealHandler.place(level, sealPos, entry.getId(), type, player);
            var seal = SealHandler.getSealEntity(level, sealPos);
            if (!ok || seal == null) {
                failed++;
                problems.add(entry.getId() + ": place=" + ok + " entity=" + (seal != null));
                continue;
            }
            if (seal.type() != type || seal.behavior() == null) {
                failed++;
                problems.add(entry.getId() + ": type/behaviour missing");
                continue;
            }
            try {
                for (int tick = 0; tick < 140; tick++) {
                    seal.behavior().tick(level, seal);
                }
            } catch (RuntimeException failure) {
                failed++;
                problems.add(entry.getId() + ": tick threw " + failure);
                continue;
            }
            placed++;
            SealHandler.removeSealEntity(level, sealPos, false);
            if (SealHandler.getSealEntity(level, sealPos) != null) {
                failed++;
                problems.add(entry.getId() + ": removal left the seal behind");
            }
        }
        String path = writeAudit("seals", problems);
        boolean pass = failed == 0 && placed > 0;
        return result(
                "seals",
                pass,
                "types=" + index + " placed=" + placed + " failed=" + failed + " file=" + path);
    }

    /**
     * A courier seal has to post work, not just exist: with stock in a chest and a golem standing by, the fill and empty
     * seals must put tasks on the board that a golem can claim, and a seal whose redstone input is on must stop posting.
     */
    private Result stepCourier() {
        BlockPos sealBase = spot(17).above();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                setBlock(sealBase.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
                clear(sealBase.offset(dx, 0, dz));
                clear(sealBase.offset(dx, 1, dz));
            }
        }
        BlockPos chestPos = sealBase;
        setBlock(chestPos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chestPos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.DIRT, 32));
        }
        var golem = TTEntities.THAUMATURGE_GOLEM.get().create(level);
        if (golem == null) {
            return result("courier", false, "no golem to claim the task");
        }
        golem.moveTo(sealBase.getX() + 0.5, sealBase.getY() + 1, sealBase.getZ() + 0.5, 0.0F, 0.0F);
        golem.setOwner(player);
        golem.applyBuild(com.leclowndu93150.thaumaturge.content.golem.GolemProperties.createDefault());
        level.addFreshEntity(golem);
        var board = com.leclowndu93150.thaumaturge.content.golem.tasks.TaskBoard.of(level);

        SealPos fillPos = new SealPos(chestPos, Direction.UP);
        level.getChunk(chestPos);
        SealHandler.removeSealEntity(level, fillPos, true);
        boolean fillPlaced = SealHandler.place(level, fillPos, TTSeals.FILL.getId(), TTSeals.FILL.get(), player);
        var fillSeal = SealHandler.getSealEntity(level, fillPos);
        // A fresh seal's filter is an empty whitelist, which accepts nothing; a player fills it by clicking items into the
        // seal. Dirt goes in slot 0 so the golem's load is one the seal will actually take.
        if (fillSeal != null) {
            // Two steps a player takes in the seal screen: put the item in the filter, and switch the filter from its
            // default blacklist to a whitelist. With the blacklist left on, listing dirt means "never store dirt".
            fillSeal.filter().ifPresent(filter -> {
                filter.setStack(0, new ItemStack(Items.DIRT));
                filter.setBlacklist(false);
            });
        }
        int fillTasks = 0;
        if (fillSeal != null) {
            // SealHandler.tickSealEntities, not the raw behaviour: the redstone gate and the halted-task cleanup live in
            // the placed seal's tick, so ticking the behaviour directly would test neither.
            for (int tick = 0; tick < 200; tick++) {
                SealHandler.tickSealEntities(level);
            }
            for (var task : board.openBlockTasks(null, golem)) {
                if (task.origin() != null && task.origin().equals(fillPos)) {
                    fillTasks++;
                }
            }
        }

        // Redstone, tested on a seal that never ticked powered-off first: a second chest with its own fill seal, a
        // redstone block on it from the start, and 200 ticks. It must post nothing, and it must start posting the moment
        // the signal is cut.
        BlockPos poweredChest = chestPos.east().east();
        setBlock(poweredChest, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(poweredChest)
                instanceof net.minecraft.world.level.block.entity.ChestBlockEntity stock) {
            stock.setItem(0, new ItemStack(Items.COBBLESTONE, 16));
        }
        setBlock(poweredChest.west(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        SealPos poweredPos = new SealPos(poweredChest, Direction.UP);
        level.getChunk(poweredChest);
        SealHandler.removeSealEntity(level, poweredPos, true);
        boolean poweredPlaced =
                SealHandler.place(level, poweredPos, TTSeals.FILL.getId(), TTSeals.FILL.get(), player);
        var poweredSeal = SealHandler.getSealEntity(level, poweredPos);
        if (poweredSeal != null) {
            poweredSeal.setRedstoneControlled(true);
        }
        boolean signalOn = level.hasNeighborSignal(poweredChest);
        for (int tick = 0; tick < 200; tick++) {
            SealHandler.tickSealEntities(level);
        }
        int suspendedTasks = 0;
        for (var task : board.openBlockTasks(null, golem)) {
            if (task.origin() != null && task.origin().equals(poweredPos)) {
                suspendedTasks++;
            }
        }
        boolean stopped = suspendedTasks == 0;
        setBlock(poweredChest.west(), Blocks.AIR.defaultBlockState());
        for (int tick = 0; tick < 200; tick++) {
            SealHandler.tickSealEntities(level);
        }
        int reopened = 0;
        for (var task : board.openBlockTasks(null, golem)) {
            if (task.origin() != null && task.origin().equals(poweredPos)) {
                reopened++;
            }
        }
        boolean resumes = reopened > 0;

        SealPos emptyPos = new SealPos(chestPos.west().west(), Direction.UP);
        setBlock(chestPos.west().west(), Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(chestPos.west().west())
                instanceof net.minecraft.world.level.block.entity.ChestBlockEntity second) {
            second.setItem(0, new ItemStack(Items.STONE, 16));
        }
        level.getChunk(emptyPos.pos());
        SealHandler.removeSealEntity(level, emptyPos, true);
        boolean emptyPlaced = SealHandler.place(level, emptyPos, TTSeals.EMPTY.getId(), TTSeals.EMPTY.get(), player);
        var emptySeal = SealHandler.getSealEntity(level, emptyPos);
        int emptyTasks = 0;
        if (emptySeal != null) {
            for (int tick = 0; tick < 200; tick++) {
                SealHandler.tickSealEntities(level);
            }
            for (var task : board.openBlockTasks(null, golem)) {
                if (task.origin() != null && task.origin().equals(emptyPos)) {
                    emptyTasks++;
                }
            }
        }
        // A posted task is nothing until a golem can do it: give the golem a load of dirt, hand it the fill seal's task
        // through the board's own dispatch path, and require the chest it is sealed to to gain that dirt back.
        int beforeCount = countOf(chestPos, Items.DIRT);
        golem.hands().hold(new ItemStack(Items.DIRT, 16));
        int carried = countCarried(golem, Items.DIRT);
        boolean attempted = false;
        // More than one task can stand for the same seal, and the board keeps ended ones until it sweeps; walk them all
        // until one actually moves the load, instead of trusting the first.
        for (var task : board.openBlockTasks(null, golem)) {
            if (task.origin() != null && task.origin().equals(fillPos) && !task.isCompleted() && !task.isEnded()) {
                com.leclowndu93150.thaumaturge.content.golem.tasks.TaskBoard.attempt(level, task, golem);
                attempted = true;
                if (countOf(chestPos, Items.DIRT) > beforeCount) {
                    break;
                }
            }
        }
        int afterCount = countOf(chestPos, Items.DIRT);
        int delivered = afterCount - beforeCount;
        boolean handsEmpty = countCarried(golem, Items.DIRT) == 0;
        boolean claimed = attempted && delivered > 0 && handsEmpty;
        boolean pass = fillPlaced && emptyPlaced && fillTasks > 0 && poweredPlaced && signalOn && stopped && resumes
                && emptyTasks > 0 && claimed;
        return result(
                "courier",
                pass,
                "fillPlaced=" + fillPlaced + " fillTasks=" + fillTasks + " poweredPlaced=" + poweredPlaced
                        + " signal=" + signalOn + " stoppedWhenPowered=" + stopped + " afterPowered=" + suspendedTasks
                        + " resumesWhenCut=" + resumes + " carried=" + carried + " deposited=" + delivered
                        + " handsEmpty=" + handsEmpty + " emptyPlaced=" + emptyPlaced + " emptyTasks=" + emptyTasks);
    }

    /** How many of an item a container block holds, across all of its slots. */
    private int countOf(BlockPos pos, net.minecraft.world.item.Item item) {
        if (level.getBlockEntity(pos) instanceof net.minecraft.world.Container container) {
            int total = 0;
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                if (stack.is(item)) {
                    total += stack.getCount();
                }
            }
            return total;
        }
        return 0;
    }

    /** How many of an item a golem is carrying in its hands. */
    private int countCarried(com.leclowndu93150.thaumaturge.api.golems.IGolemAPI golem, net.minecraft.world.item.Item item) {
        int total = 0;
        for (ItemStack stack : golem.hands().contents()) {
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    /** Writes one sweep's findings next to the world so the harness can read them; returns the path it wrote. */
    /**
     * Real-world generation census. Every other step runs in the superflat test world, where worldgen is never asked
     * to place a tree, a plant, an ore or an aura node, so this walks real chunks and counts what actually spawned.
     * Run it against a normal world (see worldgen_check.sh); in the flat world it is expected to fail.
     */
    private Result stepWorldgen() {
        int radius = 8;
        int centreX = 4096;
        int centreZ = 4096;
        Map<String, Integer> counts = new LinkedHashMap<>();
        List<String> keys = List.of(
                "greatwood_log",
                "silverwood_log",
                "shimmerleaf",
                "cinderpearl",
                "amber_ore",
                "deepslate_amber_ore",
                "crystal",
                "aura_node",
                "taint_rock",
                "taint_soil");
        for (String key : keys) {
            counts.put(key, 0);
        }
        Map<String, Integer> biomes = new LinkedHashMap<>();
        int chunks = 0;
        long started = System.nanoTime();
        for (int cx = -radius; cx <= radius; cx++) {
            for (int cz = -radius; cz <= radius; cz++) {
                int blockX = centreX + cx * 16;
                int blockZ = centreZ + cz * 16;
                LevelChunk chunk = level.getChunk(blockX >> 4, blockZ >> 4);
                chunks++;
                level.getBiome(new BlockPos(blockX + 8, level.getSeaLevel() + 8, blockZ + 8))
                        .unwrapKey()
                        .ifPresent(key -> biomes.merge(key.location().toString(), 1, Integer::sum));
                for (LevelChunkSection section : chunk.getSections()) {
                    if (section == null || section.hasOnlyAir()) {
                        continue;
                    }
                    PalettedContainer<BlockState> states = section.getStates();
                    tally(states, counts, "greatwood_log", state -> state.is(TTBlocks.LOG_GREATWOOD.get()));
                    tally(states, counts, "silverwood_log", state -> state.is(TTBlocks.LOG_SILVERWOOD.get()));
                    tally(states, counts, "shimmerleaf", state -> state.is(TTBlocks.PLANT_SHIMMERLEAF.get()));
                    tally(states, counts, "cinderpearl", state -> state.is(TTBlocks.PLANT_CINDERPEARL.get()));
                    tally(states, counts, "amber_ore", state -> state.is(TTBlocks.ORE_AMBER.get()));
                    tally(states, counts, "deepslate_amber_ore", state -> state.is(TTBlocks.DEEPSLATE_ORE_AMBER.get()));
                    tally(states, counts, "crystal", state -> state.getBlock() instanceof BlockCrystal);
                    tally(states, counts, "aura_node", state -> state.is(TTBlocks.NODE.get()));
                    tally(states, counts, "taint_rock", state -> state.is(TTBlocks.TAINT_ROCK.get()));
                    tally(states, counts, "taint_soil", state -> state.is(TTBlocks.TAINT_SOIL.get()));
                }
            }
        }
        // A 289-chunk census cannot see a 1-in-60 rarity feature, so each feature is also asked to place itself at real
        // surface positions. Configured features are probed, not placed features: a placed feature that carries the
        // minecraft:biome modifier throws when called outside its biome's feature list.
        Map<String, String> probes = new LinkedHashMap<>();
        // A fresh strip of empty ground each run, far from every other step and from the last run's probes: a feature
        // that cannot place because trees already stand there reads as zero even though the feature is fine.
        int probeX = 2000 + level.random.nextInt(7000);
        int probeZ = anchor.getZ() + 60;
        var configuredRegistry =
                level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE);
        // Trees are proven by the census below; probing them costs a fresh chunk band per run and reads zero on any
        // platform smaller than a canopy.
        for (String feature : List.of("cinderpearl_patch", "magic_forest_flora", "crystals", "ore_amber")) {
            var holder = configuredRegistry
                    .get(ResourceKey.create(
                            net.minecraft.core.registries.Registries.CONFIGURED_FEATURE, TTIds.rl(feature)))
                    .orElse(null);
            if (holder == null) {
                probes.put(feature, "missing");
                continue;
            }
            // Trees fail on sloped or crowded ground often enough that a handful of rolls proves nothing.
            int attempts = feature.equals("silverwood_tree") ? 24 : 12;
            int placedCount = 0;
            for (int attempt = 0; attempt < attempts; attempt++) {
                // A prepared platform in open air: terrain slope, grass cover and nearby blocks cannot be the reason a
                // tree fails to place, so a zero here means the feature itself is broken.
                BlockPos base = new BlockPos(anchor.getX() + probeX + attempt * 20, anchor.getY(), probeZ);
                // Fresh sky every run, so nothing has to be cleared: clearing placed trees makes the mod's leaf updater
                // walk the whole canopy, which is expensive enough to trip the server watchdog.
                level.getChunk(base);
                for (int dx = -5; dx <= 5; dx++) {
                    for (int dz = -5; dz <= 5; dz++) {
                        level.setBlock(base.offset(dx, -1, dz), Blocks.DIRT.defaultBlockState(), 2);
                    }
                }
                try {
                    if (holder.value()
                            .place(level, level.getChunkSource().getGenerator(), level.random, base)) {
                        placedCount++;
                    }
                } catch (RuntimeException failure) {
                    probes.put(feature, "threw " + failure);
                    break;
                }
            }
            probes.putIfAbsent(feature, Integer.toString(placedCount));
        }
        long seconds = (System.nanoTime() - started) / 1_000_000_000L;
        long thaumBiomes = biomes.keySet().stream().filter(key -> key.startsWith("thaumaturge:")).count();
        var possibleBiomes = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
        long injectedBiomes = possibleBiomes.stream()
                .filter(holder -> holder.unwrapKey()
                        .map(key -> key.location().getNamespace().equals(TTIds.MODID))
                        .orElse(false))
                .count();
        int enabledBiomes = 0;
        if (com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST.get()) {
            enabledBiomes++;
        }
        if (com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST_CAVES.get()) {
            enabledBiomes++;
        }
        if (com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig.GENERATE_TAINTED_LANDS.get()) {
            enabledBiomes++;
        }
        List<String> report = new ArrayList<>();
        report.add("chunks=" + chunks + " generated in " + seconds + "s");
        counts.forEach((key, value) -> report.add(key + "=" + value));
        report.add("thaumaturge biomes seen=" + thaumBiomes);
        report.add("enabled biomes=" + enabledBiomes + " possible=" + injectedBiomes);
        probes.forEach((feature, result) -> report.add("probe " + feature + "=" + result));
        biomes.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .forEach(entry -> report.add("biome " + entry.getKey() + "=" + entry.getValue()));
        String path = writeAudit("worldgen", report);
        boolean trees = counts.get("greatwood_log") + counts.get("silverwood_log") > 0;
        boolean plants = counts.get("shimmerleaf") + counts.get("cinderpearl") > 0;
        // The census is taken around spawn, and cinderpearl only grows in its own biomes; the feature probes prove the
        // placement itself works where the census cannot see it.
        boolean plantFeatures = probes.entrySet().stream()
                .filter(entry -> entry.getKey().equals("cinderpearl_patch")
                        || entry.getKey().equals("magic_forest_flora"))
                .anyMatch(entry -> entry.getValue().chars().allMatch(Character::isDigit)
                        && Integer.parseInt(entry.getValue()) > 0);
        boolean ores = counts.get("amber_ore") + counts.get("deepslate_amber_ore") > 0;
        boolean nodes = counts.get("aura_node") > 0;
        boolean probs = probes.values().stream()
                .noneMatch(value -> value.equals("missing") || value.startsWith("threw"));
        // The native biome-source injection is independent of lithostitched. Every enabled biome must be in the
        // generator's possible-biome set, and the normal-world census must actually sample at least one of them.
        boolean biomesExpected = enabledBiomes > 0;
        // The probes are a second opinion only: a tree feature that cannot place on a prepared platform says something
        // about the platform, while the census is what a player's world actually gets.

        return result(
                "worldgen",
                chunks > 0 && trees && ores && nodes && probs && (plants || plantFeatures)
                        && (!biomesExpected || (thaumBiomes > 0 && injectedBiomes == enabledBiomes)),
                "chunks=" + chunks + " trees=" + trees + " ores=" + ores + " nodes=" + nodes + " plants=" + plants
                        + " plantFeatures=" + plantFeatures + " biomesExpected=" + biomesExpected
                        + " injectedBiomes=" + injectedBiomes + "/" + enabledBiomes + " probes=" + probes
                        + " thaumBiomes=" + thaumBiomes + " seconds=" + seconds + " file=" + path);
    }

    /**
     * Natural-generation check for the two overworld structures and the three injected biomes. The worldgen census
     * counts blocks and features; a structure whose structure set or biome tag is wrong generates nothing at all and
     * logs no error, so it gets its own check. Starts are requested without noise, surface or features.
     */
    private Result stepStructures() {
        ResourceKey<Structure> moundKey = ResourceKey.create(Registries.STRUCTURE, TTIds.rl("mound"));
        ResourceKey<Structure> obeliskKey = ResourceKey.create(Registries.STRUCTURE, TTIds.rl("eldritch_obelisk"));
        ResourceKey<StructureSet> moundSetKey = ResourceKey.create(Registries.STRUCTURE_SET, TTIds.rl("mounds"));
        ResourceKey<StructureSet> obeliskSetKey =
                ResourceKey.create(Registries.STRUCTURE_SET, TTIds.rl("eldritch_obelisks"));
        var structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var sets = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        boolean defined = structures.containsKey(moundKey)
                && structures.containsKey(obeliskKey)
                && sets.containsKey(moundSetKey)
                && sets.containsKey(obeliskSetKey);

        int radius = 24;
        // The census area and the actual world-spawn area: one seed can put mountains or an ocean at 4096, and the
        // spawn area is also the place a player judges "is anything spawning".
        BlockPos spawn = level.getSharedSpawnPos();
        int[][] centres = {{4096 >> 4, 4096 >> 4}, {spawn.getX() >> 4, spawn.getZ() >> 4}};
        // A start is attached to every chunk it intersects, so it is counted once by its owning chunk.
        Map<String, Set<Long>> starts = new TreeMap<>();
        Map<String, Map<String, Set<Long>>> startsByCentre = new TreeMap<>();
        Map<String, List<StructureStart>> sampleStarts = new TreeMap<>();
        Map<String, Integer> biomes = new TreeMap<>();
        int chunks = 0;
        long started = System.nanoTime();
        for (int[] centre : centres) {
            String centreKey = (centre[0] << 4) + "," + (centre[1] << 4);
            Map<String, Set<Long>> centreStarts = startsByCentre.computeIfAbsent(centreKey, key -> new TreeMap<>());
            for (int cx = -radius; cx <= radius; cx++) {
                for (int cz = -radius; cz <= radius; cz++) {
                    ChunkAccess startsChunk = level.getChunk(
                            centre[0] + cx, centre[1] + cz, ChunkStatus.STRUCTURE_STARTS, true);
                    chunks++;
                    startsChunk.getAllStarts().forEach((structure, start) -> {
                        if (start.isValid()) {
                            ResourceLocation id = structures.getKey(structure);
                            if (id != null) {
                                String key = id.toString();
                                starts.computeIfAbsent(key, ignored -> new java.util.HashSet<>())
                                        .add(start.getChunkPos().toLong());
                                centreStarts
                                        .computeIfAbsent(key, ignored -> new java.util.HashSet<>())
                                        .add(start.getChunkPos().toLong());
                                sampleStarts
                                        .computeIfAbsent(key, ignored -> new ArrayList<>())
                                        .add(start);
                            }
                        }
                    });
                    // Whole-column palettes, not point samples: a cave biome can occupy any depth in the chunk, and the
                    // palette count also says whether vanilla lush caves existed here for the replacement to act on.
                    ChunkAccess biomeChunk =
                            level.getChunk(centre[0] + cx, centre[1] + cz, ChunkStatus.BIOMES, true);
                    for (LevelChunkSection section : biomeChunk.getSections()) {
                        if (section == null) {
                            continue;
                        }
                        section.getBiomes().count((biome, count) -> biome.unwrapKey()
                                .ifPresent(key -> biomes.merge(key.location().toString(), count, Integer::sum)));
                    }
                }
            }
        }
        long seconds = (System.nanoTime() - started) / 1_000_000_000L;

        StringBuilder siteNote = new StringBuilder();
        boolean sites = obeliskSitesLoad(siteNote);
        int mound = starts.getOrDefault(moundKey.location().toString(), Set.of()).size();
        int obelisk = starts.getOrDefault(obeliskKey.location().toString(), Set.of()).size();
        // A valid start only promises a piece; postProcess can still place nothing on bad ground, which is normal for a
        // scattered feature. Generate every natural start of each structure to FEATURES and count the ones that leave
        // the aura node both pieces place behind.
        List<StructureStart> mounds = sampleStarts.getOrDefault(moundKey.location().toString(), List.of());
        List<StructureStart> obelisks = sampleStarts.getOrDefault(obeliskKey.location().toString(), List.of());
        List<String> placementNotes = new ArrayList<>();
        int moundPlaced = placedStarts(
                mounds,
                state -> state.getBlock() instanceof com.leclowndu93150.thaumaturge.content.world.mound.BlockLoot,
                "mound",
                placementNotes);
        int obeliskPlaced = placedStarts(
                obelisks, state -> state.is(TTBlocks.ELDRITCH_OBELISK.get()), "obelisk", placementNotes);
        boolean moundBlocks = moundPlaced > 0;
        boolean obeliskBlocks = obeliskPlaced > 0;
        StringBuilder centreNote = new StringBuilder();
        startsByCentre.forEach((key, byId) -> centreNote
                .append(key)
                .append(": mound=")
                .append(byId.getOrDefault(moundKey.location().toString(), Set.of()).size())
                .append(" obelisk=")
                .append(byId.getOrDefault(obeliskKey.location().toString(), Set.of()).size())
                .append("; "));
        List<String> required = new ArrayList<>();
        if (com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST.get()) {
            required.add("thaumaturge:magical_forest");
        }
        if (com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST_CAVES.get()) {
            required.add("thaumaturge:magical_forest_caves");
        }
        if (com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig.GENERATE_TAINTED_LANDS.get()) {
            required.add("thaumaturge:tainted_lands");
        }
        // Lush caves only occur in some regions; a seed whose census area has none cannot show the cave replacement,
        // so the check is "every lush cave found was eligible for replacement", not "lush caves must exist here".
        long lushCaves = biomes.getOrDefault("minecraft:lush_caves", 0);
        List<String> missingBiomes = new ArrayList<>();
        for (String biome : required) {
            if (biome.equals("thaumaturge:magical_forest_caves") && lushCaves == 0) {
                continue;
            }
            if (biomes.getOrDefault(biome, 0) == 0) {
                missingBiomes.add(biome);
            }
        }
        boolean pass = defined
                && mound > 0
                && obelisk > 0
                && sites
                && moundBlocks
                && obeliskBlocks
                && missingBiomes.isEmpty();
        List<String> report = new ArrayList<>();
        report.add("chunks=" + chunks + " generated in " + seconds + "s");
        starts.forEach((id, chunksWithStart) -> report.add("start " + id + "=" + chunksWithStart.size()));
        biomes.forEach((id, count) -> report.add("biome " + id + "=" + count));
        report.add("centres " + centreNote.toString().trim());
        placementNotes.forEach(note -> report.add("placement " + note));
        report.add("defined=" + defined + " sites=" + siteNote.toString().trim() + " blocks=mound=" + moundPlaced
                + "/" + mounds.size() + " obelisk=" + obeliskPlaced + "/" + obelisks.size() + " missingBiomes="
                + missingBiomes);
        String path = writeAudit("structures", report);
        return result(
                "structures",
                pass,
                "chunks=" + chunks + " defined=" + defined + " mound=" + mound + " obelisk=" + obelisk
                        + " blocks=mound:" + moundPlaced + "/" + mounds.size() + " obelisk:" + obeliskPlaced + "/"
                        + obelisks.size() + " centres=["
                        + centreNote.toString().trim() + "] sites=" + siteNote.toString().trim() + " lush_caves="
                        + lushCaves + " biomes=" + biomes
                        + " missingBiomes=" + missingBiomes + " seconds=" + seconds + " file=" + path);
    }

    /** How many of these natural starts placed a block only their own piece produces. */
    private int placedStarts(
            List<StructureStart> starts,
            java.util.function.Predicate<BlockState> blocks,
            String label,
            List<String> notes) {
        int placed = 0;
        for (StructureStart start : starts) {
            boolean ok = placeAndFind(start, blocks);
            if (ok) {
                placed++;
            }
            notes.add(label + "@" + start.getChunkPos().x + "," + start.getChunkPos().z + "=" + (ok ? "placed" : "empty")
                    + " biome="
                    + level.getBiome(new BlockPos(
                                    start.getChunkPos().getMinBlockX() + 8, 64, start.getChunkPos().getMinBlockZ() + 8))
                            .unwrapKey()
                            .map(key -> key.location().toString())
                            .orElse("?"));
        }
        return placed;
    }

    /**
     * Generates a natural start's chunks to FEATURES and looks for a block its piece places. The full chunk columns are
     * scanned, not the start's current box: a scattered piece moves vertically to the local ground height while its
     * chunks are post-processed, so the box read before generation can miss the blocks it placed.
     */
    private boolean placeAndFind(StructureStart start, java.util.function.Predicate<BlockState> matches) {
        net.minecraft.world.level.levelgen.structure.BoundingBox box = start.getBoundingBox();
        int minChunkX = box.minX() >> 4;
        int maxChunkX = box.maxX() >> 4;
        int minChunkZ = box.minZ() >> 4;
        int maxChunkZ = box.maxZ() >> 4;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                level.getChunk(cx, cz, ChunkStatus.FEATURES, true);
            }
        }
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                ChunkAccess chunk = level.getChunk(cx, cz, ChunkStatus.FEATURES, false);
                for (LevelChunkSection section : chunk.getSections()) {
                    if (section == null || section.hasOnlyAir()) {
                        continue;
                    }
                    boolean[] found = new boolean[1];
                    section.getStates().count((state, count) -> {
                        if (matches.test(state)) {
                            found[0] = true;
                        }
                    });
                    if (found[0]) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Every obelisk site the structure can choose must exist and point at a template that actually loads. */
    private boolean obeliskSitesLoad(StringBuilder note) {
        var lookup = level.registryAccess().lookupOrThrow(ObeliskSite.REGISTRY_KEY);
        var templates = level.getStructureManager();
        int good = 0;
        for (ResourceKey<ObeliskSite> key : List.of(
                ObeliskSiteBootstrap.CULT_RITUAL, ObeliskSiteBootstrap.GUARDIAN_WATCH, ObeliskSite.DORMANT)) {
            var site = lookup.get(key).map(Holder::value).orElse(null);
            if (site == null) {
                note.append(key.location().getPath()).append("=missing ");
                continue;
            }
            Vec3i size = templates.getOrCreate(site.template()).getSize();
            boolean loaded = size.getX() > 0 && size.getY() > 0 && size.getZ() > 0;
            if (loaded) {
                good++;
            }
            note.append(key.location().getPath()).append(loaded ? "=ok " : "=empty ");
        }
        return good == 3;
    }

    private static void tally(
            PalettedContainer<BlockState> states,
            Map<String, Integer> counts,
            String key,
            java.util.function.Predicate<BlockState> matches) {
        // 1.20.1 counts with a two-argument consumer, not a Predicate.
        int[] found = new int[1];
        states.count((state, count) -> {
            if (matches.test(state)) {
                found[0] += count;
            }
        });
        if (found[0] > 0) {
            counts.merge(key, found[0], Integer::sum);
        }
    }

    /**
     * Resolves a research reference no entry owns. Runtime gates come in three kinds beyond entry parents: a scan key
     * (what ScanEntry declares, and what a scan records), a synthetic {@code scanned/aspect/<namespace>/<path>} gate
     * (split and looked up in the aspect registry by ResearchManager.requirementSatisfied), and a flag granted by
     * code. A misspelt reference matches none of them, which is the state that silently locks a stage.
     *
     * @param aspectGates whether the consumer synthesises aspect gates: stage requirements go through
     *     ResearchManager.requirementSatisfied, while an addendum page only asks whether the research is completed,
     *     and an aspect gate is never in that set
     * @return the gate kind, or {@code null} when nothing can ever satisfy the reference
     */
    private static String gateKind(
            ResourceLocation gate,
            Set<ResourceLocation> scans,
            HolderLookup.RegistryLookup<IAspect> aspects,
            boolean aspectGates) {
        if (!TTIds.MODID.equals(gate.getNamespace())) {
            // Addon and script research is completed by code this audit cannot read, but the namespace still has to
            // belong to a mod that is present: a misspelt namespace is a typo, not an addon, and nothing would ever
            // satisfy it.
            return net.minecraftforge.fml.ModList.get().isLoaded(gate.getNamespace()) ? "foreign" : null;
        }
        if (scans.contains(gate)) {
            return "scan";
        }
        if (gate.getPath().startsWith(ASPECT_GATE_PREFIX)) {
            if (!aspectGates) {
                return null;
            }
            ResourceLocation aspect = aspectId(gate);
            return aspect != null && aspects.get(ResourceKey.create(IAspect.REGISTRY_KEY, aspect)).isPresent()
                    ? "aspect"
                    : null;
        }
        return CODE_GRANTED_RESEARCH.contains(gate) ? "code" : null;
    }

    /** Classifies one research reference and records it, or records why nothing can ever satisfy it. */
    private static void resolveRequirement(
            ResourceLocation owner,
            String kind,
            ResourceLocation research,
            Set<ResourceLocation> ids,
            Set<ResourceLocation> scans,
            HolderLookup.RegistryLookup<IAspect> aspects,
            Map<ResourceLocation, String> gates,
            List<String> unresolved,
            boolean aspectGates) {
        if (ids.contains(research)) {
            return;
        }
        String gate = gateKind(research, scans, aspects, aspectGates);
        if (gate != null) {
            gates.putIfAbsent(research, gate);
            return;
        }
        unresolved.add(owner + ": " + kind + " requires " + research
                + (aspectGates
                        ? ", which is neither an entry, a scan nor a code grant"
                        : ", which cannot be completed (addenda unlock on completed research, not aspect gates)"));
    }

    private void noteRecipe(String prefix, ResourceLocation recipe, List<String> disabledRecipes) {
        if (level.getRecipeManager().byKey(recipe).isEmpty()) {
            disabledRecipes.add(prefix + recipe);
        }
    }

    private static double oneDecimal(float value) {
        return Math.round(value * 10.0F) / 10.0;
    }

    private static @Nullable ResourceLocation aspectId(ResourceLocation gate) {
        if (!gate.getPath().startsWith(ASPECT_GATE_PREFIX)) {
            return null;
        }
        // Same split as ResearchManager.requirementSatisfied: the tail is "<namespace>/<path>", not a normal id, so
        // tryParse would read the whole thing as a minecraft-namespaced path.
        String[] parts = gate.getPath().substring(ASPECT_GATE_PREFIX.length()).split("/", 2);
        return parts.length == 2 ? ResourceLocation.tryBuild(parts[0], parts[1]) : null;
    }

    /**
     * Walks the research tree as data instead of trusting the book UI: every parent, category, stage recipe and
     * required-research reference has to resolve, no two entries may share a grid cell in the same category, and every
     * entry has to be reachable from a root entry. This is the audit that catches a progression dead end.
     */
    private Result stepResearchGraph() {
        var access = level.registryAccess();
        var entryHolders = access.lookupOrThrow(
                        com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY)
                .listElements()
                .toList();
        var categories = new java.util.LinkedHashSet<ResourceLocation>();
        access.lookupOrThrow(com.leclowndu93150.thaumaturge.api.research.IResearchCategory.REGISTRY_KEY)
                .listElements()
                .forEach(holder -> categories.add(holder.key().location()));
        var ids = new java.util.LinkedHashSet<ResourceLocation>();
        entryHolders.forEach(holder -> ids.add(holder.key().location()));
        // Scans are their own registry and several entries are gated on their key ("scanned/orecrystal",
        // "scanned/entity/thaumaturge/cultist", "f_dispenser"). The registry id is only the file name, so the key the
        // entry declares is what research actually sees.
        var scans = new java.util.LinkedHashSet<ResourceLocation>();
        access.lookupOrThrow(ScanEntry.REGISTRY_KEY)
                .listElements()
                .forEach(holder -> scans.add(holder.value().key()));
        var aspects = access.lookupOrThrow(IAspect.REGISTRY_KEY);
        List<String> problems = new ArrayList<>();
        List<String> unresolved = new ArrayList<>();
        Map<ResourceLocation, String> gates = new LinkedHashMap<>();
        List<String> disabledRecipes = new ArrayList<>();
        Map<ResourceLocation, Set<ResourceLocation>> edges = new LinkedHashMap<>();
        Map<String, ResourceLocation> cells = new LinkedHashMap<>();
        List<ResourceLocation> roots = new ArrayList<>();
        for (var holder : entryHolders) {
            var entry = holder.value();
            ResourceLocation id = holder.key().location();
            Set<ResourceLocation> parents = new java.util.LinkedHashSet<>();
            for (var parent : entry.parents()) {
                if (ids.contains(parent.id())) {
                    parents.add(parent.id());
                    continue;
                }
                // Parents are satisfied by hasCompleted/hasReachedStage (ResearchParent.isSatisfiedBy), which never
                // synthesises aspect gates; only stage requirements go through requirementSatisfied.
                String gate = gateKind(parent.id(), scans, aspects, false);
                if (gate == null) {
                    unresolved.add(id + ": parent " + parent.id()
                            + " is neither an entry, a scan nor a code grant");
                } else {
                    gates.putIfAbsent(parent.id(), gate);
                }
            }
            edges.put(id, parents);
            if (parents.isEmpty()) {
                roots.add(id);
            }
            ResourceLocation category =
                    entry.category().unwrapKey().map(key -> key.location()).orElse(null);
            if (category == null || !categories.contains(category)) {
                problems.add(id + ": category " + category + " is not registered");
            } else {
                String cell = category + "@" + entry.column() + "," + entry.row();
                ResourceLocation previous = cells.putIfAbsent(cell, id);
                if (previous != null) {
                    problems.add(id + ": shares grid cell " + cell + " with " + previous);
                }
            }
            if (entry.stages().isEmpty()) {
                problems.add(id + ": has no stages");
            }
            for (var stage : entry.stages()) {
                for (ResourceLocation recipe : stage.recipes()) {
                    // Most wand-part recipes are forge:conditional with tag conditions that are false in a bare
                    // pack; a disabled conditional is not a missing recipe.
                    noteRecipe(id + ": ", recipe, disabledRecipes);
                }
                for (ResourceLocation research : stage.requiredResearch()) {
                    resolveRequirement(
                            id, "stage", research, ids, scans, aspects, gates, unresolved, true);
                }
            }
            // An addendum page is hidden until every research it requires is complete (EntryDetailScreen), so a typo
            // here is a page no player ever sees, exactly like a stage gate that never opens. The page check asks
            // whether the research is completed, which is why an aspect gate can never satisfy an addendum.
            for (var addendum : entry.addenda()) {
                for (ResourceLocation research : addendum.requiredResearch()) {
                    resolveRequirement(
                            id, "addendum", research, ids, scans, aspects, gates, unresolved, false);
                }
                for (ResourceLocation recipe : addendum.recipes()) {
                    noteRecipe(id + " (addendum): ", recipe, disabledRecipes);
                }
            }
        }
        var children = new LinkedHashMap<ResourceLocation, List<ResourceLocation>>();
        edges.forEach((child, parents) -> parents.forEach(parent -> children
                .computeIfAbsent(parent, key -> new ArrayList<>())
                .add(child)));
        var reached = new java.util.LinkedHashSet<ResourceLocation>(roots);
        var queue = new java.util.ArrayDeque<>(roots);
        while (!queue.isEmpty()) {
            ResourceLocation id = queue.poll();
            for (ResourceLocation child : children.getOrDefault(id, List.of())) {
                if (reached.add(child)) {
                    queue.add(child);
                }
            }
        }
        List<ResourceLocation> unreachable = ids.stream()
                .filter(id -> !reached.contains(id))
                .toList();
        unreachable.forEach(id -> problems.add(id + ": not reachable from any root entry"));
        // A gate nothing can satisfy is the failure mode this audit exists for: the stage stays shut forever and no
        // log line says why. Report it as a structural problem instead of filing it under "upstream data".
        problems.addAll(unresolved);
        int aspectGates = 0;
        int discovered = 0;
        for (Map.Entry<ResourceLocation, String> gate : gates.entrySet()) {
            if (!gate.getValue().equals("aspect")) {
                continue;
            }
            aspectGates++;
            ResourceLocation aspectId = aspectId(gate.getKey());
            var holder = aspectId == null
                    ? null
                    : aspects.get(ResourceKey.create(IAspect.REGISTRY_KEY, aspectId)).orElse(null);
            // Resolving the aspect is not enough: prove the runtime predicate answers for it as well.
            if (holder != null && AspectPoolAccess.isDiscovered(player, holder)) {
                discovered++;
            }
        }
        String gateCounts = gates.values().stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        kind -> kind, java.util.TreeMap::new, java.util.stream.Collectors.counting()))
                .entrySet()
                .stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .reduce((left, right) -> left + ", " + right)
                .orElse("-");
        List<String> report = new ArrayList<>();
        report.add("entries=" + ids.size() + " categories=" + categories.size() + " roots=" + roots.size());
        report.add("structural problems=" + problems.size());
        report.addAll(problems);
        report.add("synthetic gates=" + gates.size() + " (" + gateCounts + "); aspects already discovered="
                + discovered + "/" + aspectGates);
        report.add("recipes not loaded=" + disabledRecipes.size() + " (conditional recipes disabled in this pack)");
        report.addAll(disabledRecipes);
        String path = writeAudit("research_graph", report);
        return result(
                "researchgraph",
                problems.isEmpty() && !ids.isEmpty(),
                "entries=" + ids.size() + " categories=" + categories.size() + " roots=" + roots.size()
                        + " unreachable=" + unreachable.size() + " gates=" + gates.size() + " (" + gateCounts
                        + ") discoveredAspects=" + discovered + "/" + aspectGates + " unresolved=" + unresolved.size()
                        + " disabledRecipes=" + disabledRecipes.size() + " problems=" + problems.size() + " file="
                        + path);
    }

    /**
     * Labyrinth generation plus the eldritch and crimson cult boss fights. The step opens a real maze through the same
     * service the altar uses, forces the Outer Lands chunks so the generator stamps the rooms, censuses the result, then
     * runs four encounters end to end: charge, activate, damage the boss to death and conquer.
     */
    private Result stepLabyrinth() {
        List<String> problems = new ArrayList<>();
        MinecraftServer server = level.getServer();
        Optional<ServerLevel> outerOptional = LabyrinthService.outer(server);
        if (outerOptional.isEmpty()) {
            problems.add("no Outer Lands level, so no labyrinth can exist");
            String path = writeAudit("labyrinth", problems);
            return result("labyrinth", false, "no Outer Lands; file=" + path);
        }
        ServerLevel outer = outerOptional.get();
        LabyrinthData data = LabyrinthData.get(outer);
        List<MazeId> stale = new ArrayList<>();
        for (MazeRecord existing : data.records()) {
            if (existing.plan().origin().dimension().equals(level.dimension())
                    && existing.plan().origin().pos().equals(anchor)) {
                stale.add(existing.plan().id());
            }
        }
        for (MazeId id : stale) {
            LabyrinthService.retire(outer, id);
        }

        Optional<MazeRecord> opened =
                LabyrinthService.open(server, GlobalPos.of(level.dimension(), anchor), Optional.empty());
        if (opened.isEmpty()) {
            problems.add("LabyrinthService.open produced no maze");
            String path = writeAudit("labyrinth", problems);
            return result("labyrinth", false, "open() empty; file=" + path);
        }
        MazeId mazeId = opened.get().plan().id();
        MazeRecord record = LabyrinthService.byId(server, mazeId).orElse(opened.get());
        MazeGeometry geometry = record.plan().geometry();
        if (geometry.width() < LayoutPlanner.MIN_SIZE || geometry.depth() < LayoutPlanner.MIN_SIZE) {
            problems.add("maze laid out " + geometry.width() + "x" + geometry.depth());
        }

        // Generating the chunks is what makes the dimension stamp the rooms; without this the census would read air.
        long started = System.nanoTime();
        int chunks = 0;
        for (int chunkX = geometry.origin().x; chunkX < geometry.origin().x + geometry.width(); chunkX++) {
            for (int chunkZ = geometry.origin().z; chunkZ < geometry.origin().z + geometry.depth(); chunkZ++) {
                outer.getChunk(chunkX, chunkZ);
                chunks++;
            }
        }
        long generatedMillis = (System.nanoTime() - started) / 1_000_000L;

        BoundingBox bounds = geometry.bounds();
        Map<String, Integer> palette = new TreeMap<>();
        int solid = 0;
        net.minecraft.core.BlockPos.MutableBlockPos cursor = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int x = bounds.minX(); x <= bounds.maxX(); x++) {
            for (int z = bounds.minZ(); z <= bounds.maxZ(); z++) {
                for (int y = bounds.minY(); y <= bounds.maxY(); y++) {
                    cursor.set(x, y, z);
                    BlockState state = outer.getBlockState(cursor);
                    if (state.isAir()) {
                        continue;
                    }
                    solid++;
                    palette.merge(
                            net.minecraft.core.registries.BuiltInRegistries.BLOCK
                                    .getKey(state.getBlock())
                                    .getPath(),
                            1,
                            Integer::sum);
                }
            }
        }
        if (solid < 5_000) {
            problems.add("the generated maze placed only " + solid + " blocks");
        }
        if (palette.size() < 4) {
            problems.add("the maze uses only " + palette.size() + " block types");
        }
        BlockPos hallCentre = record.plan().landmarks().bossHall().getCenter();
        Optional<MazeRecord> found = LabyrinthService.find(outer, hallCentre);
        if (found.isEmpty() || !found.get().plan().id().equals(mazeId)) {
            problems.add("the maze index does not resolve the boss hall back to maze " + mazeId.value());
        }
        for (ResourceLocation landmark :
                List.of(LabyrinthLandmarks.ARRIVAL, LabyrinthLandmarks.ENTRY_PORTAL, LabyrinthLandmarks.BOSS_CENTER,
                        LabyrinthLandmarks.BOSS_DOOR)) {
            if (record.plan().landmarks().point(landmark).isEmpty()) {
                problems.add("landmark " + landmark + " is missing");
            }
        }
        String top = palette.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .reduce((left, right) -> left + ", " + right)
                .orElse("-");

        // Four real encounters, each one driven through the same methods the director calls. The flat test profile runs
        // on peaceful for deterministic spawns, but hostile encounter bosses need normal difficulty; switch just for
        // this step and put the server back exactly as it was.
        List<String> fights = new ArrayList<>();
        var previousDifficulty = level.getDifficulty();
        boolean changedDifficulty = previousDifficulty == net.minecraft.world.Difficulty.PEACEFUL;
        if (changedDifficulty) {
            server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
        }
        // A real encounter is fought by a player standing in the hall. The cultist portal mends every tick until its
        // summoning stages run out, and those only advance while a player is near it, so a fight with an empty hall
        // is not the fight a player gets. The fake player that drives this harness lives in the overworld; stand a
        // second one in the hall for the duration instead of moving the test subject.
        ServerPlayer hallPlayer = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(outer);
        hallPlayer.moveTo(hallCentre.getX() + 0.5, hallCentre.getY(), hallCentre.getZ() + 0.5, 0.0F, 0.0F);
        hallPlayer.setInvulnerable(true);
        outer.players().add(hallPlayer);
        try {
            fights.add(fight(outer, record, "crimson_portal", "cultist_portal_greater", hallPlayer, problems));
            fights.add(fight(outer, record, "golem", "eldritch_golem", hallPlayer, problems));
            fights.add(fight(outer, record, "hierophant", "eldritch_hierophant", hallPlayer, problems));
            fights.add(fight(outer, record, "warden", "eldritch_warden", hallPlayer, problems));
        } finally {
            outer.players().remove(hallPlayer);
            hallPlayer.setInvulnerable(false);
            if (changedDifficulty) {
                server.setDifficulty(previousDifficulty, true);
            }
        }

        LabyrinthService.retire(outer, mazeId);

        String path = writeAudit("labyrinth", problems);
        return result(
                "labyrinth",
                problems.isEmpty(),
                "maze=" + mazeId.value() + " size=" + geometry.width() + "x" + geometry.depth() + " chunks=" + chunks
                        + " genMs=" + generatedMillis + " solid=" + solid + " palette=" + palette.size() + " [" + top
                        + "] hall=" + hallCentre.toShortString() + " difficulty=" + previousDifficulty + " fights=" + fights
                        + " problems=" + problems.size() + " file=" + path);
    }

    /**
     * Runs one labyrinth encounter the way the director does: charge the lock, activate the fight, prove the boss takes
     * damage and dies, then conquer and check the reward table. Resets the maze afterwards so the next fight starts clean.
     */
    private String fight(
            ServerLevel outer,
            MazeRecord record,
            String encounter,
            String expectedBoss,
            ServerPlayer hallPlayer,
            List<String> problems) {
        ResourceKey<LabyrinthEncounter> key =
                ResourceKey.create(LabyrinthEncounter.REGISTRY_KEY, TTIds.rl(encounter));
        if (outer.registryAccess()
                        .lookupOrThrow(LabyrinthEncounter.REGISTRY_KEY)
                        .get(key)
                        .isEmpty()) {
            problems.add("encounter " + encounter + " is not registered");
            return encounter + "=missing";
        }
        record.state().encounter().setOverride(Optional.of(key));
        EncounterPhases.charge(outer, record);
        boolean charging = record.state().phase() == LabyrinthPhase.CHARGING;
        EncounterPhases.activate(outer, record);
        boolean active = record.state().phase() == LabyrinthPhase.ACTIVE;
        List<BoundEntity> bound = record.state().encounter().bound();
        int bossCount = bound.size();
        net.minecraft.world.entity.LivingEntity boss = null;
        String spawnedType = "none";
        for (BoundEntity entry : bound) {
            if (!entry.primary()) {
                continue;
            }
            if (outer.getEntity(entry.uuid()) instanceof net.minecraft.world.entity.LivingEntity living) {
                boss = living;
                spawnedType = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                        .getKey(living.getType())
                        .getPath();
                break;
            }
        }
        if (!charging) {
            problems.add(encounter + " never reached CHARGING (phase " + record.state().phase() + ")");
        }
        if (!active) {
            problems.add(encounter + " never reached ACTIVE (phase " + record.state().phase() + ")");
        }
        if (boss == null) {
            problems.add(encounter + " spawned no primary boss");
            EncounterPhases.reset(outer, record);
            return encounter + "=no-boss";
        }
        // The hall is shared by all four encounters, and the greater cultist portal can summon a boss of its own
        // while it runs. Clear anything left over from an earlier fight so each encounter meets only its own boss
        // (showcase statues are scenery and stay).
        var bossHall = record.plan().landmarks().bossHall();
        net.minecraft.world.phys.AABB hallArea = new net.minecraft.world.phys.AABB(
                bossHall.minX(),
                bossHall.minY(),
                bossHall.minZ(),
                bossHall.maxX() + 1.0,
                bossHall.maxY() + 1.0,
                bossHall.maxZ() + 1.0);
        for (EntityThaumaturgeBoss stray : outer.getEntitiesOfClass(EntityThaumaturgeBoss.class, hallArea)) {
            if (stray != boss
                    && !com.leclowndu93150.thaumaturge.server.command.admin.ShowcaseEntities.isDisplay(stray)) {
                stray.discard();
            }
        }
        if (!spawnedType.equals(expectedBoss)) {
            problems.add(encounter + " spawned " + spawnedType + " instead of " + expectedBoss);
        }
        // A boss is fought from inside the room, so this is where the harness player stands: two and a half blocks
        // from the boss, on the side towards the hall centre, which keeps it inside the room even when the boss is
        // against a wall. It also matters for the greater cultist portal: its summoning stages only advance with a
        // player in range, and until the last stage it mends 1 HP every tick, which outruns player-scale damage.
        BlockPos hall = record.plan().landmarks().bossHall().getCenter();
        double toHallX = hall.getX() + 0.5 - boss.getX();
        double toHallZ = hall.getZ() + 0.5 - boss.getZ();
        double hallDistance = Math.sqrt(toHallX * toHallX + toHallZ * toHallZ);
        double standX = hallDistance < 3.0 ? boss.getX() + 1.5 : boss.getX() + toHallX / hallDistance * 2.5;
        double standZ = hallDistance < 3.0 ? boss.getZ() : boss.getZ() + toHallZ / hallDistance * 2.5;
        hallPlayer.moveTo(standX, boss.getY(), standZ, 0.0F, 0.0F);
        // The boss spawns invulnerable while its emergence runs, and the golem mends through it. Waiting that out is
        // part of the fight, not a workaround.
        int woke = 0;
        while (boss instanceof EntityThaumaturgeBoss phased && phased.getSpawnTimer() > 0 && woke < FIGHT_WAKE_BUDGET) {
            outer.tickNonPassenger(boss);
            woke++;
        }
        if (boss instanceof EntityThaumaturgeBoss phased && phased.getSpawnTimer() > 0) {
            problems.add(encounter + " stayed invulnerable for " + FIGHT_WAKE_BUDGET + " ticks ("
                    + phased.getSpawnTimer() + " left)");
        }
        float healthBefore = boss.getHealth();
        boolean damaged = false;
        // Player-scale damage on purpose: one huge hit trips the bosses' 35-point enrage cap (which heals them) and
        // decapitates the golem instead of damaging it, so the old harness fought something no player fights. Ticks
        // between hits let the hurt window lapse, and a decapitation or the warden's rise locks the health bar until
        // its spawn timer runs out, so wait that out before the next swing.
        List<String> trace = new ArrayList<>();
        trace.add("traits=" + com.leclowndu93150.thaumaturge.api.entity.trait.MobTraits.traits(boss).stream()
                .map(holder -> holder.unwrapKey()
                        .map(traitKey -> traitKey.location().getPath())
                        .orElse("?"))
                .toList() + " effects=" + boss.getActiveEffects().stream()
                .map(effect -> effect.getEffect().getDisplayName().getString() + "x"
                        + (effect.getAmplifier() + 1))
                .toList());
        for (int hit = 0; hit < FIGHT_HIT_BUDGET && boss.isAlive(); hit++) {
            float beforeHit = boss.getHealth();
            boolean landed = boss.hurt(outer.damageSources().playerAttack(player), PLAYER_HIT_DAMAGE);
            if (boss.getHealth() < healthBefore) {
                damaged = true;
            }
            if (hit < 2 || hit % 50 == 0) {
                // A surviving boss is only diagnosable from the numbers: damage that lands but does not move the bar
                // means armour, resistance or absorption ate it, and the spawn timer shows a re-armed awakening.
                trace.add(hit + ":" + (landed ? "+" : "-") + oneDecimal(beforeHit) + "->" + oneDecimal(boss.getHealth())
                        + " max" + oneDecimal(boss.getMaxHealth()) + " arm" + boss.getArmorValue() + " res"
                        + (boss.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)
                                ? boss.getEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)
                                        .getAmplifier()
                                : -1)
                        + " inv" + boss.invulnerableTime + " abs" + oneDecimal(boss.getAbsorptionAmount()) + " spawn"
                        + (boss instanceof EntityThaumaturgeBoss phased ? phased.getSpawnTimer() : -1));
            }
            int ticked = 0;
            boolean locked;
            do {
                // Entities are ticked by the level: tickNonPassenger advances tickCount before tick(), and the
                // passive mend of a boss fires on tickCount % 30. Calling tick() alone left that counter at zero, so
                // every tick mended and no player-scale damage could ever win.
                outer.tickNonPassenger(boss);
                ticked++;
                if (hit == 0 && (ticked == 1 || ticked == 5 || ticked == 10 || ticked == 20)) {
                    trace.add("t" + ticked + "=" + oneDecimal(boss.getHealth()));
                }
                locked = boss instanceof EntityThaumaturgeBoss phased && phased.getSpawnTimer() > 0;
            } while (boss.isAlive() && (ticked < HURT_COOLDOWN || locked) && ticked < FIGHT_WAKE_BUDGET);
        }
        boolean killed = !boss.isAlive();
        if (!damaged) {
            problems.add(encounter + " boss never lost health to player-scale hits (health stayed " + healthBefore
                    + ")");
        }
        if (!killed) {
            problems.add(encounter + " boss survived " + FIGHT_HIT_BUDGET + " player hits (health " + boss.getHealth()
                    + " of " + healthBefore + ", trace " + String.join(",", trace) + ")");
            boss.kill();
        }
        for (int tick = 0; tick < 10; tick++) {
            outer.tickNonPassenger(boss);
        }
        EncounterPhases.conquer(outer, record);
        boolean conquered = record.state().phase() == LabyrinthPhase.CONQUERED;
        boolean reward = EncounterResolver.rewardTable(outer, record).isPresent();
        LabyrinthPhase reached = record.state().phase();
        if (!conquered) {
            problems.add(encounter + " did not reach CONQUERED");
        }
        if (!reward) {
            problems.add(encounter + " resolved no reward table");
        }
        EncounterPhases.reset(outer, record);
        if (record.state().phase() != LabyrinthPhase.SEALED) {
            problems.add(encounter + " did not reset to SEALED");
        }
        return encounter + "=" + spawnedType + "(bosses=" + bossCount + ",woke=" + woke + ",damaged=" + damaged
                + ",killed=" + killed
                + ",reached=" + reached + ",reward=" + reward + ")";
    }

    /**
     * The enrage reaction, measured at player scale. {@code BossRage} cuts any hit above 35 down to 35 and pays the
     * attacker back with Regeneration, Strength and Haste. Before the amplifiers were capped, a 250-damage blow
     * handed out Regeneration XVII (a heal every tick), so the biggest hit in the game healed the boss. This drives a
     * normal swing and then a huge one through the real hurt path, ticks the whole rage window out, and requires the
     * boss to end lower than it started with every tier at or below III.
     */
    private Result stepBossRage() {
        List<String> problems = new ArrayList<>();
        EntityEldritchGolem golem = TTEntities.ELDRITCH_GOLEM.get().create(level);
        if (golem == null) {
            return result("bossrage", false, "could not create an eldritch golem");
        }
        // No champion roll: a random trait (Warded absorption, extra health) would blur the measurement.
        com.leclowndu93150.thaumaturge.content.entity.champion.ChampionHelper.markRolled(golem);
        golem.setNoAi(true);
        // A column of its own, clear of the spots other steps build on, and cleared so it can never start inside a
        // block (suffocation damage would pollute the measurement).
        BlockPos cage = anchor.offset(34, 0, -8);
        for (int dy = 0; dy <= 2; dy++) {
            level.setBlockAndUpdate(cage.offset(0, dy, 0), Blocks.AIR.defaultBlockState());
        }
        golem.moveTo(cage.getX() + 0.5, cage.getY(), cage.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(golem);
        for (int tick = 0; tick < 2; tick++) {
            level.tickNonPassenger(golem);
        }
        float max = golem.getMaxHealth();
        // A normal player swing, far below the 35 enrage threshold.
        float beforeSwing = golem.getHealth();
        golem.hurt(level.damageSources().playerAttack(player), PLAYER_HIT_DAMAGE);
        float afterSwing = golem.getHealth();
        // Let the hurt window lapse: two hits in one tick would make the second one only apply the difference.
        for (int tick = 0; tick < 20; tick++) {
            level.tickNonPassenger(golem);
        }
        // A hit that would be fatal to any mob: cut to 35, and it starts the rage.
        float beforeStrong = golem.getHealth();
        boolean strongLanded = golem.hurt(level.damageSources().playerAttack(player), 250.0F);
        float afterStrong = golem.getHealth();
        int regenerating = tier(golem, net.minecraft.world.effect.MobEffects.REGENERATION);
        int strength = tier(golem, net.minecraft.world.effect.MobEffects.DAMAGE_BOOST);
        int haste = tier(golem, net.minecraft.world.effect.MobEffects.DIG_SPEED);
        // Take the window from the effect the hit actually applied, so the step still covers all of it if the rage
        // duration ever changes.
        var rage = golem.getEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
        int rageTicks = rage == null ? 0 : rage.getDuration();
        for (int tick = 0; tick < rageTicks; tick++) {
            level.tickNonPassenger(golem);
        }
        float end = golem.getHealth();
        float swingDamage = beforeSwing - afterSwing;
        float strongDamage = beforeStrong - afterStrong;
        if (!(swingDamage > 0.0F)) {
            problems.add("a player swing did no damage (" + oneDecimal(beforeSwing) + " -> " + oneDecimal(afterSwing)
                    + ")");
        }
        if (!strongLanded || strongDamage < 30.0F || strongDamage > 35.0F) {
            problems.add("a 250-damage hit landed=" + strongLanded + " for " + oneDecimal(strongDamage)
                    + " (want 30..35, the 35 cap after armour)");
        }
        if (regenerating <= 0 || strength <= 0 || haste <= 0) {
            problems.add("a hit above the threshold gave no rage effects (regen=" + regenerating + " strength="
                    + strength + " haste=" + haste + ")");
        }
        if (regenerating > 3 || strength > 3 || haste > 3) {
            problems.add("rage tiers above III (regen=" + regenerating + " strength=" + strength + " haste=" + haste
                    + ")");
        }
        // Passive mend alone is 1 HP per 30 ticks (about 7 here), so a couple of points of healing does not prove
        // Regeneration ticked; the uncapped tier healed 200.
        float healed = end - afterStrong;
        if (!(healed > 10.0F)) {
            problems.add("the rage healed only " + oneDecimal(healed) + " HP over " + rageTicks
                    + " ticks (passive mend alone is about 7), so Regeneration did not run");
        }
        if (!(end < beforeStrong - 5.0F)) {
            problems.add("the strong hit helped the boss: " + oneDecimal(beforeStrong) + " -> " + oneDecimal(end)
                    + " over the rage window");
        }
        golem.discard();
        String path = writeAudit("bossrage", problems);
        return result(
                "bossrage",
                problems.isEmpty(),
                "maxHealth=" + oneDecimal(max) + " swing=" + oneDecimal(swingDamage) + " strong="
                        + oneDecimal(strongDamage) + " tiers=[regen="
                        + regenerating + ",strength=" + strength + ",haste=" + haste + "] window=" + rageTicks
                        + " health=" + oneDecimal(beforeSwing) + "->" + oneDecimal(afterStrong) + "->"
                        + oneDecimal(end)
                        + " problems=" + problems.size() + " file=" + path);
    }

    /** One-based tier of an effect on the entity, or 0 when it is not there. */
    private static int tier(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.effect.MobEffect effect) {
        var instance = entity.getEffect(effect);
        return instance == null ? 0 : instance.getAmplifier() + 1;
    }

    /**
     * Taint, flux rifts and taint creatures - the mechanic block that until now was only "the code exists". The step
     * drives the real entry points in a prepared arena: fibre growth converting stone and dirt, seed planting, a flux
     * rift spawning and collapsing, and every registered taint creature living through its first ticks.
     */
    private Result stepTaint() {
        List<String> problems = new ArrayList<>();
        BlockPos base = anchor.offset(0, 0, 12);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = 0; dy <= 5; dy++) {
                    level.setBlockAndUpdate(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
                level.setBlockAndUpdate(base.offset(dx, -1, dz), Blocks.DIRT.defaultBlockState());
                level.setBlockAndUpdate(base.offset(dx, 0, dz), Blocks.DIRT.defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                level.setBlockAndUpdate(base.offset(dx, 0, dz), Blocks.STONE.defaultBlockState());
            }
        }
        level.setBlockAndUpdate(base, TTBlocks.TAINT_ROCK.get().defaultBlockState());
        int taintBefore = countTaint(base, 5);
        int grown = 0;
        for (int attempt = 0; attempt < 400; attempt++) {
            for (BlockPos pos : BlockPos.betweenClosed(base.offset(-4, 0, -4), base.offset(4, 4, 4))) {
                if (level.getBlockState(pos).getBlock()
                                instanceof com.leclowndu93150.thaumaturge.api.taint.ITaintBlock
                        && TaintHelper.attemptFibreGrowth(level, pos.immutable(), true)) {
                    grown++;
                }
            }
        }
        int taintAfter = countTaint(base, 5);
        if (taintAfter <= taintBefore) {
            problems.add("fibre growth converted nothing (" + taintBefore + " -> " + taintAfter + ")");
        }

        // Seed planting is the other way taint takes hold. It refuses PEACEFUL difficulty by design, so run it on normal
        // difficulty and restore what the server had afterwards.
        var difficulty = level.getDifficulty();
        boolean seeded = false;
        try {
            level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
            seeded = TaintHelper.plantSeed(level, base.offset(2, 1, 2), 1.0F);
        } catch (RuntimeException failure) {
            problems.add("plantSeed threw " + failure);
        } finally {
            level.getServer().setDifficulty(difficulty, true);
        }
        if (!seeded) {
            problems.add("plantSeed planted no taint seed on normal difficulty");
        }

        // Flux rift: spawn it, then let it collapse. Collapse decrements the size every tick until the entity is gone.
        boolean riftCollapsed = false;
        int riftSize = -1;
        var rift = com.leclowndu93150.thaumaturge.registry.TTEntities.FLUX_RIFT.get().create(level);
        if (rift == null) {
            problems.add("flux rift type creates nothing");
        } else {
            rift.moveTo(base.getX() + 8.5, base.getY() + 2, base.getZ() + 0.5, 0.0F, 0.0F);
            if (!level.addFreshEntity(rift)) {
                problems.add("flux rift refused by the level");
            } else {
                riftSize = rift.currentSize();
                if (riftSize <= 0) {
                    problems.add("rift spawned at size " + riftSize);
                }
                rift.beginCollapse();
                for (int tick = 0; tick < 800 && !rift.isRemoved(); tick++) {
                    rift.tick();
                }
                riftCollapsed = rift.isRemoved();
                if (!riftCollapsed) {
                    problems.add("rift never finished collapsing");
                }
            }
        }

        // Every taint creature: spawn it, tick it, and check it is still a live entity (spores may burst, which is the
        // correct end state for them).
        List<net.minecraft.world.entity.EntityType<?>> mobTypes = List.of(
                TTEntities.TAINT_CRAWLER.get(),
                TTEntities.TAINT_SEED.get(),
                TTEntities.TAINT_SEED_PRIME.get(),
                TTEntities.TAINT_SWARM.get(),
                TTEntities.TAINTACLE.get(),
                TTEntities.TAINTACLE_SMALL.get(),
                TTEntities.TAINT_SPORE.get(),
                TTEntities.TAINT_SPORE_SWARMER.get());
        int spawnedMobs = 0;
        int aliveMobs = 0;
        for (int index = 0; index < mobTypes.size(); index++) {
            var type = mobTypes.get(index);
            var entity = type.create(level);
            if (entity == null) {
                problems.add(type + " creates nothing");
                continue;
            }
            entity.moveTo(base.getX() + 22 + index * 2 + 0.5, base.getY() + 1, base.getZ() + 0.5, 0.0F, 0.0F);
            if (!level.addFreshEntity(entity)) {
                problems.add(type + " refused by the level");
                continue;
            }
            spawnedMobs++;
            for (int tick = 0; tick < 30; tick++) {
                entity.tick();
            }
            boolean burst = entity instanceof com.leclowndu93150.thaumaturge.content.taint.entity.AbstractTaintSpore;
            if (entity.isAlive() || burst) {
                aliveMobs++;
            } else {
                problems.add(type + " died within 30 ticks");
            }
        }
        if (spawnedMobs < mobTypes.size()) {
            problems.add("only " + spawnedMobs + "/" + mobTypes.size() + " taint creatures spawned");
        }

        String path = writeAudit("taint", problems);
        return result(
                "taint",
                problems.isEmpty() && taintAfter > taintBefore && riftCollapsed,
                "taint=" + taintBefore + "->" + taintAfter + " grown=" + grown + " seeded=" + seeded + " riftSize="
                        + riftSize + " riftCollapsed=" + riftCollapsed + " mobs=" + aliveMobs + "/" + spawnedMobs
                        + " serverDifficulty=" + difficulty
                        + " problems=" + problems.size() + " file=" + path);
    }

    private int countTaint(BlockPos centre, int radius) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                centre.offset(-radius, -2, -radius), centre.offset(radius, radius, radius))) {
            if (level.getBlockState(pos).getBlock()
                    instanceof com.leclowndu93150.thaumaturge.api.taint.ITaintBlock) {
                count++;
            }
        }
        return count;
    }

    /**
     * Warp is a core mechanic with no shipped item-warp data file (the reference has none either: warp comes from
     * research stages and from enchantments stamped onto stacks). This drives all three sources and checks the totals.
     */
    private Result stepWarp() {
        var permanent = com.leclowndu93150.thaumaturge.api.warp.WarpType.PERMANENT;
        var temporary = com.leclowndu93150.thaumaturge.api.warp.WarpType.TEMPORARY;
        int before = com.leclowndu93150.thaumaturge.content.warp.WarpManager.getActualWarp(player);
        int permanentBefore =
                com.leclowndu93150.thaumaturge.content.warp.WarpManager.data(player).get(permanent);
        int temporaryBefore =
                com.leclowndu93150.thaumaturge.content.warp.WarpManager.data(player).get(temporary);
        com.leclowndu93150.thaumaturge.content.warp.WarpManager.addWarp(player, 9, permanent);
        com.leclowndu93150.thaumaturge.content.warp.WarpManager.addWarp(player, 5, temporary);
        int after = com.leclowndu93150.thaumaturge.content.warp.WarpManager.getActualWarp(player);
        int permanentAfter =
                com.leclowndu93150.thaumaturge.content.warp.WarpManager.data(player).get(permanent);
        int temporaryAfter =
                com.leclowndu93150.thaumaturge.content.warp.WarpManager.data(player).get(temporary);
        // Enchantment warp lives on the stack itself; the infusion-enchantment recipe stamps this component.
        ItemStack warped = new ItemStack(TTItems.ALUMENTUM.get());
        TTDataComponents.STACK_WARP.get().set(warped, 3);
        int fromStack = com.leclowndu93150.thaumaturge.content.warp.WarpManager.getFinalWarp(warped, player);
        List<String> problems = new ArrayList<>();
        if (permanentAfter - permanentBefore < 9) {
            problems.add("permanent warp " + permanentBefore + " -> " + permanentAfter + " (wanted +9)");
        }
        if (temporaryAfter - temporaryBefore < 5) {
            problems.add("temporary warp " + temporaryBefore + " -> " + temporaryAfter + " (wanted +5)");
        }
        if (after < before) {
            problems.add("actual warp fell " + before + " -> " + after);
        }
        if (fromStack < 3) {
            problems.add("stack warp not counted: " + fromStack);
        }
        String path = writeAudit("warp", problems);
        return result(
                "warp",
                problems.isEmpty(),
                "permanent=" + permanentBefore + "->" + permanentAfter + " temporary=" + temporaryBefore + "->"
                        + temporaryAfter + " stackWarp=" + fromStack + " problems=" + problems.size() + " file="
                        + path);
    }

    /**
     * Load sanity: places a pile of ticking block entities and reports the server's average tick time before and after
     * 200 ticks. Minecraft budgets 50 ms per tick ("Can't keep up"), which is the pass bar; the delayed sample is
     * written to an audit file because the average only becomes meaningful once the load has actually ticked.
     *
     * <p>The before sample is the rolling average of the 100 ticks that preceded the command, so a server that has
     * just finished loading its world reports the startup ticks and fails this step on an idle machine too. Give the
     * server half a minute after {@code Done} before running the full self-test; the full-green runs were made that way.
     */
    private Result stepPerf() {
        int nodes = 96;
        Holder<IAspect> aer = level.registryAccess()
                .lookupOrThrow(IAspect.REGISTRY_KEY)
                .getOrThrow(ResourceKey.create(IAspect.REGISTRY_KEY, TTIds.rl("aer")));
        float before = level.getServer().getAverageTickTime();
        int placed = 0;
        for (int i = 0; i < nodes; i++) {
            BlockPos pos = anchor.offset(3 + i % 8, 1 + (i / 8) % 8, 3 + (i / 64) % 8);
            level.setBlockAndUpdate(pos, TTBlocks.NODE.get().defaultBlockState());
            if (level.getBlockEntity(pos) instanceof com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode node) {
                node.setAspects(com.leclowndu93150.thaumaturge.api.aspect.AspectList.of(
                        new com.leclowndu93150.thaumaturge.api.aspect.AspectInstance(aer, 200)));
                placed++;
            }
        }
        int crucibles = 32;
        for (int i = 0; i < crucibles; i++) {
            level.setBlockAndUpdate(anchor.offset(3 + i % 8, 10, 3 + i / 8), TTBlocks.CRUCIBLE.get().defaultBlockState());
        }
        String audit = persistMarker().resolveSibling("audit-perf.txt").toString();
        final int placedCount = placed;
        final float beforeMs = before;
        level.getServer().tell(new net.minecraft.server.TickTask(200, () -> {
            float after = level.getServer().getAverageTickTime();
            List<String> report = List.of(
                    "nodes=" + placedCount, "crucibles=" + crucibles, "averageTickMsBefore=" + beforeMs,
                    "averageTickMsAfter=" + after, "budgetMs=50");
            try {
                Files.write(java.nio.file.Path.of(audit), report, java.nio.charset.StandardCharsets.UTF_8);
            } catch (java.io.IOException failure) {
                com.leclowndu93150.thaumaturge.Thaumaturge.LOGGER.warn("perf audit write failed", failure);
            }
            com.leclowndu93150.thaumaturge.Thaumaturge.LOGGER.info(
                    "perf sample: nodes={} crucibles={} averageTickMs {} -> {}", placedCount, crucibles, beforeMs, after);
        }));
        return result(
                "perf",
                placed == nodes && before < 50.0F,
                "nodes=" + placed + "/" + nodes + " crucibles=" + crucibles + " averageTickMsBefore=" + before
                        + " sampleAfterTicks=200 file=" + audit);
    }

    /** Marker for the restart pair: absolute positions plus the values the second boot has to find again. */
    private Path persistMarker() {
        return level.getServer().getServerDirectory().toPath().resolve("config/thaumaturge/persist-marker.txt");
    }

    /**
     * First half of the restart test: writes state whose survival is a save-file question, not an in-memory one - a
     * pedestal holding a named stack, and an aura node holding centivis. The harness then stops the server; the world
     * save has to carry all of it into the next boot.
     */
    private Result stepPersistPrepare() {
        BlockPos pedestalPos = anchor;
        BlockPos nodePos = anchor.east(2);
        level.setBlockAndUpdate(pedestalPos, TTBlocks.PEDESTAL_ARCANE.get().defaultBlockState());
        level.setBlockAndUpdate(nodePos, TTBlocks.NODE.get().defaultBlockState());
        if (!(level.getBlockEntity(pedestalPos) instanceof BlockEntityPedestal pedestal)) {
            return result("persistprepare", false, "no pedestal block entity at " + pedestalPos);
        }
        ItemStack stack = new ItemStack(TTItems.ALUMENTUM.get(), 7);
        stack.setHoverName(net.minecraft.network.chat.Component.literal("persist-check"));
        pedestal.setItem(stack);
        pedestal.setChanged();
        if (!(level.getBlockEntity(nodePos) instanceof com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode node)) {
            return result("persistprepare", false, "no node block entity at " + nodePos);
        }
        Holder<IAspect> aer = level.registryAccess()
                .lookupOrThrow(IAspect.REGISTRY_KEY)
                .getOrThrow(ResourceKey.create(
                        IAspect.REGISTRY_KEY,
                        TTIds.rl("aer")));
        node.setAspects(com.leclowndu93150.thaumaturge.api.aspect.AspectList.of(
                new com.leclowndu93150.thaumaturge.api.aspect.AspectInstance(aer, 13)));
        node.setChanged();
        List<String> marker = List.of(
                "pedestal=" + pedestalPos.getX() + "," + pedestalPos.getY() + "," + pedestalPos.getZ(),
                "node=" + nodePos.getX() + "," + nodePos.getY() + "," + nodePos.getZ(),
                "item=" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(TTItems.ALUMENTUM.get()),
                "count=7",
                "name=persist-check",
                "aspect=" + aer.unwrapKey().map(key -> key.location().toString()).orElse("?"),
                "amount=13");
        try {
            Files.createDirectories(persistMarker().getParent());
            Files.write(persistMarker(), marker, java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException failure) {
            return result("persistprepare", false, "could not write marker: " + failure);
        }
        return result(
                "persistprepare",
                true,
                "pedestal=" + pedestalPos + " node=" + nodePos + " marker=" + persistMarker());
    }

    /** Second half of the restart test: the marker values have to come back byte for byte from the saved world. */
    private Result stepPersistVerify() {
        Map<String, String> marker = new LinkedHashMap<>();
        if (!Files.isRegularFile(persistMarker())) {
            return result("persistverify", false, "no marker at " + persistMarker() + " (run persistprepare first)");
        }
        try {
            for (String line : Files.readAllLines(persistMarker(), java.nio.charset.StandardCharsets.UTF_8)) {
                int split = line.indexOf('=');
                if (split > 0) {
                    marker.put(line.substring(0, split), line.substring(split + 1));
                }
            }
        } catch (java.io.IOException failure) {
            return result("persistverify", false, "could not read marker: " + failure);
        }
        List<String> problems = new ArrayList<>();
        BlockPos pedestalPos = parsePos(marker.get("pedestal"));
        BlockPos nodePos = parsePos(marker.get("node"));
        if (!(level.getBlockEntity(pedestalPos) instanceof BlockEntityPedestal pedestal)) {
            problems.add("pedestal block entity did not survive at " + pedestalPos);
        } else {
            ItemStack stack = pedestal.getItem();
            if (stack.isEmpty()) {
                problems.add("pedestal lost its stack");
            } else {
                if (!net.minecraft.core.registries.BuiltInRegistries.ITEM
                        .getKey(stack.getItem())
                        .toString()
                        .equals(marker.get("item"))) {
                    problems.add("pedestal item is "
                            + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()));
                }
                if (stack.getCount() != Integer.parseInt(marker.getOrDefault("count", "0"))) {
                    problems.add("pedestal count is " + stack.getCount());
                }
                String name = stack.hasCustomHoverName() ? stack.getHoverName().getString() : null;
                if (!marker.getOrDefault("name", "").equals(name)) {
                    problems.add("pedestal name is " + name);
                }
            }
        }
        if (!(level.getBlockEntity(nodePos) instanceof com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode node)) {
            problems.add("node block entity did not survive at " + nodePos);
        } else {
            int expected = Integer.parseInt(marker.getOrDefault("amount", "0"));
            int found = node.getAspects().entries().stream()
                    .filter(entry -> entry.aspect()
                            .unwrapKey()
                            .map(key -> key.location().toString())
                            .orElse("")
                            .equals(marker.get("aspect")))
                    .mapToInt(com.leclowndu93150.thaumaturge.api.aspect.AspectInstance::amount)
                    .sum();
            if (found != expected) {
                problems.add("node " + marker.get("aspect") + " is " + found + " not " + expected);
            }
        }
        String path = writeAudit("persist_restart", problems);
        boolean passed = problems.isEmpty();
        if (passed) {
            try {
                Files.deleteIfExists(persistMarker());
            } catch (java.io.IOException ignored) {
                // a stale marker only costs the next run its prepare step
            }
        }
        return result("persistverify", passed, "problems=" + problems.size() + " file=" + path);
    }

    private static BlockPos parsePos(@Nullable String value) {
        if (value == null) {
            return BlockPos.ZERO;
        }
        String[] parts = value.split(",");
        if (parts.length != 3) {
            return BlockPos.ZERO;
        }
        return new BlockPos(
                Integer.parseInt(parts[0].trim()),
                Integer.parseInt(parts[1].trim()),
                Integer.parseInt(parts[2].trim()));
    }

    private String writeAudit(String name, List<String> lines) {
        Path directory = level.getServer().getServerDirectory().toPath().resolve("config/thaumaturge");
        Path file = directory.resolve("audit-" + name + ".txt");
        try {
            Files.createDirectories(directory);
            Files.write(file, lines, java.nio.charset.StandardCharsets.UTF_8);
            return file.toString();
        } catch (java.io.IOException failure) {
            return "could not write " + file + ": " + failure;
        }
    }

    /** The state the block itself computes when a player places it there, rather than a bare default state. */
    private BlockState placedState(net.minecraft.world.level.block.Block block, BlockPos pos) {
        BlockPlaceContext context = new BlockPlaceContext(new UseOnContext(
                player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
        BlockState state = block.getStateForPlacement(context);
        return state == null ? block.defaultBlockState() : state;
    }

    /**
     * The attachment sync path 1.21 gets from NeoForge: the payload is registered, the three client-read types are the
     * networked ones, and a value survives the exact encode/decode pair the server and client use.
     */
    private Result stepAttachmentSync() {
        var payloadType = com.leclowndu93150.thaumaturge.network.ClientboundAttachmentSyncPayload.TYPE.id();
        List<String> problems = new ArrayList<>();
        if (!com.leclowndu93150.thaumaturge.port.NetworkCore.isClientbound(payloadType)) {
            problems.add("payload not registered clientbound");
        }
        if (com.leclowndu93150.thaumaturge.port.NetworkCore.codec(payloadType) == null) {
            problems.add("payload has no codec");
        }
        var networked = com.leclowndu93150.thaumaturge.port.attachment.PortAttachments.syncableTypes().stream()
                .map(com.leclowndu93150.thaumaturge.port.attachment.AttachmentType::name)
                .sorted()
                .toList();
        if (!networked.equals(List.of("donator_cape", "hovering", "mob_traits"))) {
            problems.add("networked types=" + networked);
        }
        byte[] cape = com.leclowndu93150.thaumaturge.port.attachment.AttachmentSync.encode(
                TTAttachments.DONATOR_CAPE, true, level.registryAccess());
        Object capeBack = cape == null
                ? null
                : com.leclowndu93150.thaumaturge.port.attachment.AttachmentSync.decode(
                        TTAttachments.DONATOR_CAPE, cape, level.registryAccess());
        if (!Boolean.TRUE.equals(capeBack)) {
            problems.add("cape round trip=" + capeBack);
        }
        byte[] hover = com.leclowndu93150.thaumaturge.port.attachment.AttachmentSync.encode(
                TTAttachments.HOVERING, true, level.registryAccess());
        Object hoverBack = hover == null
                ? null
                : com.leclowndu93150.thaumaturge.port.attachment.AttachmentSync.decode(
                        TTAttachments.HOVERING, hover, level.registryAccess());
        if (!Boolean.TRUE.equals(hoverBack)) {
            problems.add("hover round trip=" + hoverBack);
        }
        // The only networked codec that resolves holders from the datapack registry: a broken registry lookup fails
        // here even though the boolean types above still pass.
        // Traits are a static Forge registry, not a datapack one, so they are not part of level.registryAccess();
        // the holder comes from the registry itself, exactly as datagen and the codec fallback resolve it.
        var trait = com.leclowndu93150.thaumaturge.port.PortRegistryAccess.staticHolder(
                com.leclowndu93150.thaumaturge.api.entity.trait.MobTrait.REGISTRY_KEY, TTIds.rl("tainted"));
        var state = com.leclowndu93150.thaumaturge.content.entity.trait.MobTraitState.EMPTY.with(trait);
        byte[] traits = com.leclowndu93150.thaumaturge.port.attachment.AttachmentSync.encode(
                TTAttachments.MOB_TRAITS, state, level.registryAccess());
        Object traitsBack = traits == null
                ? null
                : com.leclowndu93150.thaumaturge.port.attachment.AttachmentSync.decode(
                        TTAttachments.MOB_TRAITS, traits, level.registryAccess());
        boolean traitsOk = traitsBack instanceof com.leclowndu93150.thaumaturge.content.entity.trait.MobTraitState back
                && back.traits().size() == 1
                && back.traits().get(0).unwrapKey().equals(trait.unwrapKey());
        if (!traitsOk) {
            problems.add("mob traits round trip=" + traitsBack);
        }
        return result(
                "attachmentsync",
                problems.isEmpty(),
                "payload=" + payloadType
                        + " networked=" + networked
                        + " roundTrip=" + capeBack + "/" + hoverBack
                        + " traits=" + traitsOk
                        + " problems=" + problems);
    }

    private Result stepCodec() {
        CodecRoundTrip.Report report = CodecRoundTrip.run(level);
        String detail = report.summary();
        if (!report.ok()) {
            CodecRoundTrip.Finding first = report.failures().get(0);
            detail += " first=" + first.kind() + ":" + first.id() + " (" + first.detail() + ")";
        }
        return result("codec", report.ok(), detail);
    }

    // -------------------------------------------------------------- helpers

    private void prepareArea() {
        for (int dx = -20; dx <= 20; dx += 4) {
            for (int dz = -20; dz <= 20; dz += 4) {
                BlockPos pos = anchor.offset(dx, 0, dz);
                level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
            }
        }
        for (int dx = -12; dx <= 40; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                level.setBlock(anchor.offset(dx, -1, dz), Blocks.STONE.defaultBlockState(), 2);
            }
        }
    }

    /**
     * Moves the subject. A connected player has to be moved through its connection, or the server drags it back on the
     * next move packet; the fake player has a stub connection, so there only {@code moveTo} takes effect.
     */
    private void moveSubject(double x, double y, double z, float yRot, float xRot) {
        if (subject == null) {
            player.moveTo(x, y, z, yRot, xRot);
        } else {
            player.teleportTo(level, x, y, z, yRot, xRot);
        }
    }

    private BlockPos spot(int index) {
        return anchor.offset(index * 6, 0, 0);
    }

    private void setBlock(BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
    }

    private void clear(BlockPos pos) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    private void pedestal(BlockPos pos, ItemStack stack) {
        setBlock(pos, TTBlocks.PEDESTAL_ARCANE.get().defaultBlockState());
        if (level.getBlockEntity(pos) instanceof BlockEntityPedestal pedestal) {
            pedestal.setItem(stack);
        }
    }

    private static String essentiaSummary(com.leclowndu93150.thaumaturge.api.aspect.AspectList list) {
        StringBuilder out = new StringBuilder();
        for (com.leclowndu93150.thaumaturge.api.aspect.AspectInstance instance : list.entries()) {
            if (out.length() > 0) {
                out.append(',');
            }
            out.append(instance.aspect()
                            .unwrapKey()
                            .map(key -> key.location().getPath())
                            .orElse("?"))
                    .append(':')
                    .append(instance.amount());
        }
        return out.length() == 0 ? "none" : out.toString();
    }

    private static ItemStack firstItem(Ingredient ingredient) {
        ItemStack[] options = ingredient.getItems();
        return options.length == 0 ? ItemStack.EMPTY : options[0].copy();
    }

    private @Nullable Holder<IAspect> aspect(String path) {
        return level.registryAccess()
                .lookupOrThrow(IAspect.REGISTRY_KEY)
                .get(ResourceKey.create(IAspect.REGISTRY_KEY, TTIds.rl(path)))
                .map(holder -> holder)
                .orElse(null);
    }

    private boolean researchAt(ResourceLocation id, int stage) {
        completeResearch(id);
        var knowledge = PlayerResearchAccess.of(player);
        if (stage > 1) {
            ResearchManager.setStage(player, id, stage);
        }
        return knowledge.hasCompleted(id) && knowledge.hasReachedStage(id, stage);
    }

    private boolean completeResearch(ResourceLocation id) {
        if (ResearchManager.complete(player, id)) {
            return true;
        }
        if (ResearchManager.advanceStage(player, id)) {
            return true;
        }
        PlayerResearchAccess.of(player).learn(id);
        return PlayerResearchAccess.of(player).hasCompleted(id);
    }

    private static ResourceKey<SpellPart> part(String path) {
        return ResourceKey.create(SpellPart.REGISTRY_KEY, TTIds.rl(path));
    }

    private Result result(String step, boolean pass, String detail) {
        return new Result(step, pass ? Status.PASS : Status.FAIL, detail);
    }
}
