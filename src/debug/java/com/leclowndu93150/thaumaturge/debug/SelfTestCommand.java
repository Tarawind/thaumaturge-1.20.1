package com.leclowndu93150.thaumaturge.debug;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.server.command.TTCommandRoot;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import javax.annotation.Nullable;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * {@code /thaumaturge selftest [step]} - runs the gameplay self-test in the calling dimension and prints one
 * PASS/FAIL line per step (also written to the server log, so it can be driven from RCON).
 */
@EventBusSubscriber(modid = TTIds.MODID)
public final class SelfTestCommand {
    private SelfTestCommand() {}

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(TTCommandRoot.root()
                .then(Commands.literal("selftest")
                        .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(context -> run(context, null, null))
                        .then(Commands.literal("as")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> run(
                                                context, null, EntityArgument.getPlayer(context, "player")))
                                        .then(Commands.argument("step", StringArgumentType.word())
                                                .executes(context -> run(
                                                        context,
                                                        StringArgumentType.getString(context, "step"),
                                                        EntityArgument.getPlayer(context, "player"))))))
                        .then(Commands.argument("step", StringArgumentType.word())
                                .executes(context -> run(
                                        context, StringArgumentType.getString(context, "step"), null)))));
    }

    /**
     * @param only one step name, or {@code null} for every step
     * @param subject the connected player to run as, or {@code null} for the cached {@code FakePlayer}
     */
    private static int run(
            CommandContext<CommandSourceStack> context, @Nullable String only, @Nullable ServerPlayer subject) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        // build the scratch platform in open sky so the harness can never carve up terrain near the caller
        var here = net.minecraft.core.BlockPos.containing(source.getPosition());
        var anchor = new net.minecraft.core.BlockPos(here.getX(), level.getMaxBuildHeight() - 40, here.getZ());
        var results = new SelfTest(level, anchor, subject).run(only);
        boolean failed = false;
        for (SelfTest.Result result : results) {
            failed |= result.status() == SelfTest.Status.FAIL;
            source.sendSuccess(() -> Component.literal(result.line()), false);
        }
        int passed = (int) results.stream().filter(r -> r.status() == SelfTest.Status.PASS).count();
        String summary = "selftest: " + passed + "/" + results.size() + " passed"
                + (subject == null ? " (fake player)" : " (as " + subject.getGameProfile().getName() + ")");
        source.sendSuccess(() -> Component.literal(summary), true);
        return failed ? 0 : results.size();
    }
}
