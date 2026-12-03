package com.leclowndu93150.thaumaturge.port.component;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;

public final class PotionContents {

    public static final PotionContents EMPTY = new PotionContents(Optional.empty(), Optional.empty(), List.of(),
            Optional.empty());

    public static final Codec<PotionContents> CODEC =
            CompoundTag.CODEC.xmap(PotionContents::fromTag, PotionContents::toTag);

    private final Optional<Holder<Potion>> potion;
    private final Optional<Integer> customColor;
    private final List<MobEffectInstance> customEffects;
    private final Optional<String> customName;

    public PotionContents(Holder<Potion> potion) {
        this(Optional.of(potion), Optional.empty(), List.of(), Optional.empty());
    }

    public PotionContents(Potion potion) {
        this(Optional.of(BuiltInRegistries.POTION.wrapAsHolder(potion)), Optional.empty(), List.of(),
                Optional.empty());
    }

    public PotionContents(Optional<Holder<Potion>> potion) {
        this(potion, Optional.empty(), List.of(), Optional.empty());
    }

    public PotionContents(Optional<Holder<Potion>> potion, Optional<Integer> customColor,
            List<MobEffectInstance> customEffects) {
        this(potion, customColor, customEffects, Optional.empty());
    }

    public PotionContents(Optional<Holder<Potion>> potion, Optional<Integer> customColor,
            List<MobEffectInstance> customEffects, Optional<String> customName) {
        this.potion = potion;
        this.customColor = customColor;
        this.customEffects = List.copyOf(customEffects);
        this.customName = customName;
    }

    public Optional<Holder<Potion>> potion() {
        return potion;
    }

    public Optional<Integer> customColor() {
        return customColor;
    }

    public List<MobEffectInstance> customEffects() {
        return customEffects;
    }

    public Optional<String> customName() {
        return customName;
    }

    public boolean hasEffects() {
        return !customEffects.isEmpty() || potion.map(p -> !p.value().getEffects().isEmpty()).orElse(false);
    }

    public List<MobEffectInstance> getAllEffects() {
        List<MobEffectInstance> all = new ArrayList<>(potion.map(p -> p.value().getEffects()).orElse(List.of()));
        all.addAll(customEffects);
        return all;
    }

    public int getColor() {
        return customColor.orElseGet(() -> potion
                .map(p -> p.value().getEffects().isEmpty()
                        ? 0x385dc6
                        : net.minecraft.world.item.alchemy.PotionUtils.getColor(p.value().getEffects()))
                .orElse(0x385dc6));
    }

    private static PotionContents fromTag(CompoundTag tag) {
        Optional<Holder<Potion>> potion = Optional.empty();
        if (tag.contains("Potion")) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("Potion"));
            if (id != null) {
                Potion found = BuiltInRegistries.POTION.get(id);
                if (found != null) {
                    potion = Optional.of(BuiltInRegistries.POTION.wrapAsHolder(found));
                }
            }
        }
        Optional<Integer> color = tag.contains("CustomPotionColor")
                ? Optional.of(tag.getInt("CustomPotionColor"))
                : Optional.empty();
        Optional<String> name = tag.contains("CustomPotionName")
                ? Optional.of(tag.getString("CustomPotionName"))
                : Optional.empty();
        return new PotionContents(potion, color, List.of(), name);
    }

    private static CompoundTag toTag(PotionContents contents) {
        CompoundTag tag = new CompoundTag();
        contents.potion.ifPresent(holder -> holder.unwrapKey()
                .ifPresent(key -> tag.putString("Potion", key.location().toString())));
        contents.customColor.ifPresent(color -> tag.putInt("CustomPotionColor", color));
        contents.customName.ifPresent(name -> tag.putString("CustomPotionName", name));
        if (contents.potion.isEmpty() && contents.customColor.isEmpty()) {
            tag.putString("Potion", BuiltInRegistries.POTION.getKey(Potions.WATER).toString());
        }
        return tag;
    }
}
