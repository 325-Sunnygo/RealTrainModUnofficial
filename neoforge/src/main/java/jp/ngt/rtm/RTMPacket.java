package jp.ngt.rtm;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.Side;
import jp.ngt.rtm.network.PacketCollisionObj;
import jp.ngt.rtm.network.PacketDataForm;
import jp.ngt.rtm.network.PacketDataMap;
import jp.ngt.rtm.network.PacketFormation;
import jp.ngt.rtm.network.PacketLargeRailBase;
import jp.ngt.rtm.network.PacketLargeRailCore;
import jp.ngt.rtm.network.PacketMarker;
import jp.ngt.rtm.network.PacketMarkerItemSettings;
import jp.ngt.rtm.network.PacketMarkerRPClient;
import jp.ngt.rtm.network.PacketModelPack;
import jp.ngt.rtm.network.PacketModelSet;
import jp.ngt.rtm.network.PacketMoveMM;
import jp.ngt.rtm.network.PacketMovingMachine;
import jp.ngt.rtm.network.PacketNotice;
import jp.ngt.rtm.network.PacketNoticeHandlerClient;
import jp.ngt.rtm.network.PacketNoticeHandlerServer;
import jp.ngt.rtm.network.PacketPlaySound;
import jp.ngt.rtm.network.PacketRTMKey;
import jp.ngt.rtm.network.PacketRailItemSettings;
import jp.ngt.rtm.network.PacketSelectModel;
import jp.ngt.rtm.network.PacketSelectResource;
import jp.ngt.rtm.network.PacketSetTrainState;
import jp.ngt.rtm.network.PacketSignal;
import jp.ngt.rtm.network.PacketSignalConverter;
import jp.ngt.rtm.network.PacketStationData;
import jp.ngt.rtm.network.PacketSyncItem;
import jp.ngt.rtm.network.PacketTextureHolder;
import jp.ngt.rtm.network.PacketVehicleMovement;
import jp.ngt.rtm.network.PacketWire;

/** 本家の通信の登録。順番は変えない */
public final class RTMPacket {
    private static int packetId;

    private RTMPacket() {
    }

    public static void init() {
        registerPacket(PacketLargeRailBase.class, PacketLargeRailBase.class, Side.CLIENT);
        registerPacket(PacketPlaySound.class, PacketPlaySound.class, Side.CLIENT);
        registerPacket(PacketLargeRailCore.class, PacketLargeRailCore.class, Side.CLIENT);
        registerPacket(PacketNoticeHandlerClient.class, PacketNotice.class, Side.CLIENT);
        registerPacket(PacketNoticeHandlerServer.class, PacketNotice.class, Side.SERVER);
        registerPacket(PacketDataMap.class, PacketDataMap.class, Side.CLIENT);
        registerPacket(PacketDataMap.class, PacketDataMap.class, Side.SERVER);
        registerPacket(PacketRTMKey.class, PacketRTMKey.class, Side.SERVER);
        registerPacket(PacketSelectModel.class, PacketSelectModel.class, Side.SERVER);
        registerPacket(PacketWire.class, PacketWire.class, Side.CLIENT);
        registerPacket(PacketTextureHolder.class, PacketTextureHolder.class, Side.SERVER);
        registerPacket(PacketSetTrainState.class, PacketSetTrainState.class, Side.SERVER);
        registerPacket(PacketModelPack.class, PacketModelPack.class, Side.CLIENT);
        registerPacket(PacketVehicleMovement.class, PacketVehicleMovement.class, Side.CLIENT);
        registerPacket(PacketMarker.class, PacketMarker.class, Side.CLIENT);
        registerPacket(PacketMarkerRPClient.class, PacketMarkerRPClient.class, Side.SERVER);
        registerPacket(PacketFormation.class, PacketFormation.class, Side.CLIENT);
        registerPacket(PacketSignalConverter.class, PacketSignalConverter.class, Side.SERVER);
        registerPacket(PacketStationData.class, PacketStationData.class, Side.SERVER);
        registerPacket(PacketMovingMachine.class, PacketMovingMachine.class, Side.SERVER);
        registerPacket(PacketMoveMM.class, PacketMoveMM.class, Side.CLIENT);
        registerPacket(PacketSyncItem.class, PacketSyncItem.class, Side.SERVER);
        registerPacket(PacketRailItemSettings.class, PacketRailItemSettings.class, Side.SERVER);
        registerPacket(PacketMarkerItemSettings.class, PacketMarkerItemSettings.class, Side.SERVER);
        registerPacket(PacketDataForm.class, PacketDataForm.class, Side.SERVER);
        registerPacket(PacketModelSet.class, PacketModelSet.class, Side.CLIENT);
        registerPacket(PacketSelectResource.class, PacketSelectResource.class, Side.SERVER);
        registerPacket(PacketSignal.class, PacketSignal.class, Side.CLIENT);
        registerPacket(PacketCollisionObj.class, PacketCollisionObj.class, Side.SERVER);
    }

    public static <Q extends IMessage, A extends IMessage> void registerPacket(
            Class<? extends IMessageHandler<Q, A>> handler, Class<Q> message, Side side) {
        RTMCore.NETWORK_WRAPPER.registerMessage(handler, message, packetId++, side);
    }
}
