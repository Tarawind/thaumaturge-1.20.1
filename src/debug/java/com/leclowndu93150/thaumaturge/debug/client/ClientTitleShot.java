package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Photographs the title screen itself, so a broken main menu can be seen instead of described. */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
public final class ClientTitleShot {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-titleshot");
    private static int ticks;
    private static int frames;
    private static boolean grabbed;
    private static boolean done;

    private ClientTitleShot() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (done || !PortUtil.flag("thaumaturge.titleshot")) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.screen instanceof TitleScreen)) {
            return;
        }
        ticks++;
        if (ticks > 260 && grabbed) {
            done = true;
            LOGGER.info("titleshot done, leaving the client on the title screen");
        }
    }

    /** Grabbing from a tick reads an unfinished frame, so the shot is taken at the end of a rendered title screen. */
    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (done || grabbed || !PortUtil.flag("thaumaturge.titleshot")) {
            return;
        }
        if (!(event.getScreen() instanceof TitleScreen)) {
            return;
        }
        if (++frames < 40) {
            return;
        }
        grabbed = true;
        Minecraft minecraft = Minecraft.getInstance();
        Screenshot.grab(
                minecraft.gameDirectory,
                "titleshot.png",
                minecraft.getMainRenderTarget(),
                message -> LOGGER.info("titleshot: {}", message.getString()));
        LOGGER.info(
                "titleshot: grabbed with {} children on the title screen after {} frames",
                event.getScreen().children().size(),
                frames);
    }
}
