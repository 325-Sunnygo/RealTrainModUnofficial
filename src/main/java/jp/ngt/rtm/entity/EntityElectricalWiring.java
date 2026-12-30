package jp.ngt.rtm.entity;

import jp.ngt.rtm.electric.Connection;
import jp.ngt.rtm.electric.Connection.ConnectionType;
import jp.ngt.rtm.electric.ElectricalWiringManager;
import jp.ngt.rtm.electric.IProvideElectricity;
import jp.ngt.rtm.electric.WiringNode;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** jp.ngt.rtm.electric.EntityElectricalWiring 1 */
public abstract class EntityElectricalWiring extends EntityInstalledObject
        implements IProvideElectricity, WiringNode {

    private static final EntityDataAccessor<String> DATA_CONNECTIONS =
            SynchedEntityData.defineId(EntityElectricalWiring.class, EntityDataSerializers.STRING);

    /** TileEntityElectricalWiring.connections */
    private final List<Connection> connections = new ArrayList<>();
    private static final EntityDataAccessor<Boolean> DATA_ACTIVATED =
            SynchedEntityData.defineId(EntityElectricalWiring.class, EntityDataSerializers.BOOLEAN);

    private int prevSignal;
    private long lastTopologyRevision = -1L;

    protected EntityElectricalWiring(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CONNECTIONS, "");
        builder.define(DATA_ACTIVATED, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key == DATA_CONNECTIONS) {
            this.readSyncedConnections(this.entityData.get(DATA_CONNECTIONS));
        }
    }

    /** getConnectionList rendering */
    public List<Connection> getConnectionList() {
        return this.connections;
    }

    @Override
    public Level wiringLevel() {
        return this.level();
    }

    @Override
    public BlockPos wiringPos() {
        return this.blockPosition();
    }

    @Override
    public boolean isEntityNode() {
        return true;
    }

    @Override
    public boolean isWiringActivated() {
        return this.entityData.get(DATA_ACTIVATED);
    }

    @Override
    public void setWiringActivated(boolean activated) {
        this.entityData.set(DATA_ACTIVATED, activated);
    }

    @Override
    public void wiringChanged() {
        this.syncConnections();
    }

    @Override
    public void onReceiveSignal(int level) {
        this.setElectricity(level);
    }

    public boolean setConnectionTo(int x, int y, int z, ConnectionType type, String wireName) {
        return this.connectTo(x, y, z, type == null ? ConnectionType.NONE : type, wireName);
    }

    private void syncConnections() {
        if (this.level().isClientSide()) {
            return;
        }
        CompoundTag tag = new CompoundTag();
        Connection.writeListToNBT(tag, this.connections);
        this.entityData.set(DATA_CONNECTIONS, tag.toString());
    }

    private void readSyncedConnections(String text) {
        this.connections.clear();
        if (text == null || text.isBlank()) {
            return;
        }
        try {
            CompoundTag tag = TagParser.parseTag(text);
            this.connections.addAll(Connection.readListFromNBT(tag));
        } catch (Exception ignored) {
        }
    }

    /** 本家 TileEntityDummyEW.updateEntity */
    @Override
    public void tick() {
        super.tick();
        if (this.isRemoved()) {
            return;
        }
        if (this.level().isClientSide()) {
            if (this.isWiringActivated()) {
                BlockPos pos = this.blockPosition();
                for (int i = 0; i < 3; i++) {
                    this.level().addParticle(net.minecraft.core.particles.DustParticleOptions.REDSTONE,
                        pos.getX() + this.random.nextFloat(), pos.getY() + this.random.nextFloat(),
                        pos.getZ() + this.random.nextFloat(), 0.0D, 0.0D, 0.0D);
                }
            }
            return;
        }
        ElectricalWiringManager manager = ElectricalWiringManager.get(this.level());
        manager.register(this);
        int signal = this.getElectricity();
        if (signal >= 0 && (signal != this.prevSignal || manager.getTopologyRevision() != this.lastTopologyRevision)) {
            manager.propagateSignal(this, signal);
            this.prevSignal = signal;
            this.lastTopologyRevision = manager.getTopologyRevision();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide()) {
            ElectricalWiringManager manager = ElectricalWiringManager.get(this.level());
            if (reason == RemovalReason.KILLED || reason == RemovalReason.DISCARDED) {
                manager.onNodeRemoved(this.level(), this.blockPosition());
            }
            manager.unregister(this);
        }
        super.remove(reason);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // spawn data connections
        if (tag.contains("connections", net.minecraft.nbt.Tag.TAG_LIST)) {
            this.connections.clear();
            this.connections.addAll(Connection.readListFromNBT(tag));
            this.connections.removeIf(c -> c.type == ConnectionType.TO_PLAYER);
            // existingworld connection entity start client
            this.syncConnections();
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        Connection.writeListToNBT(tag, this.connections);
    }

    /** getElectricity: value */
    @Override
    public abstract int getElectricity();

    /** setElectricity(int): from value */
    public abstract void setElectricity(int value);

    /** IProvideElectricity.setElectricity(x,y,z,level */
    @Override
    public void setElectricity(int x, int y, int z, int level) {
        this.setElectricity(level);
    }

    /** coordinates entity return (RTMU blockcoordinates ATC/train… */
    public static EntityElectricalWiring find(Level level, BlockPos pos) {
        if (level == null || pos == null) {
            return null;
        }
        Set<EntityElectricalWiring> loaded;
        synchronized (LOADED) {
            loaded = LOADED.get(level);
        }
        if (loaded == null || loaded.isEmpty()) {
            return null;
        }
        net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(pos).inflate(0.5D);
        for (EntityElectricalWiring entity : loaded) {
            if (!entity.isRemoved() && area.intersects(entity.getBoundingBox())) {
                return entity;
            }
        }
        return null;
    }

    /** 架線の端点は毎フレーム引かれるので、エンティティ全体からの範囲検索はしない。 */
    private static final java.util.Map<Level, Set<EntityElectricalWiring>> LOADED = new java.util.WeakHashMap<>();

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        synchronized (LOADED) {
            LOADED.computeIfAbsent(this.level(), k -> java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()))
                .add(this);
        }
    }

    @Override
    public void onRemovedFromLevel() {
        super.onRemovedFromLevel();
        synchronized (LOADED) {
            Set<EntityElectricalWiring> loaded = LOADED.get(this.level());
            if (loaded != null) {
                loaded.remove(this);
            }
        }
    }

    /** 本家 interactFirst: スニーク + 素手でモデル選択、それ以外は電線の操作 */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player == null || hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            super.interact(player, hand);
        } else if (!this.level().isClientSide()) {
            this.onRightClick(player);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }
}
