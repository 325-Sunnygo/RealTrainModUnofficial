package jp.ngt.mccompat.forge;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.network.LegacyMessagePayload;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import jp.ngt.mccompat.PlayerCompat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 旧 Forge の通信口 */
public final class SimpleNetworkWrapper {
    private static final Map<String, SimpleNetworkWrapper> CHANNELS = new ConcurrentHashMap<>();

    private final String name;
    private final Map<Integer, Class<? extends IMessage>> types = new ConcurrentHashMap<>();
    private final Map<Class<?>, Integer> ids = new ConcurrentHashMap<>();
    private final Map<Side, Map<Class<?>, List<IMessageHandler<?, ?>>>> handlers = new EnumMap<>(Side.class);

    public SimpleNetworkWrapper(String name) {
        this.name = name;
        for (Side side : Side.values()) {
            this.handlers.put(side, new ConcurrentHashMap<>());
        }
        CHANNELS.put(name, this);
    }

    static synchronized SimpleNetworkWrapper channel(String name) {
        SimpleNetworkWrapper known = CHANNELS.get(name);
        return known == null ? new SimpleNetworkWrapper(name) : known;
    }

    public <Q extends IMessage, A extends IMessage> void registerMessage(Class<? extends IMessageHandler<Q, A>> handler,
                                                                        Class<Q> message, int id, Side side) {
        this.registerMessage(create(handler), message, id, side);
    }

    public <Q extends IMessage, A extends IMessage> void registerMessage(IMessageHandler<? super Q, ? extends A> handler,
                                                                        Class<Q> message, int id, Side side) {
        this.types.put(id, message);
        this.ids.put(message, id);
        this.handlers.get(side).computeIfAbsent(message, key -> new ArrayList<>()).add(handler);
    }

    private static <T> T create(Class<? extends T> type) {
        try {
            var constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("引数なしで作れません: " + type.getName(), e);
        }
    }

    private LegacyMessagePayload pack(IMessage message) {
        Integer id = this.ids.get(message.getClass());
        if (id == null) {
            throw new IllegalArgumentException("登録されていない通信: " + message.getClass().getName());
        }
        var buffer = Unpooled.buffer();
        try {
            message.toBytes(buffer);
            return new LegacyMessagePayload(this.name, id, ByteBufUtil.getBytes(buffer));
        } finally {
            buffer.release();
        }
    }

    public void sendToServer(IMessage message) {
        PacketDistributor.sendToServer(this.pack(message));
    }

    public void sendToAll(IMessage message) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            this.send(message, server.getPlayerList().getPlayers());
        }
    }

    /** player: EntityPlayerMP */
    public void sendTo(IMessage message, Object player) {
        if (PlayerCompat.unwrap(player) instanceof ServerPlayer target) {
            PacketDistributor.sendToPlayer(target, this.pack(message));
        }
    }

    public void sendToAllAround(IMessage message, NetworkRegistry.TargetPoint point) {
        ServerLevel level = level(point.dimension);
        if (level != null) {
            this.send(message, level.getPlayers(player ->
                player.distanceToSqr(point.x, point.y, point.z) < point.range * point.range));
        }
    }

    public void sendToDimension(IMessage message, int dimension) {
        ServerLevel level = level(dimension);
        if (level != null) {
            this.send(message, level.players());
        }
    }

    private void send(IMessage message, List<ServerPlayer> players) {
        if (players.isEmpty()) {
            return;
        }
        LegacyMessagePayload payload = this.pack(message);
        for (ServerPlayer player : List.copyOf(players)) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    private static ServerLevel level(int dimension) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? null
            : server.getLevel(dimension == -1 ? Level.NETHER : dimension == 1 ? Level.END : Level.OVERWORLD);
    }

    /** player: サーバーで受けた時の送り主 */
    public static void receive(LegacyMessagePayload payload, Side side, ServerPlayer player) {
        SimpleNetworkWrapper channel = CHANNELS.get(payload.channel());
        Class<? extends IMessage> type = channel == null ? null : channel.types.get(payload.id());
        if (type == null) {
            return;
        }
        IMessage message = create(type);
        message.fromBytes(Unpooled.wrappedBuffer(payload.data()));
        channel.handle(message, side, player);
    }

    @SuppressWarnings("unchecked")
    private void handle(IMessage message, Side side, ServerPlayer player) {
        for (IMessageHandler<?, ?> handler : this.handlers.get(side).getOrDefault(message.getClass(), List.of())) {
            try {
                IMessage reply = ((IMessageHandler<IMessage, IMessage>) handler).onMessage(message, new MessageContext(side, player));
                if (reply == null) {
                    continue;
                }
                if (side == Side.SERVER) {
                    this.sendTo(reply, player);
                } else {
                    this.sendToServer(reply);
                }
            } catch (RuntimeException e) {
                RealTrainModUnofficial.LOGGER.error("[RTMU] 通信の処理に失敗: {}", message.getClass().getName(), e);
            }
        }
    }
}
