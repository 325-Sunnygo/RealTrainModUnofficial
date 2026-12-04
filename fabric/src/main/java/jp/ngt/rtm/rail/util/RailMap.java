package jp.ngt.rtm.rail.util;

import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.ngtlib.math.BezierCurve;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.rail.BlockLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.TileEntityMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 本家 jp.ngt.rtm.rail.util.RailMap (KaizPatchX) の忠実移植。
 * 道床(レールベース)ブロックの生成/破壊を担う抽象基底。
 */
public abstract class RailMap {
    protected final List<int[]> rails = new ArrayList<>();

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof RailMap) {
            RailMap rm = (RailMap) obj;
            return getStartRP().equals(rm.getStartRP());
        }
        return false;
    }

    @Override
    public int hashCode() {
        return getStartRP() != null ? getStartRP().hashCode() : 0;
    }

    public abstract RailPosition getStartRP();

    public abstract RailPosition getEndRP();

    public abstract double getLength();

    public abstract int getNearlestPoint(int paramInt, double paramDouble1, double paramDouble2);

    public abstract double[] getRailPos(int paramInt1, int paramInt2);

    public abstract double getRailHeight(int paramInt1, int paramInt2);

    public abstract float getRailYaw(int paramInt1, int paramInt2);

    @Deprecated
    public final float getRailRotation(int split, int index) {
        return getRailYaw(split, index);
    }

    public abstract float getRailPitch(int paramInt1, int paramInt2);

    public abstract float getRailRoll(int paramInt1, int paramInt2);

    @Deprecated
    public final float getCant(int split, int index) {
        return getRailRoll(split, index);
    }

    /**
     * RailMapの端同士が繋げられるかどうか(=連続した曲線になるか)
     * 同一RailMapの場合はtrue
     * @param railMap null可
     */
    public boolean canConnect(RailMap railMap) {
        if (railMap == null) {
            return false;
        }
        if (equals(railMap)) {
            return true;
        }
        if (railMap instanceof RailMapTurntable) {
            return railMap.canConnect(this);
        }
        // 端点間距離で接続判定 (本家は 1e-5 完全一致。分岐の計算誤差ぶんだけ緩和)
        return minEndpointGap(railMap) <= CONNECT_TOLERANCE;
    }

    /** 端点同士の最短距離。 */
    public double minEndpointGap(RailMap railMap) {
        double best = Double.MAX_VALUE;
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                double[] p0 = getRailPos(10, i * 10);
                double[] p1 = railMap.getRailPos(10, j * 10);
                double dz = p0[0] - p1[0];
                double dx = p0[1] - p1[1];
                double d = Math.sqrt(dz * dz + dx * dx);
                if (d < best) {
                    best = d;
                }
            }
        }
        return best;
    }

    /** 接続とみなす端点間距離。緩めると近接する別レールへ列車が飛ぶ。 */
    private static final double CONNECT_TOLERANCE = 0.001D;

    /**
     * 道床ブロックのリストを作成
     * レールの生成時と破壊時に呼ばれる
     */
    protected void createRailList(RailProperty prop) {
        int width = prop.getBallastWidth() >> 1;//本家: prop.getModelSet().getConfig().ballastWidth

        this.rails.clear();
        int split = (int) (this.getLength() * 4.0D);
        double halfPi = Math.PI * 0.5D;
        for (int j = 0; j < split; j++) {
            double[] point = this.getRailPos(split, j);
            double x = point[1];
            double z = point[0];
            double slope = Math.toRadians(this.getRailYaw(split, j));
            double height = this.getRailHeight(split, j);
            // 本家 RailMap.createRailList と同じく「レール面のあるブロック」に置く。
            // 以前は -1 して1ブロック下に埋めていたが、当たり判定の高さは
            // BlockLargeRailBase.getRailShape → TileEntityLargeRailBase.getBlockHeights
            // = (レール面Y − ブロックY)
            // で決まるため、ブロックを1つ下げるとその分だけ箱が丸ごと1ブロック高くなる。
            // ★ (int) キャストは使わない。0 方向への切り捨てなので、負の Y で 1 つ上を指す。
            int y = Mth.floor(height);
            int x0 = Mth.floor(x);
            int z0 = Mth.floor(z);

            double sinSlopePlus = Math.sin(slope + halfPi);
            double cosSlopePlus = Math.cos(slope + halfPi);
            double sinSlopeMinus = Math.sin(slope - halfPi);
            double cosSlopeMinus = Math.cos(slope - halfPi);

            for (int i = 1; i <= width; i++) {
                int x1 = Mth.floor(x + sinSlopePlus * i);
                int z1 = Mth.floor(z + cosSlopePlus * i);
                int x2 = Mth.floor(x + sinSlopeMinus * i);
                int z2 = Mth.floor(z + cosSlopeMinus * i);
                this.addRailBlock(x1, y, z1);
                this.addRailBlock(x2, y, z2);
            }
            this.addRailBlock(x0, y, z0);
        }
    }

    protected void addRailBlock(int x, int y, int z) {
        for (int i = this.rails.size() - 1; i >= 0; i--) {
            int[] ia = this.rails.get(i);
            if (ia[0] == x && ia[2] == z) {
                if (ia[1] <= y) {
                    return;
                } else {
                    this.rails.remove(i);
                }
            }
        }
        int[] sn = this.getStartRP().getNeighborPos();
        if (sn[0] == x && sn[1] == y && sn[2] == z) {
            return;
        }
        int[] en = this.getEndRP().getNeighborPos();
        if (en[0] == x && en[1] == y && en[2] == z) {
            return;
        }
        this.rails.add(new int[]{x, y, z});//始点と終点に接する位置にはブロック生成しないように
    }

    /** スクリプト互換: WorldCompat (entity.field_70170_p) を渡す SRB3 等の呼び出しを受ける。 */
    public void setRail(Object world, Object block, int x0, int y0, int z0, RailProperty prop) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        if (level != null && block instanceof Block b) {
            this.setRail(level, b, x0, y0, z0, prop);
        }
    }

    /** スクリプト互換 canPlaceRail (WorldCompat 版) */
    public boolean canPlaceRail(Object world, boolean isCreative, RailProperty prop) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        return level != null && this.canPlaceRail(level, isCreative, prop);
    }

    /** スクリプト互換 breakRail (WorldCompat 版) */
    public void breakRail(Object world, RailProperty prop, TileEntityLargeRailCore core) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        if (level != null) {
            this.breakRail(level, prop, core);
        }
    }

    /**
     * スクリプト互換オーバーロード。
     * スクリプトの world は entity.field_70170_p =
     * jp.ngt.mccompat.WorldCompat であり実 Level ではない。
     */
    public void setRail(Object world, Block block, int x0, int y0, int z0, RailProperty prop) {
        Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        if (level != null) {
            this.setRail(level, block, x0, y0, z0, prop);
        }
    }

    /** ブロックの設置 */
    public void setRail(Level world, Block block, int x0, int y0, int z0, RailProperty prop) {
        this.createRailList(prop);
        BlockEntity tile = world.getBlockEntity(new BlockPos(x0, y0, z0));
        if (tile instanceof TileEntityMarker && ((TileEntityMarker) tile).getState(MarkerState.LINE2)) {
            this.setBaseBlock(world, x0, y0, z0);
        }
        this.rails.forEach(rail -> {
            int x = rail[0];
            int y = rail[1];
            int z = rail[2];
            BlockPos pos = new BlockPos(x, y, z);
            Block block2 = world.getBlockState(pos).getBlock();
            if (!(block2 instanceof BlockLargeRailBase) || block2 == block)//異なる種類のレールを上書きしない
            {
                world.setBlock(pos, block.defaultBlockState(), 2);
                BlockEntity be = world.getBlockEntity(pos);
                if (be instanceof TileEntityLargeRailBase railBase) {
                    railBase.setStartPoint(x0, y0, z0);
                    railBase.setChanged();
                } else {
                    jp.ngt.ngtlib.io.NGTLog.debug("[RailMap] setRail: no rail BE at %d,%d,%d (block=%s)", x, y, z, String.valueOf(be));
                }
            }
        });
        this.rails.clear();
    }

    public void prepareBaseBlocks(Level world,int x,int y,int z) {
        var tile=world.getBlockEntity(new BlockPos(x,y,z));if(tile instanceof TileEntityMarker marker && marker.getState(MarkerState.LINE2))setBaseBlock(world,x,y,z);
    }

    private void setBaseBlock(Level world, int x0, int y0, int z0) {
        int split = (int) (this.getLength() * 4.0D);
        RailPosition rp = this.getStartRP();
        int minWidth = Mth.floor(rp.constLimitWN + 0.5F);
        int maxWidth = Mth.floor(rp.constLimitWP + 0.5F);
        int minHeight = Mth.floor(rp.constLimitHN);
        int maxHeight = Mth.floor(rp.constLimitHP);
        BlockState[][] blocks = new BlockState[maxHeight - minHeight + 1][maxWidth - minWidth + 1];
        for (int k = 0; k < split - 1; k++) {
            double[] point = this.getRailPos(split, k);
            double x = point[1];
            double z = point[0];
            double y = this.getRailHeight(split, k);
            float yaw = Mth.wrapDegrees(this.getRailYaw(split, k));
            for (int i = 0; i < blocks.length; i++) {
                int h = minHeight + i;
                for (int j = 0; j < (blocks[i]).length; j++) {
                    int w = minWidth + j;
                    Vec3 vec = new Vec3(w, h, 0.0D);
                    vec = vec.rotateAroundY(yaw);
                    BlockPos pos = new BlockPos(Mth.floor(x + vec.getX()), Mth.floor(y + vec.getY()), Mth.floor(z + vec.getZ()));
                    BlockState state = world.getBlockState(pos);
                    Block block = state.getBlock();
                    if (k == 0) {
                        if (!(block instanceof jp.ngt.rtm.rail.BlockMarker) && !(block instanceof BlockLargeRailBase)) {
                            blocks[i][j] = state;
                        }
                    } else if (blocks[i][j] != null) {
                        if (!(block instanceof BlockLargeRailBase)) {
                            world.setBlock(pos, blocks[i][j], 3);
                        }
                    }
                }
            }
        }
    }

    /** ブロックの破壊 */
    public void breakRail(Level world, RailProperty prop, TileEntityLargeRailCore core) {
        this.createRailList(prop);
        // 重複を避けるため Set で持つ (下の取り残し走査で同じ位置を何度も見るため)。
        java.util.Set<BlockPos> posSet = new java.util.LinkedHashSet<>();
        this.rails.forEach(anInt -> {
            // ベッド行の算出オフセットがビルド間で変わっても連鎖するよう ±1 行も確認する
            for (int dy = -1; dy <= 1; dy++) {
                BlockPos pos = new BlockPos(anInt[0], anInt[1] + dy, anInt[2]);
                BlockEntity rail = world.getBlockEntity(pos);
                if (rail instanceof TileEntityLargeRailBase) {
                    if (rail == core) {
                        continue;
                    }

                    // 重なっている他レールを破壊しないように
                    // coreが既に破壊さている場合は続行
                    TileEntityLargeRailCore core2 = ((TileEntityLargeRailBase) rail).getRailCore();
                    if (core2 == null || core2 == core) {
                        posSet.add(pos);
                    }
                }
            }
        });

        // ★道床が残る対策:
        //   道床幅の広いモデルのレールを先に置き、その上に幅の狭いレールを重ねて壊すと、
        //   このレールの rails 一覧 (自分幅ぶん) からはみ出した「どのコアにも属さない
        //   道床ブロック」(core == null) が取り残される。
        //   自分の範囲を少し広げて走査し、持ち主のいない道床だけ撤去する。
        //   (他のレールが生きていれば core != null なので消さない)
        if (!this.rails.isEmpty()) {
            final int margin = 8;
            int minX = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE;
            int minY = Integer.MAX_VALUE;
            int maxY = Integer.MIN_VALUE;
            int minZ = Integer.MAX_VALUE;
            int maxZ = Integer.MIN_VALUE;
            for (int[] r : this.rails) {
                minX = Math.min(minX, r[0]);
                maxX = Math.max(maxX, r[0]);
                minY = Math.min(minY, r[1]);
                maxY = Math.max(maxY, r[1]);
                minZ = Math.min(minZ, r[2]);
                maxZ = Math.max(maxZ, r[2]);
            }
            for (int x = minX - margin; x <= maxX + margin; x++) {
                for (int y = minY - 1; y <= maxY + 1; y++) {
                    for (int z = minZ - margin; z <= maxZ + margin; z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (posSet.contains(pos)) {
                            continue;
                        }
                        BlockEntity be = world.getBlockEntity(pos);
                        if (be instanceof TileEntityLargeRailBase railBase && railBase.getRailCore() == null) {
                            posSet.add(pos);
                        }
                    }
                }
            }
        }

        posSet.forEach(pos -> {
            world.removeBlockEntity(pos);
            world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        });
        BlockPos corePos = core.getBlockPos();
        world.removeBlockEntity(corePos);
        world.setBlock(corePos, Blocks.AIR.defaultBlockState(), 3);

        this.rails.clear();
    }

    public boolean canPlaceRail(Level world, boolean isCreative, RailProperty prop) {
        this.createRailList(prop);
        boolean flag = true;
        for (int[] rail : this.rails) {
            // 本家 canPlaceRail と同じく、レールブロックを置く位置そのもので障害物を見る。
            // (以前はレールブロックを1つ下に埋めていたので +1 してレール面を見ていた。
            BlockPos pos = new BlockPos(rail[0], rail[1], rail[2]);
            BlockState state = world.getBlockState(pos);
            Block block = state.getBlock();
            boolean b0 = state.isAir()
                    || block instanceof jp.ngt.rtm.rail.BlockMarker
                    || (block instanceof BlockLargeRailBase && !((BlockLargeRailBase) block).isCore());
            if (!isCreative && !b0) {
                NGTLog.sendChatMessageToAll("message.rail.obstacle", ":" + rail[0] + "," + rail[1] + "," + rail[2]);
                return false;
            }
            flag = b0 && flag;
        }
        return true;
    }

    public List<int[]> getRailBlockList(RailProperty prop) {
        this.createRailList(prop);
        return new ArrayList<>(this.rails);
    }

    public void showRailProp() {
        NGTLog.sendChatMessageToAll(String.format("SP X%5.1f Z%5.1f", (this.getStartRP()).posX, (this.getStartRP()).posZ));
        NGTLog.sendChatMessageToAll(String.format("SA L%5.1f Y%5.1f", (this.getStartRP()).anchorLengthHorizontal, (this.getStartRP()).anchorYaw));
        NGTLog.sendChatMessageToAll(String.format("EP X%5.1f Z%5.1f", (this.getEndRP()).posX, (this.getEndRP()).posZ));
        NGTLog.sendChatMessageToAll(String.format("EA L%5.1f Y%5.1f", (this.getEndRP()).anchorLengthHorizontal, (this.getEndRP()).anchorYaw));
    }

    // ==================================================================================
    // 以下は Remaster 旧システム (RailCollisionBlock 方式) 向けの暫定互換 API。
    // Phase 1 flip 完了時に削除する。

    /** @deprecated Remaster 独自。 */
    @Deprecated
    public static boolean suppressRailRemoval = false;

    /** @deprecated Remaster 独自 API。本家に存在しない。 */
    @Deprecated
    public boolean isStraightTrack() {
        return false;
    }

    /** @deprecated Remaster 独自 API。本家に存在しない。 */
    @Deprecated
    public double getHorizontalPathLength() {
        return this.getLength();
    }

    /** @deprecated Remaster 独自 API。本家に存在しない。 */
    @Deprecated
    public static int curveSplitForLength(double length) {
        return BezierCurve.splitForLength(length);
    }
}
