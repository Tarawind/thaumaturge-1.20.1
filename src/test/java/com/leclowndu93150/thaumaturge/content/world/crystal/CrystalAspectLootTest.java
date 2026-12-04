package com.leclowndu93150.thaumaturge.content.world.crystal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.taint.item.ItemEssentiaCrystal;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import org.junit.jupiter.api.Test;

/**
 * Pins the shipped loot tables to the aspect each one drops.
 *
 * <p>Mining any cluster used to drop an aspectless stack ("Unknown Vis Crystal") because the port's stand-in for the
 * 1.21 component function did nothing. These tests read the tables that ship in the jar, so a table that loses its
 * aspect function fails the build instead of only showing up in game.
 *
 * <p>The hover name is not asserted here because this JVM cannot build the item (Forge's {@code Item} constructor
 * writes to a frozen registry, and the item lookup falls back to air), so the resolved name is read off a live
 * server's loot message instead - see {@code STATUS.md}.
 */
class CrystalAspectLootTest {
    private static final String CRYSTAL_ITEM = "thaumaturge:essentia_crystal";
    private static final String ASPECT_FUNCTION = "thaumaturge:crystal_aspect";

    @Test
    void everyCrystalBlockTableStampsTheAspectItDrops() {
        for (String aspect : List.of("aer", "ignis", "aqua", "terra", "ordo", "perditio", "vitium")) {
            assertEquals("thaumaturge:" + aspect, crystalAspect(table("blocks/crystal_" + aspect)), aspect);
        }
    }

    @Test
    void taintRockAndThaumicSlimeDropAFluxCrystal() {
        assertEquals("thaumaturge:vitium", crystalAspect(table("blocks/taint_rock")));
        assertEquals("thaumaturge:vitium", crystalAspect(table("entities/thaumic_slime")));
    }

    @Test
    void applyWritesTheAspectToTheDroppedStack() {
        LootContext context = context(Optional.of(holder("terra")));

        // This stack is air: the test JVM cannot register items. The function is item-agnostic, so this pins the
        // component write, not an item-type guard.
        ItemStack stack = new ItemStack(TTItems.ESSENTIA_CRYSTAL.get());
        ItemStack result = new SetCrystalAspectFunction(key("terra")).apply(stack, context);

        assertSame(stack, result);
        assertEquals("thaumaturge:terra", stack.getOrCreateTag().getCompound("crystal_aspect").getString("aspect"));
        assertEquals(Optional.of(key("terra")), ItemEssentiaCrystal.aspectOf(stack).unwrapKey());
    }

    @Test
    void applyLeavesTheStackAloneWhenTheAspectIsMissing() {
        LootContext context = context(Optional.empty());

        ItemStack stack = new ItemStack(TTItems.ESSENTIA_CRYSTAL.get());
        new SetCrystalAspectFunction(key("terra")).apply(stack, context);

        assertNull(stack.getTag());
    }

    @Test
    void serializerWritesTheAspectItReads() {
        ResourceKey<IAspect> terra = key("terra");
        SetCrystalAspectFunction function = new SetCrystalAspectFunction(terra);

        JsonObject json = new JsonObject();
        SetCrystalAspectFunction.SERIALIZER.serialize(json, function, null);

        assertEquals("thaumaturge:terra", json.get("aspect").getAsString());
        assertEquals(terra, SetCrystalAspectFunction.SERIALIZER.deserialize(json, null).aspect());
    }

    private static ResourceKey<IAspect> key(String path) {
        return ResourceKey.create(IAspect.REGISTRY_KEY, TTIds.rl(path));
    }

    private static Holder.Reference<IAspect> holder(String path) {
        HolderOwner<IAspect> owner = new HolderOwner<>() {};
        return Holder.Reference.createStandAlone(owner, key(path));
    }

    @SuppressWarnings("unchecked")
    private static LootContext context(Optional<Holder.Reference<IAspect>> resolved) {
        ServerLevel level = mock(ServerLevel.class);
        RegistryAccess access = mock(RegistryAccess.class);
        HolderLookup.RegistryLookup<IAspect> lookup = mock(HolderLookup.RegistryLookup.class);
        when(level.registryAccess()).thenReturn(access);
        when(access.lookupOrThrow(IAspect.REGISTRY_KEY)).thenReturn(lookup);
        when(lookup.get(key("terra"))).thenReturn(resolved);
        LootContext context = mock(LootContext.class);
        when(context.getLevel()).thenReturn(level);
        return context;
    }

    /** The aspect named by the table's crystal entry, failing when it has none. */
    private static String crystalAspect(JsonObject table) {
        for (JsonElement pool : table.getAsJsonArray("pools")) {
            for (JsonElement entry : pool.getAsJsonObject().getAsJsonArray("entries")) {
                JsonObject item = entry.getAsJsonObject();
                if (!CRYSTAL_ITEM.equals(stringOrNull(item, "name"))) {
                    continue;
                }
                for (JsonElement function : item.getAsJsonArray("functions")) {
                    JsonObject functionObject = function.getAsJsonObject();
                    if (ASPECT_FUNCTION.equals(stringOrNull(functionObject, "function"))) {
                        return stringOrNull(functionObject, "aspect");
                    }
                }
                fail("no " + ASPECT_FUNCTION + " function on the " + CRYSTAL_ITEM + " entry");
            }
        }
        fail("no " + CRYSTAL_ITEM + " entry");
        return null;
    }

    private static String stringOrNull(JsonObject object, String name) {
        JsonElement value = object.get(name);
        return value == null || value.isJsonNull() ? null : value.getAsString();
    }

    private static JsonObject table(String path) {
        String resource = "/data/thaumaturge/loot_tables/" + path + ".json";
        try (InputStream in = CrystalAspectLootTest.class.getResourceAsStream(resource)) {
            assertNotNull(in, resource);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
