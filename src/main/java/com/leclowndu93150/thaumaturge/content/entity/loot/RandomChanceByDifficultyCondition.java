package com.leclowndu93150.thaumaturge.content.entity.loot;

import com.leclowndu93150.thaumaturge.registry.TTLootTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

/**
 * 1.20.1 replacement for the 1.21 random-chance condition that accepts a {@code NumberProvider}: rolls the chance that
 * matches the level's difficulty, so hard mode loot keeps its boosted odds.
 */
public record RandomChanceByDifficultyCondition(Map<Difficulty, Float> values, float fallback)
        implements LootItemCondition {
    public static final MapCodec<RandomChanceByDifficultyCondition> MAP_CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                            Codec.unboundedMap(Difficulty.CODEC, Codec.FLOAT)
                                    .fieldOf("values")
                                    .forGetter(RandomChanceByDifficultyCondition::values),
                            Codec.FLOAT.optionalFieldOf("default", 0.0F)
                                    .forGetter(RandomChanceByDifficultyCondition::fallback))
                    .apply(instance, RandomChanceByDifficultyCondition::new));

    public static LootItemCondition.Builder randomChance(Map<Difficulty, Float> values, float fallback) {
        return () -> new RandomChanceByDifficultyCondition(values, fallback);
    }

    @Override
    public LootItemConditionType getType() {
        return TTLootTypes.RANDOM_CHANCE_BY_DIFFICULTY.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of();
    }

    @Override
    public boolean test(LootContext context) {
        return context.getRandom().nextFloat()
                < values.getOrDefault(context.getLevel().getDifficulty(), fallback);
    }
}
