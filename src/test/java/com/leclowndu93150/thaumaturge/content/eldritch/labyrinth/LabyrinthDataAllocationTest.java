package com.leclowndu93150.thaumaturge.content.eldritch.labyrinth;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

class LabyrinthDataAllocationTest {
    @Test
    void zeroAllocatorsAreClampedToOne() {
        JsonObject json = new JsonObject();
        json.add("mazes", new JsonArray());
        json.addProperty("next_id", 0);
        json.addProperty("next_region", 0);

        LabyrinthData data = LabyrinthData.CODEC.parse(JsonOps.INSTANCE, json).result().orElseThrow();

        assertEquals(1, data.nextId().value());
        assertEquals(1, data.nextRegion());
        assertEquals(0, data.size());
    }
}
