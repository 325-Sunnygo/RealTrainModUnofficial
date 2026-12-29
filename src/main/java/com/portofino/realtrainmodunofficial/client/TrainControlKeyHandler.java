package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficialItems;
import com.portofino.realtrainmodunofficial.network.MountTrainPayload;
import com.portofino.realtrainmodunofficial.network.TrainControlPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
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

/** RTMKeyHandlerClient samekey */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID, value = Dist.CLIENT)
public final class TrainControlKeyHandler {
    private static final int HOLD_REPEAT_INITIAL_DELAY_TICKS = 7;
    private static final int HOLD_REPEAT_INTERVAL_TICKS = 2;
    private static boolean doorLeftChordDown;
    private static boolean doorRightChordDown;
    private static boolean shiftWasDown;
    private static int powerHoldTicks = -1;
    private static int brakeHoldTicks = -1;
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
        // : key vehicle GUI ( )
        if (mc.player.getVehicle() instanceof com.portofino.realtrainmodunofficial.entity.CarEntity car
                && TrainControlKeyMappings.matchesInventory(mc, event.getKey(), event.getScanCode())) {
            mc.options.keyInventory.consumeClick();
            mc.setScreen(new com.portofino.realtrainmodunofficial.client.screen.CarControlScreen(car));
            return;
        }
        // Legacy behavior.
        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrainPress
                && !rtmTrainPress.hasSeat(mc.player)) {
            if (mc.options.keyDown.matches(event.getKey(), event.getScanCode())) {
                PacketDistributor.sendToServer(new TrainControlPayload(rtmTrainPress.getId(), "mascon_power", 0));
                rtmPowerHoldTicks = 0;
                return;
            }
            if (mc.options.keyUp.matches(event.getKey(), event.getScanCode())) {
                PacketDistributor.sendToServer(new TrainControlPayload(rtmTrainPress.getId(), "mascon_brake", 0));
                rtmBrakeHoldTicks = 0;
                return;
            }
        }
        // Space + ←/→ (original same ord)
    }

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
        if (com.portofino.realtrainmodunofficial.client.ActionPartsPicker.onRightClick(mc)) {
            event.setCanceled(true);
        }
    }

    /** driving key → driving GUI ( ) */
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

        // 本家 KEY_Fire は警笛と同じキー
        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.parts.EntityArtillery artillery) {
            sendIfPressed(TrainControlKeyMappings.KEY_HORN, artillery.getId(), "fire");
        }

        // jp.ngt original train: W/S
        if (mc.player.getVehicle() instanceof jp.ngt.rtm.entity.train.EntityTrainBase rtmTrain
                && !rtmTrain.hasSeat(mc.player)) {
            tickMasconHold(mc, rtmTrain.getId());
            tickRtmTrainKeys(mc, rtmTrain.getId());
            return;
        }
        rtmPowerHoldTicks = -1;
        rtmBrakeHoldTicks = -1;
        shiftWasDown = false;
        doorLeftChordDown = false;
        doorRightChordDown = false;
        resetHoldState();
    }

    /** RTM: W= direction( ) S= direction( ) */
    private static void tickMasconHold(Minecraft mc, int trainId) {
        boolean wHeld = mc.options.keyUp.isDown();
        boolean sHeld = mc.options.keyDown.isDown();
        if (wHeld && !sHeld) {
            if (brakeHoldTicks < 0) {
                // down rear onKeyInput send
                brakeHoldTicks = 0;
                powerHoldTicks = -1;
            }
            brakeHoldTicks++;
            if (brakeHoldTicks >= HOLD_REPEAT_INITIAL_DELAY_TICKS
                    && (brakeHoldTicks - HOLD_REPEAT_INITIAL_DELAY_TICKS) % HOLD_REPEAT_INTERVAL_TICKS == 0) {
                PacketDistributor.sendToServer(new TrainControlPayload(trainId, "mascon_brake", 0));
            }
        } else if (sHeld && !wHeld) {
            if (powerHoldTicks < 0) {
                powerHoldTicks = 0;
                brakeHoldTicks = -1;
            }
            powerHoldTicks++;
            if (powerHoldTicks >= HOLD_REPEAT_INITIAL_DELAY_TICKS
                    && (powerHoldTicks - HOLD_REPEAT_INITIAL_DELAY_TICKS) % HOLD_REPEAT_INTERVAL_TICKS == 0) {
                PacketDistributor.sendToServer(new TrainControlPayload(trainId, "mascon_power", 0));
            }
        } else {
            powerHoldTicks = -1;
            brakeHoldTicks = -1;
        }
    }

    /** RTMKeyHandlerClient.keyDown (1 key) */
    private static void tickTrainKeys(int trainId) {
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

    private static void sendIfPressed(KeyMapping key, int trainId, String action) {
        if (key.consumeClick()) {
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

    private static boolean shouldSendRepeat(int heldTicks) {
        if (heldTicks < HOLD_REPEAT_INITIAL_DELAY_TICKS) {
            return false;
        }
        return (heldTicks - HOLD_REPEAT_INITIAL_DELAY_TICKS) % HOLD_REPEAT_INTERVAL_TICKS == 0;
    }

    private static void resetHoldState() {
        powerHoldTicks = -1;
        brakeHoldTicks = -1;
    }
}
