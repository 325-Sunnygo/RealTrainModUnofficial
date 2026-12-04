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
            // Phase 2: 本家忠実列車 (jp.ngt) — 乗車中の車両を TrainState 系で直接操作
            if (player.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrain) {
                handleRtmTrain(rtmTrain, player, payload.action(), payload.value());
                return;
            }
            // slotPos 座席 (EntityFloor): 降車のみ
            if (player.getVehicle() instanceof jp.ngt.rtm.entity.train.parts.EntityFloor) {
                if ("dismount".equals(payload.action())) {
                    player.stopRiding();
                }
                return;
            }
        });
    }

    /**
     * jp.ngt.rtm.entity.train.EntityTrainBase 用の操作処理 (Phase 2 先行版)。
     * 本家の TrainState 系 API で処理する。
     */
    private static void handleRtmTrain(jp.ngt.rtm.entity.train.EntityTrainBase train,
                                       ServerPlayer player, String action, int value) {
        var doorType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Door;
        var lightType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Light;
        var pantoType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Pantograph;
        var interiorType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_InteriorLight;
        switch (action) {
            case "mascon_power" -> train.addNotch(player, 1);
            case "mascon_brake" -> train.addNotch(player, -1);
            // ノッチ 0 に戻すのもマスコン操作なので、本家 addNotch と同じレバー音を鳴らす
            case "mascon_neutral" -> {
                if (train.setNotch(0)) {
                    TrainSoundPayload.broadcast(train, "rtm:sounds/train/lever.ogg", 1.0F, 1.0F);
                }
            }
            case "dismount" -> player.stopRiding();
            case "toggle_reverse" -> {
                if (train.getNotch() == 0) {
                    train.setTrainDirection(1 - train.getTrainDirection());
                }
            }
            // ↑↓ キーのレバーサ操作。
            // ★動かせるのは<b>マスコンが非常ブレーキ位置のとき</b> (ユーザー要望)。
            // 連結すると必ず非常位置になるので、ニュートラル条件だと連結後に切り替えられなかった。
            case "reverser_up", "reverser_down" -> {
                if (train.getNotch() == train.getEmergencyBrakeNotch()) {
                    var dirType = jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Direction;
                    boolean flip = (train.getCabDirection() & 1) != (train.getTrainDirection() & 1);
                    byte front = flip
                            ? jp.ngt.rtm.entity.train.util.TrainState.Direction_Back.data
                            : jp.ngt.rtm.entity.train.util.TrainState.Direction_Front.data;
                    byte back = flip
                            ? jp.ngt.rtm.entity.train.util.TrainState.Direction_Front.data
                            : jp.ngt.rtm.entity.train.util.TrainState.Direction_Back.data;
                    byte target = action.equals("reverser_up") ? front : back;
                    if (train.getTrainStateData(dirType.id) != target) {
                        train.setTrainStateData(dirType.id, target);
                        TrainSoundPayload.broadcast(train, "rtm:sounds/train/lever.ogg", 1.0F, 1.0F);
                    }
                }
            }
            case "toggle_door" -> {
                byte data = train.getTrainStateData(doorType.id);
                byte next = (byte) (data == 0 ? 3 : 0);
                train.setTrainStateData(doorType.id, next);
                jp.ngt.rtm.entity.npc.macro.MacroRecorder.recDoor(player,
                        jp.ngt.rtm.entity.train.util.TrainState.getState(doorType.id, next));
            }
            // ドアボタンの左右→ドアビット変換。
            // なので、運転士から見た左右は運転台の向き (cabDirection) だけで決まる
            // (編成内でその車両が逆向きに繋がれていても、運転士から見える左右は変わらない)。
            case "toggle_door_left" -> {
                byte data = train.getTrainStateData(doorType.id);
                boolean dir = (train.getCabDirection() & 1) == 0;
                byte next = (byte) (data ^ (dir ? 1 : 2));
                train.setTrainStateData(doorType.id, next);
                jp.ngt.rtm.entity.npc.macro.MacroRecorder.recDoor(player,
                        jp.ngt.rtm.entity.train.util.TrainState.getState(doorType.id, next));
            }
            case "toggle_door_right" -> {
                byte data = train.getTrainStateData(doorType.id);
                boolean dir = (train.getCabDirection() & 1) == 0;
                byte next = (byte) (data ^ (dir ? 2 : 1));
                train.setTrainStateData(doorType.id, next);
                jp.ngt.rtm.entity.npc.macro.MacroRecorder.recDoor(player,
                        jp.ngt.rtm.entity.train.util.TrainState.getState(doorType.id, next));
            }
            // 運転席GUI (ドアタブ) の速度設定。JSON から読まなくなったぶんをここで決める。
            // value = 最高速度 (km/h)。0 で既定へ戻す。
            // value = 加速度 (km/h/s ×100)。0 で既定へ戻す。
            // 連結解除: value = 解除する台車側 (0/1)。運転台メニューのボタンから。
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
            // 方向幕の送り/戻し。
            // (=設置される列車) 側ハンドラに case が無く、行先が一切変わらなかった (方向幕が空白のまま)。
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
            // 車内放送: 選択中のアナウンス (TrainState の Announcement が本家のインデックス) を鳴らす。
            // 本家 GuiVehicleControlPanel のボタン 129 と同じ。
            case "play_selected_announcement" -> {
                VehicleDefinition def = VehicleRegistry.getById(train.getModelName());
                List<String> sounds = def != null ? def.getAnnouncementSounds() : List.of();
                if (!sounds.isEmpty()) {
                    int index = Math.floorMod(train.getTrainStateData(
                            jp.ngt.rtm.entity.train.util.TrainState.TrainStateType.State_Announcement.id),
                            sounds.size());
                    TrainSoundPayload.broadcast(train, sounds.get(index), 1.0F, 1.0F);
                }
            }
            case "play_horn" -> {
                VehicleDefinition def = VehicleRegistry.getById(train.getModelName());
                if (def != null && !def.getHornSound().isBlank()) {
                    TrainSoundPayload.broadcast(train, def.getHornSound(), 1.0F, 1.0F,jp.ngt.rtm.RTMConfig.trainHornSoundRange);
                    jp.ngt.rtm.entity.npc.macro.MacroRecorder.recHorn(player);
                }
            }
            case "cycle_custom_button" -> {
                int index = (value >>> 8) & 0xFF;
                int currentValue = value & 0xFF;
                VehicleDefinition definition = VehicleRegistry.getById(train.getModelName());
                List<List<String>> options = definition != null ? definition.getCustomButtonOptions() : List.of();
                int next = (index < options.size() && !options.get(index).isEmpty())
                        ? (currentValue + 1) % options.get(index).size()
                        : (currentValue == 0 ? 1 : 0);
                train.getResourceState().getDataMap().setInt("Button" + index, next, 1);
            }
            // スライダー型カスタムボタン: 上位8bit=index, 下位8bit=値 (0-100)
            case "set_custom_button" -> {
                int index = (value >>> 8) & 0xFF;
                int sliderValue = value & 0xFF;
                train.getResourceState().getDataMap().setInt("Button" + index, sliderValue, 1);
            }
            default -> {
            }
        }
    }

}
