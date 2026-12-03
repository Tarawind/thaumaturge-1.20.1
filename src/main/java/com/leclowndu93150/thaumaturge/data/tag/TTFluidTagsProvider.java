package com.leclowndu93150.thaumaturge.data.tag;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.registry.TTFluids;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.data.ExistingFileHelper;

public final class TTFluidTagsProvider extends TagsProvider<Fluid> {
    public TTFluidTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        super(output, Registries.FLUID, lookupProvider, TTIds.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookupProvider) {
        // 1.20.1's fluid tag builder takes the fluid itself rather than its key.
        // 1.20.1's tag appender takes fluid registry keys, and the fluid objects themselves carry them.
        tag(FluidTags.WATER)
                .add(net.minecraft.core.registries.BuiltInRegistries.FLUID
                        .getResourceKey(TTFluids.PURIFYING_SOURCE.get())
                        .orElseThrow())
                .add(net.minecraft.core.registries.BuiltInRegistries.FLUID
                        .getResourceKey(TTFluids.PURIFYING_FLOWING.get())
                        .orElseThrow());
    }
}
