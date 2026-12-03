package com.leclowndu93150.thaumaturge.port;

import java.util.function.Supplier;
import net.minecraft.world.entity.player.Player;

public interface IPayloadContext extends Supplier<Player> {

    Player player();

    void enqueueWork(Runnable runnable);

    @Override
    default Player get() {
        return player();
    }

    default Player getPlayer() {
        return player();
    }
}
