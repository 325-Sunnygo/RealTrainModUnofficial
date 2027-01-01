package jp.ngt.ngtlib.network;

import io.netty.buffer.ByteBuf;
import jp.ngt.mccompat.forge.ByteBufUtils;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.ngtlib.protection.ProtectionManager;

/** 鍵の同期。ID が無ければ外す */
public class PacketProtection implements IMessage, IMessageHandler<PacketProtection, IMessage> {
    private String name = "";
    private NBTTagCompound data = new NBTTagCompound();

    public PacketProtection() {
    }

    public PacketProtection(String name, Object data) {
        this.name = name;
        this.data = new NBTTagCompound(NBTTagCompound.unwrap(data));
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        ByteBufUtils.writeUTF8String(buffer, this.name);
        ByteBufUtils.writeTag(buffer, this.data);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.name = ByteBufUtils.readUTF8String(buffer);
        this.data = ByteBufUtils.readTag(buffer);
    }

    @Override
    public IMessage onMessage(PacketProtection message, MessageContext ctx) {
        ProtectionManager.INSTANCE.receivePacket(message.name, message.data);
        return null;
    }
}
