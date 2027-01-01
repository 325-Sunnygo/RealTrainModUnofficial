package jp.ngt.rtm.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.ngtlib.network.PacketCustom;

/** 文字の知らせ。相手を付けられる */
public class PacketNotice extends PacketCustom {
    public static final byte Side_SERVER = 0;
    public static final byte Side_CLIENT = 1;

    /** side | 相手があれば 2 */
    public byte type;
    public String notice = "";

    public PacketNotice() {
    }

    public PacketNotice(byte type, String notice) {
        this.type = type;
        this.notice = notice;
    }

    /** target: Entity か TileEntity */
    public PacketNotice(byte type, String notice, Object target) {
        super(target);
        this.type = (byte) (type | 2);
        this.notice = notice;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        this.data.putByte("Type", this.type);
        this.data.putString("Notice", this.notice);
        super.toBytes(buffer);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        super.fromBytes(buffer);
        this.type = this.data.getByte("Type");
        this.notice = this.data.getString("Notice");
    }
}
