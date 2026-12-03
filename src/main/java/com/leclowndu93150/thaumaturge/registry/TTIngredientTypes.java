package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.spell.item.SpellPartIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;

/**
 * 1.20.1 has no ingredient-type registry: Forge keeps custom ingredient serializers in
 * {@link CraftingHelper}'s own table, keyed by the id that appears in recipe JSON, so this registers once during mod
 * construction instead of through a {@code DeferredRegister}.
 */
public final class TTIngredientTypes {

    public static final ResourceLocation SPELL_PART_ID = TTIds.rl("focus_element");

    public static final IIngredientSerializer<SpellPartIngredient> SPELL_PART = SpellPartIngredient.SERIALIZER;

    private TTIngredientTypes() {}

    public static void register() {
        CraftingHelper.register(SPELL_PART_ID, SPELL_PART);
    }
}
