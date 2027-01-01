package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.network.PacketCustom;
import jp.ngt.rtm.rail.TileEntityMarker;

import java.util.ArrayList;
import java.util.List;

/** 繋がったマーカーの位置 */
public class PacketMarker extends PacketCustom implements IMessageHandler<PacketMarker, IMessage> {
    public PacketMarker() {
    }

    public PacketMarker(TileEntityMarker marker, List<int[]> positions) {
        super(marker);
        this.data.putIntArray("List", positions.stream().flatMapToInt(java.util.Arrays::stream).toArray());
    }

    @Override
    public IMessage onMessage(PacketMarker message, MessageContext ctx) {
        if (message.getTileEntity(ctx.level()) instanceof TileEntityMarker marker) {
            int[] values = message.data.getIntArray("List");
            List<int[]> positions = new ArrayList<>();
            for (int i = 0; i + 2 < values.length; i += 3) {
                positions.add(new int[]{values[i], values[i + 1], values[i + 2]});
            }
            marker.setMarkersPos(positions);
        }
        return null;
    }
}
