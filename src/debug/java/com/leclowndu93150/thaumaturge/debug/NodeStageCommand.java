package com.leclowndu93150.thaumaturge.debug;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.Aspects;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.leclowndu93150.thaumaturge.server.command.TTCommandRoot;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Stages a fully charged aura node, which {@code /setblock} cannot do: a set block gets a bare node with a fraction of
 * one aspect, so a screenshot of it shows the smallest possible orb instead of the normal one. Debug builds only.
 */
@EventBusSubscriber(modid = TTIds.MODID)
public final class NodeStageCommand {
    private static final int DEFAULT_AMOUNT = 45;
    private static final int ASPECTS_PER_NODE = 3;

    private NodeStageCommand() {}

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(TTCommandRoot.root()
                .then(Commands.literal("node_stage")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .executes(ctx -> stage(ctx, DEFAULT_AMOUNT))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1, 500))
                                        .executes(ctx -> stage(ctx, IntegerArgumentType.getInteger(ctx, "amount")))))));
    }

    private static int stage(CommandContext<CommandSourceStack> ctx, int amount)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerLevel level = ctx.getSource().getLevel();
        BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
        BlockState state = TTBlocks.NODE.get().defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        if (!(level.getBlockEntity(pos) instanceof BlockEntityNode node)) {
            ctx.getSource().sendFailure(Component.literal("No node block entity at " + pos));
            return 0;
        }
        AspectList aspects = AspectList.EMPTY;
        int filled = 0;
        for (var key : java.util.List.of(
                TTAspects.AER, TTAspects.IGNIS, TTAspects.TERRA, TTAspects.AQUA, TTAspects.ORDO, TTAspects.PERDITIO)) {
            if (filled >= ASPECTS_PER_NODE) {
                break;
            }
            Holder<com.leclowndu93150.thaumaturge.api.aspect.IAspect> holder = Aspects.resolve(level, key);
            if (holder == null) {
                continue;
            }
            aspects = aspects.add(holder, amount);
            filled++;
        }
        final int staged = filled;
        node.setAspects(aspects);
        node.setChanged();
        ctx.getSource()
                .sendSuccess(
                        () -> Component.literal("Staged aura node at " + pos + " with " + staged + "x" + amount + " aspects"),
                        true);
        return filled;
    }
}
