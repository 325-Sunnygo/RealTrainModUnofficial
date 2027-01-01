package jp.ngt.rtm.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.mccompat.forge.ByteBufUtils;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.entity.util.ColFace;
import jp.ngt.rtm.modelpack.ModelPackManager;
import jp.ngt.rtm.modelpack.ResourceType;
import jp.ngt.rtm.modelpack.modelset.ModelSetBase;

/** 当たり判定の面 (1.12.2)。サーバーがモデルを読めなかった時だけ使う */
public class PacketCollisionObj implements IMessage, IMessageHandler<PacketCollisionObj, IMessage> {
    private String type = "", modelName = "", partsName = "";
    private ColFace face;
    /** 1: 部品の終わり, 2: 全部の終わり */
    private byte status;

    public PacketCollisionObj() {
    }

    public PacketCollisionObj(ResourceType type, String model, String parts, ColFace face, byte status) {
        this.type = type.name;
        this.modelName = model;
        this.partsName = parts;
        this.face = face;
        this.status = status;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        ByteBufUtils.writeUTF8String(buffer, this.type);
        ByteBufUtils.writeUTF8String(buffer, this.modelName);
        ByteBufUtils.writeUTF8String(buffer, this.partsName);
        buffer.writeByte(this.status);
        buffer.writeInt(this.face.vertices.length);
        for (Vec3 vertex : this.face.vertices) {
            write(buffer, vertex);
        }
        write(buffer, this.face.normal);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.type = ByteBufUtils.readUTF8String(buffer);
        this.modelName = ByteBufUtils.readUTF8String(buffer);
        this.partsName = ByteBufUtils.readUTF8String(buffer);
        this.status = buffer.readByte();
        int count = buffer.readInt();
        if (count < 3 || count > buffer.readableBytes() / 12) {
            throw new IllegalArgumentException("Bad face size: " + count);
        }
        this.face = new ColFace();
        this.face.vertices = new Vec3[count];
        for (int i = 0; i < count; i++) {
            this.face.vertices[i] = read(buffer);
        }
        this.face.normal = read(buffer);
        this.face.init();
    }

    private static void write(ByteBuf buffer, Vec3 vec) {
        buffer.writeFloat((float) vec.getX());
        buffer.writeFloat((float) vec.getY());
        buffer.writeFloat((float) vec.getZ());
    }

    private static Vec3 read(ByteBuf buffer) {
        return new Vec3(buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
    }

    @Override
    public IMessage onMessage(PacketCollisionObj message, MessageContext ctx) {
        if (ModelPackManager.INSTANCE.getResourceSet(message.type, message.modelName) instanceof ModelSetBase<?> set && set.isCollisionMissing()) {
            set.addColFace(message.partsName, message.face, message.status);
        }
        return null;
    }
}
