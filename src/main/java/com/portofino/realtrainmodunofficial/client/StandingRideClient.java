package com.portofino.realtrainmodunofficial.client;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/** (standing-ride): train player train movement … */
public final class StandingRideClient {

    /** getcheck: fromupdown range ( for) */
    private static final double SURFACE_MARGIN = 0.3D;
    /** keepcheck: already downdirection ( ) */
    private static final double RIDE_MARGIN = 1.0D;
    /** widthdirection */
    private static final double SIDE_MARGIN = 0.15D;
    /** Y count 1 tick */
    private static final double Y_CORRECTION_FACTOR = 0.35D;
    private static final double MAX_Y_CORRECTION = 0.6D;

    /** train front tick position {x, y, z, yaw} */
    private static final Map<EntityTrainBase, double[]> PREV = new WeakHashMap<>();
    /** game tick already player vehicle ( ) */
    private static long lastCarriedGameTime = -1000L;
    /** player last game tick ( for detection) */
    private static long lastRideGameTime = -1000L;
    private StandingRideClient() {
    }

    /** vehicle height inner Y */
    private static double floorY(EntityTrainBase train, double feetY) {
        double[] levels = train.getInteriorFloorLevels();
        if (levels.length == 0) {
            return train.getInteriorFloorY();
        }
        double best = train.getY() + levels[0];
        double bestDist = Math.abs(feetY - best);
        for (int i = 1; i < levels.length; i++) {
            double y = train.getY() + levels[i];
            double d = Math.abs(feetY - y);
            if (d < bestDist) {
                bestDist = d;
                best = y;
            }
        }
        return best;
    }

    /** EntityTrainBase#tick (client) from tick call */
    public static void tick(EntityTrainBase train) {
        double curX = train.getX();
        double curY = train.getY();
        double curZ = train.getZ();
        float curYaw = train.getYRot();

        double[] prev = PREV.get(train);
        if (prev == null) {
            // tick from start
            PREV.put(train, new double[]{curX, curY, curZ, curYaw});
            return;
        }
        double dx = curX - prev[0];
        double dy = curY - prev[1];
        double dz = curZ - prev[2];
        float dYaw = Mth.wrapDegrees(curYaw - (float) prev[3]);
        double prevX = prev[0];
        double prevZ = prev[2];
        prev[0] = curX;
        prev[1] = curY;
        prev[2] = curZ;
        prev[3] = curYaw;

        Player player = Minecraft.getInstance().player;
        if (player == null || !player.isAlive() || player.isPassenger()
                || player.isSpectator() || player.getAbilities().flying
                || player.level() != train.level()) {
            return;
        }

        long now = train.level().getGameTime();
        boolean rideHold = (now - lastRideGameTime) <= 2L;
        double yMargin = rideHold ? RIDE_MARGIN : SURFACE_MARGIN;

        if (!isStandingOn(train, player, rideHold, yMargin)) {
            return;
        }
        // coupling: same game tick vehicle already
        if (lastCarriedGameTime == now) {
            return;
        }
        lastCarriedGameTime = now;
        lastRideGameTime = now;

        carry(player, train, prevX, prevZ, dx, dy, dz, dYaw);
    }

    /** player vehicle inner */
    private static boolean isStandingOn(EntityTrainBase train, Player player, boolean rideHold, double yMargin) {
        double relX = player.getX() - train.getX();
        double relZ = player.getZ() - train.getZ();

        double rad = Math.toRadians(train.getYRot());
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);
        // coordinates: length = proceeddirection, width = widthdirection
        double localLength = relX * sin + relZ * cos;
        double localWidth = relX * cos - relZ * sin;

        double halfWidth = EntityTrainBase.TRAIN_WIDTH / 2.0D + SIDE_MARGIN;
        double halfLength = getHalfLength(train);
        double widthMargin = rideHold ? halfWidth + 0.5D : halfWidth;
        double lengthMargin = rideHold ? halfLength + 0.3D : halfLength;

        if (Math.abs(localWidth) > widthMargin || Math.abs(localLength) > lengthMargin) {
            return false;
        }

        double feetY = player.getBoundingBox().minY;
        double floorY = floorY(train, feetY);
        return feetY >= floorY - yMargin && feetY <= floorY + 0.5D;
    }

    /** from to length (config trainDistance) */
    private static double getHalfLength(EntityTrainBase train) {
        TrainConfig cfg = train.getConfig();
        if (cfg != null && cfg.trainDistance > 0.0F) {
            return cfg.trainDistance;
        }
        return EntityTrainBase.TRAIN_WIDTH / 2.0D;
    }

    /** train player ( downdisabled ) */
    private static void carry(Player player, EntityTrainBase train, double prevX, double prevZ,
                             double dx, double dy, double dz, float dYaw) {
        double addX;
        double addZ;
        if (dYaw != 0.0F) {
            // (front tick) player position
            double relX = player.getX() - prevX;
            double relZ = player.getZ() - prevZ;
            double rad = Math.toRadians(dYaw);
            double cos = Math.cos(rad);
            double sin = Math.sin(rad);
            double rotX = relX * cos + relZ * sin;
            double rotZ = relZ * cos - relX * sin;
            addX = (train.getX() + rotX) - player.getX();
            addZ = (train.getZ() + rotZ) - player.getZ();
        } else {
            addX = dx;
            addZ = dz;
        }

        double floorY = floorY(train, player.getBoundingBox().minY);
        double yError = floorY - player.getY();
        double yCorrection = Mth.clamp(yError * Y_CORRECTION_FACTOR, -MAX_Y_CORRECTION, MAX_Y_CORRECTION);

        // SELF: player input ( travel apply ) up
        player.move(MoverType.SELF, new Vec3(addX, dy + yCorrection, addZ));

        // : down down prevent
        Vec3 dm = player.getDeltaMovement();
        player.setDeltaMovement(dm.x, 0.0D, dm.z);
        player.fallDistance = 0.0F;
        player.setOnGround(true);
    }
}
