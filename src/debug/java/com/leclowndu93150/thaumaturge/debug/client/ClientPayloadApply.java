package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.aura.ClientAuraCache;
import com.leclowndu93150.thaumaturge.client.eldritch.ReliquaryViewHolder;
import com.leclowndu93150.thaumaturge.client.taint.TaintEnvironmentClientState;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndexHolder;
import com.leclowndu93150.thaumaturge.content.golem.seals.ClientSealHolder;
import com.leclowndu93150.thaumaturge.content.warding.ClientWardHolder;
import com.leclowndu93150.thaumaturge.debug.network.ServerboundPayloadProbePayload;
import com.leclowndu93150.thaumaturge.port.NetworkCore;
import com.leclowndu93150.thaumaturge.port.PacketDistributor;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.WorkObserver;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

/**
 * Pushes every clientbound payload at this real client and checks what the handler did with it.
 *
 * <p>The codec pass proves the bytes survive the trip; it decodes on the server and compares values there. This step is
 * the rest of the path: the payload is really sent, really decoded on a client, and its handler's body really runs.
 * Each body is watched through {@link WorkObserver}, so "the handler ran without throwing" is measured directly, and a
 * per-payload probe compared before and after the body turns that into "the client state changed".
 *
 * <p>Outcomes: CHANGED (a probe saw the state move), APPLIED (no probe exists for that payload yet, so only the run is
 * proven), FAILED (the handler threw, or its probe saw nothing move), UNREACHED (the payload never arrived).
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(
        value = net.minecraftforge.api.distmarker.Dist.CLIENT,
        modid = com.leclowndu93150.thaumaturge.TTIds.MODID,
        bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientPayloadApply {

    public static final String PROPERTY = "thaumaturge.payloadapply";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String TOUR_PROPERTY = "thaumaturge.uitour";
    /** Give the join, the chunk sends and the UI tour time to settle before pushing payloads at the client. */
    private static final int START_DELAY = 60;
    private static final int REQUEST_INTERVAL = 4;
    private static final int ARRIVAL_TIMEOUT = 80;
    /** The position every sample builder uses, so a probe can look up what the payload was told about. */
    private static final BlockPos PROBE_POS = new BlockPos(3, 4, 5);

    private enum Outcome {
        CHANGED,
        APPLIED,
        FAILED,
        NOOP,
        UNREACHED
    }

    /** Handlers that are empty on purpose, with the reason, so their silence is not reported as a failure. */
    private static final Map<ResourceLocation, String> NOOPS = Map.of(TTIds.rl("update_jei_aspect_list"),
            "JEI is parked for this release, so its handler is empty by design");
    private static final Map<ResourceLocation, Supplier<Object>> PROBES = probes();
    private static final Map<ResourceLocation, Outcome> OUTCOMES = new LinkedHashMap<>();
    private static final Map<ResourceLocation, String> DETAILS = new HashMap<>();
    private static final Map<ResourceLocation, Object> BASELINES = new HashMap<>();
    private static List<ResourceLocation> queue = List.of();
    private static int index;
    private static int wait = REQUEST_INTERVAL;
    private static int timeout;
    private static int startDelay = START_DELAY;
    private static ResourceLocation current;
    private static boolean staged;
    private static boolean done;

    private ClientPayloadApply() {}

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        if (staged && !done && PortUtil.flag(PROPERTY)) {
            LOGGER.warn("payloadapply: client left the world before finishing, pushed={}", OUTCOMES.size());
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!PortUtil.flag(PROPERTY) || done) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        try {
            if (!staged) {
                // The UI tour takes screens and expects the world as it left it, so this step waits for it.
                if (PortUtil.flag(TOUR_PROPERTY) && !ClientUiTour.isFinished()) {
                    return;
                }
                if (startDelay-- > 0) {
                    return;
                }
                start();
                return;
            }
            step();
        } catch (Throwable error) {
            done = true;
            LOGGER.error("payloadapply tick failed", error);
        }
    }

    private static void start() {
        staged = true;
        queue = NetworkCore.ids().stream().filter(NetworkCore::isClientbound).sorted().toList();
        WorkObserver.install(SINK);
        LOGGER.info("payloadapply: pushing {} clientbound payloads", queue.size());
    }

    private static void step() {
        if (current != null) {
            if (++timeout > ARRIVAL_TIMEOUT) {
                String noop = NOOPS.get(current);
                report(
                        current,
                        noop == null ? Outcome.UNREACHED : Outcome.NOOP,
                        noop != null ? noop : "no client work within " + ARRIVAL_TIMEOUT + " ticks");
                current = null;
                timeout = 0;
                wait = REQUEST_INTERVAL;
            }
            return;
        }
        if (index >= queue.size()) {
            finish();
            return;
        }
        if (wait-- > 0) {
            return;
        }
        current = queue.get(index++);
        timeout = 0;
        PacketDistributor.sendToServer(new ServerboundPayloadProbePayload(current));
    }

    /** Watches the handler's enqueued body for the payload this step is currently waiting on. */
    private static final WorkObserver.Sink SINK = new WorkObserver.Sink() {
        @Override
        public void start(ResourceLocation id) {
            if (!id.equals(current)) {
                return;
            }
            BASELINES.put(id, probe(id));
        }

        @Override
        public void end(ResourceLocation id, Throwable error) {
            if (!id.equals(current)) {
                return;
            }
            if (error != null) {
                report(id, Outcome.FAILED, "handler threw " + error);
            } else if (!PROBES.containsKey(id)) {
                report(id, Outcome.APPLIED, "no client-side probe yet");
            } else {
                Object before = BASELINES.get(id);
                Object after = probe(id);
                if (Objects.equals(before, after)) {
                    report(id, Outcome.FAILED, "handler ran but the client state did not change (" + abbreviate(after) + ")");
                } else {
                    report(id, Outcome.CHANGED, null);
                }
            }
            current = null;
            timeout = 0;
            wait = REQUEST_INTERVAL;
        }
    };

    private static void finish() {
        done = true;
        int changed = 0;
        int applied = 0;
        int failed = 0;
        int unreached = 0;
        int noop = 0;
        for (Map.Entry<ResourceLocation, Outcome> entry : OUTCOMES.entrySet()) {
            switch (entry.getValue()) {
                case CHANGED -> changed++;
                case APPLIED -> applied++;
                case FAILED -> failed++;
                case NOOP -> noop++;
                case UNREACHED -> unreached++;
            }
            if (entry.getValue() != Outcome.CHANGED) {
                LOGGER.info("payloadapply {} {}: {}", entry.getValue(), entry.getKey(), DETAILS.get(entry.getKey()));
            }
        }
        LOGGER.info(
                "payloadapply: pushed={} changed={} applied={} noop={} failed={} unreached={}",
                OUTCOMES.size(),
                changed,
                applied,
                noop,
                failed,
                unreached);
        LOGGER.info("payloadapply: done");
    }

    private static void report(ResourceLocation id, Outcome outcome, String detail) {
        OUTCOMES.put(id, outcome);
        if (detail != null) {
            DETAILS.put(id, detail);
        }
    }

    private static Object probe(ResourceLocation id) {
        Supplier<Object> probe = PROBES.get(id);
        if (probe == null) {
            return null;
        }
        try {
            return probe.get();
        } catch (RuntimeException error) {
            return "probe failed: " + error;
        }
    }

    /** Fingerprints of the client-side state each handler writes, copied so an in-place edit cannot compare equal. */
    private static Map<ResourceLocation, Supplier<Object>> probes() {
        Map<ResourceLocation, Supplier<Object>> map = new HashMap<>();
        map.put(TTIds.rl("aspect_index"), () -> String.valueOf(AspectIndexHolder.get()));
        map.put(TTIds.rl("seal"), () -> new HashMap<>(ClientSealHolder.all()));
        map.put(TTIds.rl("seal_chunk"), () -> new HashMap<>(ClientSealHolder.all()));
        map.put(TTIds.rl("ward_chunk"), () -> new HashSet<>(ClientWardHolder.sections()));
        map.put(TTIds.rl("ward_update"), () -> new HashSet<>(ClientWardHolder.sections()));
        map.put(TTIds.rl("aura_snapshot"), () -> ClientAuraCache.latest());
        map.put(TTIds.rl("reliquary_view"), () -> ReliquaryViewHolder.get(PROBE_POS));
        map.put(TTIds.rl("taint_environment"), TaintEnvironmentClientState::target);
        map.put(TTIds.rl("open_thaumonomicon"), () -> {
            Screen screen = Minecraft.getInstance().screen;
            return screen == null ? "none" : screen.getClass().getName();
        });
        return map;
    }

    private static String abbreviate(Object value) {
        String text = String.valueOf(value);
        return text.length() <= 60 ? text : text.substring(0, 57) + "...";
    }
}
