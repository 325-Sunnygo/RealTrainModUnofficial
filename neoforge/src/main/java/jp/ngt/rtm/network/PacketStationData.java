package jp.ngt.rtm.network;

import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.tileentity.TileEntityCompat;
import jp.ngt.ngtlib.network.PacketTileEntity;
import jp.ngt.rtm.block.tileentity.TileEntityStation;

/** 駅の設定 */
public class PacketStationData extends PacketTileEntity implements IMessageHandler<PacketStationData, IMessage> {
    private static final double REACH = 64.0D;

    public PacketStationData() {
    }

    public PacketStationData(TileEntityStation tile) {
        super(tile);
        NBTTagCompound nbt = new NBTTagCompound();
        TileEntityCompat.func_145841_b(tile, nbt);
        this.data.put("Data", nbt.tag);
    }

    @Override
    public IMessage onMessage(PacketStationData message, MessageContext ctx) {
        if (message.getTileEntity(ctx.level()) instanceof TileEntityStation tile && ctx.canReach(tile, REACH)) {
            tile.setData(message.data.getCompound("Data"));
        }
        return null;
    }
}
