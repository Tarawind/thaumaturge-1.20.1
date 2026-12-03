package com.leclowndu93150.thaumaturge.debug;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearch;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess;
import com.leclowndu93150.thaumaturge.api.golems.GolemDispatch;
import com.leclowndu93150.thaumaturge.api.golems.seals.ISealEntity;
import com.leclowndu93150.thaumaturge.api.golems.seals.SealPos;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanTarget;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanningManager;
import com.leclowndu93150.thaumaturge.content.aura.AuraData;
import com.leclowndu93150.thaumaturge.content.aura.AuraManager;
import com.leclowndu93150.thaumaturge.content.eldritch.altar.BlockEntityEldritchAltar;
import com.leclowndu93150.thaumaturge.content.golem.EntityThaumaturgeGolem;
import com.leclowndu93150.thaumaturge.content.golem.ItemSealPlacer;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealEntity;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.leclowndu93150.thaumaturge.port.attachment.PortAttachments;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.registry.TTEntities;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTSeals;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Writes one value per persisted store (player research, a chunk-attached seal, a golem's restriction and rank, a block
 * entity's altar state, the chunk-attached aura) and then reports every one of them under the same keys. Running
 * {@code prepare} before a restart and {@code report} after it turns a silent reset into a visible diff.
 */
public final class PersistCheck {
    private static final ResourceLocation RESEARCH = TTIds.rl("alumentum");
    private static final ResourceLocation SCAN_KEY = TTIds.rl("ore");
    private static final ResourceLocation SEAL_TYPE_ID = TTIds.rl("pickup");
    // vis equal to base, so the per-tick rebalance between chunks has nothing to move and the value stays comparable
    private static final short BASE = 137;
    private static final float VIS = 137.0F;
    private static final float FLUX = 22.0F;
    private static final int ALTAR_EYES = 4;
    private static final int GOLEM_RANK_XP = 120;
    private static final int GOLEM_HOME_RADIUS = 16;
    private static final double SEARCH_RADIUS = 64.0D;
    private static final int CODEC_FAILURES_SHOWN = 8;

    private final ServerLevel level;
    private final BlockPos anchor;
    private final ServerPlayer player;

    public PersistCheck(ServerLevel level, BlockPos anchor, ServerPlayer player) {
        this.level = level;
        this.anchor = anchor;
        this.player = player;
    }

    /** Lays down the state, then immediately reports it. */
    public List<String> prepare() {
        completeResearch(RESEARCH);
        ScanningManager.scanSilently(
                player, List.of(ScanTarget.stack(new ItemStack(TTBlocks.ORE_AMBER.get()))));
        placeSeal();
        spawnGolem();
        lightAltar();
        seedAura();
        return sample("prepared");
    }

    /** Reads the state back without writing anything. */
    public List<String> report() {
        return sample("read back");
    }

    private void placeSeal() {
        // A seal sits on the block it is clicked against, keyed by that block and face.
        BlockPos pos = sealSpot();
        level.getChunkAt(pos);
        level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
        ItemStack stack = new ItemStack(TTItems.SEAL_PICKUP.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        TTItems.SEAL_PICKUP.get()
                .onItemUseFirst(
                        stack,
                        new UseOnContext(
                                level,
                                player,
                                InteractionHand.MAIN_HAND,
                                stack,
                                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
    }

    private void spawnGolem() {
        EntityThaumaturgeGolem golem = TTEntities.THAUMATURGE_GOLEM.get().create(level);
        if (golem == null) {
            return;
        }
        BlockPos home = golemSpot();
        level.getChunkAt(home);
        // a real platform, and no AI, or the golem walks off the single block and falls out of the world
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                level.setBlock(home.offset(dx, -1, dz), Blocks.STONE.defaultBlockState(), 3);
                level.setBlock(home.offset(dx, 0, dz), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(home.offset(dx, 1, dz), Blocks.AIR.defaultBlockState(), 3);
            }
        }
        golem.moveTo(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D, 0.0F, 0.0F);
        golem.restrictTo(home, GOLEM_HOME_RADIUS);
        golem.setRankXp(GOLEM_RANK_XP);
        golem.setNoAi(true);
        golem.setValidSpawn();
        golem.setOwner(player);
        // the probe spawns far above the player: without this vanilla despawns the golem within a second
        golem.setPersistenceRequired();
        level.addFreshEntity(golem);
    }

    private void lightAltar() {
        BlockPos pos = altarSpot();
        level.getChunkAt(pos);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, TTBlocks.ELDRITCH_ALTAR.get().defaultBlockState(), 3);
        BlockState state = level.getBlockState(pos);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        for (int eye = 0; eye < ALTAR_EYES; eye++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(TTItems.ELDRITCH_EYE.get()));
            state.use(level, player, InteractionHand.MAIN_HAND, hit);
        }
    }

    private void seedAura() {
        AuraData data = AuraManager.chunkAt(level, anchor);
        if (data == null) {
            return;
        }
        data.setBase(BASE);
        data.setVis(VIS);
        data.setFlux(FLUX);
    }

    private List<String> sample(String phase) {
        List<String> lines = new ArrayList<>();
        PlayerResearch knowledge = PlayerResearchAccess.of(player);
        lines.add("research." + RESEARCH.getPath() + "=" + knowledge.hasCompleted(RESEARCH));
        lines.add("research.scan." + SCAN_KEY.getPath() + "=" + knowledge.knows(SCAN_KEY));

        Optional<ISealEntity> seal = GolemDispatch.sealAt(level, new SealPos(sealSpot(), Direction.UP));
        lines.add("seal.owner=" + seal.map(s -> String.valueOf(s.owner())).orElse("absent"));
        // the raw chunk store, so a seal that is saved but not indexed is distinguishable from one that is gone
        LevelChunk sealChunk = level.getChunkAt(sealSpot());
        lines.add("seal.chunk=" + PortAttachments.get(sealChunk, TTAttachments.SEALS).seals().size());
        // exactly what the chunk writes on save, and what the seal codec produces on its own
        var bag = sealChunk.getCapability(PortAttachments.BAG).orElse(null);
        lines.add("seal.bagkeys=" + (bag == null ? "no-bag" : bag.serializeNBT().getAllKeys().toString()));
        var encoded = TTAttachments.SEALS
                .codec()
                .encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, PortAttachments.get(sealChunk, TTAttachments.SEALS));
        lines.add("seal.encode="
                + encoded.result().map(tag -> "ok:" + tag.toString().length()).orElseGet(() -> "error:"
                        + encoded.error().map(Object::toString).orElse("?")));
        String roundTrip = "no-encode";
        if (encoded.result().isPresent()) {
            var parsed = TTAttachments.SEALS
                    .codec()
                    .parse(net.minecraft.nbt.NbtOps.INSTANCE, encoded.result().get());
            roundTrip = parsed.result()
                    .map(value -> "ok:" + value.seals().size())
                    .orElseGet(() -> "error:" + parsed.error().map(Object::toString).orElse("?"));
        }
        lines.add("seal.roundtrip=" + roundTrip);
        var stored = PortAttachments.get(sealChunk, TTAttachments.SEALS).seals();
        if (!stored.isEmpty()) {
            var one = SealEntity.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, stored.get(0));
            String text = one.result().map(Object::toString).orElse("error");
            lines.add("seal.one.encode=" + (text.length() > 240 ? text.substring(0, 240) : text));
            String back = one.result()
                    .map(tag -> SealEntity.CODEC
                            .parse(net.minecraft.nbt.NbtOps.INSTANCE, tag)
                            .result()
                            .map(value -> "ok")
                            .orElse("empty"))
                    .orElse("no-encode");
            lines.add("seal.one.roundtrip=" + back);
        }
        lines.add("seal.wrapped="
                + encoded.result().map(Object::toString).map(text -> text.length() > 240 ? text.substring(0, 240) : text).orElse("none"));
        lines.add("seal.typelookup=" + TTSeals.registry().getOptional(SEAL_TYPE_ID).isPresent());

        EntityThaumaturgeGolem golem = level.getEntitiesOfClass(
                        EntityThaumaturgeGolem.class, new AABB(anchor).inflate(SEARCH_RADIUS, 16.0D, SEARCH_RADIUS))
                .stream()
                .findFirst()
                .orElse(null);
        lines.add("golem.rankXp=" + (golem == null ? "absent" : String.valueOf(golem.getRankXp())));
        lines.add("golem.home=" + (golem == null ? "absent" : String.valueOf(golem.getRestrictCenter())));
        // level-wide, so a golem that is loaded elsewhere is distinguishable from one that was never saved
        int golems = 0;
        String firstAt = "none";
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof EntityThaumaturgeGolem other) {
                golems++;
                if ("none".equals(firstAt)) {
                    firstAt = other.blockPosition().toString();
                }
            }
        }
        lines.add("golem.level=" + golems + ("none".equals(firstAt) ? "" : "@" + firstAt));

        BlockEntity altar = level.getBlockEntity(altarSpot());
        lines.add("altar.type=" + (altar == null ? "absent" : altar.getClass().getSimpleName()));
        lines.add("altar.eyes="
                + (altar instanceof BlockEntityEldritchAltar state ? String.valueOf(state.getEyes()) : "absent"));

        CodecRoundTrip.Report codecs = CodecRoundTrip.run(level);
        lines.add("codec=" + codecs.summary());
        int shown = 0;
        for (CodecRoundTrip.Finding failure : codecs.failures()) {
            if (shown++ >= CODEC_FAILURES_SHOWN) {
                break;
            }
            lines.add("codec.fail." + failure.kind() + "." + failure.id() + "=" + failure.detail());
        }

        AuraData aura = AuraManager.chunkAt(level, anchor);
        lines.add("aura.vis=" + (aura == null ? "absent" : String.valueOf(round(aura.getVis()))));
        lines.add("aura.flux=" + (aura == null ? "absent" : String.valueOf(round(aura.getFlux()))));
        lines.add("aura.base=" + (aura == null ? "absent" : String.valueOf(aura.getBase())));
        return lines;
    }

    private static String round(float value) {
        return String.valueOf(Math.round(value * 10.0F) / 10.0D);
    }

    private void completeResearch(ResourceLocation id) {
        if (ResearchManager.complete(player, id) || ResearchManager.advanceStage(player, id)) {
            return;
        }
        PlayerResearchAccess.of(player).learn(id);
    }

    private BlockPos sealSpot() {
        return anchor.offset(4, 0, 0);
    }

    private BlockPos golemSpot() {
        return anchor.offset(12, 0, 0);
    }

    private BlockPos altarSpot() {
        return anchor.offset(8, 0, 0);
    }
}
