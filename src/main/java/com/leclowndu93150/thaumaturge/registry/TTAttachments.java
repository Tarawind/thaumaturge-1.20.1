package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.aura.AuraData;
import com.leclowndu93150.thaumaturge.content.aura.pressure.FluxPressureState;
import com.leclowndu93150.thaumaturge.content.casters.BlockWorkQueues;
import com.leclowndu93150.thaumaturge.content.eldritch.encounter.LabyrinthBinding;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.world.MazeStamp;
import com.leclowndu93150.thaumaturge.content.eldritch.portal.TransitState;
import com.leclowndu93150.thaumaturge.content.entity.trait.MobTraitRuntime;
import com.leclowndu93150.thaumaturge.content.entity.trait.MobTraitState;
import com.leclowndu93150.thaumaturge.content.equipment.DestructiveSwingMemory;
import com.leclowndu93150.thaumaturge.content.equipment.runic.RunicShieldState;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealWorldIndex;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealsChunkData;
import com.leclowndu93150.thaumaturge.content.golem.tasks.TaskBoard;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerSwapQueue;
import com.leclowndu93150.thaumaturge.content.research.PlayerKnowledge;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPoolData;
import com.leclowndu93150.thaumaturge.content.spell.casting.ChannelSummaryCache;
import com.leclowndu93150.thaumaturge.content.spell.engine.CastBudgets;
import com.leclowndu93150.thaumaturge.content.spell.engine.DelayedSpells;
import com.leclowndu93150.thaumaturge.content.taint.ecology.TaintBloomIndex;
import com.leclowndu93150.thaumaturge.content.taint.ecology.TaintColumns;
import com.leclowndu93150.thaumaturge.content.taint.ecology.TaintPressure;
import com.leclowndu93150.thaumaturge.content.taint.flux.PhysicalFluxSamples;
import com.leclowndu93150.thaumaturge.content.warding.ArcaneLockChunkData;
import com.leclowndu93150.thaumaturge.content.warding.WardChunkData;
import com.leclowndu93150.thaumaturge.content.warp.WarpData;
import com.mojang.serialization.Codec;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import net.minecraftforge.eventbus.api.IEventBus;
import com.leclowndu93150.thaumaturge.port.attachment.AttachmentType;
import com.leclowndu93150.thaumaturge.port.attachment.PortAttachments;

public final class TTAttachments {

    public static final AttachmentType<PlayerKnowledge> KNOWLEDGE = register(
            "knowledge",
            () -> AttachmentType.builder(PlayerKnowledge::new)
                    .serialize(PlayerKnowledge.CODEC.codec())
                    .copyOnDeath()
                    .build());

    public static final AttachmentType<AuraData> AURA = register(
            "aura",
            () -> AttachmentType.builder(AuraData::new)
                    .serialize(AuraData.CODEC.codec())
                    .build());

    public static final AttachmentType<AspectPoolData> ASPECT_POOL = register(
            "aspect_pool",
            () -> AttachmentType.builder(AspectPoolData::new)
                    .serialize(AspectPoolData.CODEC.codec())
                    .copyOnDeath()
                    .build());

    public static final AttachmentType<WarpData> WARP = register(
            "warp",
            () -> AttachmentType.builder(WarpData::new)
                    .serialize(WarpData.CODEC.codec())
                    .copyOnDeath()
                    .build());

    public static final AttachmentType<DustTriggerSwapQueue> DUST_TRIGGER_QUEUE =
            register(
                    "dust_trigger_queue",
                    () -> AttachmentType.builder(DustTriggerSwapQueue::new)
                            .serialize(DustTriggerSwapQueue.CODEC.codec())
                            .build());

    public static final AttachmentType<MazeStamp> LABYRINTH_STAMP = register(
            "labyrinth_stamp",
            () -> AttachmentType.builder(() -> MazeStamp.NONE)
                    .serialize(MazeStamp.CODEC.codec(), MazeStamp::present)
                    .build());

    public static final AttachmentType<BlockPos> OBELISK_SITE_MEMBER = register(
            "obelisk_site_member",
            () -> AttachmentType.builder(() -> BlockPos.ZERO)
                    .serialize(BlockPos.CODEC.fieldOf("altar").codec())
                    .build());

    public static final AttachmentType<LabyrinthBinding> LABYRINTH_BINDING =
            register(
                    "labyrinth_binding",
                    () -> AttachmentType.builder(() -> LabyrinthBinding.NONE)
                            .serialize(LabyrinthBinding.CODEC.codec(), LabyrinthBinding::bound)
                            .build());

    public static final AttachmentType<TransitState> LABYRINTH_TRANSIT = register(
            "labyrinth_transit", () -> AttachmentType.builder(TransitState::new).build());

    public static final AttachmentType<Integer> GRAPPLE_ID =
            register("grapple_id", () -> AttachmentType.builder(() -> -1).build());

    public static final AttachmentType<DestructiveSwingMemory> DESTRUCTIVE_SWING =
            register(
                    "destructive_swing",
                    () -> AttachmentType.builder(DestructiveSwingMemory::new).build());

    public static final AttachmentType<Boolean> DONATOR_CAPE = register(
            "donator_cape",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .sync(ByteBufCodecs.BOOL)
                    .copyOnDeath()
                    .build());

    public static final AttachmentType<Boolean> DONATOR_WELCOMED = register(
            "donator_welcomed",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .copyOnDeath()
                    .build());

    public static final AttachmentType<Long> CASTER_COOLDOWN =
            register("caster_cooldown", () -> AttachmentType.builder(() -> 0L).build());

    public static final AttachmentType<Long> CLOUD_JUMP_TIME =
            register("cloud_jump_time", () -> AttachmentType.builder(() -> 0L).build());

    public static final AttachmentType<RunicShieldState> RUNIC_SHIELD = register(
            "runic_shield", () -> AttachmentType.builder(RunicShieldState::new).build());

    public static final AttachmentType<CastBudgets> SPELL_BUDGETS = register(
            "spell_budgets", () -> AttachmentType.builder(CastBudgets::new).build());

    public static final AttachmentType<DelayedSpells> DELAYED_SPELLS = register(
            "delayed_spells", () -> AttachmentType.builder(DelayedSpells::new).build());

    public static final AttachmentType<BlockWorkQueues> BLOCK_WORK_QUEUES = register(
            "block_work_queues",
            () -> AttachmentType.builder(BlockWorkQueues::new).build());

    public static final AttachmentType<SealsChunkData> SEALS = register(
            "seals",
            () -> AttachmentType.builder(SealsChunkData::new)
                    .serialize(SealsChunkData.CODEC.codec())
                    .build());

    public static final AttachmentType<SealWorldIndex> SEAL_INDEX = register(
            "seal_index", () -> AttachmentType.builder(SealWorldIndex::new).build());

    public static final AttachmentType<WardChunkData> WARDS = register(
            "wards",
            () -> AttachmentType.builder(WardChunkData::new)
                    .serialize(WardChunkData.CODEC)
                    .build());

    public static final AttachmentType<ArcaneLockChunkData> ARCANE_LOCKS = register(
            "arcane_locks",
            () -> AttachmentType.builder(ArcaneLockChunkData::new)
                    .serialize(ArcaneLockChunkData.CODEC)
                    .build());

    public static final AttachmentType<TaskBoard> GOLEM_TASKS =
            register("golem_tasks", () -> AttachmentType.builder(TaskBoard::new).build());

    public static final AttachmentType<Set<BlockPos>> EAR_INDEX = register(
            "ear_index",
            () -> AttachmentType.<Set<BlockPos>>builder(() -> ConcurrentHashMap.newKeySet())
                    .build());

    public static final AttachmentType<MobTraitState> MOB_TRAITS = register(
            "mob_traits",
            () -> AttachmentType.builder(() -> MobTraitState.EMPTY)
                    .serialize(MobTraitState.CODEC.codec(), state -> !state.isEmpty())
                    .sync(MobTraitState.STREAM_CODEC)
                    .copyOnDeath()
                    .build());

    public static final AttachmentType<MobTraitRuntime> MOB_TRAIT_RUNTIME = register(
            "mob_trait_runtime",
            () -> AttachmentType.builder(MobTraitRuntime::new).build());

    public static final AttachmentType<Boolean> CHAMPION_ROLLED = register(
            "champion_rolled",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .copyOnDeath()
                    .build());

    public static final AttachmentType<ChannelSummaryCache> CHANNEL_SUMMARY =
            register(
                    "channel_summary",
                    () -> AttachmentType.builder(ChannelSummaryCache::new).build());

    public static final AttachmentType<Long> WAYFINDING_PULSE =
            register("wayfinding_pulse", () -> AttachmentType.builder(() -> 0L).build());

    public static final AttachmentType<FluxPressureState> FLUX_PRESSURE = register(
            "flux_pressure",
            () -> AttachmentType.builder(FluxPressureState::new).build());

    public static final AttachmentType<Boolean> HOVERING = register(
            "hovering",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL, hovering -> hovering)
                    .sync(ByteBufCodecs.BOOL)
                    .build());
    public static final AttachmentType<Integer> HOVER_CHARGE = register(
            "hover_charge",
            () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT, charge -> charge > 0)
                    .build());

    public static final AttachmentType<TaintPressure> TAINT_PRESSURE = register(
            "taint_pressure",
            () -> AttachmentType.builder(TaintPressure::new)
                    .serialize(TaintPressure.CODEC.codec())
                    .build());
    public static final AttachmentType<TaintColumns> TAINT_COLUMNS = register(
            "taint_columns",
            () -> AttachmentType.builder(TaintColumns::new)
                    .serialize(TaintColumns.CODEC.codec())
                    .build());
    public static final AttachmentType<TaintBloomIndex> TAINT_BLOOMS = register(
            "taint_blooms", () -> AttachmentType.builder(TaintBloomIndex::new).build());
    public static final AttachmentType<PhysicalFluxSamples> PHYSICAL_FLUX_SAMPLES =
            register(
                    "physical_flux_samples",
                    () -> AttachmentType.builder(PhysicalFluxSamples::new).build());
    public static final AttachmentType<Boolean> TAINT_LEGACY_IMPORTED = register(
            "taint_legacy_imported",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());
    public static final AttachmentType<Boolean> LEGACY_TAINT_SPIDERLING = register(
            "legacy_taint_spiderling",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());

    private TTAttachments() {}

    private static <T> AttachmentType<T> register(String name, Supplier<AttachmentType<T>> supplier) {
        AttachmentType<T> type = supplier.get();
        type.setName(name);
        PortAttachments.register(type);
        return type;
    }

    public static void register(IEventBus modBus) {
        // Types register themselves; the capability that stores them is wired in Thaumaturge.
    }

    public static final AttachmentType<Long> SLOT_SCAN_TIME =
            register("slot_scan_time", () -> AttachmentType.builder(() -> 0L).build());
}
