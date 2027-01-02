package jp.ngt.rtm.rail;

import jp.ngt.rtm.RTMRail;
import jp.ngt.rtm.item.ItemRail;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.rail.util.RailMapCustom;
import jp.ngt.rtm.rail.util.RailPosition;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/** レール 1 本の値 */
public abstract class TileEntityLargeRailCore extends TileEntityLargeRailBase {

    /** 状態をクライアントへ */
    public void sendPacket() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            net.minecraft.world.level.block.state.BlockState st = this.getBlockState();
            this.level.sendBlockUpdated(this.getBlockPos(), st, st, 3);
        }
    }
    public boolean breaking;
    protected boolean isCollidedTrain = false;
    /** 乗っている台車が毎 tick 立てる */
    public boolean colliding = false;
    private int signal = 0;

    private RailProperty property = ItemRail.getDefaultProperty();
    public final List<RailProperty> subRails = new ArrayList<>();

    protected RailPosition[] railPositions;
    protected RailMap railmap;

    private AABB renderAABB;
    /** 描画の記憶。描く側だけが書く */
    public final com.portofino.realtrainmodunofficial.client.render.Drawn drawn = new com.portofino.realtrainmodunofficial.client.render.Drawn();

    /** 描き直すか */
    public boolean shouldRerenderRail;
    public int fixRTMRailMapVersion;

    /** 読み込み済みのコア (WebCTC 用) */
    private static final java.util.Set<TileEntityLargeRailCore> LOADED_CORES =
            java.util.Collections.synchronizedSet(
                    java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>()));

    public static java.util.List<TileEntityLargeRailCore> getLoadedCores(net.minecraft.world.level.Level level) {
        synchronized (LOADED_CORES) {
            java.util.ArrayList<TileEntityLargeRailCore> result = new java.util.ArrayList<>(LOADED_CORES.size());
            for (TileEntityLargeRailCore core : LOADED_CORES) {
                if (core != null && core.getLevel() == level && !core.isRemoved()) {
                    result.add(core);
                }
            }
            return result;
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        LOADED_CORES.add(this);
        com.portofino.realtrainmodunofficial.ClientHooks.placed(this, this.drawn);
        // 道床はこの線形から作る
        this.refreshBallastArea();
    }

    /** 線形が届いたら道床を作る */
    private boolean pendingBallastRefresh;

    /** 道床を作り直す (画面側) */
    public void refreshBallastArea() {
        if (this.level == null || !this.level.isClientSide()) {
            return;
        }
        // 線形が無ければ後でやる
        if (!this.isLoaded()) {
            this.pendingBallastRefresh = true;
            return;
        }
        this.pendingBallastRefresh = false;
        // レールの形も捨てる
        com.portofino.realtrainmodunofficial.ClientHooks.invalidateRailMesh(this.level,
                this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ());
        this.shouldRerenderRail = true;
        int[] size = this.getRailSize();
        int pad = (this.getProperty().getModelSet().getConfig().ballastWidth >> 1) + 2;
        com.portofino.realtrainmodunofficial.ClientHooks.refreshRailBallast(this.level,
                size[0] - pad, size[1] - 3, size[2] - pad,
                size[3] + pad, size[4] + 3, size[5] + pad);
    }

    public TileEntityLargeRailCore(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);

        this.readRailProperties(nbt);
        this.readRailData(nbt);
        this.resourceState.dataMap.readFromNBT(nbt.getCompound("State"));
        // 線形を作り直す
        this.railmap = null;
        this.renderAABB = null;
        this.drawn.reset();
        this.shouldRerenderRail = true;
        // 道床も作り直す
        this.refreshBallastArea();
    }

    public void readRailProperties(CompoundTag nbt) {
        if (nbt.contains("Property")) {
            this.property = RailProperty.readFromNBT(nbt.getCompound("Property"));
            this.subRails.clear();
            ListTag list = nbt.getList("SubRails", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag nbt1 = list.getCompound(i);
                RailProperty property = RailProperty.readFromNBT(nbt1);
                this.subRails.add(property);
            }
        } else { // 1.7.10 の .24 まで
            this.property = RTMRail.getProperty(nbt.getByte("railShape"), ((BlockLargeRailBase) this.getBlockType()).railTextureType);
        }
    }

    protected void readRailData(CompoundTag nbt) {
        this.railPositions = new RailPosition[2];
        if (nbt.contains("StartRP")) {
            this.railPositions[0] = RailPosition.readFromNBT(nbt.getCompound("StartRP"));
            this.railPositions[1] = RailPosition.readFromNBT(nbt.getCompound("EndRP"));
            RailPosition.laid(this.railPositions);
            this.fixRTMRailMapVersion = nbt.getInt("fixRTMRailMapVersion");
        }
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);

        this.writeRailProperties(nbt);
        this.writeRailData(nbt);
        CompoundTag state = this.resourceState.dataMap.writeToNBT(true);
        if (!state.getList("DataList", net.minecraft.nbt.Tag.TAG_COMPOUND).isEmpty()) {
            nbt.put("State", state);
        }
    }

    public void writeRailProperties(CompoundTag nbt) {
        CompoundTag nbtProp = new CompoundTag();
        this.property.writeToNBT(nbtProp);
        nbt.put("Property", nbtProp);
        ListTag tagList = new ListTag();
        this.subRails.forEach(property -> {
            CompoundTag nbtProp1 = new CompoundTag();
            property.writeToNBT(nbtProp1);
            tagList.add(nbtProp1);
        });
        nbt.put("SubRails", tagList);
    }

    protected void writeRailData(CompoundTag nbt) {
        if (this.railPositions != null && this.railPositions.length >= 2
                && this.railPositions[0] != null && this.railPositions[1] != null) {
            nbt.put("StartRP", this.railPositions[0].writeToNBT());
            nbt.put("EndRP", this.railPositions[1].writeToNBT());
        }
        nbt.putInt("fixRTMRailMapVersion", this.fixRTMRailMapVersion);
    }

    public void createRailMap() {
        if (this.isLoaded()) // 線形が届くまで作らない
        {
            this.railmap = RailMapCustom.between(this.railPositions[0], this.railPositions[1], this.fixRTMRailMapVersion);
        }
    }

    /** 線形が届いたか */
    public boolean isLoaded() {
        if (this.railPositions == null || this.railPositions.length == 0) return false;
        for (RailPosition p : this.railPositions) {
            if (p == null) return false;
        }
        return true;
    }

    public int getRailRenderMinimumSplit() { return 0; }
    public int getRailRenderEndOffset() { return 0; }
    public boolean shouldRenderRailStartCap() { return true; }
    public boolean shouldRenderRailEndCap() { return true; }

    public RailPosition[] getRailPositions() {
        return this.railPositions;
    }

    public void setRailPositions(RailPosition[] par1) {
        this.railPositions = RailPosition.laid(par1);
        this.railmap = null;
        this.renderAABB = null;
        this.drawn.reset();
    }

    /** 写した先へ線形ごと動かす */
    @Override
    public void setPos(int x, int y, int z, int prevX, int prevY, int prevZ) {
        movePositions(this.railPositions, x - prevX, y - prevY, z - prevZ);
        super.setPos(x, y, z, prevX, prevY, prevZ);
        this.invalidateRailMapCache();
        this.refreshBallastArea();
    }

    protected static void movePositions(RailPosition[] positions, int x, int y, int z) {
        if (positions != null) {
            for (RailPosition rp : positions) {
                if (rp != null) rp.movePos(x, y, z);
            }
        }
    }

    public RailProperty getProperty() {
        return this.property;
    }

    public void setProperty(String s, Block block, int p3, float p4) {
        this.property = new RailProperty(s, block, p3, p4);
    }

    public void setProperty(RailProperty p1) {
        this.property = p1;
    }

    public int getSignal() {
        return this.signal;
    }

    public void setSignal(int par1) {
        this.signal = par1;
    }

    public boolean isCollidedTrain() {
        return this.isCollidedTrain;
    }

    public int getFixRTMRailMapVersion() {
        return this.fixRTMRailMapVersion;
    }

    public void setFixRTMRailMapVersion(int version) {
        this.fixRTMRailMapVersion = version;
    }

    @Override
    public TileEntityLargeRailCore getRailCore() {
        return this;
    }

    public void replaceRail(RailProperty state) {
        CompoundTag tag = new CompoundTag();
        state.writeToNBT(tag);
        this.property = RailProperty.readFromNBT(tag);
        this.subRails.clear();
        this.setChanged();
        this.markBlockForUpdate();
    }

    public void addSubRail(RailProperty state) {
        CompoundTag tag = new CompoundTag();
        state.writeToNBT(tag);
        RailProperty newState = RailProperty.readFromNBT(tag);
        RailProperty oldState = this.subRails.stream().filter(state1 -> state1.railModel.equals(newState.railModel)).findFirst().orElse(null);
        if (oldState == null) {
            if (!this.getProperty().railModel.equals(newState.railModel)) {
                this.subRails.add(newState);
            }
        } else {
            this.subRails.remove(oldState);
        }
        this.setChanged();
        this.markBlockForUpdate();
    }

    protected void markBlockForUpdate() {
        if (this.level != null) {
            BlockState state = this.level.getBlockState(this.worldPosition);
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }

    public void tick() {
        // 取りこぼした道床を作る
        if (this.pendingBallastRefresh && this.level != null && this.level.isClientSide()) {
            this.refreshBallastArea();
        }
        if (this.level != null && !this.level.isClientSide) {
            this.isCollidedTrain = this.colliding;
            this.colliding = false;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityLargeRailCore be) {
        be.tick();
    }

    @Override
    public RailMap getRailMap(Entity entity) {
        if (this.railmap == null) {
            this.createRailMap();
        }
        return this.railmap;
    }

    public void breakLogicalRail() {
        if(level==null || breaking)return;breaking=true;
        var maps=getAllRailMaps();if(maps!=null) {for(var map:maps)if(map!=null)map.breakRail(level,getProperty(),this);}
        else level.removeBlock(getBlockPos(),false);
    }
    public boolean isLogicalRailOccupied() {return isCollidedTrain();}

    public boolean isSameLogicalRail(TileEntityLargeRailCore other) {return this==other;}
    public jp.ngt.rtm.rail.util.RailPosition[] getLogicalRailPositions() {return getRailPositions();}

    private RailMap cachedSingleRailMap;
    private RailMap[] cachedSingleRailMapArray;

    public RailMap[] getAllRailMaps() {
        RailMap rm = this.getRailMap(null);
        if (rm == null) {
            return null;
        }
        if (rm != this.cachedSingleRailMap || this.cachedSingleRailMapArray == null) {
            this.cachedSingleRailMap = rm;
            this.cachedSingleRailMapArray = new RailMap[]{rm};
        }
        return this.cachedSingleRailMapArray;
    }

    @Override
    public AABB getRenderBoundingBox() {
        if (!this.isLoaded()) {
            return AABB.INFINITE;
        }

        if (this.renderAABB == null) {
            this.renderAABB = this.getRenderAABB();
            if (this.renderAABB == null) {
                return AABB.INFINITE;
            }
        }
        return this.renderAABB;
    }

    /** 最初の 1 回だけ */
    protected AABB getRenderAABB() {
        int[] size = this.getRailSize();
        double minX = size[0], minY = size[1], minZ = size[2];
        double maxX = size[3], maxY = size[4], maxZ = size[5];
        RailMap[] maps = this.getAllRailMaps();
        if (maps != null) {
            final int samples = 8;
            for (RailMap map : maps) {
                if (map == null) continue;
                for (int i = 0; i <= samples; i++) {
                    double[] p = map.getRailPos(samples, i);
                    double h = map.getRailHeight(samples, i);
                    if (p[1] < minX) minX = p[1];
                    if (p[1] > maxX) maxX = p[1];
                    if (h < minY) minY = h;
                    if (h > maxY) maxY = h;
                    if (p[0] < minZ) minZ = p[0];
                    if (p[0] > maxZ) maxZ = p[0];
                }
            }
        }
        AABB aabb = new AABB(minX - 3.5, minY - 10, minZ - 3.5, maxX + 5.5, maxY + 2, maxZ + 5.5);
        if (aabb.maxX - aabb.minX <= 3 && aabb.maxZ - aabb.minZ <= 3) {
            return null;
        }
        return aabb;
    }

    public int[] getRailSize() {
        int minX = this.railPositions[0].blockX;
        int maxX = minX;
        int minY = this.railPositions[0].blockY;
        int maxY = minY;
        int minZ = this.railPositions[0].blockZ;
        int maxZ = minZ;
        for (int i = 1; i < this.railPositions.length; i++) {
            RailPosition rp = this.railPositions[i];
            if (rp == null) continue;
            if (rp.blockX < minX) minX = rp.blockX;
            if (rp.blockX > maxX) maxX = rp.blockX;
            if (rp.blockY < minY) minY = rp.blockY;
            if (rp.blockY > maxY) maxY = rp.blockY;
            if (rp.blockZ < minZ) minZ = rp.blockZ;
            if (rp.blockZ > maxZ) maxZ = rp.blockZ;
        }
        return new int[]{minX, minY, minZ, maxX, maxY, maxZ};
    }

    /** アイテムの説明文 */
    public abstract String getRailShapeName();

    @Deprecated
    public String getRailDefinitionId() {
        return this.getProperty().railModel;
    }

    /** スクリプト用 */
    public ResourceStateCompat getResourceState() {
        return this.resourceState;
    }

    private final ResourceStateCompat resourceState = new ResourceStateCompat(this);

    /** getPos */
    public net.minecraft.core.BlockPos func_174877_v() {
        return this.getBlockPos();
    }

    /** 本家 ResourceStateRail */
    public static final class ResourceStateCompat {
        private final TileEntityLargeRailCore rail;

        public final jp.ngt.rtm.modelpack.state.DataMap dataMap = new jp.ngt.rtm.modelpack.state.DataMap();

        public ResourceStateCompat(TileEntityLargeRailCore rail) {
            this.rail = rail;
            this.dataMap.setEntity(rail);
        }

        public TileEntityLargeRailCore getRail() {
            return this.rail;
        }

        /** レールのモデル名 */
        public String getResourceName() {
            return this.rail == null ? "" : this.rail.getRailDefinitionId();
        }

        public jp.ngt.rtm.modelpack.modelset.ModelSetRail getResourceSet() {
            return this.rail.getProperty().getModelSet();
        }

        public jp.ngt.rtm.modelpack.state.DataMap getDataMap() {
            return this.dataMap;
        }
    }

    @Deprecated
    public AABB getCachedRenderBounds() {
        return this.getRenderBoundingBox();
    }

    /** 分岐でなければ null */
    @Deprecated
    public jp.ngt.rtm.rail.util.Point[] getSwitchPoints() {
        return null;
    }

    /** 開通中の番号 */
    @Deprecated
    public int getActiveSegmentIndex() {
        return 0;
    }

    @Deprecated
    public int getPreviousSegmentIndex() {
        return 0;
    }

    /** 転換の進み (0〜1) */
    @Deprecated
    public float getSwitchProgress(float partialTick) {
        return 1.0F;
    }

    protected void invalidateRailMapCache() {
        this.railmap = null;
        this.renderAABB = null;
        this.drawn.reset();
    }

    protected Block getBallastBlock() {
        return RTMRailBlocks.LARGE_RAIL_BASE.get();
    }

    protected void reconcilePositionBlocks(RailPosition[] oldPositions, RailPosition[] newPositions) {
    }

    /** 1.12.2: 置けなければ false */
    public boolean relocateRail(RailPosition[] newPositions) {
        if (this.level == null || this.level.isClientSide() || !this.isLoaded() || newPositions == null) {
            return false;
        }
        RailMap[] oldMaps = this.getAllRailMaps();
        RailPosition[] oldPositions = this.railPositions;
        java.util.Set<BlockPos> oldBlocks = new java.util.LinkedHashSet<>();
        if (oldMaps != null) {
            for (RailMap map : oldMaps) {
                for (int[] pos : map.getRailBlockList(this.getProperty())) {
                    oldBlocks.add(new BlockPos(pos[0], pos[1], pos[2]));
                }
            }
        }
        this.railPositions = RailPosition.laid(newPositions);
        this.invalidateRailMapCache();
        RailMap[] newMaps = this.getAllRailMaps();
        boolean placeable = newMaps != null && newMaps.length > 0;
        for (int i = 0; placeable && i < newMaps.length; i++) {
            placeable = newMaps[i].canPlaceRail(this.level, false, this.getProperty());
        }
        if (!placeable) {
            this.railPositions = oldPositions;
            this.invalidateRailMapCache();
            return false;
        }
        for (BlockPos pos : oldBlocks) {
            if (this.level.getBlockEntity(pos) instanceof TileEntityLargeRailBase rail && rail != this) {
                TileEntityLargeRailCore owner = rail.getRailCore();
                if (owner == null || owner == this) {
                    this.level.removeBlockEntity(pos);
                    this.level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        int[] start = this.getStartPoint();
        for (RailMap map : newMaps) {
            map.setRail(this.level, this.getBallastBlock(), start[0], start[1], start[2], this.getProperty());
        }
        this.reconcilePositionBlocks(oldPositions, newPositions);
        this.sendPacket();
        return true;
    }

    /** 1.12.2 */
    public List<int[]> getRailGroupCorePositions() {
        return java.util.Collections.singletonList(this.getStartPoint().clone());
    }

    public int[] getSelectorPos() {
        return new int[]{this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ()};
    }

    public void updateResourceState() {
        this.sendPacket();
        this.shouldRerenderRail = true;
    }

    public boolean closeGui(Object state) {
        return true;
    }

    public void readRailStates(Object nbt) {
        this.readRailProperties(jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt));
    }

    public void writeRailStates(Object nbt) {
        this.writeRailProperties(jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt));
    }

    public byte getPacketType() {
        return jp.ngt.rtm.network.PacketLargeRailCore.TYPE_NORMAL;
    }
}
