package com.leclowndu93150.thaumaturge.port.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

/**
 * 1.20.1 stand-in for the 1.20.2+ capability lookups. The mod registers its own capabilities on
 * this port's event; everything else is asked of the object itself, which is how Forge does it.
 */
public final class PortCapabilities {

    private PortCapabilities() {
    }

    public static <T, C> T get(Level level, BlockCapability<T, C> capability, BlockPos pos, C context) {
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = level.getBlockEntity(pos);
        @SuppressWarnings("unchecked")
        IBlockCapabilityProvider<T, C> blockProvider = (IBlockCapabilityProvider<T, C>)
                RegisterCapabilitiesEvent.blockProviders(capability.id).get(state.getBlock());
        if (blockProvider != null) {
            return blockProvider.getCapability(level, pos, state, blockEntity, context);
        }
        if (blockEntity == null) {
            return null;
        }
        T registered = of(blockEntity, capability, context);
        if (registered != null) {
            return registered;
        }
        if (capability.type.isInstance(blockEntity)) {
            return capability.type.cast(blockEntity);
        }
        return forgeBlock(blockEntity, capability, context);
    }

    public static <T> T get(Level level, BlockCapability<T, ?> capability, BlockPos pos) {
        return get(level, capability, pos, null);
    }

    @SuppressWarnings("unchecked")
    public static <T, C> T of(BlockEntity blockEntity, BlockCapability<T, C> capability, C context) {
        ICapabilityProvider<BlockEntity, C, T> provider = (ICapabilityProvider<BlockEntity, C, T>)
                RegisterCapabilitiesEvent.blockEntityProviders(capability.id).get(blockEntity.getType());
        return provider == null ? null : provider.getCapability(blockEntity, context);
    }

    @SuppressWarnings("unchecked")
    public static <T, C> T get(ItemStack stack, ItemCapability<T, C> capability) {
        ICapabilityProvider<ItemStack, C, T> provider = (ICapabilityProvider<ItemStack, C, T>)
                RegisterCapabilitiesEvent.itemProviders(capability.id).get(stack.getItem());
        if (provider != null) {
            T value = provider.getCapability(stack, null);
            if (value != null) {
                return value;
            }
        }
        if (capability == Capabilities.ItemHandler.ITEM) {
            return (T) stack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        }
        if (capability == Capabilities.FluidHandler.ITEM) {
            return (T) stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElse(null);
        }
        if (capability == Capabilities.EnergyStorage.ITEM) {
            return (T) stack.getCapability(ForgeCapabilities.ENERGY).orElse(null);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static <T, C> T get(Entity entity, BlockCapability<T, C> capability, C context) {
        ICapabilityProvider<Entity, C, T> provider = (ICapabilityProvider<Entity, C, T>)
                RegisterCapabilitiesEvent.entityProviders(capability.id).get(entity.getType());
        if (provider != null) {
            T value = provider.getCapability(entity, context);
            if (value != null) {
                return value;
            }
        }
        if (capability == Capabilities.ItemHandler.ENTITY) {
            return (T) entity.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        }
        return null;
    }

    public static <T> T get(Entity entity, BlockCapability<T, ?> capability) {
        return get(entity, capability, null);
    }

    /** The Forge handler behind each of the generic capabilities, held by a block entity. */
    @SuppressWarnings("unchecked")
    private static <T, C> T forgeBlock(BlockEntity blockEntity, BlockCapability<T, C> capability, C context) {
        Direction side = context instanceof Direction direction ? direction : null;
        if (capability == Capabilities.ItemHandler.BLOCK) {
            return (T) blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElse(null);
        }
        if (capability == Capabilities.FluidHandler.BLOCK) {
            return (T) blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER, side).orElse(null);
        }
        if (capability == Capabilities.EnergyStorage.BLOCK) {
            return (T) blockEntity.getCapability(ForgeCapabilities.ENERGY, side).orElse(null);
        }
        return null;
    }
}
