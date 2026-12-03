package com.leclowndu93150.thaumaturge.port.capability;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.Event;

public class RegisterCapabilitiesEvent extends Event {

    static final Map<ResourceLocation, Map<BlockEntityType<?>, ICapabilityProvider<?, ?, ?>>> BLOCK_ENTITIES =
            new HashMap<>();
    static final Map<ResourceLocation, Map<Block, IBlockCapabilityProvider<?, ?>>> BLOCKS = new HashMap<>();
    static final Map<ResourceLocation, Map<Item, ICapabilityProvider<?, ?, ?>>> ITEMS = new HashMap<>();
    static final Map<ResourceLocation, Map<EntityType<?>, ICapabilityProvider<?, ?, ?>>> ENTITIES = new HashMap<>();

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T, C, BE extends BlockEntity> void registerBlockEntity(
            BlockCapability<T, C> capability, BlockEntityType<BE> type,
            ICapabilityProvider<? super BE, C, T> provider) {
        ((Map) BLOCK_ENTITIES.computeIfAbsent(capability.id, k -> new HashMap<>())).put(type, provider);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T, C> void registerBlock(BlockCapability<T, C> capability, IBlockCapabilityProvider<T, C> provider,
            Block... blocks) {
        Map<Block, IBlockCapabilityProvider<?, ?>> map =
                BLOCKS.computeIfAbsent(capability.id, k -> new HashMap<>());
        for (Block block : blocks) {
            map.put(block, provider);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T, C> void registerItem(ItemCapability<T, C> capability, ICapabilityProvider<ItemStack, C, T> provider,
            Item... items) {
        Map<Item, ICapabilityProvider<?, ?, ?>> map =
                ((Map) ITEMS.computeIfAbsent(capability.id, k -> new HashMap<>()));
        for (Item item : items) {
            map.put(item, provider);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T, C> void registerEntity(BlockCapability<T, C> capability, EntityType<?> type,
            ICapabilityProvider<Entity, C, T> provider) {
        ((Map) ENTITIES.computeIfAbsent(capability.id, k -> new HashMap<>())).put(type, provider);
    }

    public static Map<BlockEntityType<?>, ICapabilityProvider<?, ?, ?>> blockEntityProviders(ResourceLocation id) {
        return BLOCK_ENTITIES.getOrDefault(id, Map.of());
    }

    public static Map<Block, IBlockCapabilityProvider<?, ?>> blockProviders(ResourceLocation id) {
        return BLOCKS.getOrDefault(id, Map.of());
    }

    public static Map<Item, ICapabilityProvider<?, ?, ?>> itemProviders(ResourceLocation id) {
        return ITEMS.getOrDefault(id, Map.of());
    }

    public static Map<EntityType<?>, ICapabilityProvider<?, ?, ?>> entityProviders(ResourceLocation id) {
        return ENTITIES.getOrDefault(id, Map.of());
    }
}
