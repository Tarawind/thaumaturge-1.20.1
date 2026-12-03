package com.leclowndu93150.thaumaturge.content.research.scan;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanKeys;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanningManager;
import com.leclowndu93150.thaumaturge.api.research.scan.Scans;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Every datapack reload adds a scan for each aspect and enchantment that exists; 1.20.1 posts
 * {@link TagsUpdatedEvent} on the game bus, while {@link ScanBootstrap} registers the static scans on the mod bus.
 */
@EventBusSubscriber(modid = TTIds.MODID)
public final class ScanTagRegistration {
    private static final Set<ResourceLocation> DYNAMIC_ASPECTS = new HashSet<>();
    private static final Set<ResourceLocation> DYNAMIC_ENCHANTMENTS = new HashSet<>();

    private ScanTagRegistration() {}

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        event.getRegistryAccess()
                .lookupOrThrow(IAspect.REGISTRY_KEY)
                .listElements()
                .forEach(aspect -> {
                    if (DYNAMIC_ASPECTS.add(aspect.key().location())) {
                        ScanningManager.register(new ScanAspectDiscovery(aspect.key()));
                    }
                });
        event.getRegistryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .listElements()
                .forEach(enchantment -> {
                    if (DYNAMIC_ENCHANTMENTS.add(enchantment.key().location())) {
                        ScanningManager.register(Scans.matching(
                                ScanKeys.enchantment(enchantment.key().location()),
                                CarriedTraits.enchantment(enchantment.key())));
                    }
                });
    }
}
