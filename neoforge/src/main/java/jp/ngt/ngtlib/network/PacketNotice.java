package jp.ngt.ngtlib.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.mccompat.forge.ByteBufUtils;
import jp.ngt.mccompat.forge.IMessage;

/** 文字だけの知らせ */
public class PacketNotice implements IMessage {
    public static final byte Side_SERVER = 0;
    public static final byte Side_CLIENT = 1;

    public byte type;
    public String notice = "";

    public PacketNotice() {
    }

    public PacketNotice(byte type, String notice) {
        this.type = type;
        this.notice = notice;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(this.type);
        ByteBufUtils.writeUTF8String(buffer, this.notice);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.type = buffer.readByte();
        this.notice = ByteBufUtils.readUTF8String(buffer);
    }
}
