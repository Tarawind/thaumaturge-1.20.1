package com.leclowndu93150.thaumaturge.port.registry;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class BlockDeferredRegister {

    private final String modid;
    private final DeferredRegister<Block> delegate;

    private BlockDeferredRegister(String modid) {
        this.modid = modid;
        this.delegate = DeferredRegister.create(Registries.BLOCK, modid);
    }

    public static BlockDeferredRegister create(String modid) {
        return new BlockDeferredRegister(modid);
    }

    public <B extends Block> DeferredBlock<B> registerBlock(String name,
            Function<BlockBehaviour.Properties, ? extends B> func, BlockBehaviour.Properties properties) {
        delegate.register(name, () -> func.apply(properties));
        return new DeferredBlock<>(new ResourceLocation(modid, name));
    }

    public <B extends Block> DeferredBlock<B> registerBlock(String name,
            Function<BlockBehaviour.Properties, ? extends B> func) {
        return registerBlock(name, func, BlockBehaviour.Properties.of());
    }

    public <B extends Block> DeferredBlock<B> registerBlock(String name, Supplier<? extends B> supplier) {
        delegate.register(name, supplier);
        return new DeferredBlock<>(new ResourceLocation(modid, name));
    }

    public DeferredBlock<Block> registerSimpleBlock(String name, BlockBehaviour.Properties properties) {
        return registerBlock(name, Block::new, properties);
    }

    public void register(IEventBus bus) {
        delegate.register(bus);
    }

    public java.util.Collection<RegistryObject<Block>> getEntries() {
        return delegate.getEntries();
    }
}
