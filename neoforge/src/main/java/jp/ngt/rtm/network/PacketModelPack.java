package jp.ngt.rtm.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;

/** パックの配布。本体の配布のしくみが受け持つので、受けても何もしない */
public class PacketModelPack implements IMessage, IMessageHandler<PacketModelPack, IMessage> {
    private byte[] bytes = new byte[0];

    public PacketModelPack() {
    }

    public PacketModelPack(byte[] data) {
        this.bytes = data;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(this.bytes.length);
        buffer.writeBytes(this.bytes);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.bytes = new byte[Math.min(buffer.readInt(), buffer.readableBytes())];
        buffer.readBytes(this.bytes);
    }

    @Override
    public IMessage onMessage(PacketModelPack message, MessageContext ctx) {
        return null;
    }
}
