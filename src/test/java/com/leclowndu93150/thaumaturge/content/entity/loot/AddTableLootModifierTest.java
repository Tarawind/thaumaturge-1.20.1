package com.leclowndu93150.thaumaturge.content.entity.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.leclowndu93150.thaumaturge.port.PortLootTables;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.junit.jupiter.api.Test;

class AddTableLootModifierTest {

    @Test
    void appendedTableIsReadRawInsteadOfThroughTheGlobalHook() {
        LootContext context = mock(LootContext.class);
        ServerLevel level = mock(ServerLevel.class);
        MinecraftServer server = mock(MinecraftServer.class);
        LootDataManager lootData = mock(LootDataManager.class);
        LootTable appended = mock(LootTable.class);
        ResourceKey<LootTable> key = ResourceKey.create(
                PortLootTables.REGISTRY, ResourceLocation.fromNamespaceAndPath("thaumaturge", "test_appended"));

        when(context.getLevel()).thenReturn(level);
        when(level.getServer()).thenReturn(server);
        when(server.getLootData()).thenReturn(lootData);
        when(lootData.getLootTable(key.location())).thenReturn(appended);
        doAnswer(invocation -> {
                    Consumer<ItemStack> sink = invocation.getArgument(1);
                    sink.accept(ItemStack.EMPTY);
                    return null;
                })
                .when(appended)
                .getRandomItemsRaw(eq(context), any());

        AddTableLootModifier modifier = new AddTableLootModifier(new LootItemCondition[0], key);
        ObjectArrayList<ItemStack> loot = modifier.doApply(new ObjectArrayList<>(), context);

        assertEquals(1, loot.size());
        verify(appended).getRandomItemsRaw(eq(context), any());
    }
}
