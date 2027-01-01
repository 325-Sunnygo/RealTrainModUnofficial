package jp.ngt.rtm.rail;

import jp.ngt.rtm.rail.util.RailMaker;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.rail.util.RailMapSwitch;
import jp.ngt.rtm.rail.util.RailPosition;
import jp.ngt.rtm.rail.util.SwitchType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/** 分岐レールのコア */
public class TileEntityLargeRailSwitchCore extends TileEntityLargeRailCore {
    private SwitchType switchObj;
    /** 使わないが、スクリプトが名前で触る (本家) */
    private final List<RailMapSwitch> openedRails = new ArrayList<>();

    /** 先に作って後から置く */
    public TileEntityLargeRailSwitchCore() {
        this(BlockPos.ZERO, RTMRailBlocks.LARGE_RAIL_SWITCH_CORE.get().defaultBlockState());
    }

    public TileEntityLargeRailSwitchCore(BlockPos pos, BlockState state) {
        super(RTMRailBlockEntities.LARGE_RAIL_SWITCH_CORE.get(), pos, state);
    }

    @Override
    protected void readRailData(CompoundTag nbt) {
        this.readApiOverrides(nbt);
        if (this.switchObj != null && this.isSameRail(nbt)) {
            // 転換だけの同期。作り直すと動きが飛ぶ
            this.applyApiOverrides();
            return;
        }
        if (nbt.contains("Size")) {
            byte size = nbt.getByte("Size");
            this.railPositions = new RailPosition[size];

            IntStream.range(0, size).forEach(i -> this.railPositions[i] = RailPosition.readFromNBT(nbt.getCompound("RP" + i)));
            RailPosition.laid(this.railPositions);
            this.fixRTMRailMapVersion = nbt.getInt("fixRTMRailMapVersion");
        }
        this.switchObj = null;
    }

    @Override
    protected void writeRailData(CompoundTag nbt) {
        this.writeApiOverrides(nbt);
        if (this.railPositions == null) {
            return;
        }
        nbt.putByte("Size", (byte) this.railPositions.length);

        IntStream.range(0, this.railPositions.length).forEach(i -> nbt.put("RP" + i, this.railPositions[i].writeToNBT()));
        nbt.putInt("fixRTMRailMapVersion", this.fixRTMRailMapVersion);
    }

    @Override
    public void setRailPositions(RailPosition[] par1) {
        super.setRailPositions(par1);
        this.switchObj = null;
        this.onBlockChanged();
    }

    @Override
    public void createRailMap() {
        if (this.isLoaded() && this.switchObj == null) {
            this.switchObj = (new RailMaker(this.level, this.railPositions, this.fixRTMRailMapVersion)).getSwitch();
            this.applyApiOverrides();
        }
    }

    public SwitchType getSwitch() {
        if (this.switchObj == null) {
            this.createRailMap();
        }
        return this.switchObj;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getSwitch() != null) {
            this.getSwitch().onUpdate(this.level);
        }
    }

    /** 全体の再同期はしない */
    public void onBlockChanged() {
        if (this.getSwitch() != null && this.level != null) {
            this.getSwitch().onBlockChanged(this.level);
            this.applyApiOverrides();
            if (!this.level.isClientSide) {
                this.setChanged();
            }
        }
    }

    @Override
    public RailMap getRailMap(Entity entity) {
        SwitchType st = this.getSwitch();
        if (st == null) {
            return null;
        }

        if (entity == null) {
            RailMap[] maps = this.getAllRailMaps();
            return maps != null && maps.length > 0 ? maps[0] : null;
        }

        return st.getRailMap(entity);
    }

    @Override
    public RailMapSwitch[] getAllRailMaps() {
        if (this.getSwitch() != null) {
            return this.getSwitch().getAllRailMap();
        }
        return null;
    }

    @Override
    public int[] getRailSize() {
        int minX = this.startPoint[0];
        int maxX = this.startPoint[0];
        int minY = this.worldPosition.getY();
        int maxY = this.worldPosition.getY();
        int minZ = this.startPoint[2];
        int maxZ = this.startPoint[2];
        for (RailPosition rp : this.railPositions) {
            minX = Math.min(minX, rp.blockX);
            maxX = Math.max(maxX, rp.blockX);
            minZ = Math.min(minZ, rp.blockZ);
            maxZ = Math.max(maxZ, rp.blockZ);
        }
        return new int[]{minX, minY, minZ, maxX, maxY, maxZ};
    }

    @Deprecated
    @Override
    public jp.ngt.rtm.rail.util.Point[] getSwitchPoints() {
        SwitchType st = this.getSwitch();
        return st != null ? st.getPoints() : null;
    }

    @Deprecated
    @Override
    public int getActiveSegmentIndex() {
        SwitchType st = this.getSwitch();
        return st != null ? st.firstOpenRailIndex() : 0;
    }

    @Deprecated
    @Override
    public int getPreviousSegmentIndex() {
        return this.getActiveSegmentIndex();
    }

    @Override
    public String getRailShapeName() {
        SwitchType st = this.getSwitch();
        int[] box = this.getRailSize();
        if (box == null || box.length < 6) {
            // 線形が届く前
            return "Type:Switch";
        }
        return "Type:Switch " + (st != null ? st.getName() : "?") + ", " +
                "X:" + (box[3] - box[0]) + ", " +
                "Y:" + (box[4] - box[1]) + ", " +
                "Z:" + (box[5] - box[2]);
    }

    /** 1.12.2: 番号 → 反位か */
    private final java.util.Map<Integer, Boolean> apiPointOverrides = new java.util.TreeMap<>();

    private boolean isSameRail(CompoundTag nbt) {
        if (this.railPositions == null || nbt.getByte("Size") != this.railPositions.length
                || nbt.getInt("fixRTMRailMapVersion") != this.fixRTMRailMapVersion) {
            return false;
        }
        for (int i = 0; i < this.railPositions.length; i++) {
            if (this.railPositions[i] == null || !this.railPositions[i].writeToNBT().equals(nbt.getCompound("RP" + i))) {
                return false;
            }
        }
        return true;
    }

    private void applyApiOverrides() {
        jp.ngt.rtm.rail.util.Point[] points = this.switchObj == null ? null : this.switchObj.getPoints();
        if (points == null) {
            return;
        }
        for (int i = 0; i < points.length; i++) {
            jp.ngt.rtm.rail.util.Point point = points[i];
            if (point == null) {
                continue;
            }
            Boolean reversed = this.apiPointOverrides.get(i);
            point.setForcedReversed(reversed);
            if (reversed != null && point.branchDir != jp.ngt.rtm.rail.util.RailDir.NONE) {
                point.rmMain.setState(!reversed);
                point.rmBranch.setState(reversed);
            }
        }
        this.shouldRerenderRail = true;
    }

    /** 1.12.2: 赤石入力より優先 */
    public void setApiPointPosition(int pointIndex, boolean reversed) {
        this.apiPointOverrides.put(pointIndex, reversed);
        this.applyApiOverrides();
        this.sendPacket();
    }

    public void clearApiPointPosition(int pointIndex) {
        if (this.apiPointOverrides.remove(pointIndex) != null) {
            this.onBlockChanged();
            this.applyApiOverrides();
            this.sendPacket();
        }
    }

    public Boolean getApiPointPosition(int pointIndex) {
        return this.apiPointOverrides.get(pointIndex);
    }

    public void writeApiOverrides(Object nbt) {
        CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        this.apiPointOverrides.forEach((index, reversed) -> {
            CompoundTag entry = new CompoundTag();
            entry.putInt("I", index);
            entry.putBoolean("R", reversed);
            list.add(entry);
        });
        if (!list.isEmpty()) {
            tag.put("ApiPointOverrides", list);
        }
    }

    public void readApiOverrides(Object nbt) {
        this.apiPointOverrides.clear();
        net.minecraft.nbt.ListTag list = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt).getList("ApiPointOverrides", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            this.apiPointOverrides.put(entry.getInt("I"), entry.getBoolean("R"));
        }
    }

    @Override
    protected void invalidateRailMapCache() {
        super.invalidateRailMapCache();
        this.switchObj = null;
    }

    @Override
    protected void reconcilePositionBlocks(RailPosition[] oldPositions, RailPosition[] newPositions) {
        java.util.Set<BlockPos> kept = new java.util.HashSet<>();
        for (RailPosition position : newPositions) {
            BlockPos pos = new BlockPos(position.blockX, position.blockY, position.blockZ);
            kept.add(pos);
            if (!(this.level.getBlockState(pos).getBlock() instanceof BlockLargeRailSwitchBase)) {
                this.level.setBlock(pos, RTMRailBlocks.LARGE_RAIL_SWITCH_BASE.get().defaultBlockState(), 3);
                if (this.level.getBlockEntity(pos) instanceof TileEntityLargeRailBase base) {
                    base.setStartPoint(this.startPoint[0], this.startPoint[1], this.startPoint[2]);
                }
            }
        }
        for (RailPosition position : oldPositions) {
            BlockPos pos = new BlockPos(position.blockX, position.blockY, position.blockZ);
            if (!kept.contains(pos) && this.level.getBlockState(pos).getBlock() instanceof BlockLargeRailSwitchBase) {
                this.level.removeBlock(pos, false);
            }
        }
    }

    @Override
    public byte getPacketType() {
        return jp.ngt.rtm.network.PacketLargeRailCore.TYPE_SWITCH;
    }
}
