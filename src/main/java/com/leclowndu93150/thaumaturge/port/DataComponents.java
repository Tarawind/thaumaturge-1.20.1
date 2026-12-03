package com.leclowndu93150.thaumaturge.port;

import com.leclowndu93150.thaumaturge.port.component.CustomData;
import com.leclowndu93150.thaumaturge.port.component.ItemAttributeModifiers;
import com.leclowndu93150.thaumaturge.port.component.PotionContents;
import com.leclowndu93150.thaumaturge.port.component.Tool;
import com.leclowndu93150.thaumaturge.port.component.WrittenBookContent;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.armortrim.ArmorTrim;
import com.leclowndu93150.thaumaturge.port.mc.world.item.enchantment.ItemEnchantments;

public final class DataComponents {

    private DataComponents() {
    }

    public static final DataComponentType<Component> CUSTOM_NAME =
            new DataComponentType<>("custom_name", ExtraCodecs.COMPONENT);

    public static final DataComponentType<Integer> DAMAGE =
            new DataComponentType<>("damage", Codec.INT);

    public static final DataComponentType<Rarity> RARITY =
            new DataComponentType<>("rarity", Codec.STRING.xmap(
                    name -> Rarity.valueOf(name.toUpperCase(java.util.Locale.ROOT)),
                    rarity -> rarity.name().toLowerCase(java.util.Locale.ROOT)));

    public static final DataComponentType<ArmorTrim> TRIM =
            new DataComponentType<>("trim", ArmorTrim.CODEC);

    public static final DataComponentType<ItemAttributeModifiers> ATTRIBUTE_MODIFIERS =
            new DataComponentType<>("attribute_modifiers", ItemAttributeModifiers.CODEC);

    public static final DataComponentType<ItemEnchantments> STORED_ENCHANTMENTS =
            new DataComponentType<>("stored_enchantments", ItemEnchantments.CODEC);

    public static final DataComponentType<FoodProperties> FOOD =
            new DataComponentType<>("food", com.leclowndu93150.thaumaturge.port.component.FoodCodec.CODEC);

    public static final DataComponentType<Boolean> ENCHANTMENT_GLINT_OVERRIDE =
            new DataComponentType<>("enchantment_glint_override", Codec.BOOL);

    public static final DataComponentType<CustomData> BLOCK_ENTITY_DATA =
            new DataComponentType<>("block_entity_data", CustomData.CODEC);

    public static final DataComponentType<PotionContents> POTION_CONTENTS =
            new DataComponentType<>("potion_contents", PotionContents.CODEC);

    public static final DataComponentType<Tool> TOOL =
            new DataComponentType<>("tool", Tool.CODEC);

    public static final DataComponentType<WrittenBookContent> WRITTEN_BOOK_CONTENT =
            new DataComponentType<>("written_book_content", WrittenBookContent.CODEC);
}
