package jp.ngt.ngtlib.network;

/** TileEntity に向けた通信 */
public abstract class PacketTileEntity extends PacketCustom {
    public PacketTileEntity() {
    }

    public PacketTileEntity(Object tileEntity) {
        super(tileEntity);
    }
}
