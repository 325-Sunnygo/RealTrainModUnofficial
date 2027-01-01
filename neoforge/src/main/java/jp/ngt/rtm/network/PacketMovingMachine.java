package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.network.PacketTileEntity;
import jp.ngt.rtm.block.tileentity.TileEntityMovingMachine;

/** 可動装置の設定 */
public class PacketMovingMachine extends PacketTileEntity implements IMessageHandler<PacketMovingMachine, IMessage> {
    private static final double REACH = 64.0D;

    public PacketMovingMachine() {
    }

    public PacketMovingMachine(TileEntityMovingMachine tile, int width, int height, int depth, float speed, boolean visible) {
        this(tile, width, height, depth, tile.offsetX, tile.offsetY, tile.offsetZ, speed, visible);
    }

    /** 1.12.2 */
    public PacketMovingMachine(TileEntityMovingMachine tile, int width, int height, int depth, int offsetX, int offsetY, int offsetZ, float speed,
                               boolean visible) {
        super(tile);
        this.data.putIntArray("Offset", new int[]{offsetX, offsetY, offsetZ});
        this.data.putInt("Width", width);
        this.data.putInt("Height", height);
        this.data.putInt("Depth", depth);
        this.data.putFloat("Speed", speed);
        this.data.putBoolean("Visible", visible);
    }

    @Override
    public IMessage onMessage(PacketMovingMachine message, MessageContext ctx) {
        if (message.getTileEntity(ctx.level()) instanceof TileEntityMovingMachine tile && ctx.canReach(tile, REACH)) {
            int[] offset = message.data.getIntArray("Offset");
            if (offset.length != 3) {
                return null;
            }
            tile.setData(message.data.getInt("Width"), message.data.getInt("Height"), message.data.getInt("Depth"), offset[0], offset[1], offset[2],
                message.data.getFloat("Speed"), message.data.getBoolean("Visible"));
        }
        return null;
    }
}
