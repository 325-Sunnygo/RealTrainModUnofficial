package jp.ngt.rtm.network;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.network.PacketTileEntity;

/** 信号の現示 (1.12.2) */
public class PacketSignal extends PacketTileEntity implements IMessageHandler<PacketSignal, IMessage> {
    public PacketSignal() {
    }

    public PacketSignal(Object tile, int level) {
        super(tile);
        this.data.putInt("Level", level);
    }

    @Override
    public IMessage onMessage(PacketSignal message, MessageContext ctx) {
        if (message.getTileEntity(ctx.level()) instanceof InstalledObjectBlockEntity tile) {
            tile.setSignal(message.data.getInt("Level"));
        }
        return null;
    }
}
