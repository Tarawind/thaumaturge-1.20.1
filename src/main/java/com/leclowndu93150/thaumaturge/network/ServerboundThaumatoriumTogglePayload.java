package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.BlockEntityThaumatorium;
import com.leclowndu93150.thaumaturge.content.essentia.thaumatorium.MenuThaumatorium;
import net.minecraft.core.BlockPos;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.leclowndu93150.thaumaturge.port.IPayloadContext;

public record ServerboundThaumatoriumTogglePayload(BlockPos pos, ResourceLocation recipeId)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerboundThaumatoriumTogglePayload> TYPE =
            new CustomPacketPayload.Type<>(TTIds.rl("thaumatorium_toggle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundThaumatoriumTogglePayload> STREAM_CODEC =
            StreamCodec.composite(
                    com.leclowndu93150.thaumaturge.port.PortCodecs.BLOCK_POS,
                    ServerboundThaumatoriumTogglePayload::pos,
                    com.leclowndu93150.thaumaturge.port.PortCodecs.RESOURCE_LOCATION,
                    ServerboundThaumatoriumTogglePayload::recipeId,
                    ServerboundThaumatoriumTogglePayload::new);

    public static void handle(ServerboundThaumatoriumTogglePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            BlockEntityThaumatorium machine = BlockMenuGuard.target(context, payload.pos(), MenuThaumatorium.class);
            if (machine != null
                    && context.player() instanceof ServerPlayer player
                    && player.level() instanceof ServerLevel level) {
                machine.toggleRecipe(level, player, payload.recipeId());
            }
        });
    }

    @Override
    public CustomPacketPayload.Type<ServerboundThaumatoriumTogglePayload> type() {
        return TYPE;
    }
}
