package com.leclowndu93150.thaumaturge.client.extensions;

import com.leclowndu93150.thaumaturge.port.client.PortClientExtensions;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jspecify.annotations.Nullable;

/**
 * Hands Forge an extension for a Thaumaturge item before the mod's client setup has run.
 *
 * <p>1.20.1 asks each item for its extensions from the {@code Item} constructor, which is long before the mods can
 * describe what they render with. Answering with a lookup that happens later keeps a {@code builtin/entity} item from
 * being left without its renderer, which drew it as nothing at all - an empty slot in the creative menu and nothing in
 * the hand.
 */
public final class LazyClientItemExtensions implements IClientItemExtensions {
    private final Item item;

    public LazyClientItemExtensions(Item item) {
        this.item = item;
    }

    private @Nullable IClientItemExtensions delegate() {
        return PortClientExtensions.item(item);
    }

    @Override
    public @Nullable BlockEntityWithoutLevelRenderer getCustomRenderer() {
        IClientItemExtensions delegate = delegate();
        return delegate == null ? null : delegate.getCustomRenderer();
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(
            LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        IClientItemExtensions delegate = delegate();
        return delegate == null ? original : delegate.getHumanoidArmorModel(entity, stack, slot, original);
    }
}
