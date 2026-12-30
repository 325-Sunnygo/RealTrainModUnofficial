package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.item.WireItem;
import jp.ngt.rtm.electric.Connection.ConnectionType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 本家 TileEntityElectricalWiring。碍子・コネクタ (ブロック) と ATC・列車検知器 (エンティティ) が同じ配線の節になる。
 */
public interface WiringNode {
    Level wiringLevel();

    BlockPos wiringPos();

    /** 本家 TileEntityDummyEW */
    boolean isEntityNode();

    List<Connection> getConnectionList();

    boolean isWiringActivated();

    void setWiringActivated(boolean activated);

    /** 保存とクライアントへの同期 */
    void wiringChanged();

    /** 信号が届いた時 (エンティティだけが使う) */
    default void onReceiveSignal(int level) {
    }

    /** 直付けの相手へ信号を渡す (入力コネクタだけが使う) */
    default void applyToDirectConnection(Connection connection, int level) {
    }

    default Connection getConnection(int x, int y, int z) {
        List<Connection> connections = this.getConnectionList();
        for (int i = 0; i < connections.size(); i++) {
            Connection c = connections.get(i);
            if (c.x == x && c.y == y && c.z == z) {
                return c;
            }
        }
        return null;
    }

    /** 本家 setConnectionTo。Root 側で呼ぶ。 */
    default boolean connectTo(int x, int y, int z, ConnectionType type, String wireName) {
        Level level = this.wiringLevel();
        if (level == null) {
            return false;
        }
        BlockPos self = this.wiringPos();
        if (type == ConnectionType.NONE) {
            Connection old = this.getConnection(x, y, z);
            if (old == null) {
                return false;
            }
            this.getConnectionList().remove(old);
            WiringNode other = old.type == ConnectionType.WIRE || old.type == ConnectionType.TO_ENTITY
                ? ElectricalWiringManager.findNode(level, new BlockPos(x, y, z)) : null;
            if (other != null) {
                Connection back = other.getConnection(self.getX(), self.getY(), self.getZ());
                if (back != null) {
                    other.getConnectionList().remove(back);
                    other.wiringChanged();
                }
            }
        } else {
            if (type == ConnectionType.DIRECT) {
                if (!ElectricalWiringManager.isConnective(level, new BlockPos(x, y, z))) {
                    return false;
                }
            } else if (type != ConnectionType.TO_PLAYER) {
                WiringNode other = ElectricalWiringManager.findNode(level, new BlockPos(x, y, z));
                if (other == null || other == this) {
                    return false;
                }
                if (other.getConnection(self.getX(), self.getY(), self.getZ()) == null) {
                    other.getConnectionList().add(new Connection(false, self.getX(), self.getY(), self.getZ(),
                        ConnectionType.WIRE, wireName));
                }
                other.wiringChanged();
            }
            this.getConnectionList().removeIf(c -> c.x == x && c.y == y && c.z == z);
            this.getConnectionList().add(new Connection(true, x, y, z, type, wireName));
        }
        if (!level.isClientSide) {
            ElectricalWiringManager.get(level).markTopologyChanged();
        }
        this.wiringChanged();
        return true;
    }

    /** 本家 onRightClick (サーバー側) */
    default boolean onRightClick(Player player) {
        ElectricalWiringManager manager = ElectricalWiringManager.get(this.wiringLevel());
        ItemStack held = player.getMainHandItem();
        String wire = held.getItem() instanceof WireItem item ? item.wireModelOf(held) : "";
        if (this.isWiringActivated()) {
            manager.setActivated(this, false);
            this.connectTo(player.getId(), -1, 0, ConnectionType.NONE, "");
        } else {
            WiringNode active = manager.nearestActivated(this);
            BlockPos pos = active == null ? null : active.wiringPos();
            Connection existing = pos == null ? null : this.getConnection(pos.getX(), pos.getY(), pos.getZ());
            if (wire.isEmpty()) {
                if (existing != null) {
                    manager.setActivated(active, false);
                    active.wiringChanged();
                    this.connectTo(pos.getX(), pos.getY(), pos.getZ(), ConnectionType.NONE, "");
                    return true;
                }
                manager.setActivated(this, true);
            } else {
                if (active != null && existing == null) {
                    manager.setActivated(active, false);
                    active.wiringChanged();
                    BlockPos self = this.wiringPos();
                    boolean connected = this.isEntityNode()
                        ? active.connectTo(self.getX(), self.getY(), self.getZ(), ConnectionType.TO_ENTITY, wire)
                        : this.connectTo(pos.getX(), pos.getY(), pos.getZ(),
                            active.isEntityNode() ? ConnectionType.TO_ENTITY : ConnectionType.WIRE, wire);
                    if (connected) {
                        active.connectTo(player.getId(), -1, 0, ConnectionType.NONE, "");
                        if (!player.getAbilities().instabuild) {
                            held.shrink(1);
                        }
                        return true;
                    }
                }
                manager.setActivated(this, true);
                this.connectTo(player.getId(), -1, 0, ConnectionType.TO_PLAYER, wire);
            }
        }
        this.wiringChanged();
        return true;
    }
}
