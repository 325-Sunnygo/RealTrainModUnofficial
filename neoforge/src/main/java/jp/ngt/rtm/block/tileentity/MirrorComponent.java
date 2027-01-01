package jp.ngt.rtm.block.tileentity;

import jp.ngt.mccompat.EntityCompatUtil;
import jp.ngt.ngtlib.block.EnumFace;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.rtm.block.BlockMirror;
import jp.ngt.rtm.block.BlockMirror.MirrorType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

/** ブロック 1 つの鏡面 */
public class MirrorComponent {
    public MirrorObject mirrorObject;
    public final int blockX;
    public final int blockY;
    public final int blockZ;
    public final double mirrorX;
    public final double mirrorY;
    public final double mirrorZ;
    public float uMin;
    public float uMax;
    public float vMin;
    public float vMax;
    public boolean calledFromRenderer = true;
    private boolean skipRender;
    /** 面の中の範囲。横の大・小、縦の大・小 */
    private final float[] whPos = new float[4];

    public MirrorComponent(int x, int y, int z, MirrorType type, EnumFace face) {
        this.blockX = x;
        this.blockY = y;
        this.blockZ = z;
        float depth = type == MirrorType.Mono_Panel ? -0.4375F : 0.5F;
        this.mirrorX = x + 0.5D + face.normal[0] * depth;
        this.mirrorY = y + 0.5D + face.normal[1] * depth;
        this.mirrorZ = z + 0.5D + face.normal[2] * depth;
    }

    /** 面の位置。面に沿う方向は 0 */
    public Vec3 getMirrorPos(EnumFace face) {
        return new Vec3(this.mirrorX * Math.abs(face.normal[0]), this.mirrorY * Math.abs(face.normal[1]), this.mirrorZ * Math.abs(face.normal[2]));
    }

    public void update(MirrorObject object, Object viewer) {
        Entity entity = EntityCompatUtil.unwrapEntity(viewer);
        EnumFace face = object.face;
        net.minecraft.world.phys.Vec3 eye = entity.getEyePosition();
        float vx = (float) (this.mirrorX - eye.x);
        float vy = (float) (this.mirrorY - eye.y);
        float vz = (float) (this.mirrorZ - eye.z);
        // 表から見た時だけ
        this.skipRender = vx * face.normal[0] + vy * face.normal[1] + vz * face.normal[2] > 0.0F || !this.calledFromRenderer;
        if (object.type == MirrorType.Hexa_Cube) {
            BlockPos front = new BlockPos(this.blockX + (int) face.normal[0], this.blockY + (int) face.normal[1], this.blockZ + (int) face.normal[2]);
            BlockState state = entity.level().getBlockState(front);
            this.skipRender |= state.isRedstoneConductor(entity.level(), front)
                || state.getBlock() instanceof BlockMirror mirror && mirror.mirrorType == MirrorType.Hexa_Cube;
        }
        if (this.skipRender) {
            return;
        }
        float fx = vx * face.flip[0];
        float fy = vy * face.flip[1];
        float fz = vz * face.flip[2];
        switch (face) {
            case BOTTOM -> this.setupUV(object, -fz - 0.5F, -fz + 0.5F, fx - 0.5F, fx + 0.5F);
            case TOP -> this.setupUV(object, fz - 0.5F, fz + 0.5F, fx - 0.5F, fx + 0.5F);
            case BACK -> this.setupUV(object, -fy - 0.5F, -fy + 0.5F, -fx - 0.5F, -fx + 0.5F);
            case FRONT -> this.setupUV(object, -fy - 0.5F, -fy + 0.5F, fx - 0.5F, fx + 0.5F);
            case LEFT -> this.setupUV(object, -fy - 0.5F, -fy + 0.5F, fz - 0.5F, fz + 0.5F);
            case RIGHT -> this.setupUV(object, -fy - 0.5F, -fy + 0.5F, -fz - 0.5F, -fz + 0.5F);
            default -> { }
        }
    }

    private void setupUV(MirrorObject object, float hNeg, float hPos, float wNeg, float wPos) {
        object.setSize(-hNeg, -hPos, -wPos, -wNeg);
        this.whPos[0] = wPos;
        this.whPos[1] = wNeg;
        this.whPos[2] = hPos;
        this.whPos[3] = hNeg;
    }

    /** 鏡像のどこを貼るか */
    public void updateFrustrum(float top, float bottom, float left, float right) {
        double w = 1.0D / (right - left);
        double h = 1.0D / (top - bottom);
        this.uMin = (float) ((-left - this.whPos[0]) * w);
        this.uMax = (float) ((-left - this.whPos[1]) * w);
        this.vMin = (float) ((-bottom - this.whPos[2]) * h);
        this.vMax = (float) ((-bottom - this.whPos[3]) * h);
    }

    public boolean skipRender() {
        return this.skipRender;
    }
}
