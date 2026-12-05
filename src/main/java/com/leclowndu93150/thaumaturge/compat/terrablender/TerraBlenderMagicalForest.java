package com.leclowndu93150.thaumaturge.compat.terrablender;

import com.leclowndu93150.thaumaturge.Thaumaturge;
import com.leclowndu93150.thaumaturge.config.ThaumaturgeCommonConfig;
import com.leclowndu93150.thaumaturge.content.world.biome.BiomeInjection;
import com.mojang.datafixers.util.Pair;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.Regions;

/**
 * Prototype for ATM9 No Frills: a small TerraBlender region that adds Thaumaturge's magical forest.
 * By default it uses TerraBlender's modified-vanilla overworld builder and replaces forest and
 * flower forest. The BOP look is available as an opt-in mode: it reuses BOP's overworld builder
 * and replaces one verified BOP forest
 * ({@code biomesoplenty:woodland}). This is a separate TerraBlender region, not an overlay on BOP
 * or vanilla.
 *
 * <p>TerraBlender is the only supported biome injector; without it the native whole-cell rule stays in
 * charge. This class is loaded from {@link Thaumaturge} whenever TerraBlender is installed. BOP is optional
 * in both modes.
 */
public final class TerraBlenderMagicalForest {
    private static final ResourceKey<Biome> BOP_WOODLAND = ResourceKey.create(
            Registries.BIOME, new ResourceLocation("biomesoplenty", "woodland"));
    private static final int WEIGHT = 2;

    private static boolean registered;

    private TerraBlenderMagicalForest() {}

    public static synchronized void register() {
        if (registered) {
            return;
        }
        Regions.register(new MagicalForestRegion());
        registered = true;
        // The native whole-cell rule still handles tainted lands and caves; only its magical-forest
        // branch is gated off for this prototype.
        BiomeInjection.setTerraBlenderRegionActive(true);
        Thaumaturge.LOGGER.info(
                "Registered TerraBlender magical forest region (weight {}); modified-vanilla mapping is the default",
                WEIGHT);
    }

    private static final class MagicalForestRegion extends Region {
        private MagicalForestRegion() {
            super(new ResourceLocation("thaumaturge", "magical_forest"), RegionType.OVERWORLD, WEIGHT);
        }

        @Override
        public void addBiomes(
                Registry<Biome> registry,
                Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
            if (ThaumaturgeCommonConfig.USE_BOP_TERRABLENDER_BUILDER.get()) {
                addBopRegion(registry, mapper);
            } else {
                addVanillaRegion(mapper);
            }
        }

        private void addVanillaRegion(
                Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
            addModifiedVanillaOverworldBiomes(mapper, builder -> {
                if (ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST.get()) {
                    builder.replaceBiome(Biomes.FOREST, BiomeInjection.magicalForestKey());
                    builder.replaceBiome(Biomes.FLOWER_FOREST, BiomeInjection.magicalForestKey());
                }
            });
            if (ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST.get()) {
                Thaumaturge.LOGGER.info(
                        "TerraBlender magical forest region using modified-vanilla forest/flower-forest mapping");
            } else {
                Thaumaturge.LOGGER.info(
                        "GENERATE_MAGICAL_FOREST is false; TerraBlender keeps the vanilla forest mapping");
            }
        }

        private void addBopRegion(
                Registry<Biome> registry,
                Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
            try {
                List<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> points = new ArrayList<>();
                addBopBiomes(registry, points::add);
                if (!ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST.get()) {
                    points.forEach(mapper);
                    Thaumaturge.LOGGER.info(
                            "GENERATE_MAGICAL_FOREST is false; TerraBlender keeps BOP woodland in its region");
                    return;
                }
                int replaced = 0;
                List<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapped = new ArrayList<>(points.size());
                for (Pair<Climate.ParameterPoint, ResourceKey<Biome>> pair : points) {
                    if (pair.getSecond().equals(BOP_WOODLAND)) {
                        replaced++;
                        mapped.add(Pair.of(pair.getFirst(), BiomeInjection.magicalForestKey()));
                    } else {
                        mapped.add(pair);
                    }
                }
                if (replaced == 0) {
                    Thaumaturge.LOGGER.warn(
                            "TerraBlender magical forest region found no biomesoplenty:woodland points; "
                                    + "using the modified-vanilla mapping");
                    addVanillaRegion(mapper);
                    return;
                }
                mapped.forEach(mapper);
                Thaumaturge.LOGGER.info(
                        "TerraBlender magical forest region replaced {} biomesoplenty:woodland parameter points",
                        replaced);
            } catch (ClassNotFoundException e) {
                Thaumaturge.LOGGER.info(
                        "BOP is not installed; TerraBlender is using the modified-vanilla mapping");
                addVanillaRegion(mapper);
            } catch (ReflectiveOperationException e) {
                Thaumaturge.LOGGER.error(
                        "Could not reuse BOP's overworld builder; using the modified-vanilla mapping", e);
                addVanillaRegion(mapper);
            }
        }

        private void addBopBiomes(
                Registry<Biome> registry,
                Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper)
                throws ReflectiveOperationException {
            Class<?> builderClass = Class.forName("biomesoplenty.biome.BOPOverworldBiomeBuilder");
            Object builder = builderClass.getConstructor().newInstance();
            Method addBiomes = builderClass.getMethod("addBiomes", Registry.class, Consumer.class);
            addBiomes.invoke(builder, registry, mapper);
        }
    }
}
