package jp.ngt.rtm.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.mccompat.forge.ByteBufUtils;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.rtm.modelpack.ModelPackManager;

/** サーバーにあるモデルの名前 */
public class PacketModelSet implements IMessage, IMessageHandler<PacketModelSet, IMessage> {
    private int count;
    private String type = "", name = "";

    public PacketModelSet() {
    }

    public PacketModelSet(int count, String type, String name) {
        this.count = count;
        this.type = type;
        this.name = name;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(this.count);
        ByteBufUtils.writeUTF8String(buffer, this.type);
        ByteBufUtils.writeUTF8String(buffer, this.name);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.count = buffer.readInt();
        this.type = ByteBufUtils.readUTF8String(buffer);
        this.name = ByteBufUtils.readUTF8String(buffer);
    }

    @Override
    public IMessage onMessage(PacketModelSet message, MessageContext ctx) {
        ModelPackManager.INSTANCE.addModelSetName(message.count, message.type, message.name);
        return null;
    }
}
