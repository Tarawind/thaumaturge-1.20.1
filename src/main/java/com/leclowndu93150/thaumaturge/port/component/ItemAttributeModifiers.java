package com.leclowndu93150.thaumaturge.port.component;

import com.leclowndu93150.thaumaturge.port.PortHolder;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class ItemAttributeModifiers {

    public static final ItemAttributeModifiers EMPTY = new ItemAttributeModifiers(List.of());

    public static final Codec<ItemAttributeModifiers> CODEC =
            CompoundTag.CODEC.xmap(ItemAttributeModifiers::fromTag, ItemAttributeModifiers::toTag);

    private final List<Entry> modifiers;

    public ItemAttributeModifiers(List<Entry> modifiers) {
        this.modifiers = List.copyOf(modifiers);
    }

    public List<Entry> modifiers() {
        return modifiers;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final List<Entry> entries = new ArrayList<>();

        public Builder add(Holder<Attribute> attribute, AttributeModifier modifier, SlotGroup slot) {
            this.entries.add(new Entry(attribute, modifier, slot));
            return this;
        }

        public Builder add(Attribute attribute, AttributeModifier modifier, SlotGroup slot) {
            return add(PortHolder.holder(attribute), modifier, slot);
        }

        public ItemAttributeModifiers build() {
            return new ItemAttributeModifiers(this.entries);
        }
    }

    public record Entry(Holder<Attribute> attribute, AttributeModifier modifier, SlotGroup slot) {
    }

    /** Coarse stand-in for 1.21 equipment slot groups. */
    public record SlotGroup(String name) {
        public static final SlotGroup ANY = new SlotGroup("any");
        public static final SlotGroup MAINHAND = new SlotGroup("mainhand");
        public static final SlotGroup OFFHAND = new SlotGroup("offhand");
        public static final SlotGroup ARMOR = new SlotGroup("armor");

        public boolean matches(net.minecraft.world.entity.EquipmentSlot slot) {
            return switch (name) {
                case "any" -> true;
                case "armor" -> slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.ARMOR;
                case "hand" -> slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HAND;
                case "mainhand" -> slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND;
                case "offhand" -> slot == net.minecraft.world.entity.EquipmentSlot.OFFHAND;
                default -> name.equals(slot.getName());
            };
        }

        public static SlotGroup byName(String name) {
            return switch (name) {
                case "mainhand" -> MAINHAND;
                case "offhand" -> OFFHAND;
                case "armor" -> ARMOR;
                default -> new SlotGroup(name);
            };
        }
    }

    private static ItemAttributeModifiers fromTag(CompoundTag tag) {
        List<Entry> entries = new ArrayList<>();
        ListTag list = tag.getList("modifiers", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entryTag = list.getCompound(i);
            ResourceLocation attributeId = ResourceLocation.tryParse(entryTag.getString("attribute"));
            if (attributeId == null) {
                continue;
            }
            Optional<Holder.Reference<Attribute>> attribute = BuiltInRegistries.ATTRIBUTE
                    .getHolder(ResourceKey.create(Registries.ATTRIBUTE, attributeId));
            if (attribute.isEmpty()) {
                continue;
            }
            UUID uuid;
            try {
                uuid = UUID.fromString(entryTag.getString("uuid"));
            } catch (IllegalArgumentException e) {
                uuid = UUID.nameUUIDFromBytes(entryTag.getString("name").getBytes());
            }
            String name = entryTag.contains("name") ? entryTag.getString("name") : "modifier";
            double amount = entryTag.getDouble("amount");
            AttributeModifier.Operation operation = AttributeModifier.Operation.values()[
                    Math.max(0, Math.min(AttributeModifier.Operation.values().length - 1, entryTag.getInt("operation")))];
            SlotGroup slot = SlotGroup.byName(entryTag.getString("slot"));
            entries.add(new Entry(attribute.get(), new AttributeModifier(uuid, name, amount, operation), slot));
        }
        return new ItemAttributeModifiers(entries);
    }

    private static CompoundTag toTag(ItemAttributeModifiers modifiers) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (Entry entry : modifiers.modifiers) {
            CompoundTag entryTag = new CompoundTag();
            entry.attribute.unwrapKey().ifPresent(key -> entryTag.putString("attribute", key.location().toString()));
            entryTag.putString("uuid", entry.modifier.getId().toString());
            entryTag.putString("name", entry.modifier.getName());
            entryTag.putDouble("amount", entry.modifier.getAmount());
            entryTag.putInt("operation", entry.modifier.getOperation().ordinal());
            entryTag.putString("slot", entry.slot.name());
            list.add(entryTag);
        }
        tag.put("modifiers", list);
        return tag;
    }
}
