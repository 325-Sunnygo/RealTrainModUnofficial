package jp.ngt.rtm.rail;

import jp.ngt.ngtlib.block.TileEntityCustom;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.rtm.rail.util.RailMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** レール 1 ブロックの値 */
public class TileEntityLargeRailBase extends BlockEntity implements ILargeRail, TileEntityCustom, jp.ngt.ngtlib.protection.Lockable, jp.ngt.mccompat.tileentity.LegacyTile {
    private static final int SPLIT = 128;

    /** 鍵は核に掛かる */
    @Override
    public Object getTarget(Level world, int x, int y, int z) {
        return this.getRailCore();
    }

    private static final float[] FLAT_HEIGHTS = {0.0625F, 0.0625F, 0.0625F, 0.0625F};
    protected int[] startPoint = new int[3];

    /** 高さを線形から取るか。サーバーは平らな板のまま (スクリプトも書き換える) */
    private boolean finishSetupBlockBounds;

    /** 四隅の高さ {xNzP, xPzP, xPzN, xNzN} (スクリプトも消す) */
    private float[] blockHeights;
    /** 高さを取った線形 */
    private RailMap[] heightMaps;

    /** 当たり判定の箱 */
    private VoxelShape box;
    private VoxelShape mobBox;
    private float[] boxHeights;

    /** xCoord / yCoord / zCoord */
    public int field_145851_c;
    public int field_145848_d;
    public int field_145849_e;

    public TileEntityLargeRailBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.field_145851_c = pos.getX();
        this.field_145848_d = pos.getY();
        this.field_145849_e = pos.getZ();
    }

    @Override
    public void onPositionChanged() {
        this.field_145851_c = this.worldPosition.getX();
        this.field_145848_d = this.worldPosition.getY();
        this.field_145849_e = this.worldPosition.getZ();
        this.blockHeights = null;
    }

    /** 先に作って後から置く */
    public TileEntityLargeRailBase() {
        this(BlockPos.ZERO, RTMRailBlocks.LARGE_RAIL_BASE.get().defaultBlockState());
    }

    public TileEntityLargeRailBase(BlockPos pos, BlockState state) {
        this(RTMRailBlockEntities.LARGE_RAIL_BASE.get(), pos, state);
    }

    public jp.ngt.mccompat.WorldCompat func_145831_w() {return level==null?null:new jp.ngt.mccompat.WorldCompat(level);}
    public Block getBlockType() { return this.getBlockState().getBlock(); }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);

        this.startPoint[0] = nbt.getInt("spX");
        this.startPoint[1] = nbt.getInt("spY");
        this.startPoint[2] = nbt.getInt("spZ");
        this.blockHeights = null; // 高さも取り直す
        this.refreshBallastModel();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.refreshBallastModel();
    }

    /** 道床の形を作り直す */
    public void refreshBallastModel() {
        if (this.level != null && this.level.isClientSide()) {
            this.requestModelDataUpdate();
        }
    }

    /** 道床の形 */
    @Override
    public net.neoforged.neoforge.client.model.data.ModelData getModelData() {
        if (this.level == null) {
            return net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
        }
        var shape = com.portofino.realtrainmodunofficial.client.render.BallastGeometry
                .shapeAt(this.level, this.worldPosition);
        if (shape == null) {
            return net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
        }
        return net.neoforged.neoforge.client.model.data.ModelData.builder()
                .with(com.portofino.realtrainmodunofficial.client.render.BallastGeometry.SHAPE, shape)
                .build();
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);

        nbt.putInt("spX", this.startPoint[0]);
        nbt.putInt("spY", this.startPoint[1]);
        nbt.putInt("spZ", this.startPoint[2]);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public int[] getStartPoint() {
        return this.startPoint;
    }

    public void setStartPoint(int x, int y, int z) {
        this.startPoint[0] = x;
        this.startPoint[1] = y;
        this.startPoint[2] = z;
    }

    @Override
    public void setPos(int x, int y, int z, int prevX, int prevY, int prevZ) {
        this.setStartPoint(this.startPoint[0] + x - prevX, this.startPoint[1] + y - prevY, this.startPoint[2] + z - prevZ);
        this.blockHeights = null;
        this.refreshBallastModel();
    }

    public boolean isTrainOnRail() {
        TileEntityLargeRailCore tile = this.getRailCore();
        if (tile != null) {
            return tile.isCollidedTrain();
        }
        return false;
    }

    /** markDirty */
    public void func_70296_d() {
        this.setChanged();
    }

    @Override
    public RailMap getRailMap(Entity entity) {
        TileEntityLargeRailCore tile = this.getRailCore();
        if (tile != null) {
            return ((ILargeRail) tile).getRailMap(entity);
        }
        return null;
    }

    public TileEntityLargeRailCore getRailCore() {
        if (this.level == null) {
            return null;
        }
        BlockEntity tile = this.level.getBlockEntity(new BlockPos(this.startPoint[0], this.startPoint[1], this.startPoint[2]));
        if (tile instanceof TileEntityLargeRailCore) {
            return (TileEntityLargeRailCore) tile;
        }
        return null;
    }

    /** スクリプト用 */
    public static TileEntityLargeRailBase getRailFromCoordinates(Object world, double px, double py, double pz) {
        Level level = null;
        if (world instanceof Level l) {
            level = l;
        } else if (world instanceof jp.ngt.mccompat.WorldCompat wc) {
            level = wc.getLevel();
        }
        return level == null ? null : getRailFromCoordinates(level, px, py, pz);
    }

    /** minY まで下へ探す */
    public static TileEntityLargeRailBase getRailFromCoordinates(Object world, double px, double py, double pz, int minY) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        return level == null ? null : findRail(level, px, py, pz, minY);
    }

    public static TileEntityLargeRailBase getRailFromCoordinates(Level world, double px, double py, double pz) {
        return findRail(world, px, py, pz, world.getMinBuildHeight());
    }

    private static TileEntityLargeRailBase findRail(Level world, double px, double py, double pz, int minY) {
        int x = Mth.floor(px);
        int y = Mth.floor(py);
        int z = Mth.floor(pz);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, y, z);
        while (y > minY) {
            cursor.setY(y);
            Block block = world.getBlockState(cursor).getBlock();
            if (block instanceof BlockLargeRailBase) {
                break;
            }
            --y;
        }

        cursor.setY(y);
        BlockEntity tile = world.getBlockEntity(cursor);
        if (tile instanceof TileEntityLargeRailBase) {
            return (TileEntityLargeRailBase) tile;
        }
        return null;
    }

    /** 真下のレール。スクリプト用 */
    public static RailMap getRailMapFromCoordinates(Object world, Object entity, double px, double py, double pz) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        Entity e = jp.ngt.mccompat.EntityCompatUtil.unwrapEntity(entity);
        return level == null ? null : getRailMapFromCoordinates(level, e, px, py, pz);
    }

    public static RailMap getRailMapFromCoordinates(Level world, Entity entity, double px, double py, double pz) {
        TileEntityLargeRailBase rail = TileEntityLargeRailBase.getRailFromCoordinates(world, px, py, pz);
        if (rail != null) {
            return rail.getRailMap(entity);
        }
        return null;
    }

    /** 四隅の平均の高さの箱。Mob には壁にする */
    public VoxelShape getBox(boolean wall) {
        float[] heights = this.getBlockHeights(this.worldPosition.getX(), this.worldPosition.getY(),
                this.worldPosition.getZ(), BlockLargeRailBase.THICKNESS, true);
        if (this.boxHeights != heights) {
            double top = Math.max((heights[0] + heights[1] + heights[2] + heights[3]) * 0.25F, BlockLargeRailBase.THICKNESS);
            this.box = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, top, 1.0D);
            this.mobBox = Shapes.box(0.0D, 0.0D, 0.0D, 1.0D, top + 256.0D, 1.0D);
            this.boxHeights = heights;
        }
        return wall ? this.mobBox : this.box;
    }

    /** allowCrossing でないレールは Mob が渡れない */
    public boolean preventMobMovement() {
        TileEntityLargeRailCore core = this.getRailCore();
        return core != null && !core.getProperty().getModelSet().getConfig().allowCrossing;
    }

    public float[] getBlockHeights(int x, int y, int z, float defaultHeight, boolean useCache) {
        if (!useCache) {
            float[] heights = this.getBlockHeights(x, y, z, defaultHeight);
            return heights == null ? FLAT_HEIGHTS : heights;
        }
        if (!this.finishSetupBlockBounds && (this.level == null || !this.level.isClientSide)) {
            return FLAT_HEIGHTS;
        }
        TileEntityLargeRailCore core = this.getRailCore();
        RailMap[] maps = core == null ? null : core.getAllRailMaps();
        if (this.blockHeights == null || this.heightMaps != maps) {
            this.blockHeights = blockHeightsOf(maps, x, y, z, defaultHeight);
            this.heightMaps = maps;
        }
        return this.blockHeights == null ? FLAT_HEIGHTS : this.blockHeights;
    }

    private float[] getBlockHeights(int x, int y, int z, float defaultHeight) {
        TileEntityLargeRailCore core = this.getRailCore();
        return blockHeightsOf(core == null ? null : core.getAllRailMaps(), x, y, z, defaultHeight);
    }

    /** 四隅の高さ */
    public static float[] blockHeightsOf(RailMap[] rms, int x, int y, int z, float defaultHeight) {
        if (rms == null) {
            return null;
        }

        float[] fa = new float[]{defaultHeight, defaultHeight, defaultHeight, defaultHeight};
        for (int i = 0; i < fa.length; ++i) {
            int x0 = x + ((i == 1 || i == 2) ? 1 : 0);
            int z0 = z + ((i == 0 || i == 1) ? 1 : 0);
            double distanceSq = Double.MAX_VALUE;

            for (RailMap rm : rms) {
                if (rm == null) {
                    return null;
                }
                int index = rm.getNearlestPoint(SPLIT, x0, z0);
                if (index < 0) {
                    index = 0;
                }

                double[] rpos = rm.getRailPos(SPLIT, index);
                double dSq2 = NGTMath.getDistanceSq(x0, z0, rpos[1], rpos[0]);
                if (dSq2 < distanceSq) {
                    distanceSq = dSq2;

                    double height = rm.getRailHeight(SPLIT, index);
                    float yaw = rm.getRailRotation(SPLIT, index);
                    float cant = rm.getCant(SPLIT, index);
                    float yaw2 = (float) NGTMath.toDegrees(Math.atan2(rpos[1] - x0, rpos[0] - z0));
                    // 近い点からの距離
                    double len = Math.sqrt((rpos[1] - x0) * (rpos[1] - x0) + (rpos[0] - z0) * (rpos[0] - z0));
                    // 左右の判定
                    boolean dirFlag = Mth.wrapDegrees(yaw2 - yaw) > 0.0F;
                    double h2 = NGTMath.sin(cant) * len * (dirFlag ? -1.0F : 1.0F);
                    fa[i] = (float) (height - (double) y + h2 + defaultHeight - 0.0625);
                }
            }
        }
        return fa;
    }

    public boolean isReberbSound() {
        TileEntityLargeRailCore core = this.getRailCore();
        if (core != null && this.level != null) {
            if (!core.getProperty().blockState().isSolidRender(this.level, this.worldPosition)) {
                BlockState state = this.level.getBlockState(this.worldPosition.below());
                return !state.isSolidRender(this.level, this.worldPosition.below());
            }
        }
        return false;
    }

    /** 施錠の対象はコア */
    public Object getTarget(Object world, int x, int y, int z) {
        return this.getRailCore();
    }

    public boolean lock(Object player, String code) {
        return true;
    }

    public boolean unlock(Object player, String code) {
        return true;
    }

    /** 1 = 破壊禁止 */
    public int getProhibitedAction() {
        return 1;
    }

}
