package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.mccompat.tileentity.TileEntityCompat;
import jp.ngt.ngtlib.network.PacketTileEntity;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import net.minecraft.world.level.Level;

/** 線路の形と見た目 */
public class PacketLargeRailCore extends PacketTileEntity implements IMessageHandler<PacketLargeRailCore, IMessage> {
    public static final byte TYPE_NORMAL = 0;
    public static final byte TYPE_SLOPE = 1;
    public static final byte TYPE_SWITCH = 2;
    public static final byte TYPE_SECTION = 3;

    public PacketLargeRailCore() {
    }

    public PacketLargeRailCore(TileEntityLargeRailCore tile, byte type) {
        super(tile);
        NBTTagCompound nbt = new NBTTagCompound();
        TileEntityCompat.func_145841_b(tile, nbt);
        this.data.put("Rail", nbt.tag);
        this.data.putByte("RailType", type);
    }

    @Override
    public IMessage onMessage(PacketLargeRailCore message, MessageContext ctx) {
        apply(message, ctx.level());
        return null;
    }

    /** 1.12.2: 線路があれば書き込んで true */
    public boolean processPacket(PacketLargeRailCore message) {
        return apply(message, (Level) jp.ngt.ngtlib.util.NGTUtil.getClientWorld());
    }

    private static boolean apply(PacketLargeRailCore message, Level world) {
        if (!(message.getTileEntity(world) instanceof TileEntityLargeRailCore tile)) {
            return false;
        }
        TileEntityCompat.func_145839_a(tile, new NBTTagCompound(message.data.getCompound("Rail")));
        world.sendBlockUpdated(tile.getBlockPos(), tile.getBlockState(), tile.getBlockState(), 3);
        return true;
    }
}
