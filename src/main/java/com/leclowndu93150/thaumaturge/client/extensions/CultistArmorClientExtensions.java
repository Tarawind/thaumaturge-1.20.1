package com.leclowndu93150.thaumaturge.client.extensions;

import com.leclowndu93150.thaumaturge.client.entity.TTModelLayers;
import com.leclowndu93150.thaumaturge.client.model.gear.ClericArmorModel;
import com.leclowndu93150.thaumaturge.client.model.gear.CrimsonBootsModel;
import com.leclowndu93150.thaumaturge.client.model.gear.FortressArmorModel;
import com.leclowndu93150.thaumaturge.client.model.gear.KnightArmorModel;
import com.leclowndu93150.thaumaturge.client.model.gear.PraetorArmorModel;
import com.leclowndu93150.thaumaturge.client.model.gear.RangerArmorModel;
import com.leclowndu93150.thaumaturge.client.model.gear.RobeArmorModel;
import com.leclowndu93150.thaumaturge.port.client.PortClientExtensions;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * Wires each armour set to its own model. Without this the game draws every set with the vanilla humanoid armour
 * model, so a cultist cuirass, praetor shoulders or the fortress plate render as a plain vanilla chest with the set's
 * sheet stretched over it - the shapes (and the cloth the sets are built from) never appear at all.
 *
 * <p>Forge asks a model per armour slot through {@link IClientItemExtensions#getHumanoidArmorModel}; the models are
 * baked lazily the first time the slot is worn, exactly as the reference does.
 */
public final class CultistArmorClientExtensions {
    private CultistArmorClientExtensions() {}

    public static void register() {
        register(
                new CustomArmorExtension(
                        PraetorArmorModel::new,
                        TTModelLayers.PRAETOR_ARMOR_HEAD,
                        TTModelLayers.PRAETOR_ARMOR_CHEST,
                        TTModelLayers.PRAETOR_ARMOR_LEGS),
                TTItems.CRIMSON_PRAETOR_HELM.get(),
                TTItems.CRIMSON_PRAETOR_CHEST.get(),
                TTItems.CRIMSON_PRAETOR_LEGS.get());
        register(
                new CustomArmorExtension(
                        KnightArmorModel::new,
                        TTModelLayers.KNIGHT_ARMOR_HEAD,
                        TTModelLayers.KNIGHT_ARMOR_CHEST,
                        TTModelLayers.KNIGHT_ARMOR_LEGS),
                TTItems.CRIMSON_PLATE_HELM.get(),
                TTItems.CRIMSON_PLATE_CHEST.get(),
                TTItems.CRIMSON_PLATE_LEGS.get());
        register(
                new CustomArmorExtension(
                        RangerArmorModel::new,
                        TTModelLayers.RANGER_ARMOR_HEAD,
                        TTModelLayers.RANGER_ARMOR_CHEST,
                        TTModelLayers.RANGER_ARMOR_LEGS),
                TTItems.CRIMSON_RANGER_HELM.get(),
                TTItems.CRIMSON_RANGER_CHEST.get(),
                TTItems.CRIMSON_RANGER_LEGS.get());
        register(
                new CustomArmorExtension(
                        RangerArmorModel::new,
                        TTModelLayers.CAPTAIN_ARMOR_HEAD,
                        TTModelLayers.CAPTAIN_ARMOR_CHEST,
                        TTModelLayers.RANGER_ARMOR_LEGS),
                TTItems.CRIMSON_CAPTAIN_HELM.get(),
                TTItems.CRIMSON_CAPTAIN_CHEST.get());
        register(
                new CustomArmorExtension(
                        ClericArmorModel::new,
                        TTModelLayers.CLERIC_ARMOR_HEAD,
                        TTModelLayers.CLERIC_ARMOR_CHEST,
                        TTModelLayers.CLERIC_ARMOR_LEGS),
                TTItems.CRIMSON_ROBE_HELM.get(),
                TTItems.CRIMSON_ROBE_CHEST.get(),
                TTItems.CRIMSON_ROBE_LEGS.get());
        register(
                new SingleLayerArmorExtension(CrimsonBootsModel::new, TTModelLayers.CRIMSON_BOOTS),
                TTItems.CRIMSON_BOOTS.get());
        register(
                new CustomArmorExtension(
                        RobeArmorModel::new,
                        TTModelLayers.ROBE_ARMOR_HEAD,
                        TTModelLayers.ROBE_ARMOR_CHEST,
                        TTModelLayers.ROBE_ARMOR_LEGS),
                TTItems.VOID_ROBE_HELM.get(),
                TTItems.VOID_ROBE_CHEST.get(),
                TTItems.VOID_ROBE_LEGS.get());
        register(
                new CustomArmorExtension(
                        FortressArmorModel::new,
                        TTModelLayers.FORTRESS_ARMOR_HEAD,
                        TTModelLayers.FORTRESS_ARMOR_CHEST,
                        TTModelLayers.FORTRESS_ARMOR_LEGS),
                TTItems.FORTRESS_HELM.get(),
                TTItems.FORTRESS_CHEST.get(),
                TTItems.FORTRESS_LEGS.get());
    }

    private static void register(IClientItemExtensions extensions, Item... items) {
        PortClientExtensions.item(extensions, items);
    }

    private static final class CustomArmorExtension implements IClientItemExtensions {
        private final Function<ModelPart, HumanoidModel<LivingEntity>> factory;
        private final ModelLayerLocation headLayer;
        private final ModelLayerLocation chestLayer;
        private final ModelLayerLocation legsLayer;
        private HumanoidModel<LivingEntity> head;
        private HumanoidModel<LivingEntity> chest;
        private HumanoidModel<LivingEntity> legs;

        private CustomArmorExtension(
                Function<ModelPart, HumanoidModel<LivingEntity>> factory,
                ModelLayerLocation headLayer,
                ModelLayerLocation chestLayer,
                ModelLayerLocation legsLayer) {
            this.factory = factory;
            this.headLayer = headLayer;
            this.chestLayer = chestLayer;
            this.legsLayer = legsLayer;
        }

        @Override
        public HumanoidModel<?> getHumanoidArmorModel(
                LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            if (slot == EquipmentSlot.LEGS) {
                if (legs == null) {
                    legs = bake(legsLayer);
                }
                return legs;
            }
            if (slot == EquipmentSlot.HEAD) {
                if (head == null) {
                    head = bake(headLayer);
                }
                return head;
            }
            if (chest == null) {
                chest = bake(chestLayer);
            }
            return chest;
        }

        private HumanoidModel<LivingEntity> bake(ModelLayerLocation layer) {
            return factory.apply(Minecraft.getInstance().getEntityModels().bakeLayer(layer));
        }
    }

    private static final class SingleLayerArmorExtension implements IClientItemExtensions {
        private final Function<ModelPart, HumanoidModel<LivingEntity>> factory;
        private final ModelLayerLocation layer;
        private HumanoidModel<LivingEntity> model;

        private SingleLayerArmorExtension(
                Function<ModelPart, HumanoidModel<LivingEntity>> factory, ModelLayerLocation layer) {
            this.factory = factory;
            this.layer = layer;
        }

        @Override
        public HumanoidModel<?> getHumanoidArmorModel(
                LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
            if (slot != EquipmentSlot.FEET) {
                return original;
            }
            if (model == null) {
                model = factory.apply(Minecraft.getInstance().getEntityModels().bakeLayer(layer));
            }
            return model;
        }
    }
}
