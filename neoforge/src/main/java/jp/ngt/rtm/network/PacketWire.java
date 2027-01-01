package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.mccompat.nbt.NBTTagCompound;
import jp.ngt.mccompat.tileentity.TileEntityCompat;
import jp.ngt.ngtlib.network.PacketTileEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 架線の繋がり */
public class PacketWire extends PacketTileEntity implements IMessageHandler<PacketWire, IMessage> {
    public static final int ARRAY_SIZE = 4;

    public PacketWire() {
    }

    public PacketWire(Object tile) {
        this(tile, tile);
    }

    /** 1.12.2: entity: 架線の entity */
    public PacketWire(Object entity, Object tile) {
        super(entity);
        NBTTagCompound nbt = new NBTTagCompound();
        TileEntityCompat.func_145841_b(tile, nbt);
        this.data.put("Data", nbt.tag);
    }

    @Override
    public IMessage onMessage(PacketWire message, MessageContext ctx) {
        BlockEntity tile = message.getEntity(ctx.level()) instanceof jp.ngt.rtm.entity.EntityElectricalWiring wiring ? wiring.getTileEW()
            : message.getTileEntity(ctx.level());
        if (tile != null) {
            TileEntityCompat.func_145839_a(tile, new NBTTagCompound(message.data.getCompound("Data")));
        }
        return null;
    }
}
