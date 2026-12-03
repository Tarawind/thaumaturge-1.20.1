package com.leclowndu93150.thaumaturge.debug;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.network.ClientboundAuraSnapshotPayload;
import com.leclowndu93150.thaumaturge.network.ServerboundRequestAuraChunkPayload;
import com.leclowndu93150.thaumaturge.port.PacketStats;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Two tallies for the aura pair on {@code thaumaturge:main} and the busiest tick any of them landed in, so the next
 * claim about this channel can be checked against a run instead of argued about.
 *
 * <p>Off unless the JVM is started with {@code -Dthaumaturge.netstats=true}. Logs nothing until the server stops.
 */
@EventBusSubscriber(modid = TTIds.MODID)
public final class NetStats {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-netstats");
    private static final boolean ENABLED = Boolean.getBoolean("thaumaturge.netstats");

    private static final ResourceLocation REQUEST = ServerboundRequestAuraChunkPayload.TYPE.id();
    private static final ResourceLocation SNAPSHOT = ClientboundAuraSnapshotPayload.TYPE.id();

    private static long ticks;
    private static long requests;
    private static long snapshots;
    private static int payloadsThisTick;
    private static int busiestTick;

    static {
        PacketStats.install(new PacketStats.Sink() {
            @Override
            public void sent(ResourceLocation id) {
                NetStats.sent(id);
            }

            @Override
            public void received(ResourceLocation id) {
                NetStats.received(id);
            }
        });
    }

    private NetStats() {}

    public static void sent(ResourceLocation id) {
        if (ENABLED && SNAPSHOT.equals(id)) {
            snapshots++;
            countTick();
        }
    }

    public static void received(ResourceLocation id) {
        if (ENABLED && REQUEST.equals(id)) {
            requests++;
            countTick();
        }
    }

    private static void countTick() {
        busiestTick = Math.max(busiestTick, ++payloadsThisTick);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) {
            return;
        }
        ticks++;
        payloadsThisTick = 0;
    }

    @SubscribeEvent
    public static void onStopping(ServerStoppingEvent event) {
        if (!ENABLED) {
            return;
        }
        LOGGER.info(
                "netstats TOTAL ticks={} requests={} snapshots={} busiestTick={}",
                ticks,
                requests,
                snapshots,
                busiestTick);
    }
}
