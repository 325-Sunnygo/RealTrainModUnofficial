package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.network.PacketTileEntity;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;

/** 線路ブロックの核の位置 */
public class PacketLargeRailBase extends PacketTileEntity implements IMessageHandler<PacketLargeRailBase, IMessage> {
    /** 1.12.2: 受けた側で待つ回数と間隔 */
    public static final byte RETRY = 50, INTERVAL = 5;

    public PacketLargeRailBase() {
    }

    public PacketLargeRailBase(TileEntityLargeRailBase tile) {
        super(tile);
        this.data.putIntArray("Start", tile.getStartPoint());
    }

    @Override
    public IMessage onMessage(PacketLargeRailBase message, MessageContext ctx) {
        int[] start = message.data.getIntArray("Start");
        if (message.getTileEntity(ctx.level()) instanceof TileEntityLargeRailBase tile && start.length == 3) {
            tile.setStartPoint(start[0], start[1], start[2]);
        }
        return null;
    }
}
