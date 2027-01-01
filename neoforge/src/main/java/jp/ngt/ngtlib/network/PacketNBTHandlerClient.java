package jp.ngt.ngtlib.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;

/** 画面側で受ける */
public class PacketNBTHandlerClient implements IMessageHandler<PacketNBT, IMessage> {
    @Override
    public IMessage onMessage(PacketNBT message, MessageContext ctx) {
        if (message.nbtData.getBoolean("ToClient")) {
            message.onGetPacket(ctx.level(), null);
        }
        return null;
    }
}
