package com.leclowndu93150.thaumaturge.port.component;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public record Tool(List<Rule> rules, float defaultMiningSpeed, int damagePerBlock) {

    public static final Tool DEFAULT = new Tool(List.of(), 1.0F, 1);

    public static final Codec<Tool> CODEC = CompoundTag.CODEC.xmap(Tool::fromTag, Tool::toTag);

    public record Rule(HolderSet<Block> blocks, Optional<Float> speed, Optional<Boolean> correctForDrops) {
    }

    private static Tool fromTag(CompoundTag tag) {
        List<Rule> rules = new ArrayList<>();
        ListTag ruleList = tag.getList("rules", Tag.TAG_COMPOUND);
        for (int i = 0; i < ruleList.size(); i++) {
            CompoundTag ruleTag = ruleList.getCompound(i);
            List<Holder<Block>> holders = new ArrayList<>();
            ListTag blockList = ruleTag.getList("blocks", Tag.TAG_STRING);
            for (int j = 0; j < blockList.size(); j++) {
                ResourceLocation id = ResourceLocation.tryParse(blockList.getString(j));
                if (id != null && BuiltInRegistries.BLOCK.containsKey(id)) {
                    holders.add(BuiltInRegistries.BLOCK.wrapAsHolder(BuiltInRegistries.BLOCK.get(id)));
                }
            }
            Optional<Float> speed = ruleTag.contains("speed")
                    ? Optional.of(ruleTag.getFloat("speed"))
                    : Optional.empty();
            Optional<Boolean> correctForDrops = ruleTag.contains("correct_for_drops")
                    ? Optional.of(ruleTag.getBoolean("correct_for_drops"))
                    : Optional.empty();
            rules.add(new Rule(HolderSet.direct(holders), speed, correctForDrops));
        }
        float defaultMiningSpeed = tag.contains("default_mining_speed") ? tag.getFloat("default_mining_speed") : 1.0F;
        int damagePerBlock = tag.contains("damage_per_block") ? tag.getInt("damage_per_block") : 1;
        return new Tool(List.copyOf(rules), defaultMiningSpeed, damagePerBlock);
    }

    private static CompoundTag toTag(Tool tool) {
        CompoundTag tag = new CompoundTag();
        ListTag ruleList = new ListTag();
        for (Rule rule : tool.rules) {
            CompoundTag ruleTag = new CompoundTag();
            ListTag blockList = new ListTag();
            for (Holder<Block> holder : rule.blocks) {
                holder.unwrapKey().ifPresent(key -> blockList.add(net.minecraft.nbt.StringTag.valueOf(key.location().toString())));
            }
            ruleTag.put("blocks", blockList);
            rule.speed.ifPresent(speed -> ruleTag.putFloat("speed", speed));
            rule.correctForDrops.ifPresent(correct -> ruleTag.putBoolean("correct_for_drops", correct));
            ruleList.add(ruleTag);
        }
        tag.put("rules", ruleList);
        tag.putFloat("default_mining_speed", tool.defaultMiningSpeed);
        tag.putInt("damage_per_block", tool.damagePerBlock);
        return tag;
    }
}
