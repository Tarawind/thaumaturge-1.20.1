package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.port.PortRegistryAccess;
import net.minecraftforge.registries.RegistryBuilder;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellAction;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellActionType;
import com.leclowndu93150.thaumaturge.content.spell.action.DamageAction;
import com.leclowndu93150.thaumaturge.content.spell.action.DispelAction;
import com.leclowndu93150.thaumaturge.content.spell.action.ErodeAction;
import com.leclowndu93150.thaumaturge.content.spell.action.ExplodeAction;
import com.leclowndu93150.thaumaturge.content.spell.action.ExtinguishAction;
import com.leclowndu93150.thaumaturge.content.spell.action.FreezeAction;
import com.leclowndu93150.thaumaturge.content.spell.action.FreezeWaterAction;
import com.leclowndu93150.thaumaturge.content.spell.action.GrowAction;
import com.leclowndu93150.thaumaturge.content.spell.action.HealAction;
import com.leclowndu93150.thaumaturge.content.spell.action.IgniteAction;
import com.leclowndu93150.thaumaturge.content.spell.action.KnockbackAction;
import com.leclowndu93150.thaumaturge.content.spell.action.MobEffectAction;
import com.leclowndu93150.thaumaturge.content.spell.action.PlaceBlockAction;
import com.leclowndu93150.thaumaturge.content.spell.action.PolluteAction;
import com.leclowndu93150.thaumaturge.content.spell.action.SapAction;
import com.leclowndu93150.thaumaturge.content.spell.action.TeleportAction;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class TTSpellActions {
    public static final DeferredRegister<SpellActionType<?>> ACTIONS =
            DeferredRegister.create(SpellActionType.REGISTRY_KEY, TTIds.MODID);

    static {
        ACTIONS.makeRegistry(RegistryBuilder::new);
    }

    public static final RegistryObject<SpellActionType<DamageAction>> DAMAGE =
            register("damage", DamageAction.CODEC);
    public static final RegistryObject<SpellActionType<IgniteAction>> IGNITE =
            register("ignite", IgniteAction.CODEC);
    public static final RegistryObject<SpellActionType<FreezeAction>> FREEZE =
            register("freeze", FreezeAction.CODEC);
    public static final RegistryObject<SpellActionType<MobEffectAction>> MOB_EFFECT =
            register("mob_effect", MobEffectAction.CODEC);
    public static final RegistryObject<SpellActionType<KnockbackAction>> KNOCKBACK =
            register("knockback", KnockbackAction.CODEC);
    public static final RegistryObject<SpellActionType<HealAction>> HEAL =
            register("heal", HealAction.CODEC);
    public static final RegistryObject<SpellActionType<ExtinguishAction>> EXTINGUISH =
            register("extinguish", ExtinguishAction.CODEC);
    public static final RegistryObject<SpellActionType<TeleportAction>> TELEPORT =
            register("teleport", TeleportAction.CODEC);
    // Parked: the wind-charge projectile is 1.20.5+, so there is no wind burst action here.
    public static final RegistryObject<SpellActionType<ExplodeAction>> EXPLODE =
            register("explode", ExplodeAction.CODEC);
    public static final RegistryObject<SpellActionType<PlaceBlockAction>> PLACE_BLOCK =
            register("place_block", PlaceBlockAction.CODEC);
    public static final RegistryObject<SpellActionType<FreezeWaterAction>> FREEZE_WATER =
            register("freeze_water", FreezeWaterAction.CODEC);
    public static final RegistryObject<SpellActionType<GrowAction>> GROW =
            register("grow", GrowAction.CODEC);
    public static final RegistryObject<SpellActionType<ErodeAction>> ERODE =
            register("erode", ErodeAction.CODEC);
    public static final RegistryObject<SpellActionType<SapAction>> SAP =
            register("sap", SapAction.CODEC);
    public static final RegistryObject<SpellActionType<PolluteAction>> POLLUTE =
            register("pollute", PolluteAction.CODEC);
    public static final RegistryObject<SpellActionType<DispelAction>> DISPEL =
            register("dispel", DispelAction.CODEC);

    private TTSpellActions() {}

    private static <A extends SpellAction> RegistryObject<SpellActionType<A>> register(
            String path, MapCodec<A> codec) {
        return ACTIONS.register(path, () -> new SpellActionType<>(codec));
    }

    public static Registry<SpellActionType<?>> registry() {
        return PortRegistryAccess.registry(SpellActionType.REGISTRY_KEY);
    }

    public static void register(IEventBus modBus) {
        ACTIONS.register(modBus);
    }
}
