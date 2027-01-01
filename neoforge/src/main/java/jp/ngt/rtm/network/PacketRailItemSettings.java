package jp.ngt.rtm.network;

import com.portofino.realtrainmodunofficial.menu.RailItemMenu;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.forge.NbtMessage;

/** 線路アイテムの設定 */
public class PacketRailItemSettings extends NbtMessage implements IMessageHandler<PacketRailItemSettings, IMessage> {
    public PacketRailItemSettings() {
    }

    public PacketRailItemSettings(float height, boolean noBallast) {
        this.data.putFloat("Height", height);
        this.data.putBoolean("NoBallast", noBallast);
    }

    @Override
    public IMessage onMessage(PacketRailItemSettings message, MessageContext ctx) {
        var player = ctx.getServerHandler().player;
        if (player.containerMenu instanceof RailItemMenu menu && menu.stillValid(player)) {
            menu.apply(message.data.getFloat("Height"), message.data.getBoolean("NoBallast"));
        }
        return null;
    }
}
