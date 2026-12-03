package com.leclowndu93150.thaumaturge.mixin.client;

import com.leclowndu93150.thaumaturge.client.extensions.LazyClientItemExtensions;
import com.leclowndu93150.thaumaturge.port.client.PortClientExtensions;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemClientExtensionsMixin {

    @Inject(method = "initializeClient", at = @At("HEAD"), remap = false)
    private void thaumaturge$clientExtensions(Consumer<IClientItemExtensions> consumer, CallbackInfo ci) {
        Item self = (Item) (Object) this;
        IClientItemExtensions extensions = PortClientExtensions.item(self);
        if (extensions != null) {
            consumer.accept(extensions);
            return;
        }
        // Forge asks this from the Item constructor, before client setup can say what an item renders with. Answering
        // with a lookup that is resolved when the game actually renders the item keeps a builtin/entity item from being
        // left without its renderer, which drew it as nothing at all.
        if (self.getClass().getName().startsWith("com.leclowndu93150.thaumaturge.")) {
            consumer.accept(new LazyClientItemExtensions(self));
        }
    }

    /**
     * Forge asks {@code initializeClient} from the Item constructor, so the hook above runs before any client setup and
     * sees an empty registry - which left every custom-rendered item (wand, staff, jar, research table, golem) with the
     * {@code builtin/entity} model but no renderer, i.e. an invisible item. The extension lookup is done again here, when
     * the game actually asks for it, and the registry is populated by then.
     */
    @Inject(method = "getRenderPropertiesInternal", at = @At("HEAD"), cancellable = true, remap = false)
    private void thaumaturge$lateClientExtensions(CallbackInfoReturnable<Object> cir) {
        IClientItemExtensions extensions = PortClientExtensions.item((Item) (Object) this);
        if (extensions != null) {
            cir.setReturnValue(extensions);
        }
    }
}
