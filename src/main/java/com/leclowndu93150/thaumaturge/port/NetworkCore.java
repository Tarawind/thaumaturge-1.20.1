package com.leclowndu93150.thaumaturge.port;

import com.leclowndu93150.thaumaturge.port.PortUtil;
import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkCore {

    private static final String VERSION = "1";
    private static final Map<ResourceLocation, StreamCodec<RegistryFriendlyByteBuf, ?>> CODECS = new HashMap<>();
    private static final Map<ResourceLocation, BiConsumer<Object, IPayloadContext>> CLIENT_HANDLERS = new HashMap<>();
    private static final Map<ResourceLocation, BiConsumer<Object, IPayloadContext>> SERVER_HANDLERS = new HashMap<>();
    private static final Map<ResourceLocation, Boolean> CLIENTBOUND = new HashMap<>();
    /** The payload whose handler is running on this thread, so the work it enqueues can be attributed to it. */
    private static final ThreadLocal<ResourceLocation> CURRENT = new ThreadLocal<>();

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation("thaumaturge", "main"))
            .networkProtocolVersion(() -> VERSION)
            .clientAcceptedVersions(VERSION::equals)
            .serverAcceptedVersions(VERSION::equals)
            .simpleChannel();

    private static boolean initialised;

    private NetworkCore() {
    }

    public static synchronized void init() {
        if (initialised) {
            return;
        }
        initialised = true;
        // Forge's simple channel keys its codec by message class and keeps one index per class, so the two
        // directions must not share a class: with a shared one the sends resolved to the other direction's index and
        // the receiver aborted with "Invalid packet received, aborting connection".
        CHANNEL.messageBuilder(ClientboundPortPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ClientboundPortPacket::encode)
                .decoder(ClientboundPortPacket::new)
                .consumerMainThread((msg, ctx) -> handle(msg, ctx.get(), true))
                .add();
        CHANNEL.messageBuilder(ServerboundPortPacket.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ServerboundPortPacket::encode)
                .decoder(ServerboundPortPacket::new)
                .consumerMainThread((msg, ctx) -> handle(msg, ctx.get(), false))
                .add();
    }

    /** The codec a payload id was registered with, for the codec round-trip self test. */
    public static StreamCodec<RegistryFriendlyByteBuf, ?> codec(ResourceLocation id) {
        init();
        return CODECS.get(id);
    }

    /** Every registered payload id, so the codec pass can prove it covered all of them. */
    public static java.util.Set<ResourceLocation> ids() {
        init();
        return java.util.Set.copyOf(CODECS.keySet());
    }

    /** Whether a payload id is sent to clients; a test that pushes payloads must not push a serverbound one. */
    public static boolean isClientbound(ResourceLocation id) {
        init();
        return Boolean.TRUE.equals(CLIENTBOUND.get(id));
    }

    public static <T extends CustomPacketPayload> void register(
            NetworkDirection direction,
            CustomPacketPayload.Type<T> type,
            StreamCodec<RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, IPayloadContext> handler) {
        init();
        CODECS.put(type.id(), codec);
        CLIENTBOUND.put(type.id(), direction == NetworkDirection.PLAY_TO_CLIENT);
        if (direction == NetworkDirection.PLAY_TO_CLIENT) {
            CLIENT_HANDLERS.put(type.id(), (payload, ctx) -> handler.accept((T) payload, ctx));
        } else {
            SERVER_HANDLERS.put(type.id(), (payload, ctx) -> handler.accept((T) payload, ctx));
        }
    }

    private static <T extends CustomPacketPayload> byte[] encode(T payload) {
        @SuppressWarnings("unchecked")
        StreamCodec<RegistryFriendlyByteBuf, T> codec =
                (StreamCodec<RegistryFriendlyByteBuf, T>) CODECS.get(payload.type().id());
        if (codec == null) {
            throw new IllegalStateException("no codec registered for " + payload.type().id());
        }
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), PortUtil.registries());
        codec.encode(buf, payload);
        byte[] data = new byte[buf.readableBytes()];
        buf.readBytes(data);
        buf.release();
        // Counted here rather than at the call sites: every send path goes through this encoder.
        PacketStats.sent(payload.type().id());
        return data;
    }

    private static CustomPacketPayload decode(ResourceLocation id, byte[] data, FriendlyByteBuf parent) {
        StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload> codec =
                (StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload>) CODECS.get(id);
        if (codec == null) {
            throw new IllegalStateException("no codec registered for " + id);
        }
        try {
            return codec.decode(new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), PortUtil.registries()));
        } catch (RuntimeException error) {
            // A decode failure otherwise kills the channel without a client-side log line to say which packet did it.
            com.mojang.logging.LogUtils.getLogger().error("Could not decode payload {}", id, error);
            throw error;
        }
    }

    private static void handle(PortPacket msg, net.minecraftforge.network.NetworkEvent.Context ctx, boolean toClient) {
        if (toClient && !FMLEnvironment.dist.isClient()) {
            return;
        }
        if (toClient && Dist.CLIENT.isClient()) {
            Minecraft.getInstance().execute(() -> dispatch(msg, ClientCtx.INSTANCE, CLIENT_HANDLERS));
        } else {
            Player sender = ctx.getSender();
            ctx.enqueueWork(() -> dispatch(msg, new ServerCtx(sender), SERVER_HANDLERS));
            ctx.setPacketHandled(true);
        }
    }

    private static void dispatch(PortPacket msg, IPayloadContext ctx,
            Map<ResourceLocation, BiConsumer<Object, IPayloadContext>> handlers) {
        PacketStats.received(msg.id());
        BiConsumer<Object, IPayloadContext> handler = handlers.get(msg.id());
        if (handler == null) {
            return;
        }
        CustomPacketPayload payload = decode(msg.id(), msg.data(), null);
        CURRENT.set(msg.id());
        try {
            handler.accept(payload, ctx);
        } finally {
            CURRENT.remove();
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        init();
        CHANNEL.sendToServer(new ServerboundPortPacket(payload.type().id(), encode(payload)));
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        init();
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new ClientboundPortPacket(payload.type().id(), encode(payload)));
    }

    public static void sendToAllPlayers(CustomPacketPayload payload) {
        init();
        CHANNEL.send(PacketDistributor.ALL.noArg(), new ClientboundPortPacket(payload.type().id(), encode(payload)));
    }

    public static void sendToPlayersNear(ServerLevel level, ServerPlayer excluded, double x, double y, double z,
            double radius, CustomPacketPayload payload) {
        init();
        ClientboundPortPacket packet = new ClientboundPortPacket(payload.type().id(), encode(payload));
        double sq = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player == excluded) {
                continue;
            }
            if (player.distanceToSqr(x, y, z) <= sq) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
            }
        }
    }

    public static void sendToTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload) {
        init();
        CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunk(pos.x, pos.z)),
                new ClientboundPortPacket(payload.type().id(), encode(payload)));
    }

    public static void sendToTrackingEntity(net.minecraft.world.entity.Entity entity, CustomPacketPayload payload) {
        init();
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity),
                new ClientboundPortPacket(payload.type().id(), encode(payload)));
    }

    public static void sendToTrackingEntityAndSelf(net.minecraft.world.entity.Entity entity,
            CustomPacketPayload payload) {
        init();
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity),
                new ClientboundPortPacket(payload.type().id(), encode(payload)));
    }

    /** Anything the channel carries: a payload id and its already encoded bytes. */
    public interface PortPacket {
        ResourceLocation id();

        byte[] data();
    }

    public record ClientboundPortPacket(ResourceLocation id, byte[] data) implements PortPacket {
        public ClientboundPortPacket(FriendlyByteBuf buf) {
            this(buf.readResourceLocation(), buf.readByteArray());
        }

        public void encode(FriendlyByteBuf buf) {
            buf.writeResourceLocation(id);
            buf.writeByteArray(data);
        }
    }

    public record ServerboundPortPacket(ResourceLocation id, byte[] data) implements PortPacket {
        public ServerboundPortPacket(FriendlyByteBuf buf) {
            this(buf.readResourceLocation(), buf.readByteArray());
        }

        public void encode(FriendlyByteBuf buf) {
            buf.writeResourceLocation(id);
            buf.writeByteArray(data);
        }
    }

    private static final class ClientCtx implements IPayloadContext {
        static final ClientCtx INSTANCE = new ClientCtx();

        @Override
        public Player player() {
            return Minecraft.getInstance().player;
        }

        @Override
        public void enqueueWork(Runnable runnable) {
            WorkObserver.Sink observer = WorkObserver.sink();
            ResourceLocation id = CURRENT.get();
            if (observer == null || id == null) {
                Minecraft.getInstance().execute(runnable);
                return;
            }
            // Reported around the body itself: this is the part a codec round trip cannot see.
            Minecraft.getInstance().execute(() -> {
                observer.start(id);
                try {
                    runnable.run();
                } catch (Throwable error) {
                    observer.end(id, error);
                    throw error;
                }
                observer.end(id, null);
            });
        }
    }

    private record ServerCtx(Player player) implements IPayloadContext {
        @Override
        public void enqueueWork(Runnable runnable) {
            runnable.run();
        }
    }
}
