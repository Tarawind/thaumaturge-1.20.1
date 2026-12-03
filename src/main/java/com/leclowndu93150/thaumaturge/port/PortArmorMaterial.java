package com.leclowndu93150.thaumaturge.port;

import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 1.20.1 armour materials are a plain interface implemented by constants (see {@code ArmorMaterials}), not datapack
 * entries, so the ported 1.21 materials are values handed to {@code ArmorItem} directly. 1.20.1 also takes durability
 * from the material ({@code ArmorItem} asks {@link #getDurabilityForType} unless the item's own properties already
 * carry durability), which 1.21 moved onto the item; these materials are the single source for it.
 *
 * <p>{@code name} is namespace-qualified ({@code thaumaturge:thaumium}) because Forge resolves the worn sheet from it,
 * as {@code <namespace>:textures/models/armor/<path>_layer_<n>.png}, and treats a bare name as {@code minecraft} - the
 * bare names pointed at vanilla textures that do not exist.
 */
public record PortArmorMaterial(
        String name,
        Map<ArmorItem.Type, Integer> defense,
        Map<ArmorItem.Type, Integer> durability,
        int enchantmentValue,
        SoundEvent equipSound,
        float toughness,
        float knockbackResistance,
        Supplier<Ingredient> repairIngredient)
        implements ArmorMaterial {

    public PortArmorMaterial {
        defense = Map.copyOf(defense);
        durability = Map.copyOf(durability);
    }

    /** The worn armour sheet for a material name, the way Forge's {@code HumanoidArmorLayer} resolves it. */
    public static ResourceLocation sheet(String materialName, int layer) {
        ResourceLocation material = Objects.requireNonNull(
                ResourceLocation.tryParse(materialName), () -> "not an armour material name: " + materialName);
        return new ResourceLocation(
                material.getNamespace(), "textures/models/armor/" + material.getPath() + "_layer_" + layer + ".png");
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return durability.getOrDefault(type, 0);
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return defense.getOrDefault(type, 0);
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return equipSound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairIngredient.get();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public float getToughness() {
        return toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return knockbackResistance;
    }
}
