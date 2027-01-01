package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import jp.ngt.rtm.electric.Connection.ConnectionType;
import jp.ngt.rtm.entity.EntityElectricalWiring;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 配線の節をまとめ、信号を届ける */
public final class ElectricalWiringManager {
    private static final Map<Level, ElectricalWiringManager> INSTANCES = new IdentityHashMap<>();
    private static final double SEARCH_BLOCK_SQ = 128.0D * 128.0D;
    private static final double SEARCH_ENTITY = 64.0D;

    private final Long2ObjectMap<WiringNode> registry = new Long2ObjectOpenHashMap<>();
    private final Set<WiringNode> activated = Collections.newSetFromMap(new IdentityHashMap<>());
    /** 旧版の電線。両端 → ブロック */
    private final Long2ObjectMap<List<InstalledObjectBlockEntity>> oldWires = new Long2ObjectOpenHashMap<>();
    private long topologyRevision;

    private final java.lang.ref.WeakReference<Level> world;

    private ElectricalWiringManager(Level level) {
        this.world = new java.lang.ref.WeakReference<>(level);
    }

    public static ElectricalWiringManager get(Level level) {
        return INSTANCES.computeIfAbsent(level, ElectricalWiringManager::new);
    }

    public static ElectricalWiringManager get(Object world) {
        return get(jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
    }

    public static void onWorldUnload(Object world) {
        INSTANCES.remove(jp.ngt.ngtlib.block.BlockUtil.toLevel(world));
    }

    /** サーバー終了時 */
    public static void clearAll() {
        INSTANCES.clear();
    }

    public void register(WiringNode node) {
        if (this.registry.put(node.wiringPos().asLong(), node) != node) {
            this.markTopologyChanged();
        }
    }

    /** 接続は残す */
    public void unregister(WiringNode node) {
        this.activated.remove(node);
        long key = node.wiringPos().asLong();
        if (this.registry.get(key) == node) {
            this.registry.remove(key);
            this.markTopologyChanged();
        }
    }

    public long getTopologyRevision() {
        return this.topologyRevision;
    }

    public void markTopologyChanged() {
        ++this.topologyRevision;
    }

    public void onNodeRemoved(int x, int y, int z) {
        Level level = this.world.get();
        if (level != null) {
            this.onNodeRemoved(level, new BlockPos(x, y, z));
        }
    }

    /** 無ければ null */
    public WiringNode getTile(int x, int y, int z) {
        return this.registry.get(BlockPos.asLong(x, y, z));
    }

    /** ほかの節からの接続も切る */
    public void onNodeRemoved(Level level, BlockPos pos) {
        WiringNode removed = this.registry.remove(pos.asLong());
        if (removed != null) {
            this.activated.remove(removed);
            this.markTopologyChanged();
        }
        for (WiringNode node : new ArrayList<>(this.registry.values())) {
            // 直付けの相手は置き直しに備えて残す
            Connection c = node.getConnection(pos.getX(), pos.getY(), pos.getZ());
            if (c != null && (removed != null || c.type != ConnectionType.DIRECT)) {
                node.connectTo(pos.getX(), pos.getY(), pos.getZ(), ConnectionType.NONE, "");
            }
        }
        List<InstalledObjectBlockEntity> wires = this.oldWires.get(pos.asLong());
        if (wires != null) {
            for (InstalledObjectBlockEntity wire : new ArrayList<>(wires)) {
                level.removeBlock(wire.getBlockPos(), false);
            }
        }
    }

    public void removePlayerConnections(Player player) {
        for (WiringNode node : new ArrayList<>(this.registry.values())) {
            Connection c = node.getConnection(player.getId(), -1, 0);
            if (c != null && c.type == ConnectionType.TO_PLAYER) {
                node.connectTo(player.getId(), -1, 0, ConnectionType.NONE, "");
            }
        }
    }

    public void setActivated(WiringNode node, boolean active) {
        node.setWiringActivated(active);
        if (active) {
            this.activated.add(node);
        } else {
            this.activated.remove(node);
        }
    }

    /** ブロックが先、無ければエンティティ */
    WiringNode nearestActivated(WiringNode from) {
        WiringNode block = null;
        WiringNode entity = null;
        double blockDistance = SEARCH_BLOCK_SQ;
        double entityDistance = Double.MAX_VALUE;
        BlockPos origin = from.wiringPos();
        for (WiringNode node : this.activated) {
            if (node == from) {
                continue;
            }
            BlockPos pos = node.wiringPos();
            double distance = pos.distSqr(origin);
            if (!node.isEntityNode()) {
                if (distance < blockDistance) {
                    blockDistance = distance;
                    block = node;
                }
            } else if (distance < entityDistance && Math.abs(pos.getX() - origin.getX()) <= SEARCH_ENTITY
                    && Math.abs(pos.getY() - origin.getY()) <= SEARCH_ENTITY
                    && Math.abs(pos.getZ() - origin.getZ()) <= SEARCH_ENTITY) {
                entityDistance = distance;
                entity = node;
            }
        }
        return block != null ? block : entity;
    }

    /** 読み込み済みだけ */
    static WiringNode findNode(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return null;
        }
        return level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            ? be : EntityElectricalWiring.find(level, pos);
    }

    /** 本家 IBlockConnective */
    public static boolean isConnective(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof InstalledObjectBlockEntity object) {
            InstalledObjectCategory category = object.getCategory();
            return object.isWiring() || category == InstalledObjectCategory.SIGNAL
                || category == InstalledObjectCategory.SPEAKER;
        }
        return be instanceof IProvideElectricity;
    }

    private record Hop(BlockPos pos, WiringNode node, int level) {
    }

    /** 繋がる節の全部へ届ける */
    public void propagateSignal(WiringNode origin, int level) {
        this.propagate(origin.wiringLevel(), origin.wiringPos(), origin, level);
    }

    /** 旧版の電線から */
    void propagateFromOldWire(Level level, BlockPos pos, int signal) {
        if (this.oldWires.containsKey(pos.asLong())) {
            this.propagate(level, pos, null, signal);
        }
    }

    private void propagate(Level world, BlockPos start, WiringNode origin, int level) {
        if (world == null || world.isClientSide) {
            return;
        }
        Set<BlockPos> visited = new java.util.HashSet<>();
        ArrayDeque<Hop> queue = new ArrayDeque<>();
        visited.add(start);
        this.visit(world, new Hop(start, origin, level), queue, visited);
        Hop hop;
        while ((hop = queue.poll()) != null) {
            if (hop.node != null) {
                hop.node.onReceiveSignal(hop.level);
            }
            this.visit(world, hop, queue, visited);
        }
    }

    private void visit(Level world, Hop hop, ArrayDeque<Hop> queue, Set<BlockPos> visited) {
        if (hop.node != null) {
            List<Connection> connections = List.copyOf(hop.node.getConnectionList());
            for (Connection c : connections) {
                if (c.type == ConnectionType.DIRECT) {
                    hop.node.applyToDirectConnection(c, hop.level);
                } else if (c.type == ConnectionType.WIRE || c.type == ConnectionType.TO_ENTITY) {
                    this.enqueue(world, new BlockPos(c.x, c.y, c.z), hop.level, queue, visited);
                }
            }
        }
        if (this.oldWires.isEmpty()) {
            return;
        }
        List<InstalledObjectBlockEntity> wires = this.oldWires.get(hop.pos.asLong());
        if (wires != null) {
            for (InstalledObjectBlockEntity wire : wires) {
                BlockPos other = hop.pos.equals(wire.getWireStart()) ? wire.getWireEnd() : wire.getWireStart();
                this.enqueue(world, other, hop.level, queue, visited);
            }
        }
    }

    private void enqueue(Level world, BlockPos pos, int level, ArrayDeque<Hop> queue, Set<BlockPos> visited) {
        if (!visited.add(pos)) {
            return;
        }
        WiringNode node = this.registry.get(pos.asLong());
        if (node == null) {
            node = findNode(world, pos);
        }
        if (node == null && this.oldWires.containsKey(pos.asLong()) && world.isLoaded(pos)
                && world.getBlockEntity(pos) instanceof TileEntitySignalConverter converter) {
            converter.setElectricity(pos.getX(), pos.getY(), pos.getZ(), level);
            level = switch (converter.getConverterType()) {
                case Increment, Decrement -> converter.getElectricity();
                default -> level;
            };
        } else if (node == null) {
            return;
        }
        queue.add(new Hop(pos, node, level));
    }

    // 旧版の電線
    public void addOldWire(InstalledObjectBlockEntity wire) {
        for (BlockPos end : new BlockPos[]{wire.getWireStart(), wire.getWireEnd()}) {
            List<InstalledObjectBlockEntity> list = this.oldWires.computeIfAbsent(end.asLong(), k -> new ArrayList<>(2));
            if (!list.contains(wire)) {
                list.add(wire);
                this.markTopologyChanged();
            }
        }
    }

    public void removeOldWire(InstalledObjectBlockEntity wire) {
        for (BlockPos end : new BlockPos[]{wire.getWireStart(), wire.getWireEnd()}) {
            List<InstalledObjectBlockEntity> list = this.oldWires.get(end.asLong());
            if (list != null && list.remove(wire)) {
                this.markTopologyChanged();
                if (list.isEmpty()) {
                    this.oldWires.remove(end.asLong());
                }
            }
        }
    }
}
