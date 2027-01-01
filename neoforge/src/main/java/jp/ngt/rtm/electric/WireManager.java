package jp.ngt.rtm.electric;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import jp.ngt.ngtlib.math.ILine;
import jp.ngt.ngtlib.math.StraightLine;
import jp.ngt.rtm.electric.Connection.ConnectionType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** 架線の高さ (パンタグラフ用) */
public final class WireManager {
    public static final WireManager INSTANCE = new WireManager();
    private static final int SPLIT = 512;
    private static final double Y_RANGE = 2.0D;

    private final Map<Level, Wires> loadedWires = new WeakHashMap<>();

    private WireManager() {
    }

    private static final class Wires {
        /** チャンク → 架線 */
        final Long2ObjectMap<List<WireEntry>> byChunk = new Long2ObjectOpenHashMap<>();
        /** 設置物 → 架線 */
        final Long2ObjectMap<List<WireEntry>> byOwner = new Long2ObjectOpenHashMap<>();
    }

    public static final class WireEntry {
        public final ILine lineXZ;
        public final double minX, maxX, minY, maxY, minZ, maxZ;

        public WireEntry(ILine lineXZ, double minY, double maxY) {
            this.lineXZ = lineXZ;
            this.minY = minY;
            this.maxY = maxY;
            double[] d1 = lineXZ.getPoint(SPLIT, 0);
            double[] d2 = lineXZ.getPoint(SPLIT, SPLIT);
            this.minX = Math.min(d1[1], d2[1]);
            this.maxX = Math.max(d1[1], d2[1]);
            this.minZ = Math.min(d1[0], d2[0]);
            this.maxZ = Math.max(d1[0], d2[0]);
        }

        /** 内側クラスを外から作る形 */
        public WireEntry(WireManager manager, ILine lineXZ, double minY, double maxY) {
            this(lineXZ, minY, maxY);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof WireEntry entry && entry.lineXZ.equals(this.lineXZ)
                && entry.minY == this.minY && entry.maxY == this.maxY;
        }

        @Override
        public int hashCode() {
            return this.lineXZ.hashCode();
        }

        public boolean inRange(double x, double y, double z) {
            return x >= this.minX - 1.0D && x <= this.maxX + 1.0D
                    && y >= this.minY - Y_RANGE && y <= this.maxY + Y_RANGE
                    && z >= this.minZ - 1.0D && z <= this.maxZ + 1.0D;
        }

        public boolean inRange(float yaw, double x, double y, double z) {
            float cos = Math.abs((float) Math.cos(Math.toRadians(yaw)));
            float sin = Math.abs((float) Math.sin(Math.toRadians(yaw)));
            return x >= this.minX - cos && x <= this.maxX + cos
                    && y >= this.minY - Y_RANGE && y <= this.maxY + Y_RANGE
                    && z >= this.minZ - sin && z <= this.maxZ + sin;
        }
    }

    public void clear() {
        this.loadedWires.clear();
    }

    /** 読み込み・同期のたびに登録し直す */
    public void refresh(InstalledObjectBlockEntity owner) {
        this.rebuild(owner);
        // 相手が先に読み込まれていた時
        Level level = owner.getLevel();
        List<Connection> connections = owner.getConnectionList();
        for (int i = 0; level != null && i < connections.size(); i++) {
            Connection c = connections.get(i);
            BlockPos target;
            if (c.type == ConnectionType.WIRE && level.isLoaded(target = new BlockPos(c.x, c.y, c.z))
                    && level.getBlockEntity(target) instanceof InstalledObjectBlockEntity other) {
                this.rebuild(other);
            }
        }
    }

    private void rebuild(InstalledObjectBlockEntity owner) {
        this.remove(owner);
        Level level = owner.getLevel();
        if (level == null) {
            return;
        }
        if (owner.getCategory() == InstalledObjectCategory.WIRE) {
            if (owner.getWireStart() != null && owner.getWireEnd() != null) {
                this.add(level, owner, end(level, owner.getWireStart()), end(level, owner.getWireEnd()),
                    owner.getDefinition());
            }
            return;
        }
        List<Connection> connections = owner.getConnectionList();
        for (int i = 0; i < connections.size(); i++) {
            Connection c = connections.get(i);
            BlockPos target;
            if (c.type == ConnectionType.WIRE && level.isLoaded(target = new BlockPos(c.x, c.y, c.z))
                    && level.getBlockEntity(target) instanceof InstalledObjectBlockEntity other) {
                this.add(level, owner, owner.getWireAttachPoint(), other.getWireAttachPoint(), wireOf(c));
            }
        }
    }

    static InstalledObjectDefinition wireOf(Connection c) {
        InstalledObjectDefinition def = InstalledObjectRegistry.getById(c.wireName);
        return def != null ? def : InstalledObjectRegistry.getByBareName(
            c.wireName.substring(c.wireName.lastIndexOf(':') + 1), InstalledObjectCategory.WIRE);
    }

    private static Vec3 end(Level level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be
            ? be.getWireAttachPoint() : Vec3.atCenterOf(pos);
    }

    private void add(Level level, InstalledObjectBlockEntity owner, Vec3 a, Vec3 b, InstalledObjectDefinition wire) {
        Vec3 low = a.y <= b.y ? a : b;
        Vec3 high = a.y <= b.y ? b : a;
        double yOffset = wire == null ? 0.0D : wire.getWireYOffset();
        WireEntry entry = new WireEntry(new StraightLine(low.z, low.x, high.z, high.x), low.y + yOffset, high.y + yOffset);
        Wires wires = this.loadedWires.computeIfAbsent(level, k -> new Wires());
        wires.byOwner.computeIfAbsent(owner.getBlockPos().asLong(), k -> new ArrayList<>(2)).add(entry);
        for (int cx = Mth.floor(entry.minX) >> 4; cx <= Mth.floor(entry.maxX) >> 4; ++cx) {
            for (int cz = Mth.floor(entry.minZ) >> 4; cz <= Mth.floor(entry.maxZ) >> 4; ++cz) {
                wires.byChunk.computeIfAbsent(ChunkPos.asLong(cx, cz), k -> new ArrayList<>()).add(entry);
            }
        }
    }

    public void remove(InstalledObjectBlockEntity owner) {
        Wires wires = this.loadedWires.get(owner.getLevel());
        List<WireEntry> entries = wires == null ? null : wires.byOwner.remove(owner.getBlockPos().asLong());
        if (entries == null) {
            return;
        }
        for (WireEntry entry : entries) {
            for (int cx = Mth.floor(entry.minX) >> 4; cx <= Mth.floor(entry.maxX) >> 4; ++cx) {
                for (int cz = Mth.floor(entry.minZ) >> 4; cz <= Mth.floor(entry.maxZ) >> 4; ++cz) {
                    long key = ChunkPos.asLong(cx, cz);
                    List<WireEntry> list = wires.byChunk.get(key);
                    if (list != null && list.remove(entry) && list.isEmpty()) {
                        wires.byChunk.remove(key);
                    }
                }
            }
        }
    }

    /** 無ければ y のまま */
    public double getWireY(Level level, float yaw, double x, double y, double z) {
        Wires wires = this.loadedWires.get(level);
        List<WireEntry> list = wires == null ? null
            : wires.byChunk.get(ChunkPos.asLong(Mth.floor(x) >> 4, Mth.floor(z) >> 4));
        if (list == null) {
            return y;
        }
        double best = Double.MAX_VALUE;
        for (int i = 0; i < list.size(); i++) {
            WireEntry entry = list.get(i);
            if (entry.inRange(yaw, x, y, z)) {
                int index = entry.lineXZ.getNearlestPoint(SPLIT, x, z);
                best = Math.min(best, entry.minY + (entry.maxY - entry.minY) * ((double) index / SPLIT)
                    + jp.ngt.rtm.entity.train.EntityTrainBase.TRAIN_HEIGHT);
            }
        }
        return best == Double.MAX_VALUE ? y : best;
    }

    /** 設置物の電線を登録し直す */
    public void addWire(Object tile, Object connection) {
        if (tile instanceof InstalledObjectBlockEntity owner) {
            this.refresh(owner);
        }
    }

    public void removeWire(Object tile, Object connection) {
        this.addWire(tile, connection);
    }

    /** 1.12.2: 電線そのものの高さ。無ければ y のまま */
    public double getWireY(double x, double y, double z) {
        for (Wires wires : this.loadedWires.values()) {
            List<WireEntry> list = wires.byChunk.get(ChunkPos.asLong(Mth.floor(x) >> 4, Mth.floor(z) >> 4));
            for (int i = 0; list != null && i < list.size(); i++) {
                WireEntry entry = list.get(i);
                if (entry.inRange(x, y, z)) {
                    return entry.minY + (entry.maxY - entry.minY) * ((double) entry.lineXZ.getNearlestPoint(SPLIT, x, z) / SPLIT);
                }
            }
        }
        return y;
    }

    /** スクリプト用 */
    public double getWireY(float yaw, double x, double y, double z) {
        for (Level level : this.loadedWires.keySet()) {
            double wireY = this.getWireY(level, yaw, x, y, z);
            if (wireY != y) {
                return wireY;
            }
        }
        return y;
    }
}
