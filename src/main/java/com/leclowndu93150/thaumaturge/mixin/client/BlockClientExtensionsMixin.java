package com.leclowndu93150.thaumaturge.mixin.client;

import com.leclowndu93150.thaumaturge.port.client.PortClientExtensions;
import java.util.function.Consumer;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockClientExtensionsMixin {

    @Inject(method = "initializeClient", at = @At("TAIL"), remap = false)
    private void thaumaturge$clientExtensions(Consumer<IClientBlockExtensions> consumer, CallbackInfo ci) {
        IClientBlockExtensions extensions = PortClientExtensions.block((Block) (Object) this);
        if (extensions != null) {
            consumer.accept(extensions);
        }
    }
}
