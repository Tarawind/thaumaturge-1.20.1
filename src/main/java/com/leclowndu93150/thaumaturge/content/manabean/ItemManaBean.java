package com.leclowndu93150.thaumaturge.content.manabean;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTEffectTags;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public final class ItemManaBean extends Item {
    private static final int EFFECT_AMPLIFIER = 0;
    private static final double INSTANT_HEALTH_FACTOR = 1.0;
    private static final int EFFECT_BASE_DURATION = 160;
    private static final int EFFECT_EXTRA_DURATION = 80;
    private static final float GRANT_CHANCE = 0.25F;

    public ItemManaBean(Properties properties) {
        super(properties);
    }

    public static @Nullable Holder<IAspect> aspectOf(ItemStack stack) {
        AspectInstance stored = TTDataComponents.CRYSTAL_ASPECT.get().get(stack);
        return stored == null ? null : stored.aspect();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level instanceof ServerLevel serverLevel && entity instanceof ServerPlayer player) {
            RandomSource random = serverLevel.getRandom();
            Optional<MobEffect> rolled = serverLevel
                    .registryAccess()
                    .lookupOrThrow(TTEffectTags.MANA_BEAN_EFFECTS.registry())
                    .get(TTEffectTags.MANA_BEAN_EFFECTS)
                    .flatMap(set -> set.getRandomElement(random).map(net.minecraft.core.Holder::value));
            rolled.ifPresent(effect -> {
                if (effect.isInstantenous()) {
                    effect
                            .applyInstantenousEffect(player, player, player, EFFECT_AMPLIFIER, INSTANT_HEALTH_FACTOR);
                } else {
                    player.addEffect(new MobEffectInstance(
                            effect, EFFECT_BASE_DURATION + random.nextInt(EFFECT_EXTRA_DURATION), 0));
                }
            });
            Holder<IAspect> aspect = aspectOf(stack);
            if (aspect != null && random.nextFloat() < GRANT_CHANCE) {
                AspectPools.grant(player, aspect, 1);
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thaumaturge.mana_bean.plant").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level instanceof ServerLevel serverLevel && !TTDataComponents.CRYSTAL_ASPECT.get().has(stack)) {
            assignRandomAspect(stack, serverLevel);
        }
    }

    private static void assignRandomAspect(ItemStack stack, ServerLevel level) {
        Holder<IAspect> aspect = RandomAspectFunction.roll(level.registryAccess(), level.getRandom());
        if (aspect != null) {
            TTDataComponents.CRYSTAL_ASPECT.get().set(stack, new AspectInstance(aspect, 1));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockPos logPos = context.getClickedPos();
        if (!BlockManaPod.isPodSupport(level, logPos)) {
            return InteractionResult.PASS;
        }
        Direction face = context.getClickedFace();
        if (!BlockManaPod.canPlantAt(level, logPos, face)) {
            // Clicking a log with a bean means "plant here"; refusing with PASS would fall through to eating it.
            player.displayClientMessage(Component.translatable("message.thaumaturge.mana_bean.no_room"), true);
            return InteractionResult.FAIL;
        }
        boolean side = face.getAxis().isHorizontal();
        BlockPos podPos = side ? logPos.relative(face) : logPos.below();
        Direction mount = side ? face.getOpposite() : Direction.UP;
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        level.setBlock(podPos, BlockManaPod.placementState(level, podPos, mount), 3);
        if (level.getBlockEntity(podPos) instanceof BlockEntityManaPod pod) {
            Holder<IAspect> aspect = aspectOf(context.getItemInHand());
            if (aspect != null) {
                pod.setAspect(aspect.unwrapKey().orElse(null));
            }
        }
        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
