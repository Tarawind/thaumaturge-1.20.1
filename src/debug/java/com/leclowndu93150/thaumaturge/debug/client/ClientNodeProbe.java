package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Photographs an aura node from a fixed camera pose so its size, brightness and pulse can be judged against the 1.21.1
 * reference instead of guessed at. The node itself is staged by the server (see the round notes); this only holds the
 * camera still, forces daylight and grabs a few frames a couple of seconds apart.
 * Enabled with {@code -Dthaumaturge.nodeprobe=true}.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
public final class ClientNodeProbe {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-node-probe");
    private static final int START_TICK = 80;
    private static final int[] SHOT_TICKS = {100, 140, 180, 220};

    private static int tick;
    private static int shot;
    private static boolean posed;
    private static boolean done;

    private ClientNodeProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (done || !PortUtil.flag("thaumaturge.nodeprobe")) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        tick++;
        if (!posed) {
            if (tick < START_TICK) {
                return;
            }
            if (minecraft.screen != null) {
                minecraft.setScreen(null);
            }
            minecraft.level.setDayTime(6000L);
            // The node is staged straight ahead at eye height; a level camera keeps its size readable.
            minecraft.player.setXRot(0.0F);
            minecraft.player.setYRot(0.0F);
            posed = true;
            tick = 0;
            return;
        }
        if (shot < SHOT_TICKS.length && tick >= SHOT_TICKS[shot]) {
            String name = "node_probe_" + shot + ".png";
            Screenshot.grab(
                    minecraft.gameDirectory,
                    name,
                    minecraft.getMainRenderTarget(),
                    message -> LOGGER.info("node probe {}: {}", name, message.getString()));
            shot++;
            if (shot >= SHOT_TICKS.length) {
                done = true;
                LOGGER.info("node probe done");
            }
        }
    }
}
