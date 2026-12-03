package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Photographs what the local player is holding, one hotbar slot at a time, so a held item that draws no texture can be
 * seen instead of guessed at. The items are put in the hotbar by the caller (a server give), this only cycles the slots.
 * Enabled with {@code -Dthaumaturge.itemprobe=true}.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
public final class ClientItemProbe {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-item-probe");
    private static final int SLOTS = 3;
    private static final int SETTLE_TICKS = 25;
    private static final int START_TICK = 80;

    private static int tick;
    private static int slot;
    private static boolean done;

    private ClientItemProbe() {}

    private static void screenshot(Minecraft minecraft, int index) {
        ItemStack stack = minecraft.player.getInventory().getItem(index);
        ResourceLocation id = stack.isEmpty()
                ? ResourceLocation.withDefaultNamespace("empty")
                : BuiltInRegistries.ITEM.getKey(stack.getItem());
        String name = "probe_slot" + index + "_" + id.getPath() + ".png";
        Screenshot.grab(
                minecraft.gameDirectory,
                name,
                minecraft.getMainRenderTarget(),
                message -> LOGGER.info("item probe {} ({}): {}", name, id, message.getString()));
    }

    private static boolean posed;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (done || !PortUtil.flag("thaumaturge.itemprobe")) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        if (slot >= SLOTS) {
            done = true;
            LOGGER.info("item probe done");
            return;
        }
        tick++;
        if (!posed) {
            if (tick < (slot == 0 ? START_TICK : SETTLE_TICKS)) {
                return;
            }
            // A menu left open (by a person or by an earlier run) hides the hand completely.
            if (minecraft.screen != null) {
                minecraft.setScreen(null);
            }
            minecraft.player.getInventory().selected = slot;
            // Against the sky: a hand held next to a wall cannot be judged for size.
            minecraft.level.setDayTime(6000L);
            minecraft.player.setXRot(-30.0F);
            minecraft.player.setYRot(0.0F);
            List<ItemStack> hotbar = minecraft.player.getInventory().items.subList(0, 9);
            LOGGER.info(
                    "item probe slot {}: {} (hotbar {})",
                    slot,
                    minecraft.player.getInventory().getItem(slot).isEmpty()
                            ? "empty"
                            : BuiltInRegistries.ITEM.getKey(
                                            minecraft.player.getInventory().getItem(slot).getItem())
                                    .toString(),
                    hotbar.stream()
                            .map(stack -> stack.isEmpty() ? "-" : BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath())
                            .toList());
            posed = true;
            tick = 0;
            return;
        }
        // The pose has to reach the render thread before the frame is grabbed.
        if (tick < 6) {
            return;
        }
        screenshot(minecraft, slot);
        posed = false;
        slot++;
        tick = 0;
    }
}
