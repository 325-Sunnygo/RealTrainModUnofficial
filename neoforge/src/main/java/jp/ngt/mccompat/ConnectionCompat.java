package jp.ngt.mccompat;

import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** 旧 NetHandlerPlayServer */
public record ConnectionCompat(Player player) {
    /** sendPacket */
    public void func_147359_a(Object packet) {
        if (this.player instanceof ServerPlayer target && packet instanceof Packet<?> sent) {
            target.connection.send(sent);
        }
    }
}
