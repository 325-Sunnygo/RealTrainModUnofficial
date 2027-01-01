package jp.ngt.rtm.rail.util;

import jp.ngt.ngtlib.math.NGTMath;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** レールの端点 */
public final class RailPosition {
    /** 既定の長さ = これ × 短い方の距離 */
    protected static final float Anchor_Correction_Value = 0.55228475F;
    /** 向きごとの曲線の始点 */
    public static final float[][] REVISION = new float[][]{
        {0.0F, -0.5F}, {-0.5F, -0.5F}, {-0.5F, 0.0F}, {-0.5F, 0.499999F},
        {0.0F, 0.499999F}, {0.499999F, 0.499999F}, {0.499999F, 0.0F}, {0.499999F, -0.5F}
    };
    public int blockX;
    public int blockY;
    public int blockZ;
    public final byte switchType;
    public byte direction;
    public byte height;
    public float anchorYaw;
    public float anchorPitch;
    public float anchorLengthHorizontal;
    public float anchorLengthVertical;
    public float cantCenter;
    public float cantEdge;
    public float cantRandom;
    public float constLimitHP;
    public float constLimitHN;
    public float constLimitWP;
    public float constLimitWN;
    public double offsetX, offsetY, offsetZ;

    /** 1.12.2 */
    public String scriptName;
    public String scriptArgs;

    public double posX;
    public double posY;
    public double posZ;

    /** 自由な位置の点 (ペンマーカー) */
    public boolean freePos;

    public RailPosition(int x, int y, int z, byte direction) {
        this(x, y, z, direction, 0);
    }

    public RailPosition(int x, int y, int z, int dir, int type) {
        this.blockX = x;
        this.blockY = y;
        this.blockZ = z;
        this.direction = (byte) dir;
        this.switchType = (byte) type;
        this.height = 0;
        this.anchorYaw = NGTMath.wrapAngle((float) dir * 45.0F);
        this.anchorLengthHorizontal = -1.0F;
        this.constLimitHP = 3.99F;
        this.constLimitHN = 0.0F;
        this.constLimitWP = 1.49F;
        this.constLimitWN = -1.49F;
        this.init();
    }

    public void init() {
        if (this.freePos) {
            // 座標は posX / Y / Z が正
            return;
        }
        this.posX = (double) this.blockX + 0.5D + (double) REVISION[this.direction & 7][0] + this.offsetX;
        this.posY = (double) this.blockY + (double) (this.height + 1) * 0.0625D + this.offsetY;
        this.posZ = (double) this.blockZ + 0.5D + (double) REVISION[this.direction & 7][1] + this.offsetZ;
    }

    /** 任意の位置に点を打つ */
    public static RailPosition free(double x, double y, double z, float yaw, float pitch, int switchType) {
        int bx = Mth.floor(x);
        int by = Mth.floor(y);
        int bz = Mth.floor(z);
        // 近い 8 方向も入れておく
        int dir = Math.floorMod(Math.round(NGTMath.wrapAngle(yaw) / 45.0F), 8);
        RailPosition rp = new RailPosition(bx, by, bz, dir, switchType);
        rp.freePos = true;
        rp.posX = x;
        rp.posY = y;
        rp.posZ = z;
        rp.anchorYaw = NGTMath.wrapAngle(yaw);
        rp.anchorPitch = pitch;
        return rp;
    }

    public void setPosition(double x, double y, double z) {
        if (this.freePos) {
            this.posX = x;
            this.posY = y;
            this.posZ = z;
            return;
        }
        this.offsetX = x - (this.blockX + 0.5D + REVISION[this.direction & 7][0]);
        this.offsetY = y - (this.blockY + (this.height + 1) * 0.0625D);
        this.offsetZ = z - (this.blockZ + 0.5D + REVISION[this.direction & 7][1]);
        this.init();
    }

    public void addHeight(double par1) {
        int h2 = (int) (par1 / 0.0625D);
        this.height = (byte) (this.height + h2);
        this.init();
    }

    /** 敷いた線路に負の長さは無い。0 以下はどれも「自動」なので形は同じ */
    public static RailPosition[] laid(RailPosition... positions) {
        if (positions != null) {
            for (RailPosition rp : positions) {
                if (rp != null && rp.anchorLengthHorizontal < 0.0F) {
                    rp.anchorLengthHorizontal = 0.0F;
                }
            }
        }
        return positions;
    }

    public static RailPosition readFromNBT(Object nbt) {return readFromNBT(java.util.Objects.requireNonNull(jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt)));}
    /** 種類が同じなら base をそのまま使う */
    public static RailPosition readFromNBT(Object nbt, RailPosition base) {
        CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        int[] pos = tag.getIntArray("BlockPos");
        if (base == null || pos.length < 3 || base.switchType != tag.getByte("SwitchType")) {
            return readFromNBT(tag);
        }
        base.blockX = pos[0];
        base.blockY = pos[1];
        base.blockZ = pos[2];
        base.direction = tag.getByte("Direction");
        base.read(tag);
        return base;
    }

    public static RailPosition readFromNBT(CompoundTag nbt) {
        int[] pos = nbt.getIntArray("BlockPos");
        if (pos.length < 3) return null;
        byte b0 = nbt.getByte("Direction");
        byte b2 = nbt.getByte("SwitchType");
        RailPosition rp = new RailPosition(pos[0], pos[1], pos[2], b0, b2);
        rp.read(nbt);
        return rp;
    }

    private void read(CompoundTag nbt) {
        this.setHeight(nbt.getByte("Height"));
        this.anchorYaw = nbt.getFloat("A_Direction");
        this.anchorPitch = nbt.getFloat("A_Pitch");
        this.anchorLengthHorizontal = nbt.getFloat("A_Length");
        this.anchorLengthVertical = nbt.getFloat("A_LenV");
        this.cantCenter = nbt.getFloat("C_Center");
        this.cantEdge = nbt.getFloat("C_Edge");
        this.cantRandom = nbt.getFloat("C_Random");
        this.constLimitHP = nbt.getFloat("Const_Limit_HP");
        this.constLimitHN = nbt.getFloat("Const_Limit_HN");
        this.constLimitWP = nbt.getFloat("Const_Limit_WP");
        this.constLimitWN = nbt.getFloat("Const_Limit_WN");
        this.offsetX = nbt.getDouble("OffsetX");
        this.offsetY = nbt.getDouble("OffsetY");
        this.offsetZ = nbt.getDouble("OffsetZ");
        if (nbt.contains("Script")) {
            this.scriptName = nbt.getString("Script");
            this.scriptArgs = nbt.getString("Args");
        }
        // init より先に読む
        if (nbt.getBoolean("FreePos")) {
            this.freePos = true;
            this.posX = nbt.getDouble("PosX");
            this.posY = nbt.getDouble("PosY");
            this.posZ = nbt.getDouble("PosZ");
        }
        this.init();
    }

    public CompoundTag writeToNBT() {
        CompoundTag nbt = new CompoundTag();
        nbt.putIntArray("BlockPos", new int[]{this.blockX, this.blockY, this.blockZ});
        nbt.putByte("SwitchType", this.switchType);
        nbt.putByte("Direction", this.direction);
        nbt.putByte("Height", this.height);
        nbt.putFloat("A_Direction", this.anchorYaw);
        nbt.putFloat("A_Pitch", this.anchorPitch);
        nbt.putFloat("A_Length", this.anchorLengthHorizontal);
        nbt.putFloat("A_LenV", this.anchorLengthVertical);
        nbt.putFloat("C_Center", this.cantCenter);
        nbt.putFloat("C_Edge", this.cantEdge);
        nbt.putFloat("C_Random", this.cantRandom);
        nbt.putFloat("Const_Limit_HP", this.constLimitHP);
        nbt.putFloat("Const_Limit_HN", this.constLimitHN);
        nbt.putFloat("Const_Limit_WP", this.constLimitWP);
        nbt.putFloat("Const_Limit_WN", this.constLimitWN);
        if (this.offsetX != 0.0D) nbt.putDouble("OffsetX", this.offsetX);
        if (this.offsetY != 0.0D) nbt.putDouble("OffsetY", this.offsetY);
        if (this.offsetZ != 0.0D) nbt.putDouble("OffsetZ", this.offsetZ);
        if (this.hasScript()) {
            nbt.putString("Script", this.scriptName);
            nbt.putString("Args", this.scriptArgs == null ? "" : this.scriptArgs);
        }
        if (this.freePos) {
            nbt.putBoolean("FreePos", true);
            nbt.putDouble("PosX", this.posX);
            nbt.putDouble("PosY", this.posY);
            nbt.putDouble("PosZ", this.posZ);
        }
        return nbt;
    }

    public void setHeight(byte par1) {
        this.height = par1;
        this.posY = (double) this.blockY + (double) (par1 + 1) * 0.0625D + this.offsetY;
    }

    /** 平行移動 */
    public void movePos(int x, int y, int z) {
        this.blockX += x;
        this.blockY += y;
        this.blockZ += z;
        this.posX += x;
        this.posY += y;
        this.posZ += z;
    }

    public int[] getNeighborPos() {
        int x2 = NGTMath.floor(this.posX + (double) REVISION[this.direction & 7][0]);
        int y2 = this.blockY;
        int z2 = NGTMath.floor(this.posZ + (double) REVISION[this.direction & 7][1]);
        return new int[]{x2, y2, z2};
    }

    public BlockPos getNeighborBlockPos() {
        int[] pos = this.getNeighborPos();
        return new BlockPos(pos[0], pos[1], pos[2]);
    }

    public RailDir getDir(RailPosition p1, RailPosition p2) {
        double dif1x = p1.posX - this.posX;
        double dif1z = p1.posZ - this.posZ;
        double dif2x = p2.posX - this.posX;
        double dif2z = p2.posZ - this.posZ;
        double cross = dif1z * dif2x - dif1x * dif2z;
        return cross > 0.0D ? RailDir.LEFT : cross < 0.0D ? RailDir.RIGHT : RailDir.NONE;
    }

    private transient BlockPos cachedBlockPos;

    public boolean checkRSInput(Level level) {
        if (level == null) {
            return false;
        }
        BlockPos pos = this.cachedBlockPos;
        if (pos == null || pos.getX() != this.blockX || pos.getY() != this.blockY || pos.getZ() != this.blockZ) {
            pos = new BlockPos(this.blockX, this.blockY, this.blockZ);
            this.cachedBlockPos = pos;
        }
        return level.getBestNeighborSignal(pos) > 0;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof RailPosition other)) {
            return false;
        }
        // 座標だけで比べる (本家)
        return this.blockX == other.blockX && this.blockY == other.blockY && this.blockZ == other.blockZ;
    }

    @Override
    public int hashCode() {
        return this.blockX ^ this.blockZ << 8 ^ this.blockY << 16;
    }

    public boolean hasScript() {
        return this.scriptName != null && !this.scriptName.isEmpty();
    }
}
