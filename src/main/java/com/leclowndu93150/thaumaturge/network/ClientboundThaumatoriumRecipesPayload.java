package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import java.util.List;
import com.leclowndu93150.thaumaturge.port.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.port.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.port.StreamCodec;
import com.leclowndu93150.thaumaturge.port.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record ClientboundThaumatoriumRecipesPayload(int containerId, List<Entry> entries)
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundThaumatoriumRecipesPayload> TYPE =
            new CustomPacketPayload.Type<>(TTIds.rl("thaumatorium_recipes"));

    public record Entry(ResourceLocation id, ItemStack output, boolean queued, AspectList aspects) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                com.leclowndu93150.thaumaturge.port.PortCodecs.RESOURCE_LOCATION,
                Entry::id,
                com.leclowndu93150.thaumaturge.port.PortCodecs.ITEM_STACK,
                Entry::output,
                ByteBufCodecs.BOOL,
                Entry::queued,
                AspectList.STREAM_CODEC,
                Entry::aspects,
                Entry::new);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundThaumatoriumRecipesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    ClientboundThaumatoriumRecipesPayload::containerId,
                    Entry.STREAM_CODEC.apply(ByteBufCodecs.list()),
                    ClientboundThaumatoriumRecipesPayload::entries,
                    ClientboundThaumatoriumRecipesPayload::new);

    @Override
    public CustomPacketPayload.Type<ClientboundThaumatoriumRecipesPayload> type() {
        return TYPE;
    }
}
