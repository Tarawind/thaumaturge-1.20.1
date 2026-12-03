package com.leclowndu93150.thaumaturge.client.model;

import com.leclowndu93150.thaumaturge.port.PortComponents;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.model.mesh.TTMeshGeometry;
import com.leclowndu93150.thaumaturge.client.render.crystal.CrystalUnbakedModel;
import com.leclowndu93150.thaumaturge.content.item.CelestialBody;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import com.leclowndu93150.thaumaturge.port.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.ModelEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class TTModelsHandlers {
    public static final ResourceLocation WAND_IS_STAFF_PROPERTY_ID = TTIds.rl("wand_is_staff");
    public static final ResourceLocation LINKED_PROPERTY_ID = TTIds.rl("linked");
    public static final ResourceLocation LOADED_PROPERTY_ID = TTIds.rl("loaded");
    public static final ResourceLocation NOTE_COMPLETE_PROPERTY_ID = TTIds.rl("note_complete");
    public static final ResourceLocation FILLED_PROPERTY_ID = TTIds.rl("filled");
    public static final ResourceLocation MARKED_PROPERTY_ID = TTIds.rl("marked");
    public static final ResourceLocation VERDANT_TYPE_PROPERTY_ID = TTIds.rl("verdant_type");
    public static final ResourceLocation CELESTIAL_BODY_PROPERTY_ID = TTIds.rl("celestial_body");
    public static final ResourceLocation MESH_LOADER_ID = TTIds.rl("mesh");
    private static final ResourceLocation BLOCKING_PROPERTY_ID = ResourceLocation.withDefaultNamespace("blocking");
    public static final ResourceLocation CRYSTAL_LOADER_ID = TTIds.rl("crystal");

    private TTModelsHandlers() {}

    @SubscribeEvent
    public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        // Forge prefixes the active mod id itself, so only the path is passed here.
        event.register(MESH_LOADER_ID.getPath(), TTMeshGeometry.Loader.INSTANCE);
        event.register(CRYSTAL_LOADER_ID.getPath(), CrystalUnbakedModel.Loader.INSTANCE);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // The mesh and block models carry transparent pixels; the default solid layer paints those black, which
            // hides the thaumometer, the pillar cut-outs and the bellows gaps. Vanilla's cutout layer discards them.
            ItemBlockRenderTypes.setRenderLayer(TTBlocks.BELLOWS.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(TTBlocks.PILLAR_ARCANE.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(TTBlocks.PILLAR_ANCIENT.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(TTBlocks.PILLAR_ELDRITCH.get(), RenderType.cutout());
            ItemProperties.register(
                    TTItems.WAND.get(),
                    WAND_IS_STAFF_PROPERTY_ID,
                    (stack, level, entity, seed) ->
                            WandVisHelper.getParts(stack).rod().staff() ? 1.0F : 0.0F);
            registerBlocking(TTItems.THAUMIUM_SHIELD.get());
            registerBlocking(TTItems.MIRROR_SHIELD.get());
            registerBlocking(TTItems.VOID_SHIELD.get());
            registerComponentFlag(TTItems.MIRROR.get(), LINKED_PROPERTY_ID, TTDataComponents.MIRROR_LINK.get());
            registerComponentFlag(
                    TTItems.MIRROR_ESSENTIA.get(), LINKED_PROPERTY_ID, TTDataComponents.MIRROR_LINK.get());
            registerComponentFlag(TTItems.GRAPPLE_GUN.get(), LOADED_PROPERTY_ID, TTDataComponents.GRAPPLE_LOADED.get());
            registerComponentFlag(
                    TTItems.RESEARCH_NOTE.get(), NOTE_COMPLETE_PROPERTY_ID, TTDataComponents.NOTE_COMPLETE.get());
            registerComponentFlag(TTItems.PHIAL.get(), FILLED_PROPERTY_ID, TTDataComponents.ASPECTS.get());
            registerComponentFlag(TTItems.LABEL.get(), MARKED_PROPERTY_ID, TTDataComponents.ASPECT_FILTER.get());
            ItemProperties.register(
                    TTItems.VERDANT_CHARM.get(),
                    VERDANT_TYPE_PROPERTY_ID,
                    (stack, level, entity, seed) -> TTDataComponents.VERDANT_TYPE.get().getOrDefault(stack, 0));
            ItemProperties.register(
                    TTItems.CELESTIAL_NOTES.get(), CELESTIAL_BODY_PROPERTY_ID, (stack, level, entity, seed) -> {
                        CelestialBody body = TTDataComponents.CELESTIAL_BODY.get().get(stack);
                        return body == null ? 0.0F : body.ordinal();
                    });
        });
    }

    private static void registerBlocking(Item item) {
        ItemProperties.register(
                item,
                BLOCKING_PROPERTY_ID,
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    private static void registerComponentFlag(Item item, ResourceLocation id, DataComponentType<?> component) {
        ItemProperties.register(item, id, (stack, level, entity, seed) -> PortComponents.has(stack, component) ? 1.0F : 0.0F);
    }
}
