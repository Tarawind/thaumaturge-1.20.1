package com.leclowndu93150.thaumaturge.content.equipment.bauble;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.content.wands.WandEconomy;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

class AmuletVisRechargeTest {
    @Test
    void fullWandDoesNotDrainAura() {
        Player player = mock(Player.class);
        Level level = mock(Level.class);
        when(player.level()).thenReturn(level);
        when(player.blockPosition()).thenReturn(BlockPos.ZERO);
        ItemStack wand = new ItemStack(Items.STICK);
        AmuletVisItem.RechargeTarget target = new AmuletVisItem.RechargeTarget(wand, 0.0F, TTAspects.AER);

        try (MockedStatic<WandVisHelper> wandVis = mockStatic(WandVisHelper.class);
                MockedStatic<AuraHelper> aura = mockStatic(AuraHelper.class)) {
            wandVis.when(() -> WandVisHelper.addRealVis(
                            wand, TTAspects.AER, WandEconomy.CENTIVIS_PER_VIS, false))
                    .thenReturn(WandEconomy.CENTIVIS_PER_VIS);

            assertFalse(target.recharge(player));
            aura.verifyNoInteractions();
            wandVis.verify(() -> WandVisHelper.addRealVis(
                    wand, TTAspects.AER, WandEconomy.CENTIVIS_PER_VIS, true),
                    org.mockito.Mockito.never());
        }
    }

    @Test
    void wandWithRoomDrainsOneVisAndCommitsRealVis() {
        Player player = mock(Player.class);
        Level level = mock(Level.class);
        when(player.level()).thenReturn(level);
        when(player.blockPosition()).thenReturn(BlockPos.ZERO);
        ItemStack wand = new ItemStack(Items.STICK);
        AmuletVisItem.RechargeTarget target = new AmuletVisItem.RechargeTarget(wand, 0.0F, TTAspects.AER);

        try (MockedStatic<WandVisHelper> wandVis = mockStatic(WandVisHelper.class);
                MockedStatic<AuraHelper> aura = mockStatic(AuraHelper.class)) {
            wandVis.when(() -> WandVisHelper.addRealVis(
                            wand, TTAspects.AER, WandEconomy.CENTIVIS_PER_VIS, false))
                    .thenReturn(0);
            aura.when(() -> AuraHelper.drainVis(level, BlockPos.ZERO, 1.0F, false))
                    .thenReturn(1.0F);

            assertTrue(target.recharge(player));
            aura.verify(() -> AuraHelper.drainVis(level, BlockPos.ZERO, 1.0F, false));
            wandVis.verify(() -> WandVisHelper.addRealVis(
                    wand, TTAspects.AER, WandEconomy.CENTIVIS_PER_VIS, true));
        }
    }
}
