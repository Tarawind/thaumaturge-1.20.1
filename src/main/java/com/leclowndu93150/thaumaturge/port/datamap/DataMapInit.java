package com.leclowndu93150.thaumaturge.port.datamap;

import com.leclowndu93150.thaumaturge.api.aspect.AspectDataMaps;
import com.leclowndu93150.thaumaturge.api.golems.accessory.GolemAccessoryItem;
import com.leclowndu93150.thaumaturge.api.items.trim.TTTrimMaterials;
import com.leclowndu93150.thaumaturge.api.spell.FocusTier;
import com.leclowndu93150.thaumaturge.content.entity.champion.ChampionDataMaps;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.SmelterDataMaps;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionDataMaps;
import com.leclowndu93150.thaumaturge.port.datamap.builtin.NeoForgeDataMaps;
import com.leclowndu93150.thaumaturge.registry.TTDataMaps;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;

public final class DataMapInit {

    private static boolean installed;

    private DataMapInit() {
    }

    public static void install() {
        if (installed) {
            return;
        }
        installed = true;
        MinecraftForge.EVENT_BUS.post(new RegisterDataMapTypesEvent());
        MinecraftForge.EVENT_BUS.addListener(DataMapInit::onAddReloadListener);
    }

    private static void onAddReloadListener(AddReloadListenerEvent event) {
        // A data map type registers itself from the static initializer of the class that declares it, and Java runs that
        // initializer on first use. Types declared by blocks get initialized during registry setup, but the ones only the
        // API reaches - the item base aspect map above all - would first initialize after the reload that is supposed to
        // fill them. The loader then finds no matching type, reports nothing, and every reader sees an empty map: that is
        // how items ended up with no aspects at all and the essentia machines produced nothing from them. Touching one
        // field per declaring class here, while the reload is being assembled and the registries are up, runs those
        // initializers first.
        DataMapRegistries.set(event.getRegistryAccess());
        ensureTypesRegistered();
        event.addListener(new DataMapLoader(event.getRegistryAccess()));
    }

    /** Also called from the client reload hook, which needs the same types before it parses the shipped files. */
    public static void ensureTypesRegistered() {
        touch(AspectDataMaps.BASE_ASPECTS);
        touch(AspectDataMaps.ENTITY_ASPECTS);
        touch(GolemAccessoryItem.DATA_MAP);
        touch(TTTrimMaterials.CRYSTAL_MATERIAL);
        touch(FocusTier.DATA_MAP);
        touch(ChampionDataMaps.CHAMPION_WHITELIST);
        touch(SmelterDataMaps.SMELTER_STATS);
        touch(InfusionDataMaps.PILLAR_SET);
        touch(InfusionDataMaps.MATRIX_UPGRADE);
        touch(InfusionDataMaps.PEDESTAL);
        touch(NeoForgeDataMaps.FURNACE_FUELS);
        touch(NeoForgeDataMaps.STRIPPABLES);
        touch(TTDataMaps.BIOME_AURA_MODIFIER);
        touch(TTDataMaps.BIOME_ASPECTS);
        touch(TTDataMaps.ITEM_WARP);
        touch(TTDataMaps.TRIM_MATERIAL_BONUS);
        touch(TTDataMaps.TAINTED_PROFILE);
    }

    private static void touch(Object registered) {
        // The argument is only read to make the declaring class initialize; registration is the side effect.
        if (registered == null) {
            throw new IllegalStateException("data map type failed to register");
        }
    }
}
