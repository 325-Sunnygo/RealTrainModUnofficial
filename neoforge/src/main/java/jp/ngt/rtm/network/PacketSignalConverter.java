package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.network.PacketTileEntity;
import jp.ngt.rtm.electric.TileEntitySignalConverter;

/** 信号変換器の設定 */
public class PacketSignalConverter extends PacketTileEntity implements IMessageHandler<PacketSignalConverter, IMessage> {
    private static final double REACH = 64.0D;

    public PacketSignalConverter() {
    }

    public PacketSignalConverter(TileEntitySignalConverter tile, int comparator, int onTrue, int onFalse) {
        super(tile);
        this.data.putInt("Comparator", comparator);
        this.data.putInt("OnTrue", onTrue);
        this.data.putInt("OnFalse", onFalse);
    }

    @Override
    public IMessage onMessage(PacketSignalConverter message, MessageContext ctx) {
        if (message.getTileEntity(ctx.level()) instanceof TileEntitySignalConverter tile && ctx.canReach(tile, REACH)) {
            tile.setSignalProp(message.data.getInt("OnTrue"), message.data.getInt("OnFalse"), message.data.getInt("Comparator"));
        }
        return null;
    }
}
