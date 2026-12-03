package com.leclowndu93150.thaumaturge.compat.jei.utils;

import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.compat.jei.ThaumaturgeJeiPlugin;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;

/** Turns a recipe's research gate into the tooltip lines a player sees on a locked entry. */
public final class ResearchUtils {

    private ResearchUtils() {}

    public static List<Component> generateMissingResearchList(ResearchGate... research) {
        List<Component> list = new ArrayList<>();
        list.add(Component.translatable("jei.thaumaturge.research.missing_research")
                .withStyle(ChatFormatting.GOLD));
        for (ResearchGate gate : research) {
            if (!ResearchManager.doesPassGate(Minecraft.getInstance().player, gate)) {
                RegistryAccess access = ThaumaturgeJeiPlugin.clientRegistryAccess();
                IResearchEntry entry = access == null
                        ? null
                        : access.registryOrThrow(IResearchEntry.REGISTRY_KEY)
                                .getHolder(ResourceKey.create(IResearchEntry.REGISTRY_KEY, gate.entry()))
                                .map(Holder::value)
                                .orElse(null);
                if (entry != null) {
                    list.add(Component.literal("- ")
                            .append(Component.translatable(entry.nameKey()))
                            .withStyle(ChatFormatting.RED));
                } else {
                    list.add(Component.literal("- ")
                            .append(gate.entry().toString())
                            .withStyle(ChatFormatting.RED));
                }
            }
        }
        return list;
    }
}
