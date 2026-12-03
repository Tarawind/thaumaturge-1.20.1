package com.leclowndu93150.thaumaturge.content.equipment;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.PortArmorMaterial;
import com.leclowndu93150.thaumaturge.registry.TTItemTags;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import com.leclowndu93150.thaumaturge.port.SimpleTier;
import net.minecraftforge.common.Tags;

public final class TTMaterials {
    // 1.20.1 tiers say which tag a tool needs; the 1.21 "incorrect for netherite" tags have no
    // counterpart, so every tier here is diamond level, which is what the netherite ones mine too.
    public static final Tier TOOL_THAUMIUM = new SimpleTier(
            BlockTags.NEEDS_DIAMOND_TOOL, 500, 7.0F, 2.5F, 22, () -> Ingredient.of(TTItemTags.INGOTS_THAUMIUM));
    public static final Tier TOOL_VOID = new SimpleTier(
            BlockTags.NEEDS_DIAMOND_TOOL,
            150,
            8.0F,
            3.0F,
            10,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL));
    public static final Tier TOOL_ELEMENTAL = new SimpleTier(
            BlockTags.NEEDS_DIAMOND_TOOL,
            1500,
            9.0F,
            3.0F,
            18,
            () -> Ingredient.of(TTItemTags.INGOTS_THAUMIUM));
    public static final Tier TOOL_PRIMAL_VOID = new SimpleTier(
            BlockTags.NEEDS_DIAMOND_TOOL,
            500,
            8.0F,
            4.0F,
            20,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL));
    public static final Tier TOOL_CRIMSON_VOID = new SimpleTier(
            BlockTags.NEEDS_DIAMOND_TOOL,
            200,
            8.0F,
            3.5F,
            20,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL));

    /** Base durability, expanded per slot by {@link #durability(int)} for the 1.20.1 material. */
    public static final int DURABILITY_THAUMIUM = 25;
    public static final int DURABILITY_ROBES = 25;
    public static final int DURABILITY_TRAVELLER = 25;
    public static final int DURABILITY_VOID = 10;
    public static final int DURABILITY_VOID_ROBE = 18;
    public static final int DURABILITY_FORTRESS = 40;
    public static final int DURABILITY_CULTIST_PLATE = 18;
    public static final int DURABILITY_CULTIST_RANGER = 18;
    public static final int DURABILITY_CULTIST_CAPTAIN = 18;
    public static final int DURABILITY_CULTIST_ROBE = 17;
    public static final int DURABILITY_CULTIST_BOOTS = 15;
    public static final int DURABILITY_CULTIST_LEADER = 30;

    /** 1.21 gives these two single-item materials a flat durability rather than a scaled base. */
    public static final int GOGGLES_DURABILITY = 350;
    public static final int TRAVELLER_BOOTS_DURABILITY = 350;

    public static final ArmorMaterial ARMOR_THAUMIUM = make(
            "thaumium",
            durability(DURABILITY_THAUMIUM),
            defense(2, 5, 6, 2),
            25,
            SoundEvents.ARMOR_EQUIP_IRON,
            1.0F,
            0.0F,
            () -> Ingredient.of(TTItemTags.INGOTS_THAUMIUM));
    public static final ArmorMaterial ARMOR_GOGGLES = make(
            "goggles_revealing",
            Map.of(ArmorItem.Type.HELMET, GOGGLES_DURABILITY),
            defense(0, 0, 0, 0),
            25,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            () -> Ingredient.EMPTY);
    public static final ArmorMaterial ARMOR_ROBES = make(
            "robes",
            durability(DURABILITY_ROBES),
            defense(1, 2, 3, 1),
            25,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            1.0F,
            0.0F,
            () -> Ingredient.of(ItemTags.WOOL));
    public static final ArmorMaterial ARMOR_TRAVELLER = make(
            "traveller",
            Map.of(ArmorItem.Type.BOOTS, TRAVELLER_BOOTS_DURABILITY),
            defense(1, 2, 3, 1),
            25,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            1.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.LEATHER));
    public static final ArmorMaterial ARMOR_VOID = make(
            "void",
            durability(DURABILITY_VOID),
            defense(3, 6, 8, 3),
            10,
            SoundEvents.ARMOR_EQUIP_CHAIN,
            1.0F,
            0.0F,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL));
    public static final ArmorMaterial ARMOR_VOID_ROBE = make(
            "void_robe",
            durability(DURABILITY_VOID_ROBE),
            defense(4, 7, 9, 4),
            10,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            2.0F,
            0.0F,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL));
    public static final ArmorMaterial ARMOR_FORTRESS = make(
            "fortress",
            durability(DURABILITY_FORTRESS),
            defense(3, 6, 7, 3),
            25,
            SoundEvents.ARMOR_EQUIP_IRON,
            3.0F,
            0.0F,
            () -> Ingredient.of(TTItemTags.INGOTS_THAUMIUM));
    public static final ArmorMaterial ARMOR_CULTIST_PLATE = make(
            "cultist_plate",
            durability(DURABILITY_CULTIST_PLATE),
            defense(2, 5, 6, 2),
            13,
            SoundEvents.ARMOR_EQUIP_IRON,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON));
    public static final ArmorMaterial ARMOR_CULTIST_ROBE = make(
            "cultist_robe",
            durability(DURABILITY_CULTIST_ROBE),
            defense(2, 4, 5, 2),
            13,
            SoundEvents.ARMOR_EQUIP_CHAIN,
            0.0F,
            0.0F,
            () -> Ingredient.of(ItemTags.WOOL));
    public static final ArmorMaterial ARMOR_CULTIST_BOOTS = make(
            "cultist_boots",
            durability(DURABILITY_CULTIST_BOOTS),
            defense(2, 5, 6, 2),
            9,
            SoundEvents.ARMOR_EQUIP_IRON,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON));
    public static final ArmorMaterial ARMOR_CULTIST_RANGER = make(
            "cultist_ranger",
            durability(DURABILITY_CULTIST_RANGER),
            defense(2, 5, 6, 2),
            13,
            SoundEvents.ARMOR_EQUIP_CHAIN,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON));
    public static final ArmorMaterial ARMOR_CULTIST_CAPTAIN = make(
            "cultist_captain",
            durability(DURABILITY_CULTIST_CAPTAIN),
            defense(2, 5, 6, 2),
            13,
            SoundEvents.ARMOR_EQUIP_CHAIN,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON));
    public static final ArmorMaterial ARMOR_CULTIST_LEADER = make(
            "cultist_leader",
            durability(DURABILITY_CULTIST_LEADER),
            defense(3, 6, 7, 3),
            20,
            SoundEvents.ARMOR_EQUIP_IRON,
            1.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON));
    public static final ArmorMaterial ARMOR_THAUMOSTATIC_HARNESS = make(
            "thaumostatic_harness",
            durability(DURABILITY_TRAVELLER),
            defense(1, 2, 3, 1),
            25,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_GOLD));

    /** 1.20.1 multiplies a base by the armour slot; the multiplier is a vanilla constant 1.21 dropped. */
    public static Map<ArmorItem.Type, Integer> durability(int base) {
        return Map.of(
                ArmorItem.Type.HELMET, base * 11,
                ArmorItem.Type.CHESTPLATE, base * 16,
                ArmorItem.Type.LEGGINGS, base * 15,
                ArmorItem.Type.BOOTS, base * 13);
    }

    private static ArmorMaterial make(
            String name,
            Map<ArmorItem.Type, Integer> durability,
            Map<ArmorItem.Type, Integer> defense,
            int enchantmentValue,
            SoundEvent equipSound,
            float toughness,
            float knockbackResistance,
            Supplier<Ingredient> repairIngredient) {
        // Forge builds the worn sheet path as <domain>:textures/models/armor/<name>_layer_<n>.png and defaults the
        // domain to minecraft, so an unqualified name sends every set to a vanilla texture that does not exist and the
        // armour renders as missing-texture magenta. The name has to carry this mod's namespace.
        return new PortArmorMaterial(
                TTIds.MODID + ":" + name,
                defense,
                durability,
                enchantmentValue,
                equipSound,
                toughness,
                knockbackResistance,
                repairIngredient);
    }

    private static Map<ArmorItem.Type, Integer> defense(int boots, int leggings, int chestplate, int helmet) {
        return Map.of(
                ArmorItem.Type.BOOTS, boots,
                ArmorItem.Type.LEGGINGS, leggings,
                ArmorItem.Type.CHESTPLATE, chestplate,
                ArmorItem.Type.HELMET, helmet);
    }

    private TTMaterials() {}
}
