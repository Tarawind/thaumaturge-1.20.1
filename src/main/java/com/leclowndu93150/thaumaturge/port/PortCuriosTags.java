package com.leclowndu93150.thaumaturge.port;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Curios 5.14 (1.20.1) has no {@code CuriosTags} class; the slot item tags exist only as datapack entries, so the port
 * builds the keys itself. Names match the slot identifiers Curios registers.
 */
public final class PortCuriosTags {

    public static final TagKey<Item> HEAD = tag("head");
    public static final TagKey<Item> NECKLACE = tag("necklace");
    public static final TagKey<Item> RING = tag("ring");
    public static final TagKey<Item> BELT = tag("belt");
    public static final TagKey<Item> CHARM = tag("charm");
    public static final TagKey<Item> BACK = tag("back");
    public static final TagKey<Item> BODY = tag("body");
    public static final TagKey<Item> HANDS = tag("hands");
    public static final TagKey<Item> FEET = tag("feet");
    public static final TagKey<Item> CURIO = tag("curio");

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, new ResourceLocation("curios", name));
    }

    private PortCuriosTags() {}
}
