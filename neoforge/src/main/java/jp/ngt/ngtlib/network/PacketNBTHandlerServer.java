package jp.ngt.ngtlib.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;

/** サーバーで受ける */
public class PacketNBTHandlerServer implements IMessageHandler<PacketNBT, IMessage> {
    @Override
    public IMessage onMessage(PacketNBT message, MessageContext ctx) {
        if (!message.nbtData.getBoolean("ToClient")) {
            message.onGetPacket(ctx.getServerHandler().player.level(), ctx.getServerHandler().player);
        }
        return null;
    }
}
