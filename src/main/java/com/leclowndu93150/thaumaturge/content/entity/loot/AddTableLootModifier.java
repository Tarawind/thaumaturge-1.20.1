package com.leclowndu93150.thaumaturge.content.entity.loot;

import com.leclowndu93150.thaumaturge.port.PortLootTables;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

/** Global loot modifier that appends a whole loot table to the drops of matching chests. */
public final class AddTableLootModifier extends LootModifier {
    public static final Codec<AddTableLootModifier> CODEC = RecordCodecBuilder.create(instance -> codecStart(instance)
            .and(ResourceKey.codec(PortLootTables.REGISTRY).fieldOf("table").forGetter(modifier -> modifier.table))
            .apply(instance, AddTableLootModifier::new));

    private final ResourceKey<LootTable> table;

    public AddTableLootModifier(LootItemCondition[] conditions, ResourceKey<LootTable> table) {
        super(conditions);
        this.table = table;
    }

    public ResourceKey<LootTable> table() {
        return table;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        MinecraftServer server = context.getLevel().getServer();
        if (server == null) {
            return generatedLoot;
        }
        LootTable lootTable = server.getLootData().getLootTable(table.location());
        if (lootTable != LootTable.EMPTY) {
            // Read the appended table raw. getRandomItems runs Forge's global loot hook again, and the hook still sees
            // the parent chest's queried-table id, so this same modifier matches its own appended table forever
            // (StackOverflowError when a chest or mob is looted). The appended table is already a Thaumaturge loot
            // table; applying the global chest modifiers to it a second time is not wanted.
            lootTable.getRandomItemsRaw(context, generatedLoot::add);
        }
        return generatedLoot;
    }

}
