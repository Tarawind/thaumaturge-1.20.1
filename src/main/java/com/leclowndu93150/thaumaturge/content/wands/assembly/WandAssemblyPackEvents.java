package com.leclowndu93150.thaumaturge.content.wands.assembly;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.AddPackFindersEvent;

@EventBusSubscriber(modid = TTIds.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class WandAssemblyPackEvents {
    private static final String PACK_ID = TTIds.MODID + "_wand_assembly";

    private WandAssemblyPackEvents() {}

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) {
            return;
        }
        event.addRepositorySource(consumer -> consumer.accept(Pack.create(
                PACK_ID,
                Component.literal("Thaumaturge Wand Assembly"),
                true,
                WandAssemblyPackResources::new,
                new Pack.Info(
                        Component.literal("Wand assembly recipes derived from the cap and rod registries"),
                        15,
                        FeatureFlagSet.of()),
                PackType.SERVER_DATA,
                Pack.Position.BOTTOM,
                false,
                PackSource.BUILT_IN)));
    }
}
