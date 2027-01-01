package jp.ngt.mccompat.forge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 旧 MessageContext */
public final class MessageContext {
    public final Side side;
    private final ServerHandler server;

    MessageContext(Side side, ServerPlayer player) {
        this.side = side;
        this.server = new ServerHandler(player);
    }

    public ServerHandler getServerHandler() {
        return this.server;
    }

    /** 受けた側のワールド */
    public Level level() {
        return this.side == Side.SERVER ? this.server.player.level() : Client.level();
    }

    /** サーバーでは近くの物だけ */
    public boolean canReach(Object target, double distance) {
        if (this.side == Side.CLIENT || target == null) {
            return target != null;
        }
        ServerPlayer player = this.server.player;
        double square = target instanceof Entity entity ? player.distanceToSqr(entity)
            : target instanceof BlockEntity tile ? player.distanceToSqr(tile.getBlockPos().getCenter()) : Double.MAX_VALUE;
        return square <= distance * distance;
    }

    /** サーバーで読まない */
    private static final class Client {
        static Level level() {
            return net.minecraft.client.Minecraft.getInstance().level;
        }
    }

    /** 旧 NetHandlerPlayServer */
    public static final class ServerHandler {
        public final ServerPlayer playerEntity, player, field_147369_b;

        private ServerHandler(ServerPlayer player) {
            this.playerEntity = this.player = this.field_147369_b = player;
        }
    }
}
