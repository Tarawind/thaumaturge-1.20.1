package com.leclowndu93150.thaumaturge.content.item;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.Thaumaturge;
import com.leclowndu93150.thaumaturge.api.recipe.DustTrigger;
import com.leclowndu93150.thaumaturge.api.recipe.DustTriggerInput;
import com.leclowndu93150.thaumaturge.api.recipe.DustTriggerPlacement;
import com.leclowndu93150.thaumaturge.content.misc.TTActionBar;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerFx;
import com.leclowndu93150.thaumaturge.content.recipe.dust.DustTriggerSwapQueue;
import com.leclowndu93150.thaumaturge.content.research.ResearchProgressionEvents;
import com.leclowndu93150.thaumaturge.registry.TTRecipeTypes;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jspecify.annotations.Nullable;
import com.leclowndu93150.thaumaturge.port.recipe.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class SalisMundusItem extends Item {
    private static final int SWAP_DELAY_TICKS = 50;

    public SalisMundusItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Forge's pre-block hook, which runs before the clicked block's own use on both sides, standing or crouching. A
     * dust trigger has to win that race: a crafting table opens its menu and consumes the click first, so the powder
     * is never asked. Any block that consumes the click has the same problem; blocks that pass it through (bookshelf,
     * cauldron) already reached {@link #useOn}.
     *
     * <p>The client half always returns {@link InteractionResult#PASS}. It is not predicting the conversion: the
     * client has no research state to evaluate the gate with, and opening a menu there is a no-op, so predicting it
     * would buy nothing. The click is not lost either way, because the client builds and sends its use packet before
     * the prediction runs, so the server, where the trigger runs, always receives it.
     */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (context.getLevel().isClientSide()) {
            return InteractionResult.PASS;
        }
        return tryConvert(context);
    }

    /**
     * Vanilla-contract fallback: under Forge the hook above decides every click first, so this only runs when the
     * trigger did not match (and for non-Forge callers of {@link ItemStack#useOn}).
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide()) {
            Player player = context.getPlayer();
            if (player != null) {
                player.swing(context.getHand());
            }
            return InteractionResult.SUCCESS;
        }
        return tryConvert(context);
    }

    private static InteractionResult tryConvert(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        if (!player.mayUseItemAt(pos, context.getClickedFace(), stack)) {
            return InteractionResult.FAIL;
        }
        player.swing(context.getHand());
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }
        BlockState clicked = level.getBlockState(pos);
        DustTriggerInput input = new DustTriggerInput(stack, level, pos, clicked);
        Optional<DustTrigger> match =
                serverLevel.getRecipeManager().getRecipeFor(TTRecipeTypes.DUST_TRIGGER.get(), input, level);
        if (match.isEmpty()) {
            return InteractionResult.PASS;
        }
        DustTrigger trigger = match.get();
        ResourceLocation recipeId = recipeIdOf(serverLevel, trigger);
        if (!trigger.doesPassGate(player)) {
            Thaumaturge.LOGGER.debug(
                    "Salis Mundus trigger {} blocked by research gate {}",
                    recipeId,
                    trigger.researchGate().orElse(null));
            TTActionBar.sendPurple(player, "message.thaumaturge.salis_mundus.no_research");
            // Consume the click so the blocked conversion does not fall through to the block's menu.
            return InteractionResult.SUCCESS;
        }
        ItemStack result = trigger.assemble(input, level.registryAccess());
        if (result.isEmpty()) {
            return InteractionResult.PASS;
        }
        ItemStack consumed = stack.copyWithCount(1);
        DustTriggerPlacement placement = null;
        if (trigger.isMultiblock()) {
            placement = trigger.findPlacement(input);
            if (placement == null) {
                return InteractionResult.PASS;
            }
            trigger.execute(input, player, placement, context.getClickedFace());
        } else if (result.getItem() instanceof BlockItem blockItem) {
            DustTriggerSwapQueue.enqueuePlace(
                    serverLevel, pos, clicked, blockItem.getBlock().defaultBlockState(), SWAP_DELAY_TICKS);
        } else {
            DustTriggerSwapQueue.enqueueDrop(serverLevel, pos, clicked, result, SWAP_DELAY_TICKS);
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Vec3 hitWorld = context.getClickLocation();
            DustTriggerFx.emitUseBurst(serverLevel, serverPlayer, context.getHand(), pos);
            DustTriggerFx.emitTriggerSparkles(serverLevel, serverPlayer, pos, trigger, hitWorld, placement);
            serverPlayer.awardStat(Stats.ITEM_CRAFTED.get(result.getItem()), result.getCount());
            ResearchProgressionEvents.recordCrafted(serverPlayer, result);
            if (recipeId != null) {
                CriteriaTriggers.RECIPE_CRAFTED.trigger(serverPlayer, recipeId, List.of(consumed));
            }
        }
        level.playSound(
                null,
                pos,
                TTSounds.DUST.get(),
                SoundSource.PLAYERS,
                0.33F,
                1.0F + (float) level.getRandom().nextGaussian() * 0.05F);
        return InteractionResult.SUCCESS;
    }

    /**
     * Kept from the original mod: it only matters for the {@link #useOn} fallback, since {@link #onItemUseFirst}
     * already runs before the block at every posture.
     */
    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return true;
    }

    /**
     * 1.20.1 lookups hand back the recipe, not the recipe holder that carries its id, so resolve it once here to keep
     * the debug log and the recipe-crafted criterion pointing at the real recipe.
     */
    private static @Nullable ResourceLocation recipeIdOf(ServerLevel level, DustTrigger trigger) {
        RecipeManager manager = level.getRecipeManager();
        return manager.getRecipeIds()
                .filter(id -> manager.byKey(id).orElse(null) == trigger)
                .findFirst()
                .orElse(null);
    }
}
