package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import com.leclowndu93150.thaumaturge.mixin.client.gui.CreativeModeInventoryScreenAccessor;
import com.leclowndu93150.thaumaturge.registry.TTCreativeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Opens the creative inventory, selects the mod's own tab and photographs every page of it, naming the items in each page
 * and calling out the ones that draw no icon. The creative menu is where a missing icon is visible, so this is the view
 * that has to be captured rather than a model list.
 *
 * <p>The tab is selected through an accessor rather than a guessed click, and the grid is paged by absolute row, so the
 * run does not depend on the screen's private layout or on how far one wheel notch happens to scroll. Enabled with
 * {@code -Dthaumaturge.creative=true}.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
public final class ClientCreativeCapture {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-creative");
    private static final int OPEN_DELAY = 60;
    private static final int PAGE_INTERVAL = 45;
    private static final int MAX_PAGES = 20;

    private static int tick;
    private static int page;
    private static boolean opened;
    private static boolean selected;
    private static boolean finished;
    private static String previousFirstItem = "";
    private static final List<String> emptyIcons = new ArrayList<>();
    private static final Set<String> coveredItems = new LinkedHashSet<>();
    private static int coveredSlots;
    private static final RandomSource RANDOM = RandomSource.create(7L);

    private ClientCreativeCapture() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (finished || !PortUtil.flag("thaumaturge.creative")) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        tick++;
        if (!opened) {
            if (tick >= OPEN_DELAY) {
                LOGGER.info("creative: opening the creative inventory");
                minecraft.setScreen(
                        new CreativeModeInventoryScreen(minecraft.player, minecraft.player.connection.enabledFeatures(), false));
                opened = true;
                tick = 0;
            }
            return;
        }
        if (!(minecraft.screen instanceof CreativeModeInventoryScreen screen)) {
            if (minecraft.screen == null && opened) {
                finished = true;
                LOGGER.info("creative done: screen closed, empty icons={}", emptyIcons);
            }
            return;
        }
        if (!selected) {
            // The strip's button positions move with the window and its tab pages, so the tab is opened by asking the
            // screen directly through the accessor mixin instead of guessing a click position.
            selected = true;
            CreativeModeTab tab = TTCreativeTabs.THAUMATURGE.get();
            ((CreativeModeInventoryScreenAccessor) screen).thaumaturge$selectTab(tab);
            LOGGER.info(
                    "creative: selected tab {} with {} items",
                    tab.getDisplayName().getString(),
                    tab.getDisplayItems().size());
            tick = 0;
            return;
        }
        if (tick % PAGE_INTERVAL != 0) {
            return;
        }
        List<String> pageItems = new ArrayList<>();
        List<String> pageIds = new ArrayList<>();
        List<String> pageEmpty = new ArrayList<>();
        ItemStack firstStack = ItemStack.EMPTY;
        // Slots 0..44 are the 9x5 item grid and slot 45 is the destroy slot, so the first item of a page is slot 0.
        for (int slot = 0; slot < Math.min(45, screen.getMenu().slots.size()); slot++) {
            ItemStack stack = screen.getMenu().getSlot(slot).getItem();
            if (stack.isEmpty()) {
                continue;
            }
            if (firstStack.isEmpty()) {
                firstStack = stack;
            }
            String id = String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem()));
            int quads = countQuads(minecraft, stack);
            pageItems.add(id + (quads == 0 ? "(0 quads)" : ""));
            pageIds.add(id);
            if (quads == 0) {
                pageEmpty.add(id);
            }
        }
        String firstId = firstStack.isEmpty()
                ? ""
                : String.valueOf(ForgeRegistries.ITEMS.getKey(firstStack.getItem()));
        if (page > 0 && firstId.equals(previousFirstItem)) {
            finished = true;
            // The same run also bakes every registered item and block state, so the creative pages and the "can this be
            // drawn at all" answer come from one client session instead of two.
            int assetProblems = ClientAssetProbe.runOnce(minecraft);
            reportItemsMissingFromTab();
            LOGGER.info(
                    "creative done: pages={} unique items={} slots={} empty icons={} asset problems={}",
                    page,
                    coveredItems.size(),
                    coveredSlots,
                    emptyIcons,
                    assetProblems);
            screen.onClose();
            return;
        }
        // The page only counts once it is known to be new: the clamping last scroll repeats the first item, and counting
        // before that check reported a phantom page in the totals.
        coveredItems.addAll(pageIds);
        coveredSlots += pageIds.size();
        emptyIcons.addAll(pageEmpty);
        previousFirstItem = firstId;
        page++;
        String name = "creative_thaumaturge_page" + page + ".png";
        Screenshot.grab(
                minecraft.gameDirectory,
                name,
                minecraft.getMainRenderTarget(),
                message -> LOGGER.info("creative {}: {}", name, message.getString()));
        LOGGER.info("creative page {}: {}", page, String.join(",", pageItems));
        if (page >= MAX_PAGES) {
            finished = true;
            LOGGER.info("creative done: page limit reached, empty icons={}", emptyIcons);
            screen.onClose();
            return;
        }
        // Page by absolute row instead of wheel notches: the menu's 0..1 offset spans the rows hidden below the five
        // visible ones, so offset = firstRow / (rows - 5). A wheel notch also moves a row, but clamps at the end and
        // leaves the rows in between unphotographed.
        int rows = (screen.getMenu().items.size() + 8) / 9;
        int scrollRows = Math.max(1, rows - 5);
        int firstRow = Math.min(page * 5, scrollRows);
        float offset = rows <= 5 ? 0.0F : firstRow / (float) scrollRows;
        ((CreativeModeInventoryScreenAccessor) screen).thaumaturge$setScrollOffs(offset);
        screen.getMenu().scrollTo(offset);
        tick = 0;
    }

    /**
     * Every registered item is checked against the tab's own display list, so a forgotten `output.accept` shows up as a
     * name in the log instead of an item nobody notices is missing.
     */
    private static void reportItemsMissingFromTab() {
        Set<Item> shown = new HashSet<>();
        for (ItemStack stack : TTCreativeTabs.THAUMATURGE.get().getDisplayItems()) {
            shown.add(stack.getItem());
        }
        List<String> missing = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS) {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
            if (id != null && id.getNamespace().equals(TTIds.MODID) && !shown.contains(item)) {
                missing.add(id.getPath());
            }
        }
        Collections.sort(missing);
        LOGGER.info("creative tab coverage: registered items not in the tab ({})={}", missing.size(), missing);
    }

    private static int countQuads(Minecraft minecraft, ItemStack stack) {
        var model = minecraft.getItemRenderer().getModel(stack, minecraft.level, minecraft.player, 0);
        int quads = model.getQuads(null, null, RANDOM).size();
        for (Direction side : Direction.values()) {
            quads += model.getQuads(null, side, RANDOM).size();
        }
        return quads;
    }
}
