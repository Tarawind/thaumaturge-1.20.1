package com.leclowndu93150.thaumaturge.client.color;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.equipment.ArmorTrimColors;
import com.leclowndu93150.thaumaturge.content.equipment.CultistArmorDyeing;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import com.leclowndu93150.thaumaturge.port.component.DyedItemColor;
import net.minecraft.world.level.GrassColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import static com.leclowndu93150.thaumaturge.port.PortColors.opaque;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class TTColorHandlers {
    private static final int ROBES_UNDYED_ARGB = 0xFF6A3880;
    private static final int UNDYED_HIDDEN = 0;
    private static final int UNTINTED = -1;
    private static final int PLAIN_TRIM_LAYER = 1;
    private static final int DYED_TRIM_LAYER = 2;
    private static final int GREATWOOD_FOLIAGE_ARGB = 0xFF48B518;

    private TTColorHandlers() {}

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(new CrystalAspectTint(), TTItems.ESSENTIA_CRYSTAL.get());
        event.register(new CrystalAspectTint(), TTItems.MANA_BEAN.get());
        event.register(new AspectColorTint(), TTItems.PHIAL.get());
        event.register(new LabelAspectTint(), TTItems.LABEL.get());
        event.register(new NoteColorTint(), TTItems.RESEARCH_NOTE.get());
        event.register(new GolemMaterialTint(), TTItems.GOLEM_PLACER.get());
        FocusColorTint focusColor = new FocusColorTint();
        event.register(focusColor, TTItems.FOCUS_1.get());
        event.register(focusColor, TTItems.FOCUS_2.get());
        event.register(focusColor, TTItems.FOCUS_3.get());
        for (DyeColor dye : DyeColor.values()) {
            event.register(
                    new AspectFilterTint(dye.getMapColor().col),
                    TTItems.BANNERS.get(dye).get());
            event.register(
                    constant(0xFF000000 | dye.getMapColor().col),
                    TTBlocks.CANDLES.get(dye).get());
            event.register(
                    constant(0xFF000000 | (dye.getMapColor().col & 0xFFFFFF)),
                    TTItems.NITORS.get(dye).get());
        }
        event.register(constant(GREATWOOD_FOLIAGE_ARGB), TTItems.LEAVES_GREATWOOD.get());
        event.register(
                (stack, tintIndex) -> tintIndex == 0 ? 0xFF000000 | GrassColor.get(0.5D, 1.0D) : -1,
                TTItems.GRASS_AMBIENT.get());
        event.register(dyed(opaque(CrystalBlockColors.AER)), TTItems.CRYSTAL_AER.get());
        event.register(dyed(opaque(CrystalBlockColors.IGNIS)), TTItems.CRYSTAL_IGNIS.get());
        event.register(dyed(opaque(CrystalBlockColors.AQUA)), TTItems.CRYSTAL_AQUA.get());
        event.register(dyed(opaque(CrystalBlockColors.TERRA)), TTItems.CRYSTAL_TERRA.get());
        event.register(dyed(opaque(CrystalBlockColors.ORDO)), TTItems.CRYSTAL_ORDO.get());
        event.register(dyed(opaque(CrystalBlockColors.PERDITIO)), TTItems.CRYSTAL_PERDITIO.get());
        event.register(dyed(opaque(CrystalBlockColors.VITIUM)), TTItems.CRYSTAL_VITIUM.get());
        event.register(
                trimmed(dyed(ROBES_UNDYED_ARGB), DYED_TRIM_LAYER),
                TTItems.CLOTH_CHEST.get(),
                TTItems.CLOTH_LEGS.get(),
                TTItems.CLOTH_BOOTS.get());
        event.register(
                trimmed((stack, tintIndex) -> UNTINTED, PLAIN_TRIM_LAYER),
                TTItems.THAUMIUM_HELM.get(),
                TTItems.THAUMIUM_CHEST.get(),
                TTItems.THAUMIUM_LEGS.get(),
                TTItems.THAUMIUM_BOOTS.get(),
                TTItems.VOID_HELM.get(),
                TTItems.VOID_CHEST.get(),
                TTItems.VOID_LEGS.get(),
                TTItems.VOID_BOOTS.get());
        event.register(
                dyed(ROBES_UNDYED_ARGB),
                TTItems.VOID_ROBE_HELM.get(),
                TTItems.VOID_ROBE_CHEST.get(),
                TTItems.VOID_ROBE_LEGS.get());
        ItemColor dyedCloth = dyedOverlay();
        for (Item item : CultistArmorDyeing.dyeableArmor()) {
            event.register(dyedCloth, item);
        }
    }

    private static ItemColor constant(int argb) {
        return (stack, tintIndex) -> tintIndex == 0 ? argb : -1;
    }

    private static ItemColor dyedOverlay() {
        return (stack, tintIndex) -> tintIndex == 1 ? DyedItemColor.getOrDefault(stack, UNDYED_HIDDEN) : -1;
    }

    private static ItemColor trimmed(ItemColor base, int trimLayer) {
        return (stack, tintIndex) ->
                tintIndex == trimLayer ? ArmorTrimColors.of(stack) : base.getColor(stack, tintIndex);
    }

    private static ItemColor dyed(int fallbackArgb) {
        return (stack, tintIndex) -> tintIndex == 0 ? DyedItemColor.getOrDefault(stack, fallbackArgb) : -1;
    }
}
