package com.portofino.realtrainmodunofficial.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** 通信の登録 */
public final class RealTrainModUnofficialNetwork {
    private RealTrainModUnofficialNetwork() {
    }

    public static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("2");
        registrar.playBidirectional(LegacyMessagePayload.TYPE, LegacyMessagePayload.STREAM_CODEC, LegacyMessagePayload::handle);
        registrar.playBidirectional(ServerModelPackPayload.TYPE,ServerModelPackPayload.STREAM_CODEC,ServerModelPackPayload::handle);
        registrar.playToServer(SelectModelPayload.TYPE, SelectModelPayload.STREAM_CODEC, SelectModelPayload::handleOnServer);
        registrar.playToServer(MiniatureSettingsPayload.TYPE, MiniatureSettingsPayload.STREAM_CODEC, MiniatureSettingsPayload::handleOnServer);
        registrar.playToServer(MiniatureLoadPayload.TYPE, MiniatureLoadPayload.STREAM_CODEC, MiniatureLoadPayload::handleOnServer);
        registrar.playToServer(PainterSettingsPayload.TYPE, PainterSettingsPayload.STREAM_CODEC, PainterSettingsPayload::handleOnServer);
        registrar.playToServer(ChangeEntityModelPayload.TYPE, ChangeEntityModelPayload.STREAM_CODEC, ChangeEntityModelPayload::handleOnServer);
        registrar.playToServer(TrainControlPayload.TYPE, TrainControlPayload.STREAM_CODEC, TrainControlPayload::handleOnServer);
        registrar.playToServer(DataMapClientSyncPayload.TYPE, DataMapClientSyncPayload.STREAM_CODEC, DataMapClientSyncPayload::handleOnServer);
        registrar.playToServer(SetBlockDataMapPayload.TYPE, SetBlockDataMapPayload.STREAM_CODEC, SetBlockDataMapPayload::handleOnServer);
        registrar.playBidirectional(SetEntityDataMapPayload.TYPE, SetEntityDataMapPayload.STREAM_CODEC,
            new net.neoforged.neoforge.network.handling.DirectionalPayloadHandler<>(
                SetEntityDataMapPayload::handleOnClient, SetEntityDataMapPayload::handleOnServer));
        registrar.playToServer(DecorationRegisterPayload.TYPE, DecorationRegisterPayload.STREAM_CODEC, DecorationRegisterPayload::handleOnServer);
        registrar.playToServer(NpcTradePayload.TYPE, NpcTradePayload.STREAM_CODEC, NpcTradePayload::handleOnServer);
        registrar.playToClient(DecorationSyncPayload.TYPE, DecorationSyncPayload.STREAM_CODEC, DecorationSyncPayload::handleOnClient);
        registrar.playToServer(MountTrainPayload.TYPE, MountTrainPayload.STREAM_CODEC, MountTrainPayload::handleOnServer);
        registrar.playToServer(RailPreviewAdjustPayload.TYPE, RailPreviewAdjustPayload.STREAM_CODEC, RailPreviewAdjustPayload::handleOnServer);
        registrar.playToServer(MarkerAnchorPayload.TYPE, MarkerAnchorPayload.STREAM_CODEC, MarkerAnchorPayload::handleOnServer);
        registrar.playToClient(TrainScriptDataPayload.TYPE, TrainScriptDataPayload.STREAM_CODEC, TrainScriptDataPayload::handleOnClient);
        registrar.playToClient(SpeakerPlayPayload.TYPE, SpeakerPlayPayload.STREAM_CODEC, SpeakerPlayPayload::handleOnClient);
        registrar.playToClient(ExplosionSmokePayload.TYPE, ExplosionSmokePayload.STREAM_CODEC, ExplosionSmokePayload::handleOnClient);
        registrar.playToClient(ClientNoticePayload.TYPE, ClientNoticePayload.STREAM_CODEC, ClientNoticePayload::handleOnClient);
        registrar.playToServer(ConfigureSpeakerPayload.TYPE, ConfigureSpeakerPayload.STREAM_CODEC, ConfigureSpeakerPayload::handleOnServer);
        registrar.playToServer(ChangeOffsetPayload.TYPE, ChangeOffsetPayload.STREAM_CODEC, ChangeOffsetPayload::handleOnServer);
        registrar.playToServer(SaveSignboardPayload.TYPE, SaveSignboardPayload.STREAM_CODEC, SaveSignboardPayload::handleOnServer);
        registrar.playToServer(ConfigureDetectorPayload.TYPE, ConfigureDetectorPayload.STREAM_CODEC, ConfigureDetectorPayload::handleOnServer);
        registrar.playToServer(MarkerItemPayload.TYPE, MarkerItemPayload.STREAM_CODEC, MarkerItemPayload::handleOnServer);
        registrar.playToServer(RailItemPayload.TYPE, RailItemPayload.STREAM_CODEC, RailItemPayload::handleOnServer);
        registrar.playToServer(WorkBenchRailPayload.TYPE, WorkBenchRailPayload.STREAM_CODEC, WorkBenchRailPayload::handleOnServer);
        registrar.playToServer(SetObjectModelPayload.TYPE, SetObjectModelPayload.STREAM_CODEC, SetObjectModelPayload::handleOnServer);
        registrar.playToServer(MotormanMacroPayload.TYPE, MotormanMacroPayload.STREAM_CODEC, MotormanMacroPayload::handleOnServer);
        registrar.playToClient(TrainMotionPayload.TYPE, TrainMotionPayload.STREAM_CODEC, TrainMotionPayload::handleOnClient);
        registrar.playToClient(TurntablePayload.TYPE, TurntablePayload.STREAM_CODEC, TurntablePayload::handleOnClient);
        registrar.playToClient(MarkerDisplayPayload.TYPE, MarkerDisplayPayload.STREAM_CODEC, MarkerDisplayPayload::handleOnClient);
        registrar.playToClient(VehicleStatePayload.TYPE, VehicleStatePayload.STREAM_CODEC, VehicleStatePayload::handleOnClient);
        registrar.playToClient(DataMapSyncPayload.TYPE, DataMapSyncPayload.STREAM_CODEC, DataMapSyncPayload::handleOnClient);
        registrar.playToServer(SignalConverterPayload.TYPE, SignalConverterPayload.STREAM_CODEC,
            SignalConverterPayload::handleOnServer);
        registrar.playToServer(MovingMachinePayload.TYPE, MovingMachinePayload.STREAM_CODEC,
            MovingMachinePayload::handleOnServer);
        registrar.playToServer(CargoModelPayload.TYPE, CargoModelPayload.STREAM_CODEC,
            CargoModelPayload::handleOnServer);
        registrar.playToServer(StationNamePayload.TYPE, StationNamePayload.STREAM_CODEC,
            StationNamePayload::handleOnServer);
    }
}
