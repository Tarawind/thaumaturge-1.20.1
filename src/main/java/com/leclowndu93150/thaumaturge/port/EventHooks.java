package com.leclowndu93150.thaumaturge.port;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.event.ForgeEventFactory;

public final class EventHooks {

    private EventHooks() {
    }

    @Nullable
    public static SpawnGroupData finalizeMobSpawn(Mob mob, ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType reason, @Nullable SpawnGroupData spawnData) {
        return ForgeEventFactory.onFinalizeSpawn(mob, level, difficulty, reason, spawnData, null);
    }

    /**
     * 1.21 listeners may retime the conversion; 1.20.1 keeps {@code Zombie.conversionTime} private, so the
     * timer handed to the event is discarded.
     */
    public static boolean canLivingConvert(LivingEntity entity, EntityType<?> outcome) {
        return !net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
                new net.minecraftforge.event.entity.living.LivingConversionEvent.Pre(
                        entity, (EntityType<? extends LivingEntity>) outcome, timer -> {}));
    }

    public static boolean canEntityGrief(Level level, @Nullable Entity entity) {
        return ForgeEventFactory.getMobGriefingEvent(level, entity);
    }

    public static boolean onBlockPlace(Player player, net.minecraftforge.common.util.BlockSnapshot snapshot, Direction face) {
        return false;
    }
}
