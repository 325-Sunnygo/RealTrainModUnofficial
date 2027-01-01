package jp.ngt.rtm.rail;

import com.portofino.realtrainmodunofficial.network.MarkerDisplayPayload;
import jp.ngt.rtm.RTMConfig;
import jp.ngt.rtm.rail.util.MarkerState;
import jp.ngt.rtm.rail.util.RailMaker;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.rail.util.RailMapBasic;
import jp.ngt.rtm.rail.util.RailMapCustom;
import jp.ngt.rtm.rail.util.RailPosition;
import jp.ngt.rtm.rail.util.SwitchType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** マーカーの値と仮の線形 */
public class TileEntityMarker extends BlockEntity implements jp.ngt.mccompat.tileentity.LegacyTile {
    private RailPosition rp;

    public boolean displayDistance = true; // 同期しない
    /** 0 なし / 1 格子 / 2 ベジェ */
    private byte displayMode;
    private TileEntityMarker coreMarker;
    public int editMode;

    /** アンカーを動かしている */
    public boolean followMouseMoving;
    public Player followingPlayer;

    public int startX, startY = -1, startZ;

    private List<int[]> markerPosList = new ArrayList<>();

    private RailMap[] railMaps;

    private List<int[]> grid;

    public float startPlayerPitch;
    public float startPlayerYaw;
    public byte startMarkerHeight;

    private int markerState;

    /** 同期しない */
    public boolean fitNeighbor = true;

    /** 先に作って後から置く */
    public TileEntityMarker() {
        this(BlockPos.ZERO, RTMRailBlocks.MARKER.get().defaultBlockState());
    }

    public TileEntityMarker(BlockPos pos, BlockState state) {
        this(RTMRailBlockEntities.MARKER.get(), pos, state);
    }

    public TileEntityMarker(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.markerState = MarkerState.DISTANCE.set(this.markerState, true);
        this.markerState = MarkerState.GRID.set(this.markerState, false);
        this.markerState = MarkerState.LINE1.set(this.markerState, false);
        this.markerState = MarkerState.LINE2.set(this.markerState, false);
        this.markerState = MarkerState.ANCHOR21.set(this.markerState, false);
        this.markerState = MarkerState.FIT_NEIGHBOR.set(this.markerState, true);
    }

    /** 画面側で形を変えている途中 */
    private boolean isEditing() {
        return this.level != null && this.level.isClientSide
                && (RTMConfig.use1122Marker ? this.editMode != 0 : this.followMouseMoving);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);

        if (nbt.contains("RP") && !this.isEditing()) {
            this.rp = RailPosition.readFromNBT(nbt.getCompound("RP"));
        }
        this.setMarkerState(nbt.getInt("MarkerState"));
        // 組の情報は同期だけ
        if (nbt.contains("MarkerPosList")) {
            this.startX = nbt.getInt("StartX");
            this.startY = nbt.getInt("StartY");
            this.startZ = nbt.getInt("StartZ");
            ListTag list = nbt.getList("MarkerPosList", Tag.TAG_INT_ARRAY);
            List<int[]> posList = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) {
                posList.add(((net.minecraft.nbt.IntArrayTag) list.get(i)).getAsIntArray());
            }
            this.markerPosList = posList;
            this.railMaps = null;
            this.grid = null;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);

        if (this.rp != null) {
            nbt.put("RP", this.rp.writeToNBT());
        }
        nbt.putInt("MarkerState", this.markerState);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag nbt = this.saveWithoutMetadata(registries);
        nbt.putInt("StartX", this.startX);
        nbt.putInt("StartY", this.startY);
        nbt.putInt("StartZ", this.startZ);
        ListTag list = new ListTag();
        for (int[] pos : this.markerPosList) {
            list.add(new net.minecraft.nbt.IntArrayTag(pos));
        }
        nbt.put("MarkerPosList", list);
        return nbt;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        // Fabric では設置直後に呼ばれない
        if (level != null) {
            MarkerManager.add(this);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        MarkerManager.add(this);
    }

    @Override
    public void setRemoved() {
        MarkerManager.remove(this);
        super.setRemoved();
    }

    /** rp は後から作る */
    public void tick() {
        if (this.rp == null && this.level != null) {
            BlockState state = this.getBlockState();
            if (state.getBlock() instanceof BlockMarker markerBlock) {
                byte dir = BlockMarker.getMarkerDir(state);
                byte type = (byte) (markerBlock.markerType == 1 ? 1 : 0);
                this.rp = new RailPosition(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), dir, type);
            }
        }
    }

    public void updateStartPos() {
        if (this.level == null) {
            return;
        }
        if (this.startY != -1) {
            BlockEntity tileEntity = this.level.getBlockEntity(new BlockPos(this.startX, this.startY, this.startZ));
            if (!(tileEntity instanceof TileEntityMarker)) {
                this.startY = -1;
            }
        } else {
            BlockState state = this.getBlockState();
            if (state.getBlock() instanceof BlockMarker markerBlock) {
                markerBlock.makeRailMap(this, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), null);
            }
        }
    }

    public RailPosition getMarkerRP() {
        if (this.rp == null) {
            this.tick();
        }
        return this.rp;
    }

    public void setMarkerRP(RailPosition par1) {
        this.rp = par1;
    }

    private RailPosition getMarkerRP(int[] pos) {
        return this.getMarkerRP(pos[0], pos[1], pos[2]);
    }

    private RailPosition getMarkerRP(int x, int y, int z) {
        BlockEntity tile = this.level.getBlockEntity(new BlockPos(x, y, z));
        if (tile instanceof TileEntityMarker) {
            return ((TileEntityMarker) tile).getMarkerRP();
        }
        return null;
    }

    public byte getDisplayMode() {
        return this.displayMode;
    }

    public void changeDisplayMode() {
        if (this.level != null && !this.level.isClientSide) {
            this.setDisplayMode((byte) ((this.displayMode + 1) % 3));
        }
    }

    /** サーバーは組の全員の画面へ送る */
    public void setDisplayMode(byte par1) {
        this.displayMode = par1;
        if (this.level instanceof ServerLevel serverLevel && this.getCoreMarker() != null) {
            for (int[] pos : this.getCoreMarker().markerPosList) {
                MarkerDisplayPayload.send(serverLevel, new BlockPos(pos[0], pos[1], pos[2]), par1);
            }
        }
    }

    public byte increaseHeight() {
        this.getMarkerRP().setHeight((byte) ((this.rp.height + 1) % 16));
        return this.rp.height;
    }

    public List<int[]> getGrid() {
        if (this.grid == null && this.isCoreMarker() && this.getRailMaps() != null) {
            this.grid = new ArrayList<>();
            for (RailMap rm : this.railMaps) {
                this.grid.addAll(rm.getRailBlockList(jp.ngt.rtm.item.ItemRail.getDefaultProperty()));
            }
        }
        return this.grid;
    }

    public RailMap[] getRailMaps() {
        if (this.railMaps == null && !this.markerPosList.isEmpty() && this.level != null) {
            this.rebuildRailMaps();
        }
        return this.railMaps;
    }

    /** 点から仮の線形を作る。作れなければ null */
    private RailMap[] mapsOf(List<int[]> list) {
        List<RailPosition> points = list.stream().map(this::getMarkerRP).filter(java.util.Objects::nonNull).toList();
        if (points.isEmpty()) {
            return null;
        }
        if (list.size() <= 2) {
            RailMap map = points.size() == list.size()
                ? RailMapCustom.between(points.getFirst(), points.size() == 2 ? points.get(1) : null, RailMapBasic.fixRTMRailMapVersionCurrent) : null;
            return map == null ? null : new RailMap[]{map};
        }
        SwitchType type = new RailMaker(this.level, points, RailMapBasic.fixRTMRailMapVersionCurrent).getSwitch();
        return type == null ? null : type.getAllRailMap();
    }

    private void rebuildRailMaps() {
        this.railMaps = this.mapsOf(this.markerPosList);
        this.grid = null;
    }

    public void onChangeRailShape() {
        TileEntityMarker core = this.getCoreMarker();
        if (core != null) {
            core.updateRailMap();
        } else if (!this.markerPosList.isEmpty()) {
            // コアが無くても作れる
            this.updateRailMap();
        }
    }

    public void updateRailMap() {
        // 途中で差し替わるので写す
        this.setMarkersPos(new ArrayList<>(this.markerPosList));
    }

    /** 仮の線形を作る */
    public void setMarkersPos(List<int[]> list) {
        // 途中で差し替わるので写す
        list = new ArrayList<>(list);
        RailMap[] maps = this.mapsOf(list);
        if (maps != null) {
            this.railMaps = maps;
        }
        if (this.railMaps == null) {
            return;
        }
        this.markerPosList = list;
        this.grid = null;
        for (int[] pos : list) {
            BlockEntity tile = this.level.getBlockEntity(new BlockPos(pos[0], pos[1], pos[2]));
            if (tile instanceof TileEntityMarker) {
                TileEntityMarker marker = (TileEntityMarker) tile;
                marker.setStartPos(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ());
                marker.railMaps = this.railMaps; // 線形を共有
                marker.markerPosList = list;
            }
        }

        if (!this.level.isClientSide) {
            // 相手にも同期
            for (int[] pos : list) {
                BlockPos bp = new BlockPos(pos[0], pos[1], pos[2]);
                BlockState st = this.level.getBlockState(bp);
                this.level.sendBlockUpdated(bp, st, st, 3);
            }
            BlockState st = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, st, st, 3);
        }
    }

    private void setStartPos(int x, int y, int z) {
        this.startX = x;
        this.startY = y;
        this.startZ = z;

        if (!(this.worldPosition.getX() == x && this.worldPosition.getY() == y && this.worldPosition.getZ() == z)) {
            this.markerPosList.clear();
            this.railMaps = null;
            this.grid = null;
        }
    }

    public boolean isCoreMarker() {
        return (this.startX == this.worldPosition.getX() && this.startY == this.worldPosition.getY() && this.startZ == this.worldPosition.getZ());
    }

    public TileEntityMarker getCoreMarker() {
        if (this.startY < 0) {
            return null;
        }

        if (this.coreMarker == null || this.coreMarker.worldPosition.getX() != this.startX
                || this.coreMarker.worldPosition.getY() != this.startY || this.coreMarker.worldPosition.getZ() != this.startZ) {
            this.coreMarker = null;
            BlockEntity tile = this.level.getBlockEntity(new BlockPos(this.startX, this.startY, this.startZ));
            if (tile instanceof TileEntityMarker) {
                this.coreMarker = (TileEntityMarker) tile;
            }
        }
        return this.coreMarker;
    }

    public RailPosition[] getAllRP() {
        if (this.markerPosList.isEmpty()) {
            return new RailPosition[]{this.getMarkerRP()};
        }

        List<RailPosition> list2 = new ArrayList<>();
        for (int[] ia : this.markerPosList) {
            RailPosition rp0 = this.getMarkerRP(ia[0], ia[1], ia[2]);
            if (rp0 != null) {
                list2.add(rp0);
            }
        }
        return list2.toArray(new RailPosition[0]);
    }

    public List<int[]> getMarkerPosList() {
        return this.markerPosList;
    }

    public double getDistanceFrom(double x, double y, double z) {
        double dx = this.worldPosition.getX() + 0.5D - x;
        double dy = this.worldPosition.getY() + 0.5D - y;
        double dz = this.worldPosition.getZ() + 0.5D - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public void updateMarkerRM(Player player) {
        BlockState state = this.getBlockState();
        if (state.getBlock() instanceof BlockMarker markerBlock) {
            markerBlock.makeRailMap(this, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), player);
        }
    }

    public int getMarkerState() {
        return markerState;
    }

    public void setMarkerState(int markerState) {
        this.markerState = markerState;
    }

    public boolean getState(MarkerState state) {
        return state.get(this.markerState);
    }

    public void flipState(MarkerState state) {
        boolean data = state.get(this.markerState);
        setState(state, !data);
    }

    public void setState(MarkerState state, boolean data) {
        this.updateStartPos();
        if (!isCoreMarker()) {
            TileEntityMarker marker = this.getCoreMarker();
            if (marker != null) {
                marker.setState(state, data);
            } else if (state == MarkerState.DISTANCE) {
                this.setMarkerState(state.set(this.markerState, data));
            }
        } else {
            this.setMarkerState(state.set(this.markerState, data));
            this.markerPosList.stream()
                    .map(pos -> this.level.getBlockEntity(new BlockPos(pos[0], pos[1], pos[2])))
                    .filter(TileEntityMarker.class::isInstance).map(TileEntityMarker.class::cast)
                    .forEach(marker -> marker.setMarkerState(this.markerState));
        }
    }

    public String getStateString(MarkerState state) {
        boolean data = state.get(this.markerState);
        return String.format("%s : %s", state.toString(), data ? "ON" : "OFF");
    }

    public void setMarkerHeight(int height) {
        this.getMarkerRP().setHeight((byte) Math.max(0, Math.min(15, height)));
    }
}
