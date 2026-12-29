package jp.kaiz.atsassistmod.controller;

import jp.kaiz.atsassistmod.controller.trainprotection.TrainProtectionType;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.Formation;
import jp.ngt.rtm.entity.train.util.FormationEntry;
import jp.ngt.rtm.entity.train.util.FormationManager;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * 本家 jp.kaiz.atsassistmod.controller.TrainControllerManager の移植。
 * 編成 ID → 車上装置 (TrainController)。制御車が tick ごとに onUpdate される。
 * (本家のクライアント同期パケットは、RTMU では DataMap 同期が担うため省略)
 */
public final class TrainControllerManager {
    private static final Map<Long, TrainController> trackingTrainMap = new HashMap<>();

    private TrainControllerManager() {
    }

    public static TrainController getTrainController(EntityTrainBase train) {
        if (train == null || train.getFormation() == null) {
            return TrainController.NULL;
        }
        long fid = train.getFormation().id;
        TrainController tc = trackingTrainMap.get(fid);
        if (tc == null) {
            tc = new TrainController(train);
            //再起動後の復元: 列車の DataMap に保存された保安装置を引き継ぐ
            int savedType = train.getResourceState().getDataMap().getInt("ATSAssist_TPType");
            if (savedType != 0) {
                tc.setTrainProtection(TrainProtectionType.getType(savedType));
            }
            trackingTrainMap.put(fid, tc);
        }
        return tc;
    }

    /** サーバー tick (本家 onTick の移植)。制御車が替わった・消えた編成の車上装置は外す。 */
    public static void onServerTick(ServerTickEvent.Post event) {
        trackingTrainMap.entrySet().removeIf(entry -> !update(entry.getKey(), entry.getValue()));
    }

    private static boolean update(long formationId, TrainController controller) {
        Formation formation = FormationManager.getInstance().getFormation(formationId);
        if (formation == null || formation.size() == 0) {
            // 本家と同じく、編成が読み込まれていない間は状態を保持する。
            return true;
        }
        EntityTrainBase controlCar = null;
        for (FormationEntry entry : formation.entries) {
            if (entry != null && entry.train != null && entry.train.isControlCar()) {
                if (entry.train.getId() == controller.getSavedEntityID()) {
                    controlCar = entry.train;
                    break;
                }
                return false;
            }
        }
        if (controlCar == null) {
            return false;
        }
        try {
            controller.onUpdate();
        } catch (Exception e) {
            jp.kaiz.atsassistmod.ATSAssistCore.LOGGER.debug("TrainController update failed", e);
        }
        return true;
    }

    /** 編成 ID はワールドごとの物なので、次のワールドへ持ち越さない。 */
    public static void onServerStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        trackingTrainMap.clear();
    }
}
