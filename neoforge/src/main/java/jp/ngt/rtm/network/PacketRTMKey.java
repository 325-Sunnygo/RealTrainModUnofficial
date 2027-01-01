package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.forge.NbtMessage;
import jp.ngt.rtm.event.RTMKeyHandlerServer;

/** 操作キー */
public class PacketRTMKey extends NbtMessage implements IMessageHandler<PacketRTMKey, IMessage> {
    public PacketRTMKey() {
    }

    public PacketRTMKey(Object player, byte key, String sound) {
        this.data.putByte("Key", key);
        this.data.putString("Sound", sound == null ? "" : sound);
    }

    @Override
    public IMessage onMessage(PacketRTMKey message, MessageContext ctx) {
        RTMKeyHandlerServer.INSTANCE.onKeyDown(ctx.getServerHandler().player, message.data.getByte("Key"), message.data.getString("Sound"));
        return null;
    }
}
