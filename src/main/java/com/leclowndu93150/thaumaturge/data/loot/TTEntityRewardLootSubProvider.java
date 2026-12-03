package com.leclowndu93150.thaumaturge.data.loot;

import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTLootTables;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithLootingCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class TTEntityRewardLootSubProvider implements LootTableSubProvider {
    private static final float CHAMPION_RARE_PER_LEVEL = 1.0F / 9.0F;
    private static final float CHAMPION_UNCOMMON_CHANCE = 4.0F / 9.0F;
    // 1.21 used a per-level lookup table (5/9, 5/8, 5/7, 5/6); 1.20.1 only offers a linear boost, so the average
    // step over four Looting levels stands in for it.
    private static final float CHAMPION_UNCOMMON_PER_LEVEL = 0.1F;

    public TTEntityRewardLootSubProvider(HolderLookup.Provider registries) {}

    @Override
    public void generate(BiConsumer<ResourceLocation, LootTable.Builder> output) {
        output.accept(TTLootTables.CHAMPION_BAG.location(), championBag());
    }

    private LootTable.Builder championBag() {
        LootItemCondition.Builder rare =
                LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(0.0F, CHAMPION_RARE_PER_LEVEL);
        LootItemCondition.Builder uncommon = LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(
                CHAMPION_UNCOMMON_CHANCE, CHAMPION_UNCOMMON_PER_LEVEL);
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(AlternativesEntry.alternatives(
                                LootItem.lootTableItem(TTItems.LOOT_BAG_RARE.get())
                                        .when(rare),
                                LootItem.lootTableItem(TTItems.LOOT_BAG_UNCOMMON.get())
                                        .when(uncommon),
                                LootItem.lootTableItem(TTItems.LOOT_BAG_COMMON.get()))));
    }
}
