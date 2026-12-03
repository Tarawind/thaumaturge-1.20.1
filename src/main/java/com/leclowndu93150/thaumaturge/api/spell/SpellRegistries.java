package com.leclowndu93150.thaumaturge.api.spell;

import com.leclowndu93150.thaumaturge.port.PortCodecs;
import com.leclowndu93150.thaumaturge.port.PortRegistryAccess;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellAction;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellActionType;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.fx.SpellFxStyle;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;

/**
 * Access to the code registries of the spell system and the dispatch codecs built on them.
 *
 * @apiNote {@link #bind} is called once by Thaumaturge during mod construction. Addons register
 *          into the registries through their keys and never call it.
 * @since 1.0.0
 */
public final class SpellRegistries {
    // 1.20.1 loads datapack registries with the server or level, so the keys are kept and resolved on demand.
    private static net.minecraft.resources.ResourceKey<? extends Registry<SpellBehaviorType<?>>> behaviors;
    private static net.minecraft.resources.ResourceKey<? extends Registry<SpellActionType<?>>> actions;
    private static net.minecraft.resources.ResourceKey<? extends Registry<SpellFxStyle>> fxStyles;

    /** Decodes a behaviour by its {@code type} field. Usable once the registries are bound. */
    public static final Codec<SpellBehavior> BEHAVIOR_CODEC = PortCodecs.lazy(() ->
            PortRegistryAccess.staticCodec(behaviors).dispatch(SpellBehavior::type, type -> type.codec().codec()));

    /** Decodes an affinity action by its {@code type} field. Usable once the registries are bound. */
    public static final Codec<SpellAction> ACTION_CODEC = PortCodecs.lazy(() ->
            PortRegistryAccess.staticCodec(actions).dispatch(SpellAction::type, type -> type.codec().codec()));

    private SpellRegistries() {}

    /**
     * Binds the registries.
     *
     * @param behaviorRegistry the behaviour type registry
     * @param actionRegistry   the action type registry
     * @param fxRegistry       the effect style registry
     * @throws IllegalStateException when already bound
     */
    public static void bind(
            net.minecraft.resources.ResourceKey<? extends Registry<SpellBehaviorType<?>>> behaviorRegistry,
            net.minecraft.resources.ResourceKey<? extends Registry<SpellActionType<?>>> actionRegistry,
            net.minecraft.resources.ResourceKey<? extends Registry<SpellFxStyle>> fxRegistry) {
        if (behaviors != null) {
            throw new IllegalStateException("SpellRegistries already bound");
        }
        behaviors = behaviorRegistry;
        actions = actionRegistry;
        fxStyles = fxRegistry;
    }

    /**
     * The behaviour type registry.
     *
     * @return the registry
     * @throws IllegalStateException before binding
     */
    public static Registry<SpellBehaviorType<?>> behaviors() {
        return com.leclowndu93150.thaumaturge.port.PortRegistryAccess.registry(bound(behaviors));
    }

    /**
     * The action type registry.
     *
     * @return the registry
     * @throws IllegalStateException before binding
     */
    public static Registry<SpellActionType<?>> actions() {
        return com.leclowndu93150.thaumaturge.port.PortRegistryAccess.registry(bound(actions));
    }

    /**
     * The effect style registry.
     *
     * @return the registry
     * @throws IllegalStateException before binding
     */
    public static Registry<SpellFxStyle> fxStyles() {
        return com.leclowndu93150.thaumaturge.port.PortRegistryAccess.registry(bound(fxStyles));
    }

    private static <T> net.minecraft.resources.ResourceKey<? extends Registry<T>> bound(
            net.minecraft.resources.ResourceKey<? extends Registry<T>> key) {
        if (key == null) {
            throw new IllegalStateException("SpellRegistries used before Thaumaturge bound them");
        }
        return key;
    }
}
