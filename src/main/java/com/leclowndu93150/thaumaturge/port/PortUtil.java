package com.leclowndu93150.thaumaturge.port;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class PortUtil {

    private static final java.util.Map<java.util.UUID, ResourceLocation> MODIFIER_IDS =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static RegistryAccess builtin;

    private PortUtil() {
    }

    /**
     * 1.21 names an attribute modifier by a {@code ResourceLocation}; 1.20.1 keeps a UUID plus a display name. Both are
     * minted together here so {@link #modifierId} can answer exactly instead of parsing a display string.
     */
    public static AttributeModifier modifier(
            ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        java.util.UUID uuid = uuid(id);
        MODIFIER_IDS.putIfAbsent(uuid, id);
        return new AttributeModifier(uuid, id.toString(), amount, operation);
    }

    /** @return the 1.21 id of a modifier minted by {@link #modifier}, or {@code null} for a foreign modifier. */
    public static ResourceLocation modifierId(AttributeModifier modifier) {
        return MODIFIER_IDS.get(modifier.getId());
    }

    /** Stable UUID for a 1.21-style id, so the same id always names the same modifier. */
    public static java.util.UUID uuid(net.minecraft.resources.ResourceLocation id) {
        return java.util.UUID.nameUUIDFromBytes(id.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /**
     * Reads a switch property. {@link Boolean#getBoolean} only accepts {@code true}/{@code false}, so a launch that
     * passes {@code -Dname=1} silently disables the feature; this accepts both spellings.
     */
    public static boolean flag(String name) {
        return flag(name, false);
    }

    /** As {@link #flag(String)}, with the value used when the property is absent. */
    public static boolean flag(String name, boolean fallback) {
        String value = System.getProperty(name);
        if (value == null) {
            return fallback;
        }
        return value.equalsIgnoreCase("true") || value.equals("1");
    }

    public static RegistryAccess registries() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return PortRegistryAccess.forgeAware(server.registryAccess());
        }
        RegistryAccess client = ClientHook.registries();
        if (client != null) {
            return PortRegistryAccess.forgeAware(client);
        }
        if (builtin == null) {
            builtin = PortRegistryAccess.forgeAware(
                    RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
        }
        return builtin;
    }

    private static final net.minecraft.resources.ResourceKey<
                    net.minecraft.core.Registry<net.minecraft.world.item.crafting.Recipe<?>>>
            RECIPE_REGISTRY = net.minecraft.resources.ResourceKey.createRegistryKey(
                    new net.minecraft.resources.ResourceLocation("minecraft", "recipe"));

    /** 1.20.1 has no recipe registry, but the API passes recipes around as keys; this mints one. */
    public static net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> recipeKey(
            net.minecraft.resources.ResourceLocation id) {
        return net.minecraft.resources.ResourceKey.create(RECIPE_REGISTRY, id);
    }

    private static final class ClientHook {
        private ClientHook() {
        }

        static RegistryAccess registries() {
            if (!FMLEnvironment.dist.isClient()) {
                return null;
            }
            net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
            // The connection carries the registries the server sent during login; the level only exists after it.
            // Recipes and payloads are decoded in that window, so the connection comes first.
            if (minecraft.getConnection() != null) {
                return minecraft.getConnection().registryAccess();
            }
            return minecraft.level != null ? minecraft.level.registryAccess() : null;
        }
    }
}
