package jp.ngt.mccompat.forge;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;

/** 中身が NBT 1 個の通信 */
public abstract class NbtMessage implements IMessage {
    protected CompoundTag data = new CompoundTag();

    @Override
    public void toBytes(ByteBuf buffer) {
        ByteBufUtils.writeTag(buffer, this.data);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.data = ByteBufUtils.readTag(buffer).tag;
    }
}
