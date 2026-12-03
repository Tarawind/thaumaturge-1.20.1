package com.leclowndu93150.thaumaturge.port.registry;

import com.leclowndu93150.thaumaturge.port.PortItemDefaults;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

public final class ItemDeferredRegister {

    private final String modid;
    private final DeferredRegister<Item> delegate;

    private ItemDeferredRegister(String modid) {
        this.modid = modid;
        this.delegate = DeferredRegister.create(Registries.ITEM, modid);
    }

    public static ItemDeferredRegister create(String modid) {
        return new ItemDeferredRegister(modid);
    }

    public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func,
            Item.Properties properties) {
        delegate.register(name, () -> {
            I item = func.apply(properties);
            PortItemDefaults.bind(item, properties);
            return item;
        });
        return new DeferredItem<>(new ResourceLocation(modid, name));
    }

    public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func) {
        return registerItem(name, func, new Item.Properties());
    }

    /**
     * For items the loader cannot build from properties (vanilla trim templates). Defaults declared through
     * {@link PortItemDefaults} on a properties object are only bound by the {@code Function<Item.Properties, ?>}
     * overloads, because this path never sees the properties the item uses.
     */
    public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> supplier) {
        delegate.register(name, supplier);
        return new DeferredItem<>(new ResourceLocation(modid, name));
    }

    public DeferredItem<Item> registerSimpleItem(String name) {
        return registerSimpleItem(name, new Item.Properties());
    }

    /** Same properties caveat as {@link #register(String, Supplier)}: no {@link PortItemDefaults} binding here. */
    public <I extends Item> DeferredItem<I> registerItem(String name, Supplier<? extends I> supplier) {
        delegate.register(name, () -> {
            return supplier.get();
        });
        return new DeferredItem<>(new ResourceLocation(modid, name));
    }

    public DeferredItem<Item> registerSimpleItem(String name, Item.Properties properties) {
        return registerItem(name, Item::new, properties);
    }

    public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredBlock<? extends Block> block,
            Item.Properties properties) {
        return registerItem(block.getId().getPath(), p -> new BlockItem(block.get(), p), properties);
    }

    public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredBlock<? extends Block> block) {
        return registerSimpleBlockItem(block, new Item.Properties());
    }

    public java.util.Collection<net.minecraftforge.registries.RegistryObject<Item>> getEntries() {
        return delegate.getEntries();
    }

    public void register(IEventBus bus) {
        delegate.register(bus);
    }
}
