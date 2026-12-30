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
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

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
            // 本家 PacketSetTrainState / PacketNotice: 乗っていない車両にも届く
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
            // Phase 2: original train (jp.ngt) — vehicle TrainState …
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
            // slotPos (EntityFloor): only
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

    /** 編成へ渡す扉の値は進行方向が基準。後ろ向きの車両で操作したときは左右を入れ替える。 */
    private static byte toFormationDoor(jp.ngt.rtm.entity.train.EntityTrainBase train, int state) {
        return (byte) (train.getTrainDirection() == 0 ? state : (state & 1) << 1 | state >> 1 & 1);
    }

    /** jp.ngt.rtm.entity.train.EntityTrainBase for processing (P… */
    private static void handleRtmTrain(jp.ngt.rtm.entity.train.EntityTrainBase train,
                                       ServerPlayer player, String action, int value) {
        var doorType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Door;
        var lightType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Light;
        var pantoType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Pantograph;
        var interiorType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_InteriorLight;
        switch (action) {
            case "mascon_power" -> train.addNotch(player, 1);
            case "mascon_brake" -> train.addNotch(player, -1);
            // 0 return original addNotch same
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
            // ↑↓ key ★ position ( )
            case "reverser_up", "reverser_down" -> {
                var dirType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Direction;
                int next = train.getTrainStateData(dirType.id) + (action.equals("reverser_up") ? -1 : 1);
                if (next >= dirType.min && next <= dirType.max) {
                    train.setTrainStateData(dirType.id, (byte) next);
                    train.playReversalSound(player);
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("direction: "
                        + jp.ngt.rtm.entity.train.util.TrainState.getState(dirType.id, (byte) next).stateName));
                }
            }
            case "toggle_door" -> {
                byte data = train.getTrainStateData(doorType.id);
                byte next = (byte) (data == 0 ? 3 : 0);
                train.setTrainStateData(doorType.id, next);
                jp.ngt.rtm.entity.npc.macro.MacroRecorder.recDoor(player,
                        jp.ngt.rtm.entity.train.util.TrainState.getState(doorType.id, next));
            }
            // leftright→ convert driving from leftright driving (cabDirect…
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
            // couplingunregister: value = unregister bogie (0/1) driving from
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
            }
            case "set_direction" -> train.setTrainStateData(
                    jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Direction.id, (byte) value);
            case "set_destination" -> train.setTrainStateData(
                    jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Destination.id, (byte) value);
            // direction / (= train) case …
            case "next_destination", "prev_destination" -> {
                VehicleDefinition destDef = VehicleRegistry.getById(train.getModelName());
                int count = destDef != null ? Math.max(1, destDef.getRollsignNames().size()) : 1;
                var destType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Destination;
                int cur = train.getTrainStateData(destType.id);
                int step = "next_destination".equals(action) ? 1 : -1;
                int next = Math.floorMod(cur + step, count);
                train.setTrainStateData(destType.id, (byte) next);
            }
            case "set_announcement" -> train.setTrainStateData(
                    jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Announcement.id, (byte) value);
            // Legacy behavior.
            case "ats" -> {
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
                train.syncTrainStateData(announceType.id, (byte) Math.floorMod(cur + step, count));
            }
            // 車内放送は編成の全車両から 32m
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
            // 操作パネルの状態ボタン: 上位 = 種類、下位 8bit = 値
            case "set_state" -> {
                var type = jp.ngt.rtm.entity.train.util.TrainState.getStateType(value >> 8);
                byte data = (byte) value;
                if (type.id >= lightType.id && type.id == value >> 8 && data >= type.min && data <= type.max) {
                    train.setTrainStateData(type.id, data);
                }
            }
            case "set_custom_button_formation" -> {
                if (train.getFormation() != null) {
                    train.getFormation().getTrainStream().filter(java.util.Objects::nonNull).forEach(car ->
                        car.getResourceState().getDataMap().setInt("Button" + ((value >>> 8) & 0xFF), value & 0xFF, 3));
                }
            }
            // : up 8bit=index, down 8bit=value (0-100)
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
