package com.leclowndu93150.thaumaturge.port.component;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;

/** NBT-backed codec for 1.20.1 {@link FoodProperties}, which has no codec of its own. */
public final class FoodCodec {

    public static final Codec<FoodProperties> CODEC = CompoundTag.CODEC.xmap(FoodCodec::fromTag, FoodCodec::toTag);

    private FoodCodec() {
    }

    private static FoodProperties fromTag(CompoundTag tag) {
        FoodProperties.Builder builder = new FoodProperties.Builder()
                .nutrition(tag.getInt("nutrition"))
                .saturationMod(tag.getFloat("saturation"));
        if (tag.getBoolean("is_meat")) {
            builder.meat();
        }
        if (tag.getBoolean("can_always_eat")) {
            builder.alwaysEat();
        }
        if (tag.getBoolean("fast_food")) {
            builder.fast();
        }
        ListTag effects = tag.getList("effects", Tag.TAG_COMPOUND);
        for (int i = 0; i < effects.size(); i++) {
            CompoundTag effectTag = effects.getCompound(i);
            MobEffectInstance effect = MobEffectInstance.load(effectTag.getCompound("effect"));
            if (effect != null) {
                builder.effect(effect, effectTag.getFloat("chance"));
            }
        }
        return builder.build();
    }

    private static CompoundTag toTag(FoodProperties food) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("nutrition", food.getNutrition());
        tag.putFloat("saturation", food.getSaturationModifier());
        tag.putBoolean("is_meat", food.isMeat());
        tag.putBoolean("can_always_eat", food.canAlwaysEat());
        tag.putBoolean("fast_food", food.isFastFood());
        ListTag effects = new ListTag();
        List<Pair<MobEffectInstance, Float>> foodEffects = new ArrayList<>(food.getEffects());
        for (Pair<MobEffectInstance, Float> pair : foodEffects) {
            CompoundTag effectTag = new CompoundTag();
            effectTag.put("effect", pair.getFirst().save(new CompoundTag()));
            effectTag.putFloat("chance", pair.getSecond());
            effects.add(effectTag);
        }
        tag.put("effects", effects);
        return tag;
    }
}
