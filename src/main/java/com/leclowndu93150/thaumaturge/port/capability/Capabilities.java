package com.leclowndu93150.thaumaturge.port.capability;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;

public final class Capabilities {

    private static ResourceLocation id(String path) {
        return new ResourceLocation("thaumaturge", "port_" + path);
    }

    public static final class ItemHandler {
        public static final BlockCapability<IItemHandler, Direction> BLOCK =
                BlockCapability.createSided(id("item_handler_block"), IItemHandler.class);
        public static final BlockCapability<IItemHandler, Void> ENTITY =
                BlockCapability.create(id("item_handler_entity"), IItemHandler.class);
        public static final ItemCapability<IItemHandler, Void> ITEM =
                ItemCapability.createVoid(id("item_handler_item"), IItemHandler.class);

        private ItemHandler() {
        }
    }

    public static final class FluidHandler {
        public static final BlockCapability<IFluidHandler, Direction> BLOCK =
                BlockCapability.createSided(id("fluid_handler_block"), IFluidHandler.class);
        public static final ItemCapability<IFluidHandler, Void> ITEM =
                ItemCapability.createVoid(id("fluid_handler_item"), IFluidHandler.class);

        private FluidHandler() {
        }
    }

    public static final class EnergyStorage {
        public static final BlockCapability<IEnergyStorage, Direction> BLOCK =
                BlockCapability.createSided(id("energy_storage_block"), IEnergyStorage.class);
        public static final ItemCapability<IEnergyStorage, Void> ITEM =
                ItemCapability.createVoid(id("energy_storage_item"), IEnergyStorage.class);

        private EnergyStorage() {
        }
    }

    private Capabilities() {
    }
}
