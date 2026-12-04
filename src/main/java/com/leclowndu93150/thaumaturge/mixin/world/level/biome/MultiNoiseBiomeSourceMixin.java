package com.leclowndu93150.thaumaturge.mixin.world.level.biome;

import com.leclowndu93150.thaumaturge.content.world.biome.BiomeInjection;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces the target biomes inside the Thaumaturge biome regions.
 *
 * <p>Only the coordinate overload is injected. The {@code Climate.TargetPoint} overload is called by the coordinate
 * one, so injecting both ran the point injection first, on a value that carries no position; its climate hash made
 * the replacement change from sample to sample and the outer injection saw an already-replaced biome. The result was
 * the speckled maps players saw instead of full biomes.
 */
@Mixin(MultiNoiseBiomeSource.class)
public abstract class MultiNoiseBiomeSourceMixin {
    @Inject(
            method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;",
            at = @At("RETURN"),
            cancellable = true)
    private void thaumaturge$replaceBiome(
            int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
        if (!BiomeInjection.isOverworldSource((BiomeSource) (Object) this)) {
            return;
        }
        Holder<Biome> replacement = BiomeInjection.replace(
                cir.getReturnValue(), x, y, z, sampler, (BiomeSource) (Object) this);
        if (replacement != null) {
            cir.setReturnValue(replacement);
        }
    }
}
