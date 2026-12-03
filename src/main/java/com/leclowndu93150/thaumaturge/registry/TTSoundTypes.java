package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.port.DeferredSoundType;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;

/**
 * Block sound types built from a single event. Every slot uses the same sound, which is what these blocks did before.
 */
public final class TTSoundTypes {
    public static final SoundType GORE = soundType(0.5F, 1.0F, TTSounds.GORE);
    public static final SoundType CRYSTAL = soundType(0.5F, 1.0F, TTSounds.CRYSTAL);
    public static final SoundType JAR = soundType(0.5F, 1.0F, TTSounds.JAR);
    public static final SoundType URN = soundType(0.5F, 1.5F, TTSounds.URNBREAK);

    private TTSoundTypes() {}

    private static SoundType soundType(float volume, float pitch, Supplier<SoundEvent> sound) {
        return new DeferredSoundType(volume, pitch, sound, sound, sound, sound, sound);
    }
}
