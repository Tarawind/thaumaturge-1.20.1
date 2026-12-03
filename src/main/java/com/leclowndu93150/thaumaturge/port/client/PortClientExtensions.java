package com.leclowndu93150.thaumaturge.port.client;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge lets mods hand item and block client extensions to a registry event. 1.20.1 asks each {@link Item} and
 * {@link Block} for them through {@code initializeClient}, so the association is kept here and the mixins hand it back.
 */
public final class PortClientExtensions {
    private static final Map<Item, IClientItemExtensions> ITEMS = new IdentityHashMap<>();
    private static final Map<Block, IClientBlockExtensions> BLOCKS = new IdentityHashMap<>();

    private PortClientExtensions() {}

    @SafeVarargs
    public static void item(IClientItemExtensions extensions, Item... items) {
        for (Item item : items) {
            ITEMS.put(item, extensions);
        }
    }

    public static void block(IClientBlockExtensions extensions, Block... blocks) {
        for (Block block : blocks) {
            BLOCKS.put(block, extensions);
        }
    }

    public static @Nullable IClientItemExtensions item(Item item) {
        return ITEMS.get(item);
    }

    public static @Nullable IClientBlockExtensions block(Block block) {
        return BLOCKS.get(block);
    }
}
