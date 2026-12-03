package com.leclowndu93150.thaumaturge.mixin.client.gui;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets the debug capture open a named creative tab instead of guessing where its button landed. */
@Mixin(CreativeModeInventoryScreen.class)
public interface CreativeModeInventoryScreenAccessor {
    @Invoker("selectTab")
    void thaumaturge$selectTab(CreativeModeTab tab);

    /** Keeps the scrollbar in step when the capture pages the grid by row instead of by wheel notches. */
    @org.spongepowered.asm.mixin.gen.Accessor("scrollOffs")
    void thaumaturge$setScrollOffs(float scrollOffs);
}
