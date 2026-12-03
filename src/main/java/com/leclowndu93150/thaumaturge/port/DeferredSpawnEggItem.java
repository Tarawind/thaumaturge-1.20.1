package com.leclowndu93150.thaumaturge.port;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;

public class DeferredSpawnEggItem extends ForgeSpawnEggItem {

    public DeferredSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor,
            int highlightColor, Item.Properties properties) {
        super(type, backgroundColor, highlightColor, properties);
    }
}
