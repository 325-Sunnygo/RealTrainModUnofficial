package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/** 車両の操作 (C→S) */
public record TrainControlPayload(int trainEntityId, String action, int value) implements CustomPacketPayload {

    public static final Type<TrainControlPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "train_control")
    );

    public static final StreamCodec<ByteBuf, TrainControlPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        TrainControlPayload::trainEntityId,
        ByteBufCodecs.STRING_UTF8,
        TrainControlPayload::action,
        ByteBufCodecs.INT,
        TrainControlPayload::value,
        TrainControlPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(TrainControlPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            // 乗っていない車両にも届く
            if (payload.action().startsWith("sync_")) {
                if (player.level().getEntity(payload.trainEntityId()) instanceof jp.ngt.rtm.entity.train.EntityTrainBase train
                        && player.distanceToSqr(train) <= 64.0D * 64.0D) {
                    if ("sync_state".equals(payload.action())) {
                        train.setTrainStateData(payload.value() >> 8, (byte) payload.value());
                    } else if ("sync_notch".equals(payload.action())) {
                        train.addNotch(player, payload.value());
                    }
                }
                return;
            }
            if (player.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrain) {
                handleRtmTrain(rtmTrain, player, payload.action(), payload.value());
                return;
            }
            if (player.getVehicle() instanceof jp.ngt.rtm.entity.train.parts.EntityArtillery artillery) {
                if ("fire".equals(payload.action())) {
                    artillery.onFireKeyDown(player);
                }
                return;
            }
            if (player.getVehicle() instanceof jp.ngt.rtm.entity.train.parts.EntityFloor) {
                if ("dismount".equals(payload.action())) {
                    player.stopRiding();
                }
            }
        });
    }

    private static void playHorn(jp.ngt.rtm.entity.train.EntityTrainBase train, ServerPlayer player) {
        jp.ngt.rtm.entity.npc.macro.MacroRecorder.recHorn(player);
        String horn = train.getConfig().sound_Horn;
        if (horn != null && !horn.isEmpty()) {
            jp.ngt.rtm.RTMCore.proxy.playSound(train, horn.contains(":") ? horn : "rtm:" + horn,
                    1.0F, 1.0F, jp.ngt.rtm.RTMConfig.trainHornSoundRange);
        }
    }

    private static void chat(ServerPlayer player, String message) {
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(message));
    }

    /** 後ろ向きの車両では左右を入れ替える */
    private static byte toFormationDoor(jp.ngt.rtm.entity.train.EntityTrainBase train, int state) {
        return (byte) (train.getTrainDirection() == 0 ? state : (state & 1) << 1 | state >> 1 & 1);
    }

    private static void handleRtmTrain(jp.ngt.rtm.entity.train.EntityTrainBase train,
                                       ServerPlayer player, String action, int value) {
        var doorType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Door;
        var lightType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Light;
        var pantoType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Pantograph;
        var interiorType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_InteriorLight;
        switch (action) {
            case "mascon_power" -> train.addNotch(player, 1);
            case "mascon_brake" -> train.addNotch(player, -1);
            case "mascon_neutral" -> {
                train.addNotch(player, -train.getNotch());
            }
            case "dismount" -> player.stopRiding();
            case "toggle_reverse" -> {
                if (train.getNotch() == 0) {
                    train.setTrainDirection(1 - train.getTrainDirection());
                    train.playReversalSound(player);
                }
            }
            case "reverser_up", "reverser_down" -> {
                var dirType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Direction;
                int next = train.getTrainStateData(dirType.id) + (action.equals("reverser_up") ? -1 : 1);
                if (next >= dirType.min && next <= dirType.max) {
                    train.setTrainStateData(dirType.id, (byte) next);
                    train.playReversalSound(player);
                    chat(player, "direction: " + jp.ngt.rtm.entity.train.util.TrainState.getState(dirType.id, (byte) next).stateName);
                }
            }
            case "toggle_door" -> {
                byte data = train.getTrainStateData(doorType.id);
                byte next = (byte) (data == 0 ? 3 : 0);
                train.setTrainStateData(doorType.id, next);
                jp.ngt.rtm.entity.npc.macro.MacroRecorder.recDoor(player,
                        jp.ngt.rtm.entity.train.util.TrainState.getState(doorType.id, next));
            }
            case "toggle_door_left" -> {
                byte data = train.getTrainStateData(doorType.id);
                boolean dir = (train.getCabDirection() & 1) == 0;
                byte next = toFormationDoor(train, data ^ (dir ? 1 : 2));
                train.setTrainStateData(doorType.id, next);
                jp.ngt.rtm.entity.npc.macro.MacroRecorder.recDoor(player,
                        jp.ngt.rtm.entity.train.util.TrainState.getState(doorType.id, next));
            }
            case "toggle_door_right" -> {
                byte data = train.getTrainStateData(doorType.id);
                boolean dir = (train.getCabDirection() & 1) == 0;
                byte next = toFormationDoor(train, data ^ (dir ? 2 : 1));
                train.setTrainStateData(doorType.id, next);
                jp.ngt.rtm.entity.npc.macro.MacroRecorder.recDoor(player,
                        jp.ngt.rtm.entity.train.util.TrainState.getState(doorType.id, next));
            }
            // ジャンプ + 左右。走行中は開かない
            case "door_key" -> {
                byte data = train.getTrainStateData(doorType.id);
                boolean cab = train.getCabDirection() == 0;
                byte next = toFormationDoor(train, data ^ (cab == (value != 0) ? 2 : 1));
                boolean open = next > data;
                if (open && train.getSpeed() != 0.0F) {
                    return;
                }
                chat(player, (value != 0 ? "Right" : "Left") + " door: " + (open ? "open" : "close"));
                train.setTrainStateData(doorType.id, next);
            }
            case "decouple_rtm" -> {
                jp.ngt.rtm.entity.train.util.Formation formation = train.getFormation();
                if (formation != null) {
                    formation.onDisconnectedTrain(train, value == 0 ? 0 : 1);
                }
            }
            case "toggle_headlight" -> {
                byte data = train.getTrainStateData(lightType.id);
                train.setTrainStateData(lightType.id, (byte) (data == 0 ? 1 : 0));
            }
            case "toggle_chunk_loader" -> {
                var loaderType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_ChunkLoader;
                byte data = train.getTrainStateData(loaderType.id);
                train.setTrainStateData(loaderType.id, (byte) (data == 0 ? 1 : 0));
            }
            case "set_light_mode" -> train.setTrainStateData(lightType.id, (byte) value);
            case "toggle_interior_light" -> {
                byte data = train.getTrainStateData(interiorType.id);
                train.setTrainStateData(interiorType.id, (byte) (data == 0 ? 1 : 0));
            }
            case "toggle_pantograph" -> {
                byte data = train.getTrainStateData(pantoType.id);
                train.setTrainStateData(pantoType.id, (byte) (data == 0 ? 1 : 0));
                chat(player, "Pantograph " + (data == 0 ? "Up" : "Down"));
            }
            case "set_direction" -> train.setTrainStateData(
                    jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Direction.id, (byte) value);
            case "set_destination" -> train.setTrainStateData(
                    jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Destination.id, (byte) value);
            case "next_destination", "prev_destination" -> {
                VehicleDefinition destDef = VehicleRegistry.getById(train.getModelName());
                int count = destDef != null ? destDef.getRollsignNames().size() : 0;
                if (count == 0) {
                    return;
                }
                var destType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Destination;
                int cur = train.getTrainStateData(destType.id);
                int step = "next_destination".equals(action) ? 1 : -1;
                int next = Math.floorMod(cur + step, count);
                train.setTrainStateData(destType.id, (byte) next);
                chat(player, "Destination : " + destDef.getRollsignNames().get(next));
            }
            case "set_announcement" -> train.setTrainStateData(
                    jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Announcement.id, (byte) value);
            case "ats" -> {
                chat(player, "ATS Key Pushed");
                int signal = train.getSignal();
                if (signal == 1) {
                    train.setSignal2(-1);
                } else if (signal == -1 && train.getNotch() == -8) {
                    train.setSignal2(0);
                }
            }
            case "eb" -> {
                jp.ngt.rtm.modelpack.cfg.TrainConfig cfg = train.getConfig();
                int ebNotch = cfg != null && cfg.deccelerations != null ? -(cfg.deccelerations.length - 1) : -8;
                train.syncTrainStateData(jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Notch.id, (byte) ebNotch);
                playHorn(train, player);
                chat(player, "Push EB");
            }
            case "next_sound", "prev_sound" -> {
                jp.ngt.rtm.entity.train.util.TrainState.TrainStateType announceType =
                        jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Announcement;
                jp.ngt.rtm.modelpack.cfg.TrainConfig cfg = train.getConfig();
                int count = cfg != null && cfg.sound_Announcement != null ? cfg.sound_Announcement.length : 0;
                if (count <= 0) {
                    return;
                }
                int cur = train.getTrainStateData(announceType.id);
                int step = "next_sound".equals(action) ? 1 : -1;
                int next = Math.floorMod(cur + step, count);
                train.syncTrainStateData(announceType.id, (byte) next);
                chat(player, (step > 0 ? "Next" : "Prev") + " chime(" + cfg.sound_Announcement[next][0] + ")");
            }
            // 編成の全車両から 32m
            case "play_selected_announcement" -> {
                int index = train.getTrainStateData(
                        jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Announcement.id);
                String[][] announce = train.getConfig().sound_Announcement;
                if (announce != null && index >= 0 && index < announce.length && announce[index].length > 1) {
                    String sound = announce[index][1];
                    if (sound != null && sound.split(":").length == 2) {
                        jp.ngt.rtm.entity.npc.macro.MacroRecorder.recChime(player, sound);
                        if (train.getFormation() != null) {
                            train.getFormation().getTrainStream().forEach(car ->
                                    jp.ngt.rtm.RTMCore.proxy.playSound(car, sound, 1.0F, 1.0F, 32.0F));
                        } else {
                            jp.ngt.rtm.RTMCore.proxy.playSound(train, sound, 1.0F, 1.0F, 32.0F);
                        }
                    }
                }
            }
            case "play_horn" -> playHorn(train, player);
            case "cycle_custom_button" -> {
                int index = (value >>> 8) & 0xFF;
                int currentValue = value & 0xFF;
                VehicleDefinition definition = VehicleRegistry.getById(train.getModelName());
                List<List<String>> options = definition != null ? definition.getCustomButtonOptions() : List.of();
                int next = (index < options.size() && !options.get(index).isEmpty())
                        ? (currentValue + 1) % options.get(index).size()
                        : (currentValue == 0 ? 1 : 0);
                train.getResourceState().getDataMap().setInt("Button" + index, next, 3);
            }
            // 上位: 種類、下位 8 bit: 値
            case "set_state" -> {
                var type = jp.ngt.rtm.entity.train.util.TrainState.getStateType(value >> 8);
                byte data = (byte) value;
                if (type.id >= lightType.id && type.id == value >> 8 && data >= type.min && data <= type.max) {
                    train.setTrainStateData(type.id, data);
                }
            }
            // 運転台が変わっても続くように編成全体へ
            case "apple_ats" -> {
                if (train.getFormation() != null) {
                    train.getFormation().getTrainStream().filter(java.util.Objects::nonNull)
                        .forEach(car -> jp.apple.appleextended.ats.AtsAeTickHandler.setEnabled(car, value != 0));
                }
            }
            case "set_custom_button_formation" -> {
                if (train.getFormation() != null) {
                    train.getFormation().getTrainStream().filter(java.util.Objects::nonNull).forEach(car ->
                        car.getResourceState().getDataMap().setInt("Button" + ((value >>> 8) & 0xFF), value & 0xFF, 3));
                }
            }
            case "set_custom_button" -> {
                int index = (value >>> 8) & 0xFF;
                int sliderValue = value & 0xFF;
                train.getResourceState().getDataMap().setInt("Button" + index, sliderValue, 3);
            }
            default -> {
            }
        }
    }
}
