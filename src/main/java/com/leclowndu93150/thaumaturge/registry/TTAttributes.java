package com.leclowndu93150.thaumaturge.registry;
import net.minecraftforge.registries.RegistryObject;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.items.IVisDiscountGear;
import com.leclowndu93150.thaumaturge.content.equipment.trim.TrimBonuses;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.port.PercentageAttribute;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.registries.DeferredRegister;


@EventBusSubscriber(modid = TTIds.MODID)
public final class TTAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ATTRIBUTE, TTIds.MODID);

    public static final RegistryObject<Attribute> VIS_DISCOUNT = ATTRIBUTES.register(
            "vis_discount",
            () -> new PercentageAttribute("attributes.thaumaturge.vis_discount", 0, 0, 1).setSyncable(true));

    private static final float PERCENT = 100.0F;
    private static final Map<EquipmentSlot, ResourceLocation> TRIM_DISCOUNT_IDS = trimDiscountIds();

    private TTAttributes() {}

    public static void register(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
    }

    @SubscribeEvent
    public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        addTrimDiscount(event);
        if (event.getItemStack().getItem() instanceof IVisDiscountGear gear) {
            float contribution = (float) gear.getVisDiscount(event.getItemStack()) / 100;
            if (contribution != 0) {
                // 1.20.1 fires the event once per queried slot, so the modifier lands on the gear's own slot.
                event.addModifier(
                        VIS_DISCOUNT.get(),
                        PortUtil.modifier(BuiltInRegistries.ITEM.getKey(
                                        event.getItemStack().getItem()), contribution, AttributeModifier.Operation.ADDITION));
            }
        }
    }

    private static void addTrimDiscount(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        int discount = TrimBonuses.of(stack).visDiscount();
        Equipable equipable = Equipable.get(stack);
        if (discount != 0 && equipable != null) {
            EquipmentSlot slot = equipable.getEquipmentSlot();
            event.addModifier(
                    VIS_DISCOUNT.get(),
                    PortUtil.modifier(TRIM_DISCOUNT_IDS.get(slot), discount / PERCENT, AttributeModifier.Operation.ADDITION));
        }
    }

    private static Map<EquipmentSlot, ResourceLocation> trimDiscountIds() {
        Map<EquipmentSlot, ResourceLocation> ids = new EnumMap<>(EquipmentSlot.class);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ids.put(slot, TTIds.rl("trim_vis_discount/" + slot.getName()));
        }
        return ids;
    }
}
