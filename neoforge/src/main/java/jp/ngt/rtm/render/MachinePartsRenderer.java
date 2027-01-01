package jp.ngt.rtm.render;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import net.minecraft.world.level.block.entity.BlockEntity;

/** 機械の描画 */
public class MachinePartsRenderer extends TileEntityPartsRenderer {

    public MachinePartsRenderer(String... par1) {
        super(par1);
    }

    public float getMovingCount(Object tile) {
        if (tile instanceof InstalledObjectBlockEntity be) {
            if (be.getCategory() == InstalledObjectCategory.CROSSING) {
                return (float) be.getBarMoveCount() / 90.0F;
            }
            if (be.getCategory() == InstalledObjectCategory.TICKET_GATE) {
                return be.isTicketGateOpen() ? 0.0F : 1.0F;
            }
            if (be.getCategory() == InstalledObjectCategory.POINT) {
                return be.isPointActivated() ? 1.0F : 0.0F;
            }
        }
        return 0.0F;
    }

    public int getLightState(Object tile) {
        if (tile instanceof InstalledObjectBlockEntity be) {
            if (be.getCategory() == InstalledObjectCategory.CROSSING) {
                return be.getLightCount();
            }
            if (be.getCategory() == InstalledObjectCategory.LIGHT) {
                return be.isPowered() ? 1 : -1;
            }
        }
        return -1;
    }

    public int getLodState(Object tile) {
        if (tile instanceof InstalledObjectBlockEntity be
                && be.getCategory() == InstalledObjectCategory.POINT) {
            return be.getPointMove() > 0.0F ? 1 : -1;
        }
        return 0;
    }

    public float getPitch(Object tile) {
        return tile instanceof InstalledObjectBlockEntity be ? be.getPitch() : 0.0F;
    }

    public float getYaw(Object tile) {
        return tile instanceof InstalledObjectBlockEntity be ? be.getRotation() : 0.0F;
    }

    public int getTick(Object tile) {
        markTimeAccessed();
        if (tile instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity io
                && io.getLevel() != null) {
            return (int) (io.getLevel().getGameTime() & 0x7FFFFFFF);
        }
        return 0;
    }

    public static void rotateVec(jp.ngt.ngtlib.math.Vec3 vec, int dir, float pitch, float yaw) {
        switch (dir) {
            case 0 -> {
                vec.rotateAroundX(jp.ngt.ngtlib.math.NGTMath.toRadians(pitch));
                vec.rotateAroundY(jp.ngt.ngtlib.math.NGTMath.toRadians(yaw));
            }
            case 1 -> {
                vec.rotateAroundX(jp.ngt.ngtlib.math.NGTMath.toRadians(-pitch));
                vec.rotateAroundY(jp.ngt.ngtlib.math.NGTMath.toRadians(yaw));
            }
            case 2 -> vec.rotateAroundX(jp.ngt.ngtlib.math.NGTMath.toRadians(pitch));
            case 3 -> vec.rotateAroundX(jp.ngt.ngtlib.math.NGTMath.toRadians(-pitch));
            case 4 -> vec.rotateAroundZ(jp.ngt.ngtlib.math.NGTMath.toRadians(pitch));
            case 5 -> vec.rotateAroundZ(jp.ngt.ngtlib.math.NGTMath.toRadians(-pitch));
            default -> {
            }
        }
    }

    @Override
    public int getMetadata(Object tile) {
        if (tile instanceof InstalledObjectBlockEntity) {
            return mountFaceOf(tile);
        }
        return super.getMetadata(tile);
    }

    private static int mountFaceOf(Object tile) {
        if (tile instanceof InstalledObjectBlockEntity be) {
            int face = be.getMountFace();
            return face >= 0 ? face : 1;
        }
        return 0;
    }

    public jp.ngt.ngtlib.math.Vec3 getNormal(Object tile, float x, float y, float z, float pitch, float yaw) {
        jp.ngt.ngtlib.math.Vec3 vec = new jp.ngt.ngtlib.math.Vec3(x, y, z);
        rotateVec(vec, mountFaceOf(tile), pitch, yaw);
        return vec;
    }

    public double[] getLightPos(Object tile, float x, float y, float z, float pitch, float yaw) {
        if (!(tile instanceof BlockEntity be)) {
            return new double[3];
        }
        jp.ngt.ngtlib.math.Vec3 vec = new jp.ngt.ngtlib.math.Vec3(x, y, z);
        rotateVec(vec, mountFaceOf(tile), pitch, yaw);
        return new double[]{
            be.getBlockPos().getX() + 0.5D + vec.getX(),
            be.getBlockPos().getY() + 0.5D + vec.getY(),
            be.getBlockPos().getZ() + 0.5D + vec.getZ()};
    }

}
