package com.leclowndu93150.thaumaturge.content.equipment;

import net.minecraft.world.level.Level;

import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class FortressArmorItem extends ArmorItem {
    public static final int NO_MASK = -1;

    public FortressArmorItem(ArmorMaterial material, ArmorItem.Type type, Properties properties) {
        super(material, type, properties);
    }

    public static boolean hasGoggles(ItemStack stack) {
        return TTDataComponents.GOGGLES_UPGRADE.get().has(stack);
    }

    public static int mask(ItemStack stack) {
        Integer mask = TTDataComponents.FORTRESS_MASK.get().get(stack);
        return mask == null ? NO_MASK : mask;
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        if (hasGoggles(stack)) {
            tooltip.add(
                    Component.translatable("item.thaumaturge.goggles_revealing").withStyle(ChatFormatting.DARK_PURPLE));
        }
        int mask = mask(stack);
        if (mask != NO_MASK) {
            tooltip.add(Component.translatable("item.thaumaturge.fortress_helm.mask." + mask)
                    .withStyle(ChatFormatting.GOLD));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
