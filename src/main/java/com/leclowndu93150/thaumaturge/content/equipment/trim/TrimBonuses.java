package com.leclowndu93150.thaumaturge.content.equipment.trim;

import com.leclowndu93150.thaumaturge.api.items.trim.TrimMaterialBonus;
import com.leclowndu93150.thaumaturge.registry.TTDataMaps;
import com.leclowndu93150.thaumaturge.port.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;

public final class TrimBonuses {
    private static final TrimMaterialBonus NONE = new TrimMaterialBonus(0, 0);

    private TrimBonuses() {}

    public static TrimMaterialBonus of(ItemStack stack) {
        ArmorTrim trim = DataComponents.TRIM.get().get(stack);
        if (trim == null) {
            return NONE;
        }
        TrimMaterialBonus bonus = TTDataMaps.TRIM_MATERIAL_BONUS.get(trim.material());
        return bonus == null ? NONE : bonus;
    }
}
