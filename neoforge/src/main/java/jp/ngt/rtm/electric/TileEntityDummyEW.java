package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialBlocks;
import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.electric.Connection.ConnectionType;
import jp.ngt.rtm.entity.EntityElectricalWiring;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;

/** レール上の設置物の配線。中身はエンティティが持つ */
public final class TileEntityDummyEW extends InstalledObjectBlockEntity {
    public final EntityElectricalWiring entityEW;

    public TileEntityDummyEW(EntityElectricalWiring entity) {
        super(entity.blockPosition(), RealTrainModUnofficialBlocks.INSTALLED_OBJECT.get().defaultBlockState());
        this.entityEW = entity;
        this.setLevel(entity.level());
    }

    @Override
    public Level wiringLevel() {
        return this.entityEW.wiringLevel();
    }

    @Override
    public BlockPos wiringPos() {
        return this.entityEW.wiringPos();
    }

    @Override
    public boolean isEntityNode() {
        return true;
    }

    @Override
    public boolean isWiring() {
        return true;
    }

    @Override
    public boolean isBlockTile() {
        return false;
    }

    @Override
    public List<Connection> getConnectionList() {
        return this.entityEW.getConnectionList();
    }

    @Override
    public boolean connectTo(int x, int y, int z, ConnectionType type, String wireName) {
        return this.entityEW.connectTo(x, y, z, type, wireName);
    }

    @Override
    public boolean isWiringActivated() {
        return this.entityEW.isWiringActivated();
    }

    @Override
    public void setWiringActivated(boolean activated) {
        this.entityEW.setWiringActivated(activated);
    }

    @Override
    public void wiringChanged() {
        this.entityEW.wiringChanged();
    }

    @Override
    public void onReceiveSignal(int level) {
        this.entityEW.setElectricity(level);
    }

    @Override
    public int getElectricity() {
        return this.entityEW.getElectricity();
    }

    @Override
    public void setElectricity(int level) {
        this.entityEW.setElectricity(level);
    }

    @Override
    public Vec3 getWirePos() {
        return Vec3.ZERO;
    }
}
