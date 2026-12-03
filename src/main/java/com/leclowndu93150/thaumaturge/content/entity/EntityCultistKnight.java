package com.leclowndu93150.thaumaturge.content.entity;

import net.minecraft.world.entity.EquipmentSlot;
import com.leclowndu93150.thaumaturge.registry.TTLootTables;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.LootTable;

public class EntityCultistKnight extends EntityCultist {

    private static final float ENCHANT_CHANCE = 0.25F;

    public EntityCultistKnight(EntityType<? extends EntityCultistKnight> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createCultistAttributes().add(Attributes.MAX_HEALTH, 30.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, false));
        this.addIdleGoals();
        this.addTargetGoals();
    }

    @Override
    protected ResourceKey<LootTable> equipmentTable() {
        return TTLootTables.EQUIPMENT_CULTIST_KNIGHT;
    }

    @Override
    protected void populateDefaultEquipmentEnchantments(RandomSource random, DifficultyInstance difficulty) {
        float f = difficulty.getSpecialMultiplier();
        ItemStack weapon = this.getMainHandItem();
        if (!weapon.isEmpty() && random.nextFloat() < ENCHANT_CHANCE * f) {
            // 1.20.1 has no enchantment providers, so this is Mob#enchantSpawnedWeapon's own roll: the level is
            // 5 + f * (0..17) and the enchanted stack is put back into the slot.
            this.setItemSlot(EquipmentSlot.MAINHAND, EnchantmentHelper.enchantItem(
                    random, weapon, (int) (5.0F + f * random.nextInt(18)), false));
        }
    }
}
