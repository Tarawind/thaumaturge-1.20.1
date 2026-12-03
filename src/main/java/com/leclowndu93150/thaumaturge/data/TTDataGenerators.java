package com.leclowndu93150.thaumaturge.data;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.labyrinth.LabyrinthEncounter;
import com.leclowndu93150.thaumaturge.api.recipe.Blueprint;
import com.leclowndu93150.thaumaturge.api.research.IResearchCategory;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanEntry;
import com.leclowndu93150.thaumaturge.api.spell.affinity.AspectAffinity;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import com.leclowndu93150.thaumaturge.compat.apothicenchanting.data.EnchantingStatsProvider;
import com.leclowndu93150.thaumaturge.compat.curio.data.TTCurioProvider;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.definition.LabyrinthDefinition;
import com.leclowndu93150.thaumaturge.content.eldritch.labyrinth.definition.RoomType;
import com.leclowndu93150.thaumaturge.content.eldritch.site.ObeliskSite;
import com.leclowndu93150.thaumaturge.content.infusion.instability.InstabilityOutcome;
import com.leclowndu93150.thaumaturge.content.pech.PechTradeTable;
import com.leclowndu93150.thaumaturge.data.damagetype.TTDamageTypeBootstrap;
import com.leclowndu93150.thaumaturge.data.datamap.AuraModifierProvider;
import com.leclowndu93150.thaumaturge.data.datamap.ChampionWhitelistProvider;
import com.leclowndu93150.thaumaturge.data.datamap.CrystalTrimMaterialProvider;
import com.leclowndu93150.thaumaturge.data.datamap.EntityAspectsProvider;
import com.leclowndu93150.thaumaturge.data.datamap.FocusTierProvider;
import com.leclowndu93150.thaumaturge.data.datamap.FuelValuesProvider;
import com.leclowndu93150.thaumaturge.data.datamap.GolemAccessoryItemProvider;
import com.leclowndu93150.thaumaturge.data.datamap.InfernalBonusProvider;
import com.leclowndu93150.thaumaturge.data.datamap.InfusionModifierProvider;
import com.leclowndu93150.thaumaturge.data.datamap.SmelterStatsProvider;
import com.leclowndu93150.thaumaturge.data.datamap.StrippingProvider;
import com.leclowndu93150.thaumaturge.data.datamap.TaintedProfileProvider;
import com.leclowndu93150.thaumaturge.data.datamap.TrimMaterialBonusProvider;
import com.leclowndu93150.thaumaturge.data.infusion.InstabilityOutcomeBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthDefinitionBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthEncounterBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthProcessorBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthRoomBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.LabyrinthRoomProvider;
import com.leclowndu93150.thaumaturge.data.labyrinth.ObeliskSiteBootstrap;
import com.leclowndu93150.thaumaturge.data.labyrinth.SparseTemplateProvider;
import com.leclowndu93150.thaumaturge.data.labyrinth.TTLabyrinthRoomTagsProvider;
import com.leclowndu93150.thaumaturge.data.lang.TTEnglishProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTBlockLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTEntityLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTEntityRewardLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTEquipmentLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTGameplayLootSubProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTGlobalLootModifierProvider;
import com.leclowndu93150.thaumaturge.data.loot.TTTaintedLootSubProvider;
import com.leclowndu93150.thaumaturge.data.model.TTModelProvider;
import com.leclowndu93150.thaumaturge.data.recipe.TTRecipeProvider;
import com.leclowndu93150.thaumaturge.data.sound.TTSoundDefinitionsProvider;
import com.leclowndu93150.thaumaturge.data.spell.AffinityBootstrap;
import com.leclowndu93150.thaumaturge.data.spell.SpellPartBootstrap;
import com.leclowndu93150.thaumaturge.data.tag.TTBiomeTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTBlockTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTDamageTypeTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTEntityTypeTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTFluidTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTItemTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTMobEffectTagsProvider;
import com.leclowndu93150.thaumaturge.data.tag.TTStructureTagsProvider;
import com.leclowndu93150.thaumaturge.data.trim.TTTrimBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.aspect.AspectBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.biome.TTBiomeModifiers;
import com.leclowndu93150.thaumaturge.data.worldgen.biome.TTBiomes;
import com.leclowndu93150.thaumaturge.data.worldgen.blueprint.BlueprintBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.dimension.OuterLandsBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.feature.TTConfiguredFeatures;
import com.leclowndu93150.thaumaturge.data.worldgen.feature.TTPlacedFeatures;
import com.leclowndu93150.thaumaturge.data.worldgen.feature.TTStructureBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.pech.PechTradeBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.research.CategoryBootstrap;
import com.leclowndu93150.thaumaturge.data.worldgen.scan.ScanEntryBootstrap;
import com.leclowndu93150.thaumaturge.port.NeoForgeRegistries;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.registries.DataPackRegistriesHooks;

@EventBusSubscriber(modid = TTIds.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class TTDataGenerators {
    private TTDataGenerators() {}

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();
        // Forge's datagen lookup only carries the vanilla datapack registries. Build the same patched lookup the
        // datapack provider writes from, so later providers can resolve this mod's own registries (aspects, room
        // types, ...) instead of aborting on the first lookup of one.
        CompletableFuture<HolderLookup.Provider> modRegistries =
                lookup.thenApply(TTDataGenerators::withModRegistries);
        ExistingFileHelper files = event.getExistingFileHelper();
        boolean server = event.includeServer();
        boolean client = event.includeClient();

        add(generator, server, out -> new DatapackBuiltinEntriesProvider(out, modRegistries, Set.of(TTIds.MODID)));

        add(generator, client, TTEnglishProvider::new);
        add(generator, client, out -> new TTSoundDefinitionsProvider(out, files));
        add(generator, client, TTModelProvider::new);

        add(generator, server, LabyrinthRoomProvider::new);
        add(generator, server, SparseTemplateProvider::new);
        add(generator, server, out -> new TTLabyrinthRoomTagsProvider(out, modRegistries));
        add(generator, server, out -> new TTRecipeProvider(out, modRegistries));

        add(generator, server, out -> new AuraModifierProvider(out, modRegistries));
        add(generator, server, out -> new EntityAspectsProvider(out, modRegistries));
        add(generator, server, out -> new ChampionWhitelistProvider(out, modRegistries));
        add(generator, server, out -> new InfernalBonusProvider(out, modRegistries));
        add(generator, server, out -> new GolemAccessoryItemProvider(out, modRegistries));
        add(generator, server, out -> new TaintedProfileProvider(out, modRegistries));
        add(generator, server, out -> new StrippingProvider(out, modRegistries));
        add(generator, server, out -> new FuelValuesProvider(out, modRegistries));
        add(generator, server, out -> new EnchantingStatsProvider(out, modRegistries));
        add(generator, server, out -> new FocusTierProvider(out, modRegistries));
        add(generator, server, out -> new TrimMaterialBonusProvider(out, modRegistries));
        add(generator, server, out -> new CrystalTrimMaterialProvider(out, modRegistries));
        add(generator, server, out -> new SmelterStatsProvider(out, modRegistries));
        add(generator, server, out -> new InfusionModifierProvider(out, modRegistries));
        // Curios is compileOnly here, so its provider class is absent at datagen
        // time unless the API jar is on the runtime classpath. Skip it rather
        // than abort the whole generation; nothing else in the pack needs it.
        if (ModList.get().isLoaded("curios")) {
            add(generator, server, out -> new TTCurioProvider(out, files, modRegistries));
        }

        TTBlockTagsProvider blockTags =
                add(generator, server, out -> new TTBlockTagsProvider(out, modRegistries, files));
        add(
                generator,
                server,
                out -> new TTItemTagsProvider(out, modRegistries, blockTags.contentsGetter(), files));
        add(generator, server, out -> new TTDamageTypeTagsProvider(out, modRegistries, files));
        add(generator, server, out -> new TTStructureTagsProvider(out, modRegistries, files));
        add(generator, server, out -> new TTBiomeTagsProvider(out, modRegistries, files));
        add(generator, server, out -> new TTEntityTypeTagsProvider(out, modRegistries, files));
        add(generator, server, out -> new TTFluidTagsProvider(out, modRegistries, files));
        add(generator, server, out -> new TTMobEffectTagsProvider(out, modRegistries, files));

        add(generator, server, out -> new LootTableProvider(
                out,
                Set.of(),
                List.of(
                        new LootTableProvider.SubProviderEntry(() -> new TTBlockLootSubProvider(modRegistries.join()), LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(
                                () -> new TTEntityLootSubProvider(modRegistries.join()), LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(
                                () -> new TTEntityRewardLootSubProvider(modRegistries.join()), LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(
                                () -> new TTEquipmentLootSubProvider(modRegistries.join()), LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(
                                () -> new TTTaintedLootSubProvider(modRegistries.join()), LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(
                                () -> new TTGameplayLootSubProvider(modRegistries.join()), LootContextParamSets.CHEST))));

        add(generator, server, out -> new TTGlobalLootModifierProvider(out, modRegistries));
    }

    /** Resolves the boolean-plus-factory overload the providers are written against. */
    private static <T extends DataProvider> T add(
            DataGenerator generator, boolean run, DataProvider.Factory<T> factory) {
        return generator.addProvider(run, factory);
    }

    /**
     * Patches the mod's bootstrapped datapack registries into a lookup, the way Forge's datapack provider does it.
     * Registries that are not bootstrapped here get an empty bootstrap so references to them stay ids instead of
     * being inlined into the generated JSON.
     */
    private static HolderLookup.Provider withModRegistries(HolderLookup.Provider base) {
        RegistrySetBuilder builder = datapackRegistries();
        Set<ResourceKey<? extends Registry<?>>> built = new HashSet<>(builder.getEntryKeys());
        DataPackRegistriesHooks.getDataPackRegistriesWithDimensions()
                .filter(data -> !built.contains(data.key()))
                .forEach(data -> addEmptyRegistry(builder, data));
        return builder.buildPatch(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY), base);
    }

    private static <T> void addEmptyRegistry(RegistrySetBuilder builder, RegistryDataLoader.RegistryData<T> data) {
        builder.add(data.key(), context -> {});
    }

    private static RegistrySetBuilder datapackRegistries() {
        return new RegistrySetBuilder()
                .add(IAspect.REGISTRY_KEY, AspectBootstrap::bootstrap)
                .add(IResearchCategory.REGISTRY_KEY, CategoryBootstrap::bootstrap)
                .add(ScanEntry.REGISTRY_KEY, ScanEntryBootstrap::bootstrap)
                .add(PechTradeTable.REGISTRY_KEY, PechTradeBootstrap::bootstrap)
                .add(Blueprint.REGISTRY_KEY, BlueprintBootstrap::bootstrap)
                .add(Registries.DAMAGE_TYPE, TTDamageTypeBootstrap::bootstrap)
                .add(Registries.CONFIGURED_FEATURE, TTConfiguredFeatures::bootstrap)
                .add(Registries.PLACED_FEATURE, TTPlacedFeatures::bootstrap)
                .add(Registries.BIOME, TTBiomes::bootstrap)
                .add(Registries.DIMENSION_TYPE, OuterLandsBootstrap::bootstrapTypes)
                .add(Registries.LEVEL_STEM, OuterLandsBootstrap::bootstrapStems)
                .add(Registries.STRUCTURE, TTStructureBootstrap::bootstrapStructures)
                .add(Registries.STRUCTURE_SET, TTStructureBootstrap::bootstrapSets)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, TTBiomeModifiers::bootstrap)
                .add(SpellPart.REGISTRY_KEY, SpellPartBootstrap::bootstrap)
                .add(AspectAffinity.REGISTRY_KEY, AffinityBootstrap::bootstrap)
                .add(Registries.PROCESSOR_LIST, LabyrinthProcessorBootstrap::bootstrap)
                .add(RoomType.REGISTRY_KEY, LabyrinthRoomBootstrap::bootstrap)
                .add(LabyrinthEncounter.REGISTRY_KEY, LabyrinthEncounterBootstrap::bootstrap)
                .add(LabyrinthDefinition.REGISTRY_KEY, LabyrinthDefinitionBootstrap::bootstrap)
                .add(ObeliskSite.REGISTRY_KEY, ObeliskSiteBootstrap::bootstrap)
                .add(InstabilityOutcome.REGISTRY_KEY, InstabilityOutcomeBootstrap::bootstrap)
                .add(Registries.TRIM_MATERIAL, TTTrimBootstrap::materials)
                .add(Registries.TRIM_PATTERN, TTTrimBootstrap::patterns);
    }
}
