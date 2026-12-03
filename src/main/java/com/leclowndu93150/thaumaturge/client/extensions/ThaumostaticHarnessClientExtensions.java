package com.leclowndu93150.thaumaturge.client.extensions;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import com.leclowndu93150.thaumaturge.port.client.PortClientExtensions;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.entity.TTModelLayers;
import com.leclowndu93150.thaumaturge.client.model.gear.ThaumostaticHarnessModel;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ThaumostaticHarnessClientExtensions {
    private ThaumostaticHarnessClientExtensions() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        PortClientExtensions.item(new HarnessExtension(), TTItems.THAUMOSTATIC_HARNESS.get());
    }

    private static final class HarnessExtension implements IClientItemExtensions {
        private ThaumostaticHarnessModel model;

        @Override
        public HumanoidModel<?> getHumanoidArmorModel(
                LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            if (model == null) {
                model = new ThaumostaticHarnessModel(
                        Minecraft.getInstance().getEntityModels().bakeLayer(TTModelLayers.THAUMOSTATIC_HARNESS));
            }
            return model;
        }
    }
}
