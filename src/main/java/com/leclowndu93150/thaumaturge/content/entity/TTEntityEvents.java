package com.leclowndu93150.thaumaturge.content.entity;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.registry.TTBiomeTags;
import com.leclowndu93150.thaumaturge.registry.TTEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Where each Thaumaturge mob may spawn. 1.20.1 has no spawn-placement event, so these are written during common setup,
 * which is also where the mod bus posts that.
 */
@EventBusSubscriber(modid = TTIds.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class TTEntityEvents {
    private static final Heightmap.Types HEIGHTMAP = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;

    private TTEntityEvents() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            SpawnPlacements.register(
                    TTEntities.WISP.get(),
                    SpawnPlacements.Type.NO_RESTRICTIONS,
                    HEIGHTMAP,
                    WispEntity::checkWispSpawnRules);
            onGround(
                    TTEntities.BRAINY_ZOMBIE.get(),
                    (type, level, reason, pos, random) -> !level.getBiome(pos).is(TTBiomeTags.IS_TAINTED)
                            && Monster.checkMonsterSpawnRules(type, level, reason, pos, random));
            onGround(TTEntities.BRAINY_HUSK.get(), Monster::checkMonsterSpawnRules);
            onGround(TTEntities.GIANT_BRAINY_ZOMBIE.get(), Monster::checkMonsterSpawnRules);
            onGround(TTEntities.PECH.get(), EntityPech::checkPechSpawnRules);
            onGround(TTEntities.ELDRITCH_CRAB.get(), Monster::checkMonsterSpawnRules);
            onGround(TTEntities.INHABITED_ZOMBIE.get(), EntityInhabitedZombie::checkInhabitedSpawnRules);
            onGround(TTEntities.ELDRITCH_GUARDIAN.get(), EntityEldritchGuardian::checkGuardianSpawnRules);
            onGround(TTEntities.CULTIST_KNIGHT.get(), Monster::checkAnyLightMonsterSpawnRules);
            onGround(TTEntities.CULTIST_CLERIC.get(), Monster::checkAnyLightMonsterSpawnRules);
            onGround(TTEntities.FIRE_BAT.get(), EntityFireBat::checkFireBatSpawnRules);
            onGround(TTEntities.THAUMIC_SLIME.get(), ThaumicSlime::checkSpawnRules);
            onGround(TTEntities.TAINTACLE.get(), AbstractTaintacle::checkTaintacleSpawnRules);
        });
    }

    private static <T extends Mob> void onGround(EntityType<T> type, SpawnPlacements.SpawnPredicate<T> predicate) {
        SpawnPlacements.register(type, SpawnPlacements.Type.ON_GROUND, HEIGHTMAP, predicate);
    }
}
