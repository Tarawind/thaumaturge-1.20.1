package com.leclowndu93150.thaumaturge.compat.curio;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.port.PortUtil;

import com.leclowndu93150.thaumaturge.api.items.GogglesAccess;
import com.leclowndu93150.thaumaturge.api.items.IVisDiscountGear;
import com.leclowndu93150.thaumaturge.api.items.RechargeAccess;
import com.leclowndu93150.thaumaturge.compat.curio.client.CuriosityBandCurioRenderer;
import com.leclowndu93150.thaumaturge.compat.curio.client.GoggleCurioRenderer;
import com.leclowndu93150.thaumaturge.compat.curio.client.HoverHarnessCurioRenderer;
import com.leclowndu93150.thaumaturge.content.equipment.bauble.AmuletVisItem;
import com.leclowndu93150.thaumaturge.content.equipment.bauble.VerdantCharmItem;
import com.leclowndu93150.thaumaturge.content.equipment.bauble.VoidseerCharmItem;
import com.leclowndu93150.thaumaturge.registry.TTAttributes;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public final class ThaumaturgeCuriosCompat {

    private ThaumaturgeCuriosCompat() {}

    public static void init(IEventBus modBus) {
        GogglesAccess.bindCurios(ThaumaturgeCuriosCompat::anyCurioMatches);
        modBus.addListener(ThaumaturgeCuriosCompat::onClientSetup);
        MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class, ThaumaturgeCuriosCompat::attachCurio);
        MinecraftForge.EVENT_BUS.addListener(ThaumaturgeCuriosCompat::onItemAttributeModifier);
    }

    private static void attachCurio(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        Item item = stack.getItem();
        ICurio curio;
        if (plainCurios().contains(item)) {
            curio = () -> stack;
        } else if (item == TTItems.THAUMOSTATIC_HARNESS.get()) {
            curio = new HoverHarnessCurio(stack);
        } else if (tickingCurios().contains(item)) {
            curio = tickingCurio(stack);
        } else {
            return;
        }
        event.addCapability(TTIds.rl("curio"), new CurioCapabilityProvider(curio));
    }

    /** 1.20.1 Forge attaches capabilities per stack instead of per item. */
    private static final class CurioCapabilityProvider implements ICapabilityProvider {
        private final LazyOptional<ICurio> curio;

        private CurioCapabilityProvider(ICurio curio) {
            this.curio = LazyOptional.of(() -> curio);
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
            return capability == CuriosCapability.ITEM ? curio.cast() : LazyOptional.empty();
        }
    }

    private static ICurio tickingCurio(ItemStack stack) {
        return new ICurio() {
            @Override
            public ItemStack getStack() {
                return stack;
            }

            @Override
            public void curioTick(SlotContext slotContext) {
                LivingEntity wearer = slotContext.entity();
                if (stack.getItem() instanceof AmuletVisItem amulet) {
                    amulet.wornTick(stack, wearer);
                } else if (stack.getItem() instanceof VerdantCharmItem charm) {
                    charm.wornTick(stack, wearer);
                } else if (stack.getItem() instanceof VoidseerCharmItem charm) {
                    charm.wornTick(stack, wearer);
                }
            }

            @Override
            public void onUnequip(SlotContext slotContext, ItemStack newStack) {
                if (stack.getItem() instanceof VoidseerCharmItem && !newStack.is(stack.getItem())) {
                    VoidseerCharmItem.clearDiscount(slotContext.entity());
                }
            }
        };
    }

    /**
     * Built on first use, not on class load: this class initializes from the mod constructor, which runs before item
     * registration, and a static Set.of(...) there read unbound holders and threw "duplicate element: air" whenever
     * Curios was installed.
     */
    private static Set<Item> plainCurios;

    private static Set<Item> plainCurios() {
        if (plainCurios == null) {
            plainCurios = Set.of(
                    TTItems.GOGGLES_REVEALING.get(),
                    TTItems.AMULET_MUNDANE.get(),
                    TTItems.RING_MUNDANE.get(),
                    TTItems.GIRDLE_MUNDANE.get(),
                    TTItems.RING_APPRENTICE.get(),
                    TTItems.AMULET_FANCY.get(),
                    TTItems.RING_FANCY.get(),
                    TTItems.GIRDLE_FANCY.get(),
                    TTItems.CHARM_UNDYING.get(),
                    TTItems.CLOUD_RING.get(),
                    TTItems.CURIOSITY_BAND.get(),
                    TTItems.FOCUS_POUCH.get());
        }
        return plainCurios;
    }

    private static Set<Item> tickingCurios;

    private static Set<Item> tickingCurios() {
        if (tickingCurios == null) {
            tickingCurios = Set.of(
                    TTItems.AMULET_VIS.get(),
                    TTItems.AMULET_VIS_CRAFTED.get(),
                    TTItems.VERDANT_CHARM.get(),
                    TTItems.VOIDSEER_CHARM.get());
        }
        return tickingCurios;
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        CuriosRendererRegistry.register(TTItems.THAUMOSTATIC_HARNESS.get(), HoverHarnessCurioRenderer::new);
        CuriosRendererRegistry.register(TTItems.GOGGLES_REVEALING.get(), GoggleCurioRenderer::new);
        CuriosRendererRegistry.register(TTItems.CURIOSITY_BAND.get(), CuriosityBandCurioRenderer::new);
    }

    public static List<ItemStack> equippedCurios(LivingEntity entity) {
        Optional<ICuriosItemHandler> invOpt = CuriosApi.getCuriosInventory(entity).resolve();
        if (invOpt.isEmpty()) {
            return List.of();
        }
        IItemHandlerModifiable equipped = invOpt.get().getEquippedCurios();
        List<ItemStack> stacks = new ArrayList<>(equipped.getSlots());
        for (int slot = 0; slot < equipped.getSlots(); slot++) {
            ItemStack stack = equipped.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }
        return stacks;
    }

    public static boolean anyCurioMatches(LivingEntity entity, Predicate<ItemStack> predicate) {
        Optional<ICuriosItemHandler> invOpt = CuriosApi.getCuriosInventory(entity).resolve();
        return invOpt.isPresent() && invOpt.get().findFirstCurio(predicate).isPresent();
    }

    public static ItemStack findCurio(LivingEntity entity, Predicate<ItemStack> predicate) {
        return CuriosApi.getCuriosInventory(entity)
                .resolve()
                .flatMap(inv -> inv.findFirstCurio(predicate))
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }

    public static boolean isCurioEquipped(LivingEntity entity, Item item) {
        return anyCurioMatches(entity, stack -> stack.is(item));
    }

    public static ItemStack extractCurio(LivingEntity entity, Item item) {
        Optional<ICuriosItemHandler> invOpt = CuriosApi.getCuriosInventory(entity).resolve();
        if (invOpt.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ICuriosItemHandler inv = invOpt.get();
        Optional<SlotResult> slotOpt = inv.findFirstCurio(stack -> stack.is(item));
        if (slotOpt.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int index = slotIndex(inv, slotOpt.get());
        if (index < 0) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = inv.getEquippedCurios().getStackInSlot(index).copy();
        inv.getEquippedCurios().setStackInSlot(index, ItemStack.EMPTY);
        return removed;
    }

    public static boolean rechargeFirstCurio(Player player) {
        Optional<ICuriosItemHandler> invOpt = CuriosApi.getCuriosInventory(player).resolve();
        if (invOpt.isEmpty()) {
            return false;
        }
        IItemHandlerModifiable equipped = invOpt.get().getEquippedCurios();
        for (int slot = 0; slot < equipped.getSlots(); slot++) {
            if (RechargeAccess.drawFromAura(
                            player.level(), equipped.getStackInSlot(slot), player.blockPosition(), player, 1)
                    > 0) {
                return true;
            }
        }
        return false;
    }

    public static List<CurioPouchRef> equippedPouches(LivingEntity entity, Predicate<ItemStack> predicate) {
        Optional<ICuriosItemHandler> invOpt = CuriosApi.getCuriosInventory(entity).resolve();
        if (invOpt.isEmpty()) {
            return List.of();
        }
        IItemHandlerModifiable equipped = invOpt.get().getEquippedCurios();
        List<CurioPouchRef> refs = new ArrayList<>();
        for (int slot = 0; slot < equipped.getSlots(); slot++) {
            ItemStack stack = equipped.getStackInSlot(slot);
            if (!stack.isEmpty() && predicate.test(stack)) {
                refs.add(new CurioPouchRef(equipped, slot));
            }
        }
        return refs;
    }

    public record CurioPouchRef(IItemHandlerModifiable handler, int slot) {
        public ItemStack stack() {
            return handler.getStackInSlot(slot);
        }
    }

    private static int slotIndex(ICuriosItemHandler inv, SlotResult result) {
        IItemHandlerModifiable equipped = inv.getEquippedCurios();
        for (int slot = 0; slot < equipped.getSlots(); slot++) {
            if (equipped.getStackInSlot(slot) == result.stack()) {
                return slot;
            }
        }
        return -1;
    }

    private static void onItemAttributeModifier(CurioAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof IVisDiscountGear gear) {
            float contribution = (float) gear.getVisDiscount(stack) / 100;
            if (contribution != 0) {
                event.addModifier(
                        TTAttributes.VIS_DISCOUNT.get(),
                        PortUtil.modifier(BuiltInRegistries.ITEM.getKey(stack.getItem()), contribution, AttributeModifier.Operation.ADDITION));
            }
        }
    }
}
