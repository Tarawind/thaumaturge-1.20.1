package com.leclowndu93150.thaumaturge.port.event;

import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Event;

public class LevelTickEvent extends Event {

    public final Level level;

    public LevelTickEvent(Level level) {
        this.level = level;
    }

    public Level getLevel() {
        return level;
    }

    public static class Pre extends LevelTickEvent {
        public Pre(Level level) {
            super(level);
        }
    }

    public static class Post extends LevelTickEvent {
        public Post(Level level) {
            super(level);
        }
    }
}
