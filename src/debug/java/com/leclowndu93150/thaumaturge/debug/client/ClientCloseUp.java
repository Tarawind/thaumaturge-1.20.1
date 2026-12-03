package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.debug.UiTourLayout;
import com.leclowndu93150.thaumaturge.debug.network.ServerboundUiTourPayload;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.port.PacketDistributor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Photographs the park stations from two blocks away instead of from the park's south edge. The wide tour shots showed the
 * props but not what they are made of, so a missing face, a wrong texture or a hitbox smaller than the model survived a
 * green run. Enabled with {@code -Dthaumaturge.closeup=true}; staging is the server's job, exactly as the UI tour does it.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
public final class ClientCloseUp {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-closeup");
    private static final int[] STATIONS = stations();

    /** `-Dthaumaturge.closeup.stations=4,2` limits a run to the stations under test; the default is the full tour. */
    private static int[] stations() {
        String requested = System.getProperty("thaumaturge.closeup.stations");
        if (requested == null || requested.isBlank()) {
            return new int[] {11, 14, 15, 10, 6, 16, 17, 4, 2, UiTourLayout.WISP_STATION};
        }
        String[] parts = requested.split(",");
        int[] parsed = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            parsed[i] = Integer.parseInt(parts[i].trim());
        }
        return parsed;
    }

    private static String stationName(int station) {
        return switch (station) {
            case 2 -> "infusion_matrix";
            case 4 -> "bellows";
            case 6 -> "essentia_plumbing";
            case 10 -> "eldritch_altar";
            case 11 -> "cultist_armor";
            case 14 -> "crystal_cave";
            case 15 -> "pillars";
            case 16 -> "geometry_free_blocks";
            case 17 -> "mana_beans";
            case 18 -> "aura_node";
            case UiTourLayout.WISP_STATION -> "wisp_glow";
            default -> "station_" + station;
        };
    }
    private static final String[] NAMES = names();

    private static String[] names() {
        int[] stations = stations();
        String[] names = new String[stations.length];
        for (int i = 0; i < stations.length; i++) {
            names[i] = stationName(stations[i]);
        }
        return names;
    }

    private static final int STAGE_TICK = 60;
    private static final int MOVE_TICK = 20;
    private static final int SHOT_TICK = 70;
    private static final int CYCLE = 170;

    private static int tick;
    private static int index;
    private static boolean staged;
    private static boolean done;
    /** Set once the staging request is on its way, so it is not sent again while the server builds the park. */
    private static boolean stageRequested;
    private static int stageRequestTick;
    /** Staging took 26s on a cold world; anything past this is a failure to report, not slowness to wait out. */
    private static final int STAGE_TIMEOUT = 60 * 20;
    /** Set on the tick that asks for a shot, cleared by the render pass that actually grabs it. */
    private static boolean shotPending;

    private ClientCloseUp() {}

    /** Bright enough to be a wisp core rather than this room's unlit wall, which reads 3-11. */
    private static final int CORE_LEVEL = 200;
    /**
     * Corner offsets, per axis, of each wisp's quad, at 720 px tall. The sprite spans about 116x116 px at this station's
     * distance, so 90x90 and 100x100 px sit inside the sprite but well outside the ~80 px round glow: a square lifts them,
     * a disc does not. Two offsets, because sampling one radius right on the sprite's edge straddles the boundary and
     * reads the wall however bright the square is - the whole point of the check. The sprite grows with the window, so the
     * offsets are scaled by the frame's height before use; a fixed 720 px offset reads inside the glow at 1080p.
     */
    private static final int[] QUAD_PROBES = {45, 50};
    private static final int CORNER_PATCH = 3;
    private static final int EXPECTED_WISPS = 4;
    /** The wall varies by a few units across the frame; a straight-alpha quad lifts its border by far more. */
    private static final int MAX_LIFT = 8;

    /**
     * Reads the shot back and measures the glow, so an empty room cannot pass as evidence. Each wisp draws a ~116x116
     * px quad whose inset corners sit outside the round glow, so a straight-alpha atlas - which adds its transparent texels'
     * RGB across the whole square - lights those corners, while a premultiplied one leaves them at the unlit wall's
     * level. The corners are what separates the two: the glow's own edge is a radial falloff and reads brighter than
     * the wall at every angle, so sampling that would test the texture's brightness, not its premultiplication. Medians
     * over a small patch keep a drifting aspect mote from looking like a halo. The core count is what catches a room
     * whose wisps never drew: Peaceful discards them, and under Iris the late queue only flushes after this stage, so
     * both failures would otherwise produce a black rectangle labelled done.
     */
    private static void checkGlow(java.nio.file.Path file) {
        int width;
        int height;
        int[] pixels;
        try (var in = java.nio.file.Files.newInputStream(file)) {
            var image = com.mojang.blaze3d.platform.NativeImage.read(in);
            try {
                width = image.getWidth();
                height = image.getHeight();
                pixels = new int[width * height];
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int packed = image.getPixelRGBA(x, y);
                        pixels[y * width + x] = Math.max(packed & 0xFF, Math.max((packed >> 8) & 0xFF, (packed >> 16) & 0xFF));
                    }
                }
            } finally {
                image.close();
            }
        } catch (Throwable error) {
            LOGGER.error("closeup wisp_glow: GLOW CHECK FAILED, cannot read the shot back: {}", error.toString());
            return;
        }

        // Cores, clustered by column: one cluster per wisp, separated by the dark gaps between them.
        java.util.List<int[]> cores = new java.util.ArrayList<>();
        int runStart = -1;
        int runLast = -1;
        long runX = 0;
        long runY = 0;
        int runCount = 0;
        for (int x = 0; x <= width; x++) {
            int column = 0;
            long columnY = 0;
            if (x < width) {
                for (int y = 0; y < height; y++) {
                    if (pixels[y * width + x] >= CORE_LEVEL) {
                        column++;
                        columnY += y;
                    }
                }
            }
            if (column > 0) {
                if (runStart < 0) {
                    runStart = x;
                }
                runLast = x;
                runX += x * column;
                runY += columnY;
                runCount += column;
            } else if (runStart >= 0 && (x >= width || x - runLast > 12)) {
                cores.add(new int[] {(int) (runX / runCount), (int) (runY / runCount)});
                runStart = -1;
                runX = 0;
                runY = 0;
                runCount = 0;
            }
        }

        int corner = 0;
        for (int[] core : cores) {
            for (int offset : QUAD_PROBES) {
                int probe = offset * height / 720;
                for (int sideX = -1; sideX <= 1; sideX += 2) {
                    for (int sideY = -1; sideY <= 1; sideY += 2) {
                        int[] patch = new int[(CORNER_PATCH * 2 + 1) * (CORNER_PATCH * 2 + 1)];
                        int filled = 0;
                        for (int dx = -CORNER_PATCH; dx <= CORNER_PATCH; dx++) {
                            for (int dy = -CORNER_PATCH; dy <= CORNER_PATCH; dy++) {
                                int x = core[0] + sideX * probe + dx;
                                int y = core[1] + sideY * probe + dy;
                                if (x >= 0 && y >= 0 && x < width && y < height) {
                                    patch[filled++] = pixels[y * width + x];
                                }
                            }
                        }
                        if (filled > 0) {
                            java.util.Arrays.sort(patch, 0, filled);
                            corner = Math.max(corner, patch[filled / 2]);
                        }
                    }
                }
            }
        }
        // A patch of the same room well away from the glows: the wall's own level, which the quad border must match.
        int wall = 0;
        for (int y = height - 120; y < height; y++) {
            for (int x = 0; x < 120; x++) {
                wall = Math.max(wall, pixels[y * width + x]);
            }
        }

        if (cores.size() == EXPECTED_WISPS && corner <= wall + MAX_LIFT) {
            LOGGER.info(
                    "closeup wisp_glow: GLOW CHECK PASS: {} round glows, quad corner {} against unlit wall {}",
                    cores.size(),
                    corner,
                    wall);
        } else {
            LOGGER.error(
                    "closeup wisp_glow: GLOW CHECK FAILED: {} glow(s) (expected {}), quad corner {} against unlit wall {}",
                    cores.size(),
                    EXPECTED_WISPS,
                    corner,
                    wall);
        }
    }

    /**
     * The server's staging ack, run on the client thread: the park is built and the player has been moved onto it. The
     * station cycle starts from here, so the first shot cannot photograph the spawn the player joined at.
     */
    public static void onStaged() {
        if (staged) {
            return;
        }
        LOGGER.info("closeup: the server confirmed the park is staged");
        staged = true;
        tick = 0;
    }

    private static boolean readyToShoot(Minecraft minecraft) {
        return minecraft.player != null
                && minecraft.player.onGround()
                && minecraft.hitResult != null
                && minecraft.hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(net.minecraftforge.client.event.RenderLevelStageEvent event) {
        // A GUI stage hook would be simpler, but hiding the HUD also hides the GUI pass, so the shots are taken at the
        // end of the level pass instead - after entities and weather, before anything is drawn over the world.
        if (!shotPending || event.getStage() != net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            return;
        }
        shotPending = false;
        Minecraft minecraft = Minecraft.getInstance();
        final int station = index;
        final String shotName = "closeup_" + NAMES[station] + ".png";
        final boolean glowShot = STATIONS[station] == UiTourLayout.WISP_STATION;
        Screenshot.grab(
                minecraft.gameDirectory,
                shotName,
                minecraft.getMainRenderTarget(),
                message -> {
                    LOGGER.info("closeup {}: {}", NAMES[station], message.getString());
                    if (glowShot) {
                        checkGlow(minecraft.gameDirectory.toPath().resolve("screenshots").resolve(shotName));
                    }
                });
        index++;
        tick = 0;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (done || !PortUtil.flag("thaumaturge.closeup")) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        if (PortUtil.flag("thaumaturge.closeup.aimnode") && index < STATIONS.length && STATIONS[index] == 18) {
            // Pin the camera on the node from a repeatable angle; the server's teleport alone can land the player on a
            // neighbouring park block after collision ejection. The goggles are opt-in so the same post can photograph
            // the ungoggled faint path (the user's main report) as well as the revealed shells.
            minecraft.player.setYRot(0.0F);
            minecraft.player.setXRot(0.0F);
            // The node is at eye height; a level camera puts it on the crosshair. Clear both hands so the
            // photograph always shows the ungoggled faint path, never the thaumometer-revealed core.
            minecraft.player.setItemSlot(
                    net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.item.ItemStack.EMPTY);
            minecraft.player.setItemSlot(
                    net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.EMPTY);
            minecraft.player.setItemSlot(
                    net.minecraft.world.entity.EquipmentSlot.HEAD,
                    PortUtil.flag("thaumaturge.closeup.goggles")
                            ? new net.minecraft.world.item.ItemStack(
                                    com.leclowndu93150.thaumaturge.registry.TTItems.GOGGLES_REVEALING.get())
                            : net.minecraft.world.item.ItemStack.EMPTY);
        }
        tick++;
        if (!staged) {
            if (!stageRequested) {
                if (tick >= STAGE_TICK) {
                    LOGGER.info("closeup: asking the server to stage the park");
                    PacketDistributor.sendToServer(new ServerboundUiTourPayload(ServerboundUiTourPayload.STAGE));
                    stageRequested = true;
                    stageRequestTick = tick;
                }
                return;
            }
            if (tick - stageRequestTick >= STAGE_TIMEOUT) {
                LOGGER.error("closeup: the server never confirmed staging within {} ticks", STAGE_TIMEOUT);
                done = true;
                minecraft.options.hideGui = false;
            }
            return;
        }
        if (index >= STATIONS.length) {
            done = true;
            minecraft.options.hideGui = false;
            LOGGER.info("closeup done");
            return;
        }
        int phase = tick % CYCLE;
        if (phase == MOVE_TICK) {
            int station = STATIONS[index];
            LOGGER.info("closeup: station {} ({})", station, NAMES[index]);
            PacketDistributor.sendToServer(
                    new ServerboundUiTourPayload(ServerboundUiTourPayload.CLOSEUP_BASE + station));
            return;
        }
        if (phase >= SHOT_TICK) {
            // Nothing to photograph yet: the teleport lands the camera in chunks the client has not streamed, so it is
            // still falling and every ray misses. The player has to be standing on ground and looking at a block.
            if (!readyToShoot(minecraft) && phase < SHOT_TICK + 90) {
                return;
            }
            // What the camera is actually pointed at: a close-up that frames something else is worthless evidence.
            LOGGER.info(
                    "closeup {}: eye=({}, {}, {}) hit={}",
                    NAMES[index],
                    String.format("%.2f", minecraft.player.getX()),
                    String.format("%.2f", minecraft.player.getEyeY()),
                    String.format("%.2f", minecraft.player.getZ()),
                    minecraft.hitResult == null
                            ? "none"
                            : minecraft.hitResult.getType() + " " + minecraft.hitResult.getLocation());
            if (minecraft.level != null) {
                // Light as the client actually renders it, in the sealed room: the block light on the floor under the
                // camera and two blocks to its right, plus the sky light there (must be 0 - no sun in the room).
                var pos = minecraft.player.blockPosition();
                LOGGER.info(
                        "closeup light {}: block under camera={}, two east={}, sky two east={}",
                        NAMES[index],
                        minecraft.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos.below()),
                        minecraft.level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos.east(2)),
                        minecraft.level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos.east(2)));
            }
            // The chat spam and the crosshair sit over every shot, and the frame is meant to show the props only.
            minecraft.gui.getChat().clearMessages(false);
            minecraft.options.hideGui = true;
            // Grabbing straight from the tick can read a framebuffer from before the teleport (the client renders at its
            // own pace, so a tick can easily run ahead of the frames). The shot is taken from the render pass instead.
            shotPending = true;
        }
    }
}
