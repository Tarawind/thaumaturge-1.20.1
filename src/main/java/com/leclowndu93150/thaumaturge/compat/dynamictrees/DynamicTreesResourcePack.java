package com.leclowndu93150.thaumaturge.compat.dynamictrees;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.network.chat.Component;
import java.nio.file.Path;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.resource.PathPackResources;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.AddPackFindersEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class DynamicTreesResourcePack {
    private DynamicTreesResourcePack() {}

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES || !ModList.get().isLoaded("dynamictrees")) {
            return;
        }

        Path root = ModList.get()
                .getModFileById(TTIds.MODID)
                .getFile()
                .findResource("resourcepacks", "dynamictrees");
        event.addRepositorySource(source -> {
            Pack pack = Pack.readMetaAndCreate(
                    "thaumaturge:dynamictrees",
                    Component.literal("Thaumaturge Dynamic Trees"),
                    true,
                    name -> new PathPackResources(name, true, root),
                    PackType.CLIENT_RESOURCES,
                    Pack.Position.TOP,
                    PackSource.BUILT_IN);
            if (pack != null) {
                source.accept(pack);
            }
        });
    }
}
