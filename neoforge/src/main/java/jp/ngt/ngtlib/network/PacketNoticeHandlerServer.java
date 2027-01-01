package jp.ngt.ngtlib.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;

/** サーバーで受ける。本家も何もしない */
public class PacketNoticeHandlerServer implements IMessageHandler<PacketNotice, IMessage> {
    @Override
    public IMessage onMessage(PacketNotice message, MessageContext ctx) {
        return null;
    }
}
