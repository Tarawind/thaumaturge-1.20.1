package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.aura.node.CopyNodeDataFunction;
import com.leclowndu93150.thaumaturge.content.decor.banner.CopyBannerAspectFunction;
import com.leclowndu93150.thaumaturge.content.device.mirror.CopyMirrorLinkFunction;
import com.leclowndu93150.thaumaturge.content.essentia.jar.CopyJarContentsFunction;
import com.leclowndu93150.thaumaturge.content.manabean.RandomAspectFunction;
import com.leclowndu93150.thaumaturge.content.entity.loot.AddTableLootModifier;
import com.leclowndu93150.thaumaturge.content.entity.loot.DifficultyValue;
import com.leclowndu93150.thaumaturge.content.entity.loot.LabyrinthBoundCondition;
import com.leclowndu93150.thaumaturge.content.entity.loot.NoNearbyKinCondition;
import com.leclowndu93150.thaumaturge.content.entity.loot.RandomChanceByDifficultyCondition;
import com.leclowndu93150.thaumaturge.content.world.crystal.SetCrystalAspectFunction;
import com.leclowndu93150.thaumaturge.port.loot.PortSerializers;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class TTLootTypes {
    public static final DeferredRegister<LootItemConditionType> CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, TTIds.MODID);
    public static final RegistryObject<LootItemConditionType> LABYRINTH_BOUND = CONDITIONS.register(
            "labyrinth_bound", () -> new LootItemConditionType(PortSerializers.of(LabyrinthBoundCondition.MAP_CODEC)));
    public static final RegistryObject<LootItemConditionType> NO_NEARBY_KIN = CONDITIONS.register(
            "no_nearby_kin", () -> new LootItemConditionType(PortSerializers.of(NoNearbyKinCondition.MAP_CODEC)));
    public static final RegistryObject<LootItemConditionType> RANDOM_CHANCE_BY_DIFFICULTY =
            CONDITIONS.register(
                    "random_chance_by_difficulty",
                    () -> new LootItemConditionType(
                            PortSerializers.of(RandomChanceByDifficultyCondition.MAP_CODEC)));
    public static final DeferredRegister<LootNumberProviderType> NUMBER_PROVIDERS =
            DeferredRegister.create(Registries.LOOT_NUMBER_PROVIDER_TYPE, TTIds.MODID);
    public static final RegistryObject<LootNumberProviderType> BY_DIFFICULTY =
            NUMBER_PROVIDERS.register("by_difficulty", () -> new LootNumberProviderType(
                    PortSerializers.of(DifficultyValue.MAP_CODEC)));
    public static final DeferredRegister<LootItemFunctionType> FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, TTIds.MODID);
    public static final RegistryObject<LootItemFunctionType> COPY_MIRROR_LINK = FUNCTIONS.register(
            "copy_mirror_link", () -> new LootItemFunctionType(CopyMirrorLinkFunction.SERIALIZER));
    public static final RegistryObject<LootItemFunctionType> COPY_BANNER_ASPECT = FUNCTIONS.register(
            "copy_banner_aspect", () -> new LootItemFunctionType(CopyBannerAspectFunction.SERIALIZER));
    public static final RegistryObject<LootItemFunctionType> COPY_NODE_DATA = FUNCTIONS.register(
            "copy_node_data", () -> new LootItemFunctionType(CopyNodeDataFunction.SERIALIZER));
    public static final RegistryObject<LootItemFunctionType> COPY_JAR_CONTENTS = FUNCTIONS.register(
            "copy_jar_contents", () -> new LootItemFunctionType(CopyJarContentsFunction.SERIALIZER));
    public static final RegistryObject<LootItemFunctionType> RANDOM_ASPECT = FUNCTIONS.register(
            "random_aspect", () -> new LootItemFunctionType(RandomAspectFunction.SERIALIZER));
    public static final RegistryObject<LootItemFunctionType> CRYSTAL_ASPECT = FUNCTIONS.register(
            "crystal_aspect", () -> new LootItemFunctionType(SetCrystalAspectFunction.SERIALIZER));
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, TTIds.MODID);
    public static final RegistryObject<Codec<AddTableLootModifier>> ADD_TABLE =
            LOOT_MODIFIERS.register("add_table", () -> AddTableLootModifier.CODEC);

    private TTLootTypes() {}

    public static void register(IEventBus modBus) {
        CONDITIONS.register(modBus);
        NUMBER_PROVIDERS.register(modBus);
        FUNCTIONS.register(modBus);
        LOOT_MODIFIERS.register(modBus);
    }
}
