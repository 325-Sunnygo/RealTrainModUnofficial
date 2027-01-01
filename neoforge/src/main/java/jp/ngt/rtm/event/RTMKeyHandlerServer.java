package jp.ngt.rtm.event;

import jp.ngt.mccompat.PlayerCompat;
import jp.ngt.rtm.RTMConfig;
import jp.ngt.rtm.RTMCore;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.parts.EntityArtillery;
import jp.ngt.rtm.entity.vehicle.EntityVehicle;
import net.minecraft.world.entity.player.Player;

/** 操作キーの処理 */
public final class RTMKeyHandlerServer {
    public static final RTMKeyHandlerServer INSTANCE = new RTMKeyHandlerServer();

    private RTMKeyHandlerServer() {
    }

    public void onKeyDown(Object target, byte key, String sound) {
        Player player = PlayerCompat.unwrap(target);
        if (player == null) {
            return;
        }
        EntityTrainBase train = player.getVehicle() instanceof EntityTrainBase riding ? riding : null;
        switch (key) {
            case RTMCore.KEY_Forward -> addNotch(train, player, 1);
            case RTMCore.KEY_Back -> addNotch(train, player, -1);
            case RTMCore.KEY_JUMP -> setUpDown(player, 1);
            case RTMCore.KEY_SNEAK -> setUpDown(player, -1);
            case RTMCore.KEY_Horn -> playSound(train, sound, false, RTMConfig.trainHornSoundRange);
            case RTMCore.KEY_Chime -> playSound(train, sound, true, 32.0F);
            case RTMCore.KEY_Fire -> {
                if (player.getVehicle() instanceof EntityArtillery artillery) {
                    artillery.onFireKeyDown(player);
                }
            }
            case RTMCore.KEY_ATS -> setATS(train);
            default -> {
            }
        }
    }

    private static void addNotch(EntityTrainBase train, Player player, int notch) {
        if (train != null) {
            train.addNotch(player, notch);
        }
    }

    private static void setUpDown(Player player, int direction) {
        if (player.getVehicle() instanceof EntityVehicle vehicle) {
            vehicle.setUpDown(direction);
        } else if (player.getVehicle() instanceof com.portofino.realtrainmodunofficial.entity.CarEntity car) {
            car.setUpDown(direction);
        }
    }

    private static void playSound(EntityTrainBase train, String sound, boolean allCars, float range) {
        if (train == null || sound == null || sound.split(":").length != 2) {
            return;
        }
        if (allCars && train.getFormation() != null) {
            train.getFormation().getTrainStream().forEach(car -> RTMCore.proxy.playSound(car, sound, 1.0F, 1.0F, range));
        } else {
            RTMCore.proxy.playSound(train, sound, 1.0F, 1.0F, range);
        }
    }

    private static void setATS(EntityTrainBase train) {
        if (train == null) {
            return;
        }
        if (train.getSignal() == 1) {
            train.setSignal2(-1);
        } else if (train.getSignal() == -1 && train.getNotch() == -8) {
            train.setSignal2(0);
        }
    }
}
