package com.leclowndu93150.thaumaturge.debug;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.server.command.TTCommandRoot;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * {@code /thaumaturge persist prepare <player>} writes the persisted state and prints it; {@code ... report <player>}
 * prints the same keys without writing. Run prepare, stop the server, start it again, run report: any key that changed
 * is a store that did not survive.
 */
@EventBusSubscriber(modid = TTIds.MODID)
public final class PersistCheckCommand {
    private PersistCheckCommand() {}

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(TTCommandRoot.root()
                .then(Commands.literal("persist")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("prepare")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> run(context, true))))
                        .then(Commands.literal("report")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> run(context, false))))));
    }

    private static int run(CommandContext<CommandSourceStack> context, boolean prepare)
            throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "player");
        CommandSourceStack source = context.getSource();
        ServerLevel level = (ServerLevel) player.level();
        // The probe always builds at the same place, so prepare and the report after a restart describe one spot.
        var spawn = level.getSharedSpawnPos();
        var anchor = new net.minecraft.core.BlockPos(spawn.getX(), level.getMaxBuildHeight() - 40, spawn.getZ());
        PersistCheck check = new PersistCheck(level, anchor, player);
        List<String> lines = prepare ? check.prepare() : check.report();
        source.sendSuccess(
                () -> Component.literal("persist " + (prepare ? "prepare" : "report") + " at " + anchor), false);
        for (String line : lines) {
            source.sendSuccess(() -> Component.literal(line), false);
        }
        source.sendSuccess(() -> Component.literal("persist: " + lines.size() + " values"), false);
        return lines.size();
    }
}
