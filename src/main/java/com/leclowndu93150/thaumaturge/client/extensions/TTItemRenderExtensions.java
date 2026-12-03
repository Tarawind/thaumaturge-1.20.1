package com.leclowndu93150.thaumaturge.client.extensions;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import com.leclowndu93150.thaumaturge.port.client.PortClientExtensions;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.model.AdvancedAlchemicalFurnaceItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.DeconTableItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.EldritchObeliskItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.GolemBuilderItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.GolemItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.HungryChestItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.JarBrainItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.JarItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.JarNodeItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.NitorItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.NodeStabilizerItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.ResearchTableItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.ThaumometerItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.model.WandItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import java.util.function.Supplier;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.util.Lazy;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class TTItemRenderExtensions {
    private TTItemRenderExtensions() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        register(JarItemSpecialRenderer::new, TTItems.JAR_NORMAL.get(), TTItems.JAR_VOID.get(), TTItems.JAR_CREATIVE.get());
        register(JarBrainItemSpecialRenderer::new, TTItems.JAR_BRAIN.get());
        register(JarNodeItemSpecialRenderer::new, TTItems.JAR_NODE.get());
        register(AdvancedAlchemicalFurnaceItemSpecialRenderer::new, TTItems.ADVANCED_ALCHEMICAL_FURNACE.get());
        register(GolemBuilderItemSpecialRenderer::new, TTItems.GOLEM_BUILDER.get());
        register(GolemItemSpecialRenderer::new, TTItems.GOLEM_PLACER.get());
        register(DeconTableItemSpecialRenderer::new, TTItems.DECONSTRUCTION_TABLE.get());
        register(ResearchTableItemSpecialRenderer::new, TTItems.RESEARCH_TABLE.get());
        register(WandItemSpecialRenderer::new, TTItems.WAND.get());
        register(ThaumometerItemSpecialRenderer::new, TTItems.THAUMOMETER.get());
        register(() -> new NodeStabilizerItemSpecialRenderer(false), TTItems.NODE_STABILIZER.get());
        register(() -> new NodeStabilizerItemSpecialRenderer(true), TTItems.NODE_STABILIZER_ADVANCED.get());
        register(() -> new NodeStabilizerItemSpecialRenderer(false, true), TTItems.NODE_TRANSDUCER.get());
        register(HungryChestItemSpecialRenderer::new, TTItems.HUNGRY_CHEST.get());
        register(EldritchObeliskItemSpecialRenderer::new, TTItems.ELDRITCH_OBELISK.get());
        TTItems.NITORS.values().forEach(item -> register(NitorItemSpecialRenderer::new, item.get()));
        CultistArmorClientExtensions.register();
    }

    @SafeVarargs
    private static void register(Supplier<BlockEntityWithoutLevelRenderer> factory, Item... items) {
        PortClientExtensions.item(new BewlrExtension(factory), items);
    }

    private static final class BewlrExtension implements IClientItemExtensions {
        private final Lazy<BlockEntityWithoutLevelRenderer> renderer;

        private BewlrExtension(Supplier<BlockEntityWithoutLevelRenderer> factory) {
            this.renderer = Lazy.of(factory);
        }

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            return renderer.get();
        }
    }
}
