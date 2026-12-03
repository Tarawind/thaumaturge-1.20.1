package com.leclowndu93150.thaumaturge.data.loot;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.entity.loot.RandomChanceByDifficultyCondition;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.leclowndu93150.thaumaturge.registry.TTLootTables;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public final class TTEquipmentLootSubProvider implements LootTableSubProvider {
    private static final float CLERIC_BOOTS_CHANCE = 0.1F;
    private static final float CLERIC_BOOTS_CHANCE_HARD = 0.3F;
    private static final float KNIGHT_SPECIAL_CHANCE = 0.01F;
    private static final float KNIGHT_SPECIAL_CHANCE_HARD = 0.05F;
    private static final int KNIGHT_VOID_WEIGHT = 1;
    private static final int KNIGHT_THAUMIUM_BARE_WEIGHT = 2;
    private static final int KNIGHT_THAUMIUM_HELMED_WEIGHT = 2;
    private static final float ZOMBIE_GEAR_CHANCE = 0.6F;
    private static final float ZOMBIE_GEAR_CHANCE_HARD = 0.9F;

    /**
     * 1.20.1 has no inline nested tables, so the knight kits are written as their own loot tables and referenced by
     * id from the equipment tables.
     */
    private static final ResourceLocation KIT_KNIGHT_IRON = TTIds.rl("equipment/knight_kit_iron");
    private static final ResourceLocation KIT_KNIGHT_VOID = TTIds.rl("equipment/knight_kit_void");
    private static final ResourceLocation KIT_KNIGHT_THAUMIUM = TTIds.rl("equipment/knight_kit_thaumium");
    private static final ResourceLocation KIT_KNIGHT_SPECIAL = TTIds.rl("equipment/knight_kit_special");
    private static final ResourceLocation KNIGHT_ARMS = TTIds.rl("equipment/knight_arms");

    public TTEquipmentLootSubProvider(HolderLookup.Provider registries) {}

    @Override
    public void generate(BiConsumer<ResourceLocation, LootTable.Builder> output) {
        output.accept(KIT_KNIGHT_VOID, kit(TTItems.VOID_SWORD.get(), TTItems.CRIMSON_ROBE_HELM.get()));
        output.accept(KIT_KNIGHT_THAUMIUM, kit(TTItems.THAUMIUM_SWORD.get(), TTItems.CRIMSON_PLATE_HELM.get()));
        output.accept(KIT_KNIGHT_IRON, kit(Items.IRON_SWORD, TTItems.CRIMSON_PLATE_HELM.get()));
        output.accept(
                KIT_KNIGHT_SPECIAL,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(ConstantValue.exactly(1.0F))
                                .add(reference(KIT_KNIGHT_VOID).setWeight(KNIGHT_VOID_WEIGHT))
                                .add(LootItem.lootTableItem(TTItems.THAUMIUM_SWORD.get())
                                        .setWeight(KNIGHT_THAUMIUM_BARE_WEIGHT))
                                .add(reference(KIT_KNIGHT_THAUMIUM)
                                        .setWeight(KNIGHT_THAUMIUM_HELMED_WEIGHT))));
        output.accept(KNIGHT_ARMS, knightArmsTable());

        output.accept(
                TTLootTables.EQUIPMENT_CULTIST_CLERIC.location(),
                withEach(
                                LootTable.lootTable(),
                                TTItems.CRIMSON_ROBE_HELM.get(),
                                TTItems.CRIMSON_ROBE_CHEST.get(),
                                TTItems.CRIMSON_ROBE_LEGS.get())
                        .withPool(chance(
                                TTItems.CRIMSON_BOOTS.get(), hardOr(CLERIC_BOOTS_CHANCE_HARD, CLERIC_BOOTS_CHANCE))));
        output.accept(
                TTLootTables.EQUIPMENT_CULTIST_KNIGHT.location(),
                withEach(
                        LootTable.lootTable().withPool(single(reference(KNIGHT_ARMS))),
                        TTItems.CRIMSON_PLATE_CHEST.get(),
                        TTItems.CRIMSON_PLATE_LEGS.get(),
                        TTItems.CRIMSON_BOOTS.get()));
        output.accept(
                TTLootTables.EQUIPMENT_CULTIST_LEADER.location(),
                withEach(
                                LootTable.lootTable(),
                                TTItems.CRIMSON_PRAETOR_HELM.get(),
                                TTItems.CRIMSON_PRAETOR_CHEST.get(),
                                TTItems.CRIMSON_PRAETOR_LEGS.get(),
                                TTItems.CRIMSON_BOOTS.get())
                        .withPool(single(AlternativesEntry.alternatives(
                                LootItem.lootTableItem(TTItems.VOID_SWORD.get())
                                        .when(RandomChanceByDifficultyCondition.randomChance(
                                                Map.of(Difficulty.EASY, 1.0F), 0.0F)),
                                LootItem.lootTableItem(TTItems.CRIMSON_BLADE.get())))));
        output.accept(
                TTLootTables.EQUIPMENT_CULTIST_RANGER.location(),
                withEach(
                                LootTable.lootTable(),
                                TTItems.CRIMSON_RANGER_HELM.get(),
                                TTItems.CRIMSON_RANGER_CHEST.get(),
                                TTItems.CRIMSON_RANGER_LEGS.get(),
                                TTItems.THAUMIUM_AXE.get())
                        .withPool(chance(
                                TTItems.CRIMSON_BOOTS.get(), hardOr(CLERIC_BOOTS_CHANCE_HARD, CLERIC_BOOTS_CHANCE))));
        output.accept(
                TTLootTables.EQUIPMENT_CULTIST_RANGER_CAPTAIN.location(),
                withEach(
                        LootTable.lootTable(),
                        TTItems.CRIMSON_CAPTAIN_HELM.get(),
                        TTItems.CRIMSON_CAPTAIN_CHEST.get(),
                        TTItems.CRIMSON_RANGER_LEGS.get(),
                        TTItems.CRIMSON_BOOTS.get(),
                        TTItems.THAUMIUM_AXE.get()));
        LootItemCondition.Builder zombieGear = hardOr(ZOMBIE_GEAR_CHANCE_HARD, ZOMBIE_GEAR_CHANCE);
        output.accept(
                TTLootTables.EQUIPMENT_INHABITED_ZOMBIE.location(),
                withEach(LootTable.lootTable(), TTItems.CRIMSON_PLATE_HELM.get())
                        .withPool(chance(TTItems.CRIMSON_PLATE_CHEST.get(), zombieGear))
                        .withPool(chance(TTItems.CRIMSON_PLATE_LEGS.get(), zombieGear)));
    }

    private static LootTable.Builder knightArmsTable() {
        return LootTable.lootTable()
                .withPool(single(AlternativesEntry.alternatives(
                        reference(KIT_KNIGHT_SPECIAL)
                                .when(RandomChanceByDifficultyCondition.randomChance(
                                        Map.of(Difficulty.HARD, KNIGHT_SPECIAL_CHANCE_HARD),
                                        KNIGHT_SPECIAL_CHANCE)),
                        reference(KIT_KNIGHT_IRON))));
    }

    private static LootTable.Builder kit(ItemLike... items) {
        return withEach(LootTable.lootTable(), items);
    }

    private static LootTable.Builder withEach(LootTable.Builder table, ItemLike... items) {
        for (ItemLike item : items) {
            table.withPool(single(LootItem.lootTableItem(item)));
        }
        return table;
    }

    private static LootPool.Builder chance(ItemLike item, LootItemCondition.Builder condition) {
        return single(LootItem.lootTableItem(item)).when(condition);
    }

    private static LootPool.Builder single(LootPoolEntryContainer.Builder<?> entry) {
        return LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(entry);
    }

    private static LootPoolSingletonContainer.Builder<?> reference(ResourceLocation id) {
        return LootTableReference.lootTableReference(id);
    }

    private static LootItemCondition.Builder hardOr(float hard, float otherwise) {
        return RandomChanceByDifficultyCondition.randomChance(Map.of(Difficulty.HARD, hard), otherwise);
    }
}
