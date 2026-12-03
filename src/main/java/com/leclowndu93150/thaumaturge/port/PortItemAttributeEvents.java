package com.leclowndu93150.thaumaturge.port;

import com.leclowndu93150.thaumaturge.port.component.ItemAttributeModifiers;
import net.minecraftforge.event.ItemAttributeModifierEvent;

/**
 * Replays the attribute modifiers that {@code props.attributes(...)} declared through
 * {@link PortItemDefaults}: 1.20.1 has no item components, so they are added to the stack's default
 * modifiers here, for the slot each declaration named.
 */
public final class PortItemAttributeEvents {

    private PortItemAttributeEvents() {
    }

    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        ItemAttributeModifiers declared = PortItemDefaults.attributes(event.getItemStack().getItem());
        if (declared == null) {
            return;
        }
        for (ItemAttributeModifiers.Entry entry : declared.modifiers()) {
            if (entry.slot().matches(event.getSlotType())) {
                event.addModifier(entry.attribute().value(), entry.modifier());
            }
        }
    }
}
