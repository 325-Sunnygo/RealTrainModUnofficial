package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.network.MountTrainPayload;
import com.portofino.realtrainmodunofficial.network.TrainControlPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** 運転キーの処理 */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class TrainControlKeyHandler {
    /** これより長く押すと毎 tick 進む */
    private static final int HOLD_TICKS = 10;
    private static int powerHoldTicks;
    private static int brakeHoldTicks;
    private static int sideHoldTicks;
    /** 押したままのキー */
    private static final java.util.Set<KeyMapping> HELD = new java.util.HashSet<>();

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
        if (mc.player.getVehicle() instanceof com.portofino.realtrainmodunofficial.entity.CarEntity car
                && TrainControlKeyMappings.matchesInventory(mc, event.getKey(), event.getScanCode())) {
            mc.options.keyInventory.consumeClick();
            mc.setScreen(new com.portofino.realtrainmodunofficial.client.screen.CarControlScreen(car));
            return;
        }
        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrainPress
                && !rtmTrainPress.hasSeat(mc.player)) {
            // ジャンプと一緒なら左右でドア
            if (mc.options.keyJump.isDown()) {
                boolean right = mc.options.keyRight.matches(event.getKey(), event.getScanCode());
                if (right || mc.options.keyLeft.matches(event.getKey(), event.getScanCode())) {
                    PacketDistributor.sendToServer(new TrainControlPayload(rtmTrainPress.getId(), "door_key", right ? 1 : 0));
                }
                return;
            }
            if (mc.options.keyDown.matches(event.getKey(), event.getScanCode())) {
                PacketDistributor.sendToServer(new TrainControlPayload(rtmTrainPress.getId(), "mascon_power", 0));
                return;
            }
            if (mc.options.keyUp.matches(event.getKey(), event.getScanCode())) {
                PacketDistributor.sendToServer(new TrainControlPayload(rtmTrainPress.getId(), "mascon_brake", 0));
                return;
            }
        }
    }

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

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            resetHoldState();
            return;
        }

        if (mc.screen != null) {
            resetHoldState();
            return;
        }

        // 飛行機の上げ下げ
        if (mc.player.getVehicle() instanceof com.portofino.realtrainmodunofficial.entity.CarEntity car) {
            boolean up = mc.options.keyJump.isDown();
            if (up || mc.options.keyShift.isDown() && car.disableUnmount()) {
                jp.ngt.rtm.RTMCore.NETWORK_WRAPPER.sendToServer(new jp.ngt.rtm.network.PacketRTMKey(mc.player,
                    up ? jp.ngt.rtm.RTMCore.KEY_JUMP : jp.ngt.rtm.RTMCore.KEY_SNEAK, ""));
            }
        }

        // 警笛と同じキー
        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.parts.EntityArtillery artillery) {
            sendIfPressed(TrainControlKeyMappings.KEY_HORN, artillery.getId(), "fire");
        }

        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrain
                && !rtmTrain.hasSeat(mc.player)) {
            tickMasconHold(mc, rtmTrain.getId());
            tickRtmTrainKeys(mc, rtmTrain.getId());
            return;
        }
        resetHoldState();
    }

    private static void tickMasconHold(Minecraft mc, int trainId) {
        if (mc.options.keyJump.isDown()) {
            return;
        }
        powerHoldTicks = mc.options.keyDown.isDown() ? powerHoldTicks + 1 : 0;
        brakeHoldTicks = mc.options.keyUp.isDown() ? brakeHoldTicks + 1 : 0;
        if (powerHoldTicks > HOLD_TICKS) {
            PacketDistributor.sendToServer(new TrainControlPayload(trainId, "mascon_power", 0));
        } else if (brakeHoldTicks > HOLD_TICKS) {
            PacketDistributor.sendToServer(new TrainControlPayload(trainId, "mascon_brake", 0));
        }
        tickSideNotch(mc, trainId, jp.apple.appleextended.config.AppleConfig.notchRepeatInterval);
    }

    /** AppleExtended の A/D ノッチ */
    private static void tickSideNotch(Minecraft mc, int trainId, int interval) {
        boolean left = mc.options.keyLeft.isDown();
        if (interval <= 0 || left == mc.options.keyRight.isDown()) {
            sideHoldTicks = 0;
        } else if (sideHoldTicks++ % interval == 0) {
            PacketDistributor.sendToServer(new TrainControlPayload(trainId, left ? "mascon_brake" : "mascon_power", 0));
        }
    }

    private static void tickRtmTrainKeys(Minecraft mc, int trainId) {
        if (mc.options.keyShift.isDown()) {
            PacketDistributor.sendToServer(new TrainControlPayload(trainId, "dismount", 0));
            return;
        }
        sendIfPressed(TrainControlKeyMappings.KEY_HORN, trainId, "play_horn");
        sendIfPressed(TrainControlKeyMappings.KEY_CHIME, trainId, "play_selected_announcement");
        sendIfPressed(TrainControlKeyMappings.KEY_ATS, trainId, "ats");
        sendIfPressed(TrainControlKeyMappings.KEY_EB, trainId, "eb");
        sendIfPressed(TrainControlKeyMappings.KEY_CHIME_NEXT, trainId, "next_sound");
        sendIfPressed(TrainControlKeyMappings.KEY_CHIME_PREV, trainId, "prev_sound");
        sendIfPressed(TrainControlKeyMappings.KEY_REVERSER_FORWARD, trainId, "reverser_up");
        sendIfPressed(TrainControlKeyMappings.KEY_REVERSER_BACK, trainId, "reverser_down");
        sendIfPressed(TrainControlKeyMappings.KEY_PANTOGRAPH, trainId, "toggle_pantograph");
        sendIfPressed(TrainControlKeyMappings.KEY_DEST_NEXT, trainId, "next_destination");
        sendIfPressed(TrainControlKeyMappings.KEY_DEST_PREV, trainId, "prev_destination");
    }

    /** 押し続けても 1 回。毎 tick 呼ぶ */
    public static boolean pressed(KeyMapping key) {
        boolean clicked = false;
        while (key.consumeClick()) {
            clicked = true;
        }
        boolean first = clicked && HELD.add(key);
        if (!key.isDown()) {
            HELD.remove(key);
        }
        return first;
    }

    private static void sendIfPressed(KeyMapping key, int trainId, String action) {
        if (pressed(key)) {
            PacketDistributor.sendToServer(new TrainControlPayload(trainId, action, 0));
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

    private static void resetHoldState() {
        powerHoldTicks = 0;
        brakeHoldTicks = 0;
        sideHoldTicks = 0;
    }
}
