package com.leclowndu93150.thaumaturge.debug.client;

import com.leclowndu93150.thaumaturge.compat.jei.ThaumaturgeJeiPlugin;
import com.leclowndu93150.thaumaturge.compat.jei.category.InfernalFurnaceCategory;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * Runs once per client session, as soon as the player is in a world, and proves the two optional integrations from the
 * inside instead of trusting that they loaded: it equips a curio through the Curios API, reads the slot inventory back,
 * calls the registered curio renderer against a real player model and counts the vertices it emits, then asks the live
 * JEI runtime how many infernal furnace recipes it built from the client data maps.
 */
public final class ClientCompatProbe {
    private static final Logger LOGGER = LoggerFactory.getLogger("thaumaturge-compat-probe");
    private static final ResourceLocation PLAYER_TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/steve.png");
    private static final int FULL_LIGHT = 0xF000F0;

    private static boolean done;
    private static boolean failed;

    private ClientCompatProbe() {}

    /** @return true when something the mod is responsible for did not work */
    public static boolean runOnce(Minecraft minecraft) {
        if (done) {
            return failed;
        }
        done = true;
        List<String> problems = new ArrayList<>();
        String curios = ModList.get().isLoaded("curios")
                ? checkCurios(minecraft, problems)
                : "absent";
        String jei = ModList.get().isLoaded("jei") ? checkJei(problems) : "absent";
        for (String problem : problems) {
            LOGGER.error("uitour compat: {}", problem);
        }
        LOGGER.info(
                "uitour compat: curios={} jei={} problems={}",
                curios,
                jei,
                problems.size());
        failed = !problems.isEmpty();
        return failed;
    }

    private static String checkCurios(Minecraft minecraft, List<String> problems) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            problems.add("no player to equip a curio on");
            return "no-player";
        }
        Optional<ICuriosItemHandler> inventory = CuriosApi.getCuriosInventory(player).resolve();
        if (inventory.isEmpty()) {
            problems.add("the player has no curio inventory");
            return "no-inventory";
        }
        ICuriosItemHandler curios = inventory.get();
        Map<String, ?> slots = curios.getCurios();
        int slotCount = curios.getSlots();
        if (slotCount <= 0) {
            problems.add("the curio inventory reports " + slotCount + " slots");
        }
        if (slots.isEmpty()) {
            problems.add("the curio inventory has no slot types");
        }
        StringBuilder slotNames = new StringBuilder();
        for (String slot : slots.keySet()) {
            if (slotNames.length() > 0) {
                slotNames.append('+');
            }
            slotNames.append(slot);
        }

        ItemStack goggles = new ItemStack(TTItems.GOGGLES_REVEALING.get());
        boolean equipped = false;
        if (curios.getStacksHandler("head").isEmpty()) {
            problems.add("the head curio slot is missing");
        } else {
            curios.setEquippedCurio("head", 0, goggles);
            equipped = curios.isEquipped(TTItems.GOGGLES_REVEALING.get());
            if (!equipped) {
                problems.add("equipping the goggles in the head slot did not stick");
            }
        }

        int vertices = 0;
        Optional<ICurioRenderer> renderer = CuriosRendererRegistry.getRenderer(goggles.getItem());
        if (renderer.isEmpty()) {
            problems.add("no curio renderer is registered for the goggles");
        } else {
            CountingBuffers buffers = new CountingBuffers(minecraft.renderBuffers().bufferSource());
            HumanoidModel<LivingEntity> model =
                    new HumanoidModel<>(minecraft.getEntityModels().bakeLayer(ModelLayers.PLAYER));
            RenderLayerParent<LivingEntity, HumanoidModel<LivingEntity>> parent =
                    new RenderLayerParent<>() {
                        @Override
                        public HumanoidModel<LivingEntity> getModel() {
                            return model;
                        }

                        @Override
                        public ResourceLocation getTextureLocation(LivingEntity entity) {
                            return PLAYER_TEXTURE;
                        }
                    };
            try {
                renderer.get()
                        .render(
                                goggles,
                                new SlotContext("head", player, 0, false, true),
                                new PoseStack(),
                                parent,
                                buffers,
                                FULL_LIGHT,
                                0.0F,
                                0.0F,
                                0.0F,
                                0.0F,
                                0.0F,
                                0.0F);
                buffers.endBatch();
                vertices = buffers.vertices;
            } catch (Throwable error) {
                problems.add("the curio renderer threw " + error);
            }
            if (vertices <= 0) {
                problems.add("the curio renderer emitted no vertices");
            }
        }
        return "slots=" + slotCount + "[" + slotNames + "] equipped=" + equipped + " vertices=" + vertices;
    }

    private static String checkJei(List<String> problems) {
        var runtime = ThaumaturgeJeiPlugin.runtime();
        if (runtime == null) {
            problems.add("JEI is installed but its runtime was never handed to the plugin");
            return "no-runtime";
        }
        long infernal;
        long arcane;
        try {
            infernal = runtime.getRecipeManager()
                    .createRecipeLookup(InfernalFurnaceCategory.TYPE)
                    .includeHidden()
                    .get()
                    .count();
        } catch (Throwable error) {
            problems.add("reading the infernal furnace recipes from JEI threw " + error);
            return "error";
        }
        if (infernal <= 0) {
            problems.add("JEI built no infernal furnace recipes, so the client data maps are empty");
        }
        return "infernalFurnace=" + infernal;
    }

    /** Counts the vertices a renderer writes so "it drew something" is measured rather than assumed. */
    private static final class CountingBuffers implements MultiBufferSource {
        private final MultiBufferSource delegate;
        private int vertices;

        private CountingBuffers(MultiBufferSource delegate) {
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            return new CountingConsumer(delegate.getBuffer(type), this);
        }

        private void endBatch() {
            if (delegate instanceof MultiBufferSource.BufferSource bufferSource) {
                bufferSource.endBatch();
            }
        }
    }

    private static final class CountingConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final CountingBuffers owner;

        private CountingConsumer(VertexConsumer delegate, CountingBuffers owner) {
            this.delegate = delegate;
            this.owner = owner;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            owner.vertices++;
            return delegate.vertex(x, y, z);
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return delegate.color(red, green, blue, alpha);
        }

        @Override
        public VertexConsumer color(float red, float green, float blue, float alpha) {
            return delegate.color(red, green, blue, alpha);
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return delegate.uv(u, v);
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return delegate.overlayCoords(u, v);
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return delegate.uv2(u, v);
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return delegate.normal(x, y, z);
        }

        @Override
        public void endVertex() {
            delegate.endVertex();
        }

        @Override
        public void unsetDefaultColor() {
            delegate.unsetDefaultColor();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            delegate.defaultColor(red, green, blue, alpha);
        }
    }
}
