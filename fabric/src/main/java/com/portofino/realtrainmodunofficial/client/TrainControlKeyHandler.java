package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.network.MountTrainPayload;
import com.portofino.realtrainmodunofficial.network.TrainControlPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class TrainControlKeyHandler {
    private static final int HOLD_REPEAT_INITIAL_DELAY_TICKS = 7;
    private static final int HOLD_REPEAT_INTERVAL_TICKS = 2;
    private static boolean doorLeftChordDown;
    private static boolean doorRightChordDown;
    private static boolean shiftWasDown;
    private static int powerHoldTicks = -1;
    private static int brakeHoldTicks = -1;
    // jp.ngt 列車の W/S 長押しノッチ用
    private static int rtmPowerHoldTicks = -1;
    private static int rtmBrakeHoldTicks = -1;

    private TrainControlKeyHandler() {
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        // Phase 2: 本家忠実列車 (jp.ngt) — マスコン/降車/ドアのみ先行対応
        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrain) {
            handleRtmTrainKeys(mc, rtmTrain, event);
            return;
        }
        // slotPos 座席 (EntityFloor): スニークで降車
        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.parts.EntityFloor floor) {
            if (TrainControlKeyMappings.matchesSneak(event.getKey(), event.getScanCode())) {
                PacketDistributor.sendToServer(new TrainControlPayload(floor.getId(), "dismount", 0));
            }
            return;
        }
        // 自動車 (ModelVehicle): 本家 GuiVehicleControl 相当のカスタムボタン画面を開く。
        // (シールドマシン等は Button0 を GUI で操作する。列車用画面しか無かったため操作できなかった)
        if (mc.player.getVehicle() instanceof com.portofino.realtrainmodunofficial.entity.CarEntity car) {
            if (TrainControlKeyMappings.OPEN_CONTROL.matches(event.getKey(), event.getScanCode())) {
                mc.setScreen(new com.portofino.realtrainmodunofficial.client.screen.CarControlScreen(car));
            }
        }
    }

    /**
     * 本家 1122: マーカーのアンカー線を右クリックで掴む/確定 (レール形状編集)。
     * 掴み/確定時はブロック・アイテムの右クリックを消費する。
     */
    @SubscribeEvent
    public static void onMouseButton(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT || event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        if (com.portofino.realtrainmodunofficial.client.renderer.MarkerBlockEntityRenderer.onRightClick()) {
            event.setCanceled(true);
            return;
        }
        // 本家 ActionParts: 乗車中に運転台のマスコン/スイッチへ右クリックを送る。
        if (com.portofino.realtrainmodunofficial.client.ActionPartsPicker.onRightClick(mc)) {
            event.setCanceled(true);
        }
    }

    /** 本家: 運転席乗車中にインベントリキー → 運転台 GUI (通常インベントリを差し替え)。 */
    @SubscribeEvent
    public static void onScreenOpening(net.neoforged.neoforge.client.event.ScreenEvent.Opening event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        if (!(event.getNewScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen)) {
            return;
        }
        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrain
                && !rtmTrain.hasSeat(mc.player)) {
            event.setNewScreen(new com.portofino.realtrainmodunofficial.client.screen.RtmTrainControlScreen(rtmTrain));
        }
    }

    /** jp.ngt.rtm.entity.train.EntityTrainBase 用のキー処理 (Phase 2 先行版)。 */
    private static void handleRtmTrainKeys(Minecraft mc, jp.ngt.rtm.entity.train.EntityTrainBase train,
                                           InputEvent.Key event) {
        int id = train.getId();
        if (TrainControlKeyMappings.matchesSneak(event.getKey(), event.getScanCode())) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "dismount", 0));
            return;
        }
        // 客席 (座席オフセット搭乗) は降車のみ — マスコン/ドア等の運転操作は不可
        if (train.hasSeat(mc.player)) {
            return;
        }
        if (TrainControlKeyMappings.TOGGLE_CAB.matches(event.getKey(), event.getScanCode())) {
            TrainHudOverlay.toggleCabHidden();
            return;
        }
        if (TrainControlKeyMappings.POWER_OFF.matches(event.getKey(), event.getScanCode())) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "mascon_power", 0));
            return;
        }
        if (TrainControlKeyMappings.BRAKE_OFF.matches(event.getKey(), event.getScanCode())) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "mascon_brake", 0));
            return;
        }
        if (TrainControlKeyMappings.NEUTRAL.matches(event.getKey(), event.getScanCode())) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "mascon_neutral", 0));
            return;
        }
        if (TrainControlKeyMappings.PLAY_ANNOUNCEMENT.matches(event.getKey(), event.getScanCode())) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "play_selected_announcement", 0));
            return;
        }
        if (TrainControlKeyMappings.PLAY_HORN.matches(event.getKey(), event.getScanCode())) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "play_horn", 0));
            return;
        }
        // 矢印キー単独でドア開閉 (← = 左ドア, → = 右ドア)
        if (event.getKey() == GLFW.GLFW_KEY_LEFT) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "toggle_door_left", 0));
            return;
        }
        if (event.getKey() == GLFW.GLFW_KEY_RIGHT) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "toggle_door_right", 0));
            return;
        }
        // ↑↓ でレバーサ (前後切り替え)。↑=前進側, ↓=後進側。
        if (event.getKey() == GLFW.GLFW_KEY_UP) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "reverser_up", 0));
            return;
        }
        if (event.getKey() == GLFW.GLFW_KEY_DOWN) {
            PacketDistributor.sendToServer(new TrainControlPayload(id, "reverser_down", 0));
        }
    }

    // 座席乗車中の視点追従 (followSeatRotation) は削除した。
    // 本家 (KaizPatchX EntityFloor.updateRiderPosition) は 1.7.10 バニラの
    // 「乗員が車両の回転に追従する」挙動をわざわざ打ち消しており、
    // 座席の視点は運転席と同じく完全フリーが正 (視点が座った角度に
    // 引っ張られてがくがくする副作用もあった)。

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            shiftWasDown = false;
            resetHoldState();
            return;
        }

        if (mc.screen != null) {
            doorLeftChordDown = false;
            doorRightChordDown = false;
            resetHoldState();
            return;
        }

        // jp.ngt 本家忠実列車: ノッチの長押しリピートだけをここで出す。
        // ★1 回の押下で 2 段進んでいた原因:
        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrain
                && !rtmTrain.hasSeat(mc.player)) {
            boolean powerHeld = TrainControlKeyMappings.POWER_OFF.isDown();
            boolean brakeHeld = TrainControlKeyMappings.BRAKE_OFF.isDown();
            if (powerHeld && !brakeHeld) {
                rtmPowerHoldTicks = Math.max(0, rtmPowerHoldTicks + 1);
                rtmBrakeHoldTicks = -1;
                if (shouldSendRepeat(rtmPowerHoldTicks)) {
                    PacketDistributor.sendToServer(new TrainControlPayload(rtmTrain.getId(), "mascon_power", 0));
                }
            } else if (brakeHeld && !powerHeld) {
                rtmBrakeHoldTicks = Math.max(0, rtmBrakeHoldTicks + 1);
                rtmPowerHoldTicks = -1;
                if (shouldSendRepeat(rtmBrakeHoldTicks)) {
                    PacketDistributor.sendToServer(new TrainControlPayload(rtmTrain.getId(), "mascon_brake", 0));
                }
            } else {
                rtmPowerHoldTicks = -1;
                rtmBrakeHoldTicks = -1;
            }
        } else {
            rtmPowerHoldTicks = -1;
            rtmBrakeHoldTicks = -1;
        }
    }

    @SubscribeEvent
    public static void onUseKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || mc.player.getVehicle() != null) {
            return;
        }
        if (mc.hitResult instanceof EntityHitResult) {
            return;
        }
        ItemStack mainHand = mc.player.getMainHandItem();
        ItemStack offHand = mc.player.getOffhandItem();
        boolean holdingCrowbar = mainHand.is(RealTrainModUnofficialItems.CROWBAR_ITEM.get())
            || offHand.is(RealTrainModUnofficialItems.CROWBAR_ITEM.get());
        if (!holdingCrowbar) {
            return;
        }
        PacketDistributor.sendToServer(MountTrainPayload.INSTANCE);
    }

    private static boolean shouldSendRepeat(int heldTicks) {
        if (heldTicks < HOLD_REPEAT_INITIAL_DELAY_TICKS) {
            return false;
        }
        return (heldTicks - HOLD_REPEAT_INITIAL_DELAY_TICKS) % HOLD_REPEAT_INTERVAL_TICKS == 0;
    }

    private static void resetHoldState() {
        // 注意: rtmPowerHoldTicks/rtmBrakeHoldTicks はここでリセットしない。
        // このメソッドはレガシー列車が null の tick (= jp.ngt 列車搭乗中) にも
        // 毎 tick 呼ばれるため、リセットすると W/S 長押しカウンタが進まなくなる。
        powerHoldTicks = -1;
        brakeHoldTicks = -1;
    }
}
