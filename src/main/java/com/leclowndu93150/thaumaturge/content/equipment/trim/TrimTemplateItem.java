package com.leclowndu93150.thaumaturge.content.equipment.trim;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.armortrim.TrimPattern;

/**
 * The trim templates use a non-default rarity. 1.21 sets it through a default-components event, but 1.20.1 has no
 * components and {@link SmithingTemplateItem} fixes its own properties, so the rarity is carried by this subclass.
 * The icon lists copy vanilla's trim-template ones; building a template item just to read them would leave an
 * unregistered item behind in the registry.
 */
public final class TrimTemplateItem extends SmithingTemplateItem {

    private static final ChatFormatting TITLE_FORMAT = ChatFormatting.GRAY;
    private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.BLUE;

    private static final List<ResourceLocation> BASE_SLOT_ICONS = List.of(
            icon("empty_armor_slot_helmet"),
            icon("empty_armor_slot_chestplate"),
            icon("empty_armor_slot_leggings"),
            icon("empty_armor_slot_boots"));

    private static final List<ResourceLocation> MATERIAL_SLOT_ICONS = List.of(
            icon("empty_slot_ingot"),
            icon("empty_slot_redstone_dust"),
            icon("empty_slot_lapis_lazuli"),
            icon("empty_slot_quartz"),
            icon("empty_slot_diamond"),
            icon("empty_slot_emerald"),
            icon("empty_slot_amethyst_shard"));

    private final Rarity rarity;

    private TrimTemplateItem(Rarity rarity, ResourceLocation patternId) {
        super(
                description("smithing_template.armor_trim.applies_to"),
                description("smithing_template.armor_trim.ingredients"),
                Component.translatable(Util.makeDescriptionId("trim_pattern", patternId)).withStyle(TITLE_FORMAT),
                description("smithing_template.armor_trim.base_slot_description"),
                description("smithing_template.armor_trim.additions_slot_description"),
                BASE_SLOT_ICONS,
                MATERIAL_SLOT_ICONS);
        this.rarity = rarity;
    }

    public static TrimTemplateItem of(ResourceKey<TrimPattern> pattern, Rarity rarity) {
        return new TrimTemplateItem(rarity, pattern.location());
    }

    private static ResourceLocation icon(String path) {
        return new ResourceLocation("item", path);
    }

    private static Component description(String path) {
        return Component.translatable(Util.makeDescriptionId("item", new ResourceLocation(path)))
                .withStyle(DESCRIPTION_FORMAT);
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return this.rarity;
    }
}
