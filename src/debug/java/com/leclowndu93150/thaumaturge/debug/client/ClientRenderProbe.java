package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.event.ClientTickEvent;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.client.model.WandItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.port.client.PortClientExtensions;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import java.util.List;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Photographs the held models and the hotbar icons of the wand, staff and thaumometer in one run. Items are placed in
 * the selected slot on the client every tick, so the server cannot take them back out between the pose and the shot.
 * Enabled with {@code -Dthaumaturge.renderprobe=true}.
 */
@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.FORGE)
public final class ClientRenderProbe {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-renderprobe");

    private static int tick;
    private static ItemStack held = ItemStack.EMPTY;
    private static boolean hideHud;
    private static CameraType camera = CameraType.FIRST_PERSON;
    private static float yaw;
    private static boolean finished;
    private static int savedSlot = -1;
    private static ItemStack savedStack = ItemStack.EMPTY;

    private ClientRenderProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!PortUtil.flag("thaumaturge.renderprobe")) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || finished) {
            return;
        }
        tick++;
        if (minecraft.screen != null) {
            minecraft.setScreen(null);
        }
        if (tick == 40) {
            savedSlot = minecraft.player.getInventory().selected;
            savedStack = minecraft.player.getInventory().items.get(savedSlot).copy();
            hold(new ItemStack(TTItems.WAND.get()));
            report(minecraft, "wand", new ItemStack(TTItems.WAND.get()));
            report(minecraft, "thaumometer", new ItemStack(TTItems.THAUMOMETER.get()));
            report(minecraft, "infusion_matrix", new ItemStack(TTItems.INFUSION_MATRIX.get()));
            WandItemSpecialRenderer.WandArg arg = WandItemSpecialRenderer.extract(new ItemStack(TTItems.WAND.get()));
            LOGGER.info(
                    "renderprobe wand parts: rod={} cap={} rodTexture={} capTexture={}",
                    arg.rod().getClass().getSimpleName(),
                    arg.cap().getClass().getSimpleName(),
                    arg.rod().texture(),
                    arg.cap().texture());
        } else if (tick == 60) {
            shoot(minecraft, "rp_wand_hand");
        } else if (tick == 70) {
            hideHud = false;
        } else if (tick == 80) {
            shoot(minecraft, "rp_wand_hotbar");
        } else if (tick == 90) {
            hideHud = true;
            camera = CameraType.THIRD_PERSON_BACK;
        } else if (tick == 130) {
            shoot(minecraft, "rp_wand_third");
        } else if (tick == 140) {
            camera = CameraType.FIRST_PERSON;
            hold(new ItemStack(TTItems.THAUMOMETER.get()));
        } else if (tick == 180) {
            shoot(minecraft, "rp_thaum_hand");
        } else if (tick == 190) {
            hideHud = false;
        } else if (tick == 200) {
            shoot(minecraft, "rp_thaum_hotbar");
        } else if (tick == 210) {
            hideHud = true;
            hold(new ItemStack(TTItems.INFUSION_MATRIX.get()));
        } else if (tick == 220) {
            hideHud = false;
        } else if (tick == 230) {
            shoot(minecraft, "rp_matrix_hotbar");
        } else if (tick == 240) {
            hold(new ItemStack(TTItems.BELLOWS.get()));
            hideHud = false;
        } else if (tick == 250) {
            shoot(minecraft, "rp_bellows_hotbar");
        } else if (tick == 255) {
            hideHud = true;
            yaw = 0.0F;
        } else if (tick == 260) {
            shoot(minecraft, "rp_scene_front");
        } else if (tick == 275) {
            yaw = 35.0F;
        } else if (tick == 285) {
            shoot(minecraft, "rp_scene_angle");
        } else if (tick == 300) {
            yaw = -35.0F;
        } else if (tick == 310) {
            shoot(minecraft, "rp_scene_other");
        } else if (tick == 330) {
            release(minecraft);
        }
        if (!finished) {
            apply(minecraft);
        }
    }

    private static void hold(ItemStack stack) {
        held = stack;
    }

    private static void release(Minecraft minecraft) {
        if (minecraft.player == null) {
            return;
        }
        if (savedSlot >= 0) {
            minecraft.player.getInventory().selected = savedSlot;
            minecraft.player.getInventory().items.set(savedSlot, savedStack);
        }
        minecraft.options.hideGui = false;
        minecraft.options.setCameraType(CameraType.FIRST_PERSON);
        finished = true;
        LOGGER.info("renderprobe finished: player released in slot {} with {}", savedSlot, savedStack);
    }

    private static void apply(Minecraft minecraft) {
        if (minecraft.player == null) {
            return;
        }
        minecraft.player.getInventory().selected = 0;
        minecraft.player.getInventory().items.set(0, held);
        minecraft.player.setXRot(0.0F);
        minecraft.player.setYRot(yaw);
        minecraft.options.hideGui = hideHud;
        minecraft.options.setCameraType(camera);
    }

    private static void report(Minecraft minecraft, String name, ItemStack stack) {
        IClientItemExtensions ext = IClientItemExtensions.of(stack);
        BakedModel model = minecraft.getModelManager()
                .getModel(new ModelResourceLocation(stack.getItem().builtInRegistryHolder().key().location(), "inventory"));
        List<BakedQuad> quadList = model.getQuads(null, null, RandomSource.create(42L));
        int quads = quadList.size();
        var gui = model.getTransforms().getTransform(net.minecraft.world.item.ItemDisplayContext.GUI);
        LOGGER.info(
                "renderprobe {} gui transform: rotation={} translation={} scale={}",
                name, gui.rotation, gui.translation, gui.scale);
        if (!quadList.isEmpty()) {
            int[] uvData = quadList.get(0).getVertices();
            LOGGER.info(
                    "renderprobe {} quad0 dir={} uv=({},{}) ({},{}) ({},{}) ({},{})",
                    name,
                    quadList.get(0).getDirection(),
                    Float.intBitsToFloat(uvData[4]),
                    Float.intBitsToFloat(uvData[5]),
                    Float.intBitsToFloat(uvData[12]),
                    Float.intBitsToFloat(uvData[13]),
                    Float.intBitsToFloat(uvData[20]),
                    Float.intBitsToFloat(uvData[21]),
                    Float.intBitsToFloat(uvData[28]),
                    Float.intBitsToFloat(uvData[29]));
            int[] data = quadList.get(0).getVertices();
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, minZ = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
            for (int vertex = 0; vertex < 4; vertex++) {
                float x = Float.intBitsToFloat(data[vertex * 8]);
                float y = Float.intBitsToFloat(data[vertex * 8 + 1]);
                float z = Float.intBitsToFloat(data[vertex * 8 + 2]);
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                minZ = Math.min(minZ, z);
                maxX = Math.max(maxX, x);
                maxY = Math.max(maxY, y);
                maxZ = Math.max(maxZ, z);
            }
            LOGGER.info(
                    "renderprobe {} quad0 bounds=({},{},{})-({},{},{}) sprite={}",
                    name,
                    minX,
                    minY,
                    minZ,
                    maxX,
                    maxY,
                    maxZ,
                    quadList.get(0).getSprite().contents().name());
        }
        LOGGER.info(
                "renderprobe {}: registry={} ext={} renderer={} model={} custom={} quads={}",
                name,
                PortClientExtensions.item(stack.getItem()),
                ext,
                ext == null ? null : ext.getCustomRenderer(),
                model.getClass().getName(),
                model.isCustomRenderer(),
                quads);
    }

    private static void shoot(Minecraft minecraft, String name) {
        Screenshot.grab(
                minecraft.gameDirectory,
                name + ".png",
                minecraft.getMainRenderTarget(),
                message -> LOGGER.info("renderprobe {}: {}", name, message.getString()));
    }
}
