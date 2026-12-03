package com.leclowndu93150.thaumaturge.debug.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.debug.UiTourLayout;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;
import com.leclowndu93150.thaumaturge.port.PacketDistributor;
import com.leclowndu93150.thaumaturge.port.PortUtil;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

/**
 * The client UI tour asks the server to build the stage ({@link #STAGE}) or to stand the player in front of one of the
 * tour blocks ({@code 0..n}). Staging runs on the server because a dedicated server owns the level and the real player;
 * the client cannot reach either one.
 *
 * <p>Debug tooling only: the handler ignores the request unless {@code -Dthaumaturge.uitour=true} is set on the server
 * and the sender is an operator.
 */
public record ServerboundUiTourPayload(int step) implements CustomPacketPayload {
    /** Builds the platform and moves the player onto it. */
    public static final int STAGE = -1;
    /** Uses the ordinary Thaumonomicon through the item's own {@code use}, the path a player takes. */
    public static final int USE_BOOK = -2;
    /** Uses the creative-only cheat Thaumonomicon, which grants every research entry. */
    public static final int CHEAT_BOOK = -3;
    /** Close-up camera: {@code CLOSEUP_BASE + park station} stands the player two blocks from that station's block. */
    public static final int CLOSEUP_BASE = 1000;

    public static final Type<ServerboundUiTourPayload> TYPE = new Type<>(TTIds.rl("ui_tour"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundUiTourPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, ServerboundUiTourPayload::step, ServerboundUiTourPayload::new);

    public static void handle(ServerboundUiTourPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!PortUtil.flag(UiTourLayout.PROPERTY)
                    || !(context.player() instanceof ServerPlayer player)
                    || !player.hasPermissions(2)) {
                return;
            }
            if (payload.step() == STAGE) {
                UiTourLayout.logGolemTraitState("server");
                UiTourLayout.stage(player);
                // Staging rebuilds every station and both walls, so the ack only goes out once the park exists; the
                // camera waits for it rather than guessing a delay.
                PacketDistributor.sendToPlayer(player, new ClientboundUiTourStagedPayload());
            } else if (payload.step() == USE_BOOK || payload.step() == CHEAT_BOOK) {
                UiTourLayout.useBook(player, payload.step() == CHEAT_BOOK);
            } else if (payload.step() >= CLOSEUP_BASE) {
                UiTourLayout.standCloseAt(player, payload.step() - CLOSEUP_BASE);
            } else {
                UiTourLayout.standAt(player, payload.step());
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
