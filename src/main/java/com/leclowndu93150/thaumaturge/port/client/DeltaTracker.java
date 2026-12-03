package com.leclowndu93150.thaumaturge.port.client;

public interface DeltaTracker {

    float getGameTimeDeltaTicks();

    float getGameTimeDeltaPartialTick(boolean ignoreFreeze);

    float getRealtimeDeltaTicks();

    /** 1.20.1 hands overlays a bare partial tick; this wraps it in the 1.21 type the layers use. */
    static DeltaTracker of(float partialTick) {
        return new DeltaTracker() {
            @Override
            public float getGameTimeDeltaTicks() {
                return 1.0F;
            }

            @Override
            public float getGameTimeDeltaPartialTick(boolean ignoreFreeze) {
                return partialTick;
            }

            @Override
            public float getRealtimeDeltaTicks() {
                return 1.0F;
            }
        };
    }

    DeltaTracker ZERO = new DeltaTracker() {
        @Override
        public float getGameTimeDeltaTicks() {
            return 0.0F;
        }

        @Override
        public float getGameTimeDeltaPartialTick(boolean ignoreFreeze) {
            return 1.0F;
        }

        @Override
        public float getRealtimeDeltaTicks() {
            return 0.0F;
        }
    };
}
