package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.casters.MenuFocusPouch;
import com.leclowndu93150.thaumaturge.content.device.MenuVoidSiphon;
import com.leclowndu93150.thaumaturge.content.device.bore.MenuArcaneBore;
import com.leclowndu93150.thaumaturge.content.device.mirror.MenuHandMirror;
import com.leclowndu93150.thaumaturge.content.device.sprayer.MenuPotionSprayer;
import com.leclowndu93150.thaumaturge.content.entity.construct.MenuTurretAdvanced;
import com.leclowndu93150.thaumaturge.content.entity.construct.MenuTurretBasic;
import com.leclowndu93150.thaumaturge.content.equipment.hover.MenuThaumostaticHarness;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.MenuSmelter;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.MenuThaumatorium;
import com.leclowndu93150.thaumaturge.content.golem.logistics.MenuGolemLogistics;
import com.leclowndu93150.thaumaturge.content.golem.press.MenuGolemBuilder;
import com.leclowndu93150.thaumaturge.content.golem.seals.MenuSealBase;
import com.leclowndu93150.thaumaturge.content.infusion.grindstone.MenuArcaneGrindstone;
import com.leclowndu93150.thaumaturge.content.pech.MenuPech;
import com.leclowndu93150.thaumaturge.content.research.decon.MenuDeconstructionTable;
import com.leclowndu93150.thaumaturge.content.research.table.MenuResearchTable;
import com.leclowndu93150.thaumaturge.content.spa.MenuSpa;
import com.leclowndu93150.thaumaturge.content.spell.manipulator.MenuFocalManipulator;
import com.leclowndu93150.thaumaturge.content.workbench.MenuArcaneWorkbench;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class TTMenus {
    private static <T extends AbstractContainerMenu> MenuType<T> menu(MenuFactory<T> factory) {
        return net.minecraftforge.common.extensions.IForgeMenuType.create(
                (id, inventory, buf) -> factory.create(
                        id, inventory,
                        new com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf(
                                buf, com.leclowndu93150.thaumaturge.port.PortUtil.registries())));
    }

    @FunctionalInterface
    private interface MenuFactory<T extends AbstractContainerMenu> {
        T create(int id, net.minecraft.world.entity.player.Inventory inventory,
                com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf buf);
    }

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, TTIds.MODID);

    public static final RegistryObject<MenuType<MenuArcaneGrindstone>> ARCANE_GRINDSTONE =
            MENUS.register("arcane_grindstone", () -> menu(MenuArcaneGrindstone::new));

    public static final RegistryObject<MenuType<MenuFocalManipulator>> FOCAL_MANIPULATOR =
            MENUS.register("focal_manipulator", () -> menu(MenuFocalManipulator::new));

    public static final RegistryObject<MenuType<MenuResearchTable>> RESEARCH_TABLE =
            MENUS.register("research_table", () -> menu(MenuResearchTable::new));

    public static final RegistryObject<MenuType<MenuDeconstructionTable>> DECONSTRUCTION_TABLE =
            MENUS.register("deconstruction_table", () -> menu(MenuDeconstructionTable::new));

    public static final RegistryObject<MenuType<MenuArcaneWorkbench>> ARCANE_WORKBENCH =
            MENUS.register("arcane_workbench", () -> menu(MenuArcaneWorkbench::new));

    public static final RegistryObject<MenuType<MenuSpa>> SPA =
            MENUS.register("spa", () -> menu(MenuSpa::new));

    public static final RegistryObject<MenuType<MenuPotionSprayer>> POTION_SPRAYER =
            MENUS.register("potion_sprayer", () -> menu(MenuPotionSprayer::new));

    public static final RegistryObject<MenuType<MenuSmelter>> SMELTER =
            MENUS.register("smelter", () -> menu(MenuSmelter::new));

    public static final RegistryObject<MenuType<MenuGolemBuilder>> GOLEM_BUILDER =
            MENUS.register("golem_builder", () -> menu(MenuGolemBuilder::new));

    public static final RegistryObject<MenuType<MenuGolemLogistics>> GOLEM_LOGISTICS =
            MENUS.register("golem_logistics", () -> menu(MenuGolemLogistics::new));

    public static final RegistryObject<MenuType<MenuThaumatorium>> THAUMATORIUM =
            MENUS.register("thaumatorium", () -> menu(MenuThaumatorium::new));

    public static final RegistryObject<MenuType<MenuVoidSiphon>> VOID_SIPHON =
            MENUS.register("void_siphon", () -> menu(MenuVoidSiphon::new));

    public static final RegistryObject<MenuType<MenuSealBase>> SEAL =
            MENUS.register("seal", () -> menu(MenuSealBase::new));

    public static final RegistryObject<MenuType<MenuFocusPouch>> FOCUS_POUCH =
            MENUS.register("focus_pouch", () -> menu(MenuFocusPouch::new));

    public static final RegistryObject<MenuType<MenuPech>> PECH =
            MENUS.register("pech", () -> menu(MenuPech::new));

    public static final RegistryObject<MenuType<MenuTurretBasic>> TURRET_BASIC =
            MENUS.register("turret_basic", () -> menu(MenuTurretBasic::new));

    public static final RegistryObject<MenuType<MenuTurretAdvanced>> TURRET_ADVANCED =
            MENUS.register("turret_advanced", () -> menu(MenuTurretAdvanced::new));

    public static final RegistryObject<MenuType<MenuArcaneBore>> ARCANE_BORE =
            MENUS.register("arcane_bore", () -> menu(MenuArcaneBore::new));

    public static final RegistryObject<MenuType<MenuHandMirror>> HAND_MIRROR =
            MENUS.register("hand_mirror", () -> menu(MenuHandMirror::new));

    public static final RegistryObject<MenuType<MenuThaumostaticHarness>> THAUMOSTATIC_HARNESS =
            MENUS.register("thaumostatic_harness", () -> menu(MenuThaumostaticHarness::new));

    private TTMenus() {}

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
