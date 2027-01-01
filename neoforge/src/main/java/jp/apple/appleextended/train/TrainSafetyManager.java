package jp.apple.appleextended.train;

import jp.apple.appleextended.config.AppleConfig;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** レールが無い列車を止めて、運転士に一度だけ知らせる (AE) */
public final class TrainSafetyManager {
    private static final Set<UUID> NOTIFIED = new HashSet<>();

    private TrainSafetyManager() {
    }

    /** サーバーの毎 tick */
    public static void handleDerailment(EntityTrainBase train) {
        if (train.onRail) {
            cleanup(train);
        } else if (AppleConfig.enableTrainSafety) {
            train.setDeltaMovement(Vec3.ZERO);
            train.setSpeed_NoSync(0.0F);
            if (NOTIFIED.add(train.getUUID()) && train.getFirstPassenger() instanceof Player driver) {
                driver.sendSystemMessage(Component.literal("§cRail not found"));
            }
        }
    }

    public static void cleanup(EntityTrainBase train) {
        if (!NOTIFIED.isEmpty()) {
            NOTIFIED.remove(train.getUUID());
        }
    }
}
