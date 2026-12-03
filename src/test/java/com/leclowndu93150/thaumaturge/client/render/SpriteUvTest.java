package com.leclowndu93150.thaumaturge.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class SpriteUvTest {
    @Test
    void normalisedCoordinatesLandOnTheSpritesEdgesAndMiddle() {
        float u0 = 0.25F;
        float u1 = 0.375F;
        assertEquals(u0, SpriteUv.map(0.0F, u0, u1), 1.0E-6F);
        assertEquals(u1, SpriteUv.map(1.0F, u0, u1), 1.0E-6F);
        assertEquals((u0 + u1) / 2.0F, SpriteUv.map(0.5F, u0, u1), 1.0F / 1024.0F);
    }

    /** Guards the 1.1.9 regression: production code must not feed 0..1 values to the 0..16 sprite helpers. */
    @Test
    void productionCodeDoesNotCallTheAssetSpaceSpriteHelpers() throws IOException {
        List<String> offenders = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                List<String> lines = Files.readAllLines(file);
                for (int i = 0; i < lines.size(); i++) {
                    String line = lines.get(i);
                    if (line.contains(".getU(") || line.contains(".getV(")) {
                        offenders.add(file + ":" + (i + 1) + ": " + line.trim());
                    }
                }
            }
        }
        assertTrue(offenders.isEmpty(), "use SpriteUv instead of TextureAtlasSprite#getU/getV: " + offenders);
    }
}
