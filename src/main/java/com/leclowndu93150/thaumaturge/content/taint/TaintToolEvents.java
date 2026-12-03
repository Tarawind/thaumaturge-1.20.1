package com.leclowndu93150.thaumaturge.content.taint;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.registry.TTBlockTags;
import com.leclowndu93150.thaumaturge.registry.TTItemTags;
import com.leclowndu93150.thaumaturge.port.DataComponents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.leclowndu93150.thaumaturge.port.component.Tool;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = TTIds.MODID)
public final class TaintToolEvents {
    private static final float TAINT_TOOL_SPEED_MULTIPLIER = 4.0F;

    private TaintToolEvents() {}

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!event.getState().is(TTBlockTags.TAINT_BLOCKS)) {
            return;
        }
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!held.is(TTItemTags.TAINT_TOOLS)) {
            return;
        }
        Tool tool = DataComponents.TOOL.get().get(held);
        if (tool == null) {
            return;
        }
        // Parked: 1.20.1 has no mining-efficiency attribute (Efficiency is an enchantment here),
        // so only the tool's own rules count towards speed.
        float toolSpeed = bestRuleSpeed(tool);
        event.setNewSpeed(event.getNewSpeed() * toolSpeed * TAINT_TOOL_SPEED_MULTIPLIER);
    }

    private static float bestRuleSpeed(Tool tool) {
        float best = tool.defaultMiningSpeed();
        for (Tool.Rule rule : tool.rules()) {
            if (rule.speed().isPresent()) {
                best = Math.max(best, rule.speed().get());
            }
        }
        return best;
    }
}
