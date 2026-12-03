package com.leclowndu93150.thaumaturge.mixin.world.level.biome;

import com.leclowndu93150.thaumaturge.content.world.biome.BiomeInjection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes the injected Thaumaturge biomes visible to feature and structure placement. */
@Mixin(BiomeSource.class)
public abstract class BiomeSourceMixin {
    @Inject(method = "possibleBiomes", at = @At("RETURN"), cancellable = true)
    private void thaumaturge$includeThaumaturgeBiomes(CallbackInfoReturnable<Set<Holder<Biome>>> cir) {
        Set<Holder<Biome>> original = cir.getReturnValue();
        if (!BiomeInjection.isOverworldSource((BiomeSource) (Object) this)) {
            return;
        }
        List<Holder<Biome>> extra = BiomeInjection.holders();
        if (extra.isEmpty()) {
            return;
        }
        Set<Holder<Biome>> augmented = new HashSet<>(original);
        augmented.addAll(extra);
        cir.setReturnValue(augmented);
    }
}
