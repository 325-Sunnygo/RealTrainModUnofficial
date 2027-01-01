package jp.ngt.ngtlib.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.NGTCore;
import jp.ngt.ngtlib.util.NGTCertificate;

/** 画面側で受ける */
public class PacketNoticeHandlerClient implements IMessageHandler<PacketNotice, IMessage> {
    @Override
    public IMessage onMessage(PacketNotice message, MessageContext ctx) {
        if (message.type == PacketNotice.Side_CLIENT && message.notice.equals("regKey")) {
            NGTCertificate.writePlayerData(NGTCore.proxy.getUserName());
        }
        return null;
    }
}
