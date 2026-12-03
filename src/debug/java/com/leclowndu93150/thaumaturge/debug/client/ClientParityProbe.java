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
 * Photographs the parity scenes the server poses (aura node, wand, thaumometer) from the fixed camera, once every
 * three seconds, so the frame that matches the reference's settled pose can be picked afterwards. The server owns the
 * scene - position, rotation, held item, time - so this only waits and grabs. Enabled with
 * {@code -Dthaumaturge.parity=true}.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
public final class ClientParityProbe {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-parity");
    private static final int START_TICK = 100;
    private static final int INTERVAL = 60;
    private static final int SHOTS = 90;

    private static int tick;
    private static int shot;

    private ClientParityProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!PortUtil.flag("thaumaturge.parity") || shot >= SHOTS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        tick++;
        if (tick < START_TICK || (tick - START_TICK) % INTERVAL != 0) {
            return;
        }
        if (minecraft.screen != null) {
            minecraft.setScreen(null);
        }
        String name = "parity_" + String.format("%03d", shot) + ".png";
        Screenshot.grab(
                minecraft.gameDirectory,
                name,
                minecraft.getMainRenderTarget(),
                message -> LOGGER.info("parity {}: {}", name, message.getString()));
        shot++;
        if (shot >= SHOTS) {
            LOGGER.info("parity probe done");
        }
    }
}
