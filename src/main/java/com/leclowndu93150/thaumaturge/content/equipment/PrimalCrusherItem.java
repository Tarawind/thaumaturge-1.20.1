package com.leclowndu93150.thaumaturge.content.equipment;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class PrimalCrusherItem extends Item {
    private static final int CRUSHER_WARP = 2;

    public PrimalCrusherItem(Properties properties) {
        super(GearWarp.with(properties, CRUSHER_WARP));
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return TTMaterials.TOOL_PRIMAL_VOID.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return TTMaterials.TOOL_PRIMAL_VOID.getRepairIngredient().test(repairCandidate);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide()) {
            VoidGearItem.selfRepairTick(stack, entity);
        }
    }
}
