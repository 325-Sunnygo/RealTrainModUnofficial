package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.item.TrainItem;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientHooksClient {
    private ClientHooksClient() {
    }

    public static boolean isLeftControlDown() {
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(),
            org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL);
    }

    public static void openPainterSettingsScreen(ItemStack stack, boolean offHand) {
        net.minecraft.client.Minecraft.getInstance().setScreen(
            new com.portofino.realtrainmodunofficial.client.screen.PainterSettingsScreen(
                offHand ? net.minecraft.world.InteractionHand.OFF_HAND
                        : net.minecraft.world.InteractionHand.MAIN_HAND, stack));
    }

    public static void openMiniatureSettingsScreen(ItemStack stack, boolean offHand) {
        net.minecraft.client.Minecraft.getInstance().setScreen(
            new com.portofino.realtrainmodunofficial.client.screen.MiniatureSettingsScreen(
                offHand ? net.minecraft.world.InteractionHand.OFF_HAND
                        : net.minecraft.world.InteractionHand.MAIN_HAND, stack));
    }

    public static void openRailSelectScreen(Player player, ItemStack stack) {
        ClientItemHelper.openRailSelectScreen(player, stack);
    }

    public static void openTrainSelectScreen(Player player, ItemStack stack, TrainItem.Category category) {
        ClientItemHelper.openTrainSelectScreen(player, stack, category);
    }

    /** train model ( guiIdSelectEntityModel) */
    public static void openEntityModelSelectScreen(Object vehicle) {
        ClientItemHelper.openEntityModelSelectScreen(vehicle);
    }

    public static void openTrainSelectScreen(Player player, ItemStack stack) {
        ClientItemHelper.openTrainSelectScreen(player, stack);
    }

    public static void openCarSelectScreen(Player player, ItemStack stack) {
        ClientItemHelper.openCarSelectScreen(player, stack);
    }

    public static void openPlacedModelSelectScreen(net.minecraft.core.BlockPos pos) {
        ClientItemHelper.openPlacedModelSelectScreen(pos);
    }

    public static void openInstalledObjectSelectScreen(Player player, ItemStack stack, InstalledObjectCategory category) {
        ClientItemHelper.openInstalledObjectSelectScreen(player, stack, category);
    }

    /** GuiChangeOffset: right → GUI */
    public static void openChangeOffsetScreen(Object blockEntity) {
        if (blockEntity instanceof InstalledObjectBlockEntity be) {
            Minecraft.getInstance().setScreen(
                new com.portofino.realtrainmodunofficial.client.screen.ChangeOffsetScreen(be));
        }
    }

    /** rail set: right */
    public static void openMarkerOffsetScreen(Object marker) {
        if (marker instanceof jp.ngt.rtm.rail.TileEntityMarker te) {
            Minecraft.getInstance().setScreen(
                new com.portofino.realtrainmodunofficial.client.screen.MarkerOffsetScreen(te));
        }
    }

    public static void openMarkerItemScreen() {
        Minecraft.getInstance().setScreen(new com.portofino.realtrainmodunofficial.client.screen.MarkerItemScreen());
    }

    public static void openRailMarkerScreen(Object marker) {
        if (marker instanceof jp.ngt.rtm.rail.TileEntityMarker te && te.getMarkerRP() != null) {
            Minecraft.getInstance().setScreen(
                new com.portofino.realtrainmodunofficial.client.screen.RailMarkerScreen(te));
        }
    }

    /** customForm (DataMap) DataForm GUI */
    public static void openMachineConfigScreen(BlockPos pos) {
        var mc = Minecraft.getInstance();
        if (mc.level == null
                || !(mc.level.getBlockEntity(pos)
                    instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity be)) {
            return;
        }
        var def = be.getDefinition();
        if (def == null || def.getCustomForm() == null) {
            return;
        }
        mc.setScreen(new com.portofino.realtrainmodunofficial.client.screen.MachineConfigScreen(
            def, formValues(def, be.getResourceState().getDataMap()),
            values -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.portofino.realtrainmodunofficial.network.SetBlockDataMapPayload(pos, values))));
    }

    private static java.util.Map<String, String> formValues(
            com.portofino.realtrainmodunofficial.installedobject.InstalledObjectDefinition def,
            jp.ngt.rtm.modelpack.state.DataMap dataMap) {
        java.util.Map<String, String> values = new java.util.HashMap<>();
        for (var field : def.getCustomForm().fields()) {
            values.put(field.key(), dataMap.getValueText(field.key()));
        }
        return values;
    }

    public static void openAppleScreen(Object blockEntity) {
        jp.apple.appleextended.client.AppleClient.openScreen((net.minecraft.world.level.block.entity.BlockEntity) blockEntity);
    }

    public static void openTrainModelSelectScreen(Object blockEntity) {
        jp.apple.appleextended.client.AppleClient.openTrainModelSelect((net.minecraft.world.level.block.entity.BlockEntity) blockEntity);
    }

    public static void playAttachedTrainSound(Object train, String sound, boolean loop) {
        jp.apple.appleextended.client.AppleClient.playAttached((net.minecraft.world.entity.Entity) train, sound, loop);
    }

    /** レール上の設置物 (エンティティ) の DataForm GUI */
    public static void openEntityConfigScreen(Object target) {
        if (!(target instanceof jp.ngt.rtm.entity.EntityInstalledObject entity)) {
            return;
        }
        var def = com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry.getById(entity.getModelId());
        if (def == null || def.getCustomForm() == null) {
            return;
        }
        Minecraft.getInstance().setScreen(new com.portofino.realtrainmodunofficial.client.screen.MachineConfigScreen(
            def, formValues(def, entity.getResourceState().getDataMap()),
            edited -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.portofino.realtrainmodunofficial.network.SetEntityDataMapPayload(entity.getId(), edited))));
    }

    public static void openSpeakerScreen(BlockPos pos) {
        Minecraft.getInstance().setScreen(
            new com.portofino.realtrainmodunofficial.client.screen.SpeakerScreen(pos));
    }

    public static void openSignboardScreen(BlockPos pos) {
        if (Minecraft.getInstance().level != null
            && Minecraft.getInstance().level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be) {
            Minecraft.getInstance().setScreen(
                new com.portofino.realtrainmodunofficial.client.screen.SignboardScreen(be));
        }
    }

    public static void openDetectorConfigScreen(BlockPos pos) {
        if (Minecraft.getInstance().level != null
            && Minecraft.getInstance().level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be) {
            Minecraft.getInstance().setScreen(
                new com.portofino.realtrainmodunofficial.client.screen.TrainDetectorConfigScreen(be));
        }
    }

    /** : right mode */
    public static void toggleCamera() {
        com.portofino.realtrainmodunofficial.client.camera.RtmCamera.INSTANCE.toggle();
    }

    public static void openCameraScreen() {
        Minecraft.getInstance().setScreen(
            new com.portofino.realtrainmodunofficial.client.screen.CameraScreen());
    }

    /** texturechange ( guiIdSelectTileEntityTexture) */
    public static void openRailroadSignScreen(BlockPos pos) {
        if (Minecraft.getInstance().level != null
            && Minecraft.getInstance().level.getBlockEntity(pos) instanceof InstalledObjectBlockEntity be) {
            ClientItemHelper.openRailroadSignScreen(be);
        }
    }

    public static void openNpcItemModelScreen(boolean offHand) {
        ClientItemHelper.openNpcModelScreen(-1, offHand);
    }

    public static void openCargoModelScreen(int entityId) {
        ClientItemHelper.openCargoModelScreen(entityId, false);
    }

    public static void openCargoItemModelScreen(boolean offHand) {
        ClientItemHelper.openCargoModelScreen(-1, offHand);
    }

    /** block ( guiIdDecoration) */
    public static void openDecorationEditScreen() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player != null) {
            mc.setScreen(new com.portofino.realtrainmodunofficial.client.screen.DecorationEditScreen(mc.player));
        }
    }

    public static void openMovingMachineScreen(BlockPos pos) {
        com.portofino.realtrainmodunofficial.client.screen.MovingMachineScreen.open(pos);
    }

    public static void openSignalConverterScreen(BlockPos pos) {
        com.portofino.realtrainmodunofficial.client.screen.SignalConverterScreen.open(pos);
    }

    public static void openStationCoreScreen(BlockPos pos) {
        com.portofino.realtrainmodunofficial.client.screen.StationCoreScreen.open(pos);
    }

    public static void showScriptErrorMessage(String message) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || message == null || message.isBlank()) {
            return;
        }
        minecraft.player.displayClientMessage(Component.literal("[RTMU Script] " + message), false);
    }

    /** range rail */
    /** rail 1 mesh ( ) */
    public static void invalidateRailMesh(Level level, int x, int y, int z) {
        if (level == null || !level.isClientSide()) {
            return;
        }
        com.portofino.realtrainmodunofficial.client.render.RailScriptRenderers.invalidate(
            new net.minecraft.core.BlockPos(x, y, z));
    }

    public static void refreshRailBallast(Level level, int x0, int y0, int z0, int x1, int y1, int z1) {
        if (level == null || !level.isClientSide()) {
            return;
        }
        int minCX = x0 >> 4, maxCX = x1 >> 4;
        int minCZ = z0 >> 4, maxCZ = z1 >> 4;
        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                // block chunk BlockEntity list ( range 64m)
                for (var be : level.getChunk(cx, cz).getBlockEntities().values()) {
                    if (!(be instanceof jp.ngt.rtm.rail.TileEntityLargeRailBase rail)) {
                        continue;
                    }
                    BlockPos p = rail.getBlockPos();
                    if (p.getX() < x0 || p.getX() > x1 || p.getY() < y0 || p.getY() > y1
                            || p.getZ() < z0 || p.getZ() > z1) {
                        continue;
                    }
                    rail.requestModelDataUpdate();
                }
            }
        }
        Minecraft.getInstance().levelRenderer.setBlocksDirty(x0, y0, z0, x1, y1, z1);
    }
}
