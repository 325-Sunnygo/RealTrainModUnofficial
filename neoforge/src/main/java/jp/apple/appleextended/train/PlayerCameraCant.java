package jp.apple.appleextended.train;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.apple.appleextended.config.AppleConfig;
import jp.apple.appleextended.train.render.TrainBodySway;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.StandingRide;
import jp.ngt.rtm.entity.train.parts.EntityVehiclePart;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** 視点をカントに合わせて傾ける */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class PlayerCameraCant {
    private PlayerCameraCant() {
    }

    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (!AppleConfig.enableCantCamera || mc.player == null || mc.getCameraEntity() != mc.player) {
            return;
        }
        EntityTrainBase train = findTrain(mc.player);
        if (train == null) {
            return;
        }
        float partialTick = (float) event.getPartialTick();
        float roll = AppleConfig.enableBodySway ? TrainBodySway.getTotalRoll(train, partialTick)
            : Mth.lerp(partialTick, train.prevRotationRoll, train.rotationRoll);
        if (roll != 0.0F) {
            float delta = Mth.wrapDegrees(Mth.rotLerp(partialTick, train.yRotO, train.getYRot()) + event.getYaw()) * Mth.DEG_TO_RAD;
            event.setRoll(event.getRoll() + roll * Mth.cos(delta));
            event.setPitch(event.getPitch() + roll * Mth.sin(delta));
        }
    }

    /** 運転席・座席・立ち乗り */
    public static EntityTrainBase findTrain(Player player) {
        Entity riding = player.getVehicle();
        if (riding == null) {
            return StandingRide.train(player);
        }
        return riding instanceof EntityTrainBase train ? train
            : riding instanceof EntityVehiclePart part && part.getVehicle() instanceof EntityTrainBase owner ? owner : null;
    }
}
