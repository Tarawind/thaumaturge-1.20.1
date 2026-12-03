package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.client.screen.SmelterScreen;
import com.leclowndu93150.thaumaturge.client.screen.casters.focal.FocalManipulatorScreen;
import com.leclowndu93150.thaumaturge.client.screen.golem.GolemBuilderScreen;
import com.leclowndu93150.thaumaturge.client.screen.research.EntryDetailScreen;
import com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconBrowserScreen;
import com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconClientOpener;
import com.leclowndu93150.thaumaturge.debug.UiTourLayout;
import com.leclowndu93150.thaumaturge.debug.network.ServerboundUiTourPayload;
import com.leclowndu93150.thaumaturge.port.PacketDistributor;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

/**
 * Client-side UI tour, driven by {@code -Dthaumaturge.uitour=true} (or {@code =1} on the client and the server). Asks
 * the server to build the platform and to stand the player in front of each block, then opens every screen through its
 * real path (menu opened by the block interaction, Thaumonomicon opened by its own opener) and writes
 * {@code uitour_<step>.png} into the run's {@code screenshots} folder. Each step logs the screen class that ended up
 * open, so a screen that failed to open shows up in the log rather than as a blank screenshot.
 *
 * <p>The pixels are checked as well, because an open screen proves nothing about what it painted: a shot has to have
 * the colour variety and detail its screen draws, and it must not contain the missing-texture magenta checker. A
 * screen that renders nothing photographs as the world behind it, which is exactly how the round 212 Thaumonomicon
 * defect passed an earlier tour; the per-step thresholds below are measured against the known-good shots.
 *
 * <p>Staging is the server's job (see {@code ServerboundUiTourPayload}): an integrated server is not required, so the
 * tour runs against a dedicated server. Test tooling only; nothing in normal play reads the system property. The game
 * is closed three seconds after the last step unless {@code -Dthaumaturge.uitour.exit=false} is also passed, so a
 * failing run can be inspected.
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(
        value = net.minecraftforge.api.distmarker.Dist.CLIENT,
        modid = com.leclowndu93150.thaumaturge.TTIds.MODID,
        bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientUiTour {
    private static final Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final int SETTLE_TICKS = 30;
    /** A screen has to be fully drawn before the grab copies the frame; the Thaumonomicon animates in. */
    private static final int RENDER_TICKS = 40;
    private static final int IDLE_LOG_LIMIT = 10;
    private static final int JOIN_DELAY = 40;
    /** How long to wait for the server's teleport to land, and for the block under it to arrive. */
    private static final int ARRIVE_TIMEOUT = 200;
    /** Close enough to count as standing where the server put us. */
    private static final double ARRIVE_DISTANCE = 2.0D;

    /**
     * {@code expected} is the screen that must be open when the shot is taken; {@code null} means no GUI at all.
     * {@code pixels} is what that screen's shot has to show.
     */
    private record Step(
            String name,
            int standIndex,
            BlockPos target,
            Class<? extends Screen> expected,
            PixelCheck pixels,
            Runnable action) {}

    /**
     * Lower bound on the distinct colours the shot must contain (a screen paints far more than the world behind it),
     * the largest share one colour may cover (a blank or single-colour frame is ~1.0), and the least horizontal detail.
     * Values come from the five known-good shots: 75/0.27/0.032 for the in-world altar, 241-388 colours, 0.15-0.18
     * dominant and 0.041-0.115 edges for the four screens, with room for UI animation.
     */
    private record PixelCheck(int minColours, double maxDominant, double minEdges) {}

    /** What a screenshot actually contains, as fractions of its pixels. */
    private record Shot(int width, int height, int colours, double dominant, double magenta, double edges) {}

    private static final int MIN_WIDTH = 400;
    private static final int MIN_HEIGHT = 300;
    /** The missing-texture checker is half magenta; real UI never gets near half a percent. */
    private static final double MAX_MAGENTA = 0.005D;
    /** Least share of the frame a screen must change against the same spot with no screen open. */
    private static final double MIN_CHANGED = 0.10D;

    private static List<Step> steps;
    private static int index;
    private static int phase;
    private static int wait;
    private static int failures;
    private static boolean stageRequested;
    private static boolean staged;
    /** The Curios and JEI checks run once, before the tour stages anything. */
    private static boolean compatChecked;
    /** Set once the harness asked to join; the connect itself waits for the client to finish loading. */
    private static boolean joinRequested;
    private static boolean done;
    private static int idleTicks;
    private static int idleLogs;
    private static int joinDelay = JOIN_DELAY;
    private static int arriveWait;
    /** Set while a screenshot's file has not been written yet; the screen must stay open until it has. */
    private static boolean capturePending;
    private static int captureWait;

    private ClientUiTour() {}

    private static List<Step> steps() {
        if (steps != null) {
            return steps;
        }
        steps = List.of(
                new Step(
                        "thaumonomicon",
                        -1,
                        null,
                        ThaumonomiconBrowserScreen.class,
                        new PixelCheck(220, 0.45D, 0.020D),
                        () -> {
                            logBookRegistryCensus();
                            // Use the real item first: its use() grants gotthaumonomicon, which the first page of
                            // research hangs off. Opening the screen alone shows a book where nothing can start.
                            PacketDistributor.sendToServer(
                                    new ServerboundUiTourPayload(ServerboundUiTourPayload.USE_BOOK));
                            minecraftScreenless();
                            ThaumonomiconClientOpener.open();
                        }),
                // The creative book grants every entry; the shot should show a fully unlocked map.
                new Step(
                        "book_creative",
                        -1,
                        null,
                        ThaumonomiconBrowserScreen.class,
                        new PixelCheck(220, 0.45D, 0.020D),
                        () -> {
                            logBookRegistryCensus();
                            PacketDistributor.sendToServer(
                                    new ServerboundUiTourPayload(ServerboundUiTourPayload.CHEAT_BOOK));
                            minecraftScreenless();
                            ThaumonomiconClientOpener.open();
                        }),
                // Clicking an entry has to open its page. The browser only knows what is under the cursor after a
                // render, so the step moves the cursor and clicks over a grid until a page opens.
                new Step(
                        "book_page",
                        -1,
                        null,
                        EntryDetailScreen.class,
                        new PixelCheck(120, 0.50D, 0.020D),
                        () -> {
                            minecraftScreenless();
                            ThaumonomiconClientOpener.open();
                            startBookClickScan();
                        }),
                new Step(
                        "smelter",
                        0,
                        UiTourLayout.TARGETS.get(0),
                        SmelterScreen.class,
                        new PixelCheck(140, 0.45D, 0.040D),
                        null),
                new Step(
                        "focal_manipulator",
                        1,
                        UiTourLayout.TARGETS.get(1),
                        FocalManipulatorScreen.class,
                        new PixelCheck(170, 0.45D, 0.070D),
                        null),
                new Step(
                        "golem",
                        2,
                        UiTourLayout.TARGETS.get(2),
                        GolemBuilderScreen.class,
                        new PixelCheck(150, 0.45D, 0.045D),
                        null),
                // The altar has no GUI upstream; its renderer can only be photographed in the world.
                new Step(
                        "altar_inworld",
                        3,
                        UiTourLayout.TARGETS.get(3),
                        null,
                        new PixelCheck(40, 0.55D, 0.020D),
                        () -> LOGGER.info("uitour altar has no GUI, in-world shot only")),
                // The exhibit: every block and every item model rendered by the real client. A missing model, a broken
                // block-entity renderer or a texture that only fails on the graphics side is a picture, not a test result.
                new Step(
                        "blocks_wall",
                        UiTourLayout.RENDER_STAND_OFFSET,
                        UiTourLayout.BLOCK_WALL_ORIGIN.offset(12, 6, 0),
                        null,
                        new PixelCheck(200, 0.40D, 0.040D),
                        () -> LOGGER.info("uitour photographing the block wall")),
                new Step(
                        "items_wall",
                        UiTourLayout.RENDER_STAND_OFFSET + 1,
                        // One block north of the frames: the stone they hang on, which is what can be "present".
                        UiTourLayout.ITEM_WALL_ORIGIN.offset(8, 8, -1),
                        null,
                        new PixelCheck(200, 0.40D, 0.020D),
                        () -> LOGGER.info("uitour photographing the item wall")),
                new Step(
                        "exhibit_wide",
                        UiTourLayout.RENDER_STAND_OFFSET + 2,
                        UiTourLayout.BLOCK_WALL_ORIGIN.offset(12, 14, 0),
                        null,
                        new PixelCheck(150, 0.50D, 0.020D),
                        () -> LOGGER.info("uitour photographing the whole exhibit")),
                // The machine park: one assembled multiblock per station, from the aisle in front of it, so a missing
                // part is a missing part in the picture and not just in a log line.
                parkStep("park_crucible", 0),
                parkStep("park_tables", 1),
                parkStep("park_infusion", 2),
                parkStep("park_thaumatorium", 3),
                parkStep("park_smelter", 4),
                parkStep("park_furnace", 5),
                parkStep("park_essentia", 6),
                parkStep("park_wards", 7),
                parkStep("park_devices", 8),
                parkStep("park_press", 9),
                parkStep("park_eldritch_altar", 10),
                // And the same four blocks from two blocks away: the aisle shots proved the props exist, not that they are
                // drawn correctly, so a missing face or a wrong texture survived a green run.
                closeUpStep("closeup_infusion_altar", 2),
                closeUpStep("closeup_bellows", 4),
                // Station 6 is the essentia-transport row; station 7 is the wards row (glass, levitator, fetter), and
                // pointing the mirror step at it is what photographed warded glass and called it the mirror.
                closeUpStep("closeup_essentia_mirror", 6),
                closeUpStep("closeup_eldritch_altar", 10),
                parkStep("park_armor", 11));
        index = 0;
        phase = 0;
        wait = 0;
        return steps;
    }

    private static Step closeUpStep(String name, int station) {
        return new Step(
                name,
                com.leclowndu93150.thaumaturge.debug.network.ServerboundUiTourPayload.CLOSEUP_BASE + station,
                UiTourLayout.parkStation(station),
                null,
                new PixelCheck(120, 0.55D, 0.020D),
                () -> LOGGER.info("uitour photographing close-up of park station {} ({})", station,
                        UiTourLayout.PARK_STATIONS.get(station)));
    }

    private static Step parkStep(String name, int station) {
        return new Step(
                name,
                UiTourLayout.PARK_STAND_OFFSET + station,
                UiTourLayout.parkStation(station),
                null,
                new PixelCheck(120, 0.55D, 0.020D),
                () -> LOGGER.info("uitour photographing park station {} ({})", station,
                        UiTourLayout.PARK_STATIONS.get(station)));
    }

    /** Records that the run ended before the tour did; the tour itself cannot log anything after the channel closes. */
    @SubscribeEvent
    public static void onLoggingOut(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        // Only a tour that had started can end early; this event also fires while the client sits on the connect screen.
        if (staged && !done && com.leclowndu93150.thaumaturge.port.PortUtil.flag(UiTourLayout.PROPERTY)) {
            LOGGER.warn("uitour: client left the world before finishing, failures={}", failures);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!com.leclowndu93150.thaumaturge.port.PortUtil.flag(UiTourLayout.PROPERTY)) {
            // The captures run without the tour, but they still need the join that lives here.
            if (com.leclowndu93150.thaumaturge.port.PortUtil.flag("thaumaturge.creative")
                    || com.leclowndu93150.thaumaturge.port.PortUtil.flag("thaumaturge.closeup")
                    || com.leclowndu93150.thaumaturge.port.PortUtil.flag("thaumaturge.itemprobe")
                    || com.leclowndu93150.thaumaturge.port.PortUtil.flag("thaumaturge.nodeprobe")
                    || com.leclowndu93150.thaumaturge.port.PortUtil.flag("thaumaturge.parity")
                    || com.leclowndu93150.thaumaturge.port.PortUtil.flag("thaumaturge.particleprobe")) {
                Minecraft capture = Minecraft.getInstance();
                if (capture.player == null || capture.level == null) {
                    requestJoin(capture);
                }
            }
            return;
        }
        if (done) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            requestJoin(minecraft);
            // Waiting to join: record what the client believes, so a drop is distinguishable from a hang.
            if (++idleTicks % 20 == 0 && idleLogs < IDLE_LOG_LIMIT) {
                idleLogs++;
                LOGGER.info(
                        "uitour idle: screen={}, connection={}, level={}",
                        minecraft.screen == null ? "none" : minecraft.screen.getClass().getSimpleName(),
                        minecraft.getConnection() == null ? "none" : "open",
                        minecraft.level == null ? "none" : "present");
            }
            return;
        }
        try {
            tick(minecraft);
        } catch (Throwable error) {
            failures++;
            LOGGER.error("uitour tick failed", error);
            finish(minecraft);
        }
    }

    /**
     * Joins the server named by {@code -Dthaumaturge.joinHost=host:port} once the client is actually ready.
     *
     * <p>The launcher's quick-play flag connects while the client is still busy with its first resource reload, and the
     * shared background executor can then miss the login window: the client sits on the connect screen while the server
     * times the login out after thirty seconds. Starting the connect from the title screen, with the loading overlay
     * gone, removes that race.
     */
    private static void requestJoin(Minecraft minecraft) {
        String host = System.getProperty("thaumaturge.joinHost");
        if (joinRequested || host == null || host.isEmpty()) {
            return;
        }
        if (minecraft.screen == null || minecraft.getOverlay() != null || !(minecraft.screen instanceof TitleScreen)) {
            return;
        }
        joinRequested = true;
        LOGGER.info("uitour joining {} from the title screen", host);
        ConnectScreen.startConnecting(
                minecraft.screen, minecraft, ServerAddress.parseString(host), new ServerData("porttest", host, false), false);
    }

    private static void tick(Minecraft minecraft) {
        if (!compatChecked) {
            compatChecked = true;
            if (ClientCompatProbe.runOnce(minecraft)) {
                failures++;
            }
            failures += ClientAssetProbe.runOnce(minecraft);
        }
        if (!staged) {
            // let the join settle before touching chunks, or the client drops the world while it is still loading
            if (joinDelay > 0) {
                joinDelay--;
                return;
            }
            if (!stageRequested) {
                stageRequested = true;
                arriveWait = ARRIVE_TIMEOUT;
                UiTourLayout.logGolemTraitState("client");
                PacketDistributor.sendToServer(new ServerboundUiTourPayload(ServerboundUiTourPayload.STAGE));
                LOGGER.info("uitour asked the server to stage the platform");
                return;
            }
            if (!near(UiTourLayout.START)) {
                if (--arriveWait <= 0) {
                    failures++;
                    LOGGER.error("uitour the server never staged the platform");
                    finish(minecraft);
                }
                return;
            }
            staged = true;
            wait = SETTLE_TICKS;
            return;
        }
        List<Step> plan = steps();
        if (index >= plan.size()) {
            finish(minecraft);
            return;
        }
        Step step = plan.get(index);
        if (wait > 0) {
            wait--;
            return;
        }
        switch (phase) {
            case 0 -> {
                // A screen left open by the previous step ends up in this step's "no screen" reference shot and eats
                // the block use, so every step begins from a closed screen.
                if (minecraft.screen != null) {
                    minecraftScreenless();
                    wait = 4;
                    return;
                }
                if (step.standIndex() >= 0) {
                    arriveWait = ARRIVE_TIMEOUT;
                    PacketDistributor.sendToServer(new ServerboundUiTourPayload(step.standIndex()));
                }
                phase = 1;
            }
            case 1 -> {
                if (step.standIndex() >= 0 && !inPosition(minecraft, step)) {
                    if (--arriveWait > 0) {
                        return;
                    }
                    failures++;
                    LOGGER.warn("uitour {} never arrived, shooting from here", step.name());
                }
                wait = SETTLE_TICKS;
                phase = 2;
            }
            case 2 -> {
                // Aim first: turning the head changes the frame, and the reference shot must be of the same view.
                if (step.target() != null) {
                    aim(minecraft, step.target());
                }
                phase = 3;
            }
            case 3 -> {
                if (step.expected() != null) {
                    // Photograph the same spot with nothing open: what the screen paints is measured against this.
                    capture(minecraft, step, WORLD_SUFFIX);
                    wait = 6;
                    phase = 4;
                    return;
                }
                phase = 4;
            }
            case 4 -> {
                // A close-up only needs the camera: clicking the station's block opened the smelter GUI over the
                // bellows shot, so the framed blocks are never used.
                if (step.target() != null
                        && step.standIndex() < com.leclowndu93150.thaumaturge.debug.network.ServerboundUiTourPayload
                                .CLOSEUP_BASE) {
                    interact(minecraft, step.target());
                }
                if (step.action() != null) {
                    try {
                        step.action().run();
                    } catch (Throwable error) {
                        failures++;
                        LOGGER.error("uitour {} failed to open: {}", step.name(), error.toString());
                    }
                }
                wait = RENDER_TICKS;
                if ("book_page".equals(step.name())) {
                    scanBudget = 800;
                }
                phase = 5;
            }
            case 5 -> {
                if ("book_page".equals(step.name()) && scanBudget-- > 0) {
                    pumpBookClickScan(minecraft);
                    if (!(minecraft.screen instanceof EntryDetailScreen)) {
                        return;
                    }
                }
                Screen open = minecraft.screen;
                String screen = open == null ? "none" : open.getClass().getSimpleName();
                String expected = step.expected() == null ? "none" : step.expected().getSimpleName();
                LOGGER.info("uitour {} screen={} expected={}", step.name(), screen, expected);
                // Any screen is not good enough: a step that photographs the creative inventory has proved nothing.
                if (step.expected() == null && open != null) {
                    failures++;
                    LOGGER.warn("uitour {} opened a screen where none was expected: {}", step.name(), screen);
                } else if (step.expected() != null && !step.expected().isInstance(open)) {
                    failures++;
                    LOGGER.warn("uitour {} wrong screen: expected {} but {} is open", step.name(), expected, screen);
                }
                capture(minecraft, step, "");
                wait = 8;
                phase = 6;
            }
            case 6 -> {
                // The grab copies the frame from a fenced task, so the screen has to survive until the file is written.
                if (capturePending && --captureWait > 0) {
                    return;
                }
                if (capturePending) {
                    LOGGER.warn("uitour {} screenshot never finished", step.name());
                    capturePending = false;
                }
                if (minecraft.screen != null) {
                    minecraft.setScreen(null);
                    if (minecraft.player != null) {
                        minecraft.player.closeContainer();
                    }
                }
                index++;
                phase = 0;
                wait = 10;
            }
            default -> phase = 0;
        }
    }

    /** True once the server's teleport has landed and the block we are about to click exists on this client. */
    private static boolean inPosition(Minecraft minecraft, Step step) {
        return near(UiTourLayout.standPoint(step.standIndex())) && blockPresent(minecraft, step.target());
    }

    /**
     * Counts what the client actually received of the mod's datapack registries. The Thaumonomicon builds its tabs and
     * pages from {@code level().registryAccess()}, so an empty book on a connected client is a synchronisation question,
     * not a drawing one, and this line is what separates them.
     */
    private static void logBookRegistryCensus() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            LOGGER.warn("uitour book census: no level");
            return;
        }
        var access = minecraft.level.registryAccess();
        int categories = access.lookup(com.leclowndu93150.thaumaturge.api.research.IResearchCategory.REGISTRY_KEY)
                .map(lookup -> lookup.listElements().toList().size())
                .orElse(-1);
        int entries = access.lookup(com.leclowndu93150.thaumaturge.api.research.IResearchEntry.REGISTRY_KEY)
                .map(lookup -> lookup.listElements().toList().size())
                .orElse(-1);
        int aspects = access.lookup(com.leclowndu93150.thaumaturge.api.aspect.IAspect.REGISTRY_KEY)
                .map(lookup -> lookup.listElements().toList().size())
                .orElse(-1);
        LOGGER.info("uitour book census: categories={} entries={} aspects={}", categories, entries, aspects);
    }

    /** Closes whatever screen is up; the tour drives the book itself, not a leftover menu. */
    private static void minecraftScreenless() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null) {
            LOGGER.warn("uitour: closing {} before opening the book", minecraft.screen.getClass().getSimpleName());
            minecraft.setScreen(null);
        }
    }

    /** Grid scan for a clickable entry node: move there, let a frame render, then click what the screen highlighted. */
    private static int scanX;
    private static int scanY;
    private static boolean scanMoved;
    private static int scanBudget;

    private static void startBookClickScan() {
        scanX = 70;
        scanY = 60;
        scanMoved = false;
        scanBudget = 800;
    }

    private static void pumpBookClickScan(Minecraft minecraft) {
        if (!(minecraft.screen instanceof ThaumonomiconBrowserScreen browser) || minecraft.player == null) {
            return;
        }
        if (!scanMoved) {
            browser.mouseMoved(scanX, scanY);
            scanMoved = true;
            return;
        }
        if (bookHighlight() != null) {
            LOGGER.info("uitour book: clicking the highlighted entry at {},{}", scanX, scanY);
            browser.mouseClicked(scanX, scanY, 0);
            return;
        }
        scanMoved = false;
        scanX += 12;
        if (scanX > browser.width - 24) {
            scanX = 24;
            scanY += 12;
        }
        if (scanY > browser.height - 24) {
            scanY = 24;
        }
    }

    /** The browser's current highlight, read reflectively so production code carries no test hooks. */
    private static Object bookHighlight() {
        try {
            var field = ThaumonomiconBrowserScreen.class.getDeclaredField("currentHighlight");
            field.setAccessible(true);
            return field.get(Minecraft.getInstance().screen);
        } catch (ReflectiveOperationException | RuntimeException error) {
            return null;
        }
    }

    private static boolean blockPresent(Minecraft minecraft, BlockPos target) {
        if (minecraft.level == null || target == null) {
            return false;
        }
        // Some stations have nothing at their centre block: the infusion matrix floats two blocks up between its pillars,
        // and the armour row is only stands. Looking at the centre alone reported those stations as never staged.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 0; dy <= 2; dy++) {
                    if (!minecraft.level.getBlockState(target.offset(dx, dy, dz)).isAir()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean near(Vec3 point) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.position().distanceTo(point) < ARRIVE_DISTANCE;
    }

    /** Turns the player towards the block; separate from the click so the reference shot uses the final view. */
    private static void aim(Minecraft minecraft, BlockPos pos) {
        LocalPlayer player = minecraft.player;
        if (player != null) {
            player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(pos));
        }
    }

    private static void interact(Minecraft minecraft, BlockPos pos) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        // These stations open on an empty hand, exactly as a player opens them; clicking while the previous step's
        // item was still held made the block PASS the interaction and the screen never appeared.
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Vec3 centre = Vec3.atCenterOf(pos);
        if (minecraft.gameMode != null) {
            minecraft.gameMode.useItemOn(
                    player, InteractionHand.MAIN_HAND, new BlockHitResult(centre, Direction.UP, pos, false));
        }
    }

    /** Suffix of the no-screen reference shot taken before a screen is opened. */
    private static final String WORLD_SUFFIX = "_world";

    private static void capture(Minecraft minecraft, Step step, String suffix) {
        String name = step.name() + suffix;
        // Tutorial and chat toasts are drawn over the screen and would end up in the evidence.
        minecraft.getToasts().clear();
        File directory = minecraft.gameDirectory;
        File shots = new File(directory, "screenshots");
        // The grab writes its own file name; the one that was not there before this call is ours.
        String[] listing = shots.list();
        Set<String> before = listing == null ? Set.of() : Set.of(listing);
        capturePending = true;
        captureWait = RENDER_TICKS;
        Screenshot.grab(
                directory,
                minecraft.getMainRenderTarget(),
                (Consumer<Component>) message -> {
                    LOGGER.info(
                            "uitour {} captured with screen={}",
                            name,
                            minecraft.screen == null ? "none" : minecraft.screen.getClass().getSimpleName());
                    copyNewest(shots, before, step, suffix);
                    capturePending = false;
                });
    }

    private static void copyNewest(File shots, Set<String> before, Step step, String suffix) {
        String name = step.name() + suffix;
        File[] files = shots.listFiles((dir, file) -> file.endsWith(".png") && !before.contains(file));
        if (files == null) {
            return;
        }
        List<File> newFiles = new ArrayList<>(List.of(files));
        File newest = null;
        for (File file : newFiles) {
            if (newest == null || file.lastModified() > newest.lastModified()) {
                newest = file;
            }
        }
        if (newest == null) {
            failures++;
            LOGGER.warn("uitour {} captured no file", name);
            return;
        }
        File shot = new File(shots, "uitour_" + name + ".png");
        try {
            Files.copy(newest.toPath(), shot.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception error) {
            failures++;
            LOGGER.error("uitour {} could not copy screenshot: {}", name, error.toString());
            return;
        }
        if (suffix.isEmpty()) {
            verify(step, shot);
        }
    }

    /**
     * A screen being open is not evidence; the shot has to contain the screen's own drawing. Fails the step when the
     * frame is too small, too flat (nothing painted over the world), almost edgeless, or shows the missing-texture
     * magenta checker.
     */
    private static void verify(Step step, File shot) {
        Shot pixels = measure(shot);
        if (pixels == null) {
            failures++;
            LOGGER.warn("uitour {} screenshot could not be read", step.name());
            return;
        }
        LOGGER.info(
                "uitour {} pixels={}x{} colours={} dominant={} magenta={} edges={}",
                step.name(),
                pixels.width(),
                pixels.height(),
                pixels.colours(),
                String.format("%.3f", pixels.dominant()),
                String.format("%.5f", pixels.magenta()),
                String.format("%.3f", pixels.edges()));
        PixelCheck check = step.pixels();
        List<String> problems = new ArrayList<>();
        if (pixels.width() < MIN_WIDTH || pixels.height() < MIN_HEIGHT) {
            problems.add("frame " + pixels.width() + "x" + pixels.height() + " is smaller than " + MIN_WIDTH + "x"
                    + MIN_HEIGHT);
        }
        if (pixels.dominant() > check.maxDominant()) {
            problems.add(String.format(
                    "flat frame: one colour covers %.0f%% (at most %.0f%%)",
                    pixels.dominant() * 100.0D, check.maxDominant() * 100.0D));
        }
        if (pixels.colours() < check.minColours()) {
            problems.add("only " + pixels.colours() + " distinct colours, the screen paints at least "
                    + check.minColours());
        }
        if (pixels.edges() < check.minEdges()) {
            problems.add(String.format(
                    "almost no detail: %.1f%% of sampled pixels are edges, the screen draws at least %.1f%%",
                    pixels.edges() * 100.0D, check.minEdges() * 100.0D));
        }
        if (step.expected() != null) {
            File world = new File(shot.getParentFile(), "uitour_" + step.name() + WORLD_SUFFIX + ".png");
            double changed = changed(world, shot, pixels.width(), pixels.height());
            LOGGER.info("uitour {} changed={}", step.name(), changed < 0 ? "unreadable" : String.format("%.3f", changed));
            if (changed < 0) {
                problems.add("no readable no-screen reference shot (" + world.getName() + ")");
            } else if (changed < MIN_CHANGED) {
                problems.add(String.format(
                        "the screen changed only %.1f%% of the frame, so it painted almost nothing (at least %.0f%%)",
                        changed * 100.0D, MIN_CHANGED * 100.0D));
            }
        }
        if (pixels.magenta() > MAX_MAGENTA) {
            problems.add(String.format(
                    "%.2f%% of pixels are missing-texture magenta (at most %.2f%%)",
                    pixels.magenta() * 100.0D, MAX_MAGENTA * 100.0D));
        }
        if (!problems.isEmpty()) {
            failures++;
            LOGGER.warn("uitour {} screenshot failed: {}", step.name(), String.join("; ", problems));
        }
    }

    /** Share of sampled pixels that differ between the same viewpoint with no screen open and with the screen open. */
    private static double changed(File world, File shot, int width, int height) {
        BufferedImage before;
        BufferedImage after;
        try {
            before = ImageIO.read(world);
            after = ImageIO.read(shot);
        } catch (IOException | RuntimeException error) {
            return -1.0D;
        }
        if (before == null || after == null
                || before.getWidth() != width || before.getHeight() != height
                || after.getWidth() != width || after.getHeight() != height) {
            return -1.0D;
        }
        int changed = 0;
        int sampled = 0;
        for (int y = 0; y < height; y += 4) {
            for (int x = 0; x < width; x += 4) {
                int left = before.getRGB(x, y);
                int right = after.getRGB(x, y);
                sampled++;
                if (Math.abs(((left >> 16) & 0xFF) - ((right >> 16) & 0xFF)) > 24
                        || Math.abs(((left >> 8) & 0xFF) - ((right >> 8) & 0xFF)) > 24
                        || Math.abs((left & 0xFF) - (right & 0xFF)) > 24) {
                    changed++;
                }
            }
        }
        return sampled == 0 ? -1.0D : (double) changed / sampled;
    }

    private static Shot measure(File shot) {
        BufferedImage image;
        try {
            image = ImageIO.read(shot);
        } catch (IOException | RuntimeException error) {
            LOGGER.error("uitour screenshot {} is unreadable: {}", shot.getName(), error.toString());
            return null;
        }
        if (image == null) {
            return null;
        }
        int width = image.getWidth();
        int height = image.getHeight();
        Map<Integer, Integer> buckets = new HashMap<>();
        long magenta = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;
                buckets.merge(((red >> 4) << 8) | ((green >> 4) << 4) | (blue >> 4), 1, Integer::sum);
                if (red >= 200 && green <= 60 && blue >= 200) {
                    magenta++;
                }
            }
        }
        int largest = 0;
        for (int count : buckets.values()) {
            largest = Math.max(largest, count);
        }
        int edges = 0;
        int sampled = 0;
        for (int y = 0; y < height; y += 4) {
            for (int x = 0; x + 4 < width; x += 4) {
                int left = image.getRGB(x, y);
                int right = image.getRGB(x + 4, y);
                sampled++;
                if (Math.abs(((left >> 16) & 0xFF) - ((right >> 16) & 0xFF)) > 24
                        || Math.abs(((left >> 8) & 0xFF) - ((right >> 8) & 0xFF)) > 24
                        || Math.abs((left & 0xFF) - (right & 0xFF)) > 24) {
                    edges++;
                }
            }
        }
        long total = (long) width * height;
        return new Shot(
                width,
                height,
                buckets.size(),
                (double) largest / total,
                (double) magenta / total,
                sampled == 0 ? 1.0D : (double) edges / sampled);
    }

    /** Whether the run has ended, so a later client step can take screens and the world without disturbing it. */
    public static boolean isFinished() {
        return done;
    }

    private static void finish(Minecraft minecraft) {
        LOGGER.info("uitour finished, failures={}", failures);
        done = true;
        steps = null;
        if (minecraft.screen != null) {
            minecraft.setScreen(null);
        }
        if (!com.leclowndu93150.thaumaturge.port.PortUtil.flag("thaumaturge.uitour.exit", true)) {
            return;
        }
        new Thread(() -> {
                    try {
                        Thread.sleep(3000L);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                    System.exit(0);
                }, "uitour-exit")
                .start();
    }
}
