package jp.ngt.mccompat.forge;

import io.netty.buffer.ByteBuf;

/** 旧 IMessage */
public interface IMessage {
    void fromBytes(ByteBuf buf);

    void toBytes(ByteBuf buf);
}
