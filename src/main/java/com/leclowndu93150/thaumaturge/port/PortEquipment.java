package com.leclowndu93150.thaumaturge.port;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * 1.21 rolls a mob's starting gear straight from a loot table ({@code Mob#equip(ResourceKey, Map)}). In order, every
 * stack the table yields is offered to {@code resolveSlot}, the chosen stack is trimmed to what the slot can hold and
 * recorded so the next stack goes somewhere else, and the drop chance for a slot is applied only once that slot was
 * actually filled. 1.20.1 has no such helper, so the same loop lives here, written against the 1.21.1 jar.
 */
public final class PortEquipment {

    private PortEquipment() {
    }

    public static void equip(Mob mob, ResourceKey<LootTable> table, Map<EquipmentSlot, Float> dropChances) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return;
        }
        LootTable loot = level.getServer().getLootData().getLootTable(table.location());
        if (loot == LootTable.EMPTY) {
            return;
        }
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, mob)
                .withParameter(LootContextParams.ORIGIN, mob.position())
                // 1.21's equipment set requires only the entity and the origin; 1.20.1's advancement_entity set
                // requires exactly those two, while its entity set would also demand a damage source a spawn has not.
                .create(LootContextParamSets.ADVANCEMENT_ENTITY);
        List<EquipmentSlot> filled = new ArrayList<>();
        for (ItemStack stack : loot.getRandomItems(params, 0L)) {
            EquipmentSlot slot = resolveSlot(mob, stack, filled);
            if (slot == null) {
                continue;
            }
            mob.setItemSlot(slot, slotLimit(slot, stack));
            Float chance = dropChances.get(slot);
            if (chance != null) {
                mob.setDropChance(slot, chance);
            }
            filled.add(slot);
        }
    }

    /**
     * 1.21's {@code EquipmentUser#resolveSlot(stack, filledSlots)}, checked against the 1.21.1 server jar: an empty
     * stack resolves to nothing, otherwise the item's own slot if that slot is still free, otherwise nothing. Vanilla
     * never moves a second item into the other hand, so a table that rolls two swords only outfits the main hand.
     */
    private static EquipmentSlot resolveSlot(Mob mob, ItemStack stack, List<EquipmentSlot> filled) {
        if (stack.isEmpty()) {
            return null;
        }
        EquipmentSlot natural = mob.getEquipmentSlotForItem(stack);
        return filled.contains(natural) ? null : natural;
    }

    /** 1.21's {@code EquipmentSlot#limit}: armour holds a single item, hands hold up to the stack's normal size. */
    private static ItemStack slotLimit(EquipmentSlot slot, ItemStack stack) {
        int limit = slot.getType() == EquipmentSlot.Type.ARMOR ? 1 : stack.getMaxStackSize();
        return stack.getCount() <= limit ? stack : stack.copyWithCount(limit);
    }
}
