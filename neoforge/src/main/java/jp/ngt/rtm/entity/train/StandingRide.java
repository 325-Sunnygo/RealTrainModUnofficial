package jp.ngt.rtm.entity.train;

import jp.ngt.ngtlib.math.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** 立ち乗り。床に立つ人を列車と一緒に運ぶ (AppleExtended の TrainPlatformHandler) */
public final class StandingRide {
    /** 乗る時に床と合っていなければならない高さ */
    private static final double ENTER = 0.2D;
    /** 乗っている間は広く見る。跳んでも降りない */
    private static final double BELOW = 1.0D, ABOVE = 1.5D;
    private static final double SIDE = 0.15D;
    /** 1 tick に床へ寄せる高さ */
    private static final double LIFT = 0.5D;
    /** 人 → 乗っている列車 */
    private static final Map<Player, EntityTrainBase> RIDING = Collections.synchronizedMap(new WeakHashMap<>());

    private StandingRide() {
    }

    /** 立ち乗り中か。サーバーの浮遊判定に使う */
    public static boolean riding(Entity entity) {
        EntityTrainBase train = entity instanceof Player player ? RIDING.get(player) : null;
        return train != null && train.isAlive() && !entity.isPassenger();
    }

    /** 乗っていなければ null */
    public static EntityTrainBase train(Player player) {
        return riding(player) ? RIDING.get(player) : null;
    }

    /** 列車の tick の最後に呼ぶ */
    static void tick(EntityTrainBase train) {
        double half = train.getConfig().trainDistance;
        double reach = half + EntityTrainBase.TRAIN_WIDTH + 2.0D;
        for (Player player : train.level().players()) {
            EntityTrainBase current = RIDING.get(player);
            if (player.isPassenger() || player.isSpectator() || player.distanceToSqr(train) > reach * reach) {
                if (current == train) RIDING.remove(player);
                continue;
            }
            if (!onFloor(train, half, player, current == train)) {
                if (current == train) RIDING.remove(player);
                continue;
            }
            // 車両の境目では、先に乗っていた方に任せる
            if (current != null && current != train && current.isAlive()
                    && onFloor(current, current.getConfig().trainDistance, player, true)) continue;
            RIDING.put(player, train);
            player.resetFallDistance();
            // 動かすのは自分の画面の自分だけ。位置は普段どおりサーバーへ届く
            if (player.isLocalPlayer()) carry(train, half, player);
        }
    }

    /** 床の上にいるか。列車の向きに合わせた箱で見る */
    private static boolean onFloor(EntityTrainBase train, double half, Player player, boolean riding) {
        double along = along(train, player), across = across(train, player);
        double width = EntityTrainBase.TRAIN_WIDTH / 2.0D + SIDE;
        if (Math.abs(across) > width + (riding ? 0.5D : 0.0D) || Math.abs(along) > half + (riding ? 0.3D : 0.0D)) return false;
        double height = player.getY() - floor(train, along);
        return height >= -(riding ? BELOW : ENTER) && height <= (riding ? ABOVE : 0.5D);
    }

    private static double along(EntityTrainBase train, Entity entity) {
        double rad = Math.toRadians(train.getYRot());
        return (entity.getX() - train.getX()) * Math.sin(rad) + (entity.getZ() - train.getZ()) * Math.cos(rad);
    }

    private static double across(EntityTrainBase train, Entity entity) {
        double rad = Math.toRadians(train.getYRot());
        return (entity.getX() - train.getX()) * Math.cos(rad) - (entity.getZ() - train.getZ()) * Math.sin(rad);
    }

    /** 床の高さ。列車の位置がそのまま床 (モデルの原点)。勾配では前後で変わる */
    private static double floor(EntityTrainBase train, double along) {
        return train.getY() + new Vec3(0.0D, 0.0D, along).rotateAroundX(train.getXRot()).getY();
    }

    /** 列車が動いた分だけ動かし、回った分だけ向きも回す */
    private static void carry(EntityTrainBase train, double half, Player player) {
        float turn = Mth.wrapDegrees(train.getYRot() - train.yRotO);
        double rad = Math.toRadians(turn), cos = Math.cos(rad), sin = Math.sin(rad);
        double x = player.getX() - train.xo, z = player.getZ() - train.zo;
        double moveX = train.getX() + x * cos + z * sin - player.getX();
        double moveZ = train.getZ() + z * cos - x * sin - player.getZ();
        double height = floor(train, along(train, player)) - player.getY();
        // 床より下か、床に着く所なら立たせる。跳んでいる間は列車の上下だけ足す
        boolean grounded = height >= -0.05D && player.getDeltaMovement().y <= 0.0D;
        double moveY = grounded ? Mth.clamp(height, -LIFT, LIFT) : train.getY() - train.yo;
        player.move(MoverType.SELF, new net.minecraft.world.phys.Vec3(moveX, moveY, moveZ));
        if (grounded) {
            var motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, 0.0D, motion.z);
            player.setOnGround(true);
        }
        player.setYRot(player.getYRot() - turn);
    }
}
