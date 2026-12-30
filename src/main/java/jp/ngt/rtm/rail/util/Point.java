package jp.ngt.rtm.rail.util;

import net.minecraft.world.level.Level;

public final class Point {
    private static final int MAX_COUNT = 80;

    public final RailPosition rpRoot;
    public final RailMapSwitch rmMain;
    public final RailMapSwitch rmBranch;
    public final RailDir branchDir;
    public final boolean mainDirIsPositive;
    public final boolean branchDirIsPositive;
    private int moveCount;
    /** 直前 tick の moveCount。描画で partialTick 補間してトング移動を滑らか… */
    private int prevMoveCount;

    public Point(RailPosition railPos, RailMapSwitch rms1, RailMapSwitch rms2) {
        this.rpRoot = railPos;
        boolean mainFirst = rms1.getLength() <= rms2.getLength();
        this.rmMain = mainFirst ? rms1 : rms2;
        this.rmBranch = mainFirst ? rms2 : rms1;
        this.branchDir = getDir(this.rpRoot, this.rmMain, this.rmBranch);
        this.mainDirIsPositive = this.rmMain.getStartRP() == this.rpRoot;
        this.branchDirIsPositive = this.rmBranch.getStartRP() == this.rpRoot;
    }

    public Point(RailPosition railPos, RailMapSwitch rms1) {
        this.rpRoot = railPos;
        this.rmMain = rms1;
        this.rmBranch = null;
        this.branchDir = RailDir.NONE;
        this.mainDirIsPositive = rms1.getStartRP() == railPos;
        this.branchDirIsPositive = false;
    }

    private static RailDir getDir(RailPosition root, RailMapSwitch rms1, RailMapSwitch rms2) {
        RailPosition rp1 = rms1.getStartRP() == root ? rms1.getEndRP() : rms1.getStartRP();
        RailPosition rp2 = rms2.getStartRP() == root ? rms2.getEndRP() : rms2.getStartRP();
        return root.getDir(rp1, rp2);
    }

    public void onUpdate(Level level) {
        if (level == null) {
            return;
        }
        // 描画の partialTick 補間用に、この tick の変化前の値を控えておく。
        this.prevMoveCount = this.moveCount;
        boolean powered = this.isReversed(level);
        if (powered) {
            if (this.moveCount < MAX_COUNT) {
                ++this.moveCount;
            }
        } else if (this.moveCount > 0) {
            --this.moveCount;
        }
    }

    public float getMovement() {
        return (float) this.moveCount / (float) MAX_COUNT;
    }

    /** partialTick 補間したトング移動量 (0.0〜1.0)。 */
    public float getMovement(float partialTick) {
        float t = partialTick < 0.0F ? 0.0F : (partialTick > 1.0F ? 1.0F : partialTick);
        float interp = this.prevMoveCount + (this.moveCount - this.prevMoveCount) * t;
        return interp / (float) MAX_COUNT;
    }

    public RailMap getActiveRailMap(Level level) {
        if (this.branchDir == RailDir.NONE || this.rmBranch == null) {
            return this.rmMain;
        }
        return this.isReversed(level) ? this.rmBranch : this.rmMain;
    }

    /** スクリプト互換オーバーロード。 SRB3 の描画スクリプトは nearestPoint.getAc… */
    public RailMap getActiveRailMap(Object levelLike) {
        return getActiveRailMap(jp.ngt.ngtlib.block.BlockUtil.toLevel(levelLike));
    }

    private float crossAngle;
    private int crossPosMain = -1;
    private int crossPosBranch = -1;

    /** (1.12.2) 本線と分岐線の内側レールが交わる所の角度。getCrossPos を呼ぶと決まる */
    public float getCrossAngle() {
        return this.crossAngle;
    }

    /** (1.12.2) 本線と分岐線の内側レールが交わる位置 */
    public int getCrossPos(float hGauge, int splitM, int splitB, boolean isMain) {
        if (this.rmBranch == null) {
            return 0;
        }
        boolean left = this.branchDir == RailDir.LEFT;
        boolean right = this.branchDir == RailDir.RIGHT;
        float vxM = (this.mainDirIsPositive ? left : right) ? hGauge : -hGauge;
        float vxB = (this.branchDirIsPositive ? right : left) ? hGauge : -hGauge;
        double[][] branch = new double[splitB + 1][];
        float[] branchYaw = new float[splitB + 1];
        for (int j = 0; j <= splitB; ++j) {
            branchYaw[j] = this.rmBranch.getRailYaw(splitB, j);
            branch[j] = offset(this.rmBranch.getRailPos(splitB, j), vxB, branchYaw[j]);
        }
        int indexM = 0;
        int indexB = 0;
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i <= splitM; ++i) {
            float yaw = this.rmMain.getRailYaw(splitM, i);
            double[] main = offset(this.rmMain.getRailPos(splitM, i), vxM, yaw);
            for (int j = 0; j <= splitB; ++j) {
                double dx = main[0] - branch[j][0];
                double dz = main[1] - branch[j][1];
                double distance = dx * dx + dz * dz;
                if (distance < nearest) {
                    nearest = distance;
                    indexM = i;
                    indexB = j;
                    this.crossAngle = net.minecraft.util.Mth.wrapDegrees(yaw - branchYaw[j]) % 90.0F;
                }
            }
        }
        return isMain ? indexM : indexB;
    }

    private static double[] offset(double[] pos, float x, float yaw) {
        jp.ngt.ngtlib.math.Vec3 vec = new jp.ngt.ngtlib.math.Vec3(x, 0.0D, 0.0D).rotateAroundY(yaw);
        return new double[]{pos[1] + vec.getX(), pos[0] + vec.getZ()};
    }

    public int getCrossPosMain(float hGauge, int splitM, int splitB) {
        if (this.crossPosMain < 0) {
            this.crossPosMain = this.getCrossPos(hGauge, splitM, splitB, true);
        }
        return this.crossPosMain;
    }

    public int getCrossPosBranch(float hGauge, int splitM, int splitB) {
        if (this.crossPosBranch < 0) {
            this.crossPosBranch = this.getCrossPos(hGauge, splitM, splitB, false);
        }
        return this.crossPosBranch;
    }

    /** (1.12.2) スクリプトからの転換。null の間は RS 入力に従う */
    private Boolean forcedReversed;

    public void setForcedReversed(Boolean reversed) {
        this.forcedReversed = reversed;
    }

    public Boolean getForcedReversed() {
        return this.forcedReversed;
    }

    private boolean isReversed(Level level) {
        return this.forcedReversed != null ? this.forcedReversed : this.rpRoot.checkRSInput(level);
    }
}
