package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.forge.NbtMessage;
import jp.ngt.rtm.rail.BlockMarker;
import jp.ngt.rtm.rail.TileEntityMarker;
import jp.ngt.rtm.rail.util.RailPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/** マーカーの編集結果 */
public class PacketMarkerRPClient extends NbtMessage implements IMessageHandler<PacketMarkerRPClient, IMessage> {
    private static final double REACH = 512.0D;

    public PacketMarkerRPClient() {
    }

    public PacketMarkerRPClient(TileEntityMarker marker) {
        ListTag list = new ListTag();
        for (RailPosition rp : marker.getAllRP()) {
            list.add(rp.writeToNBT());
        }
        this.data.put("List", list);
        this.data.putInt("State", marker.getMarkerState());
    }

    public PacketMarkerRPClient(int x, int y, int z, TileEntityMarker marker) {
        this(marker);
    }

    @Override
    public IMessage onMessage(PacketMarkerRPClient message, MessageContext ctx) {
        this.some(message, ctx.getServerHandler().player, ctx.level());
        return null;
    }

    /** 1.12.2: 受けた RP を書いて、つなぎ直す */
    public void some(PacketMarkerRPClient message, net.minecraft.server.level.ServerPlayer player, net.minecraft.world.level.Level world) {
        for (Tag tag : message.data.getList("List", Tag.TAG_COMPOUND)) {
            RailPosition rp = RailPosition.readFromNBT((CompoundTag) tag);
            BlockPos pos = rp == null ? null : new BlockPos(rp.blockX, rp.blockY, rp.blockZ);
            if (pos == null || !player.level().isLoaded(pos) || !(player.level().getBlockEntity(pos) instanceof TileEntityMarker marker)
                    || player.distanceToSqr(pos.getCenter()) > REACH * REACH) {
                continue;
            }
            marker.setMarkerRP(rp);
            if (marker.isCoreMarker() && marker.getBlockState().getBlock() instanceof BlockMarker block) {
                block.onMarkerActivated(player.level(), pos.getX(), pos.getY(), pos.getZ(), player, false);
            }
            marker.setMarkerState(message.data.getInt("State"));
            marker.setChanged();
            player.level().sendBlockUpdated(pos, marker.getBlockState(), marker.getBlockState(), 3);
        }
    }
}
