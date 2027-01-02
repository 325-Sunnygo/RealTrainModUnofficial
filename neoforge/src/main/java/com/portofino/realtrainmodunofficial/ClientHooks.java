package com.portofino.realtrainmodunofficial;

import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.item.TrainItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

/** 共通コードから呼ぶ画面側の処理 */
public final class ClientHooks {
    private static final String CLIENT_HOOKS_CLASS = "com.portofino.realtrainmodunofficial.client.ClientHooksClient";

    private ClientHooks() {
    }

    public static void openStationCoreScreen(BlockPos pos) {
        invokeClient("openStationCoreScreen", new Class<?>[]{BlockPos.class}, pos);
    }

    public static void openCargoModelScreen(int entityId) {
        invokeClient("openCargoModelScreen", new Class<?>[]{int.class}, entityId);
    }

    public static void openCargoItemModelScreen(boolean offHand) {
        invokeClient("openCargoItemModelScreen", new Class<?>[]{boolean.class}, offHand);
    }

    public static void openMovingMachineScreen(BlockPos pos) {
        invokeClient("openMovingMachineScreen", new Class<?>[]{BlockPos.class}, pos);
    }

    public static void openNpcItemModelScreen(boolean offHand) {
        invokeClient("openNpcItemModelScreen", new Class<?>[]{boolean.class}, offHand);
    }

    public static void openSignalConverterScreen(BlockPos pos) {
        invokeClient("openSignalConverterScreen", new Class<?>[]{BlockPos.class}, pos);
    }

    public static void openDecorationEditScreen() {
        invokeClient("openDecorationEditScreen", new Class<?>[]{});
    }

    public static void openPainterSettingsScreen(ItemStack stack, boolean offHand) {
        invokeClient("openPainterSettingsScreen", new Class<?>[]{ItemStack.class, boolean.class}, stack, offHand);
    }

    public static void openMiniatureSettingsScreen(ItemStack stack, boolean offHand) {
        invokeClient("openMiniatureSettingsScreen", new Class<?>[]{ItemStack.class, boolean.class}, stack, offHand);
    }

    public static void openRailSelectScreen(Player player, ItemStack stack) {
        invokeClient("openRailSelectScreen", new Class<?>[]{Player.class, ItemStack.class}, player, stack);
    }

    public static void openTrainSelectScreen(Player player, ItemStack stack, TrainItem.Category category) {
        invokeClient("openTrainSelectScreen", new Class<?>[]{Player.class, ItemStack.class, TrainItem.Category.class}, player, stack, category);
    }

    public static void openTrainSelectScreen(Player player, ItemStack stack) {
        invokeClient("openTrainSelectScreen", new Class<?>[]{Player.class, ItemStack.class}, player, stack);
    }

    public static void openCarSelectScreen(Player player, ItemStack stack) {
        invokeClient("openCarSelectScreen", new Class<?>[]{Player.class, ItemStack.class}, player, stack);
    }

    public static void openPlacedModelSelectScreen(net.minecraft.core.BlockPos pos) {
        invokeClient("openPlacedModelSelectScreen", new Class<?>[]{net.minecraft.core.BlockPos.class}, pos);
    }

    public static void openInstalledObjectSelectScreen(Player player, ItemStack stack, InstalledObjectCategory category) {
        invokeClient("openInstalledObjectSelectScreen", new Class<?>[]{Player.class, ItemStack.class, InstalledObjectCategory.class}, player, stack, category);
    }

    public static void openPaintTool(Player player) {
        invokeClient("openPaintTool", new Class<?>[]{Player.class}, player);
    }

    public static void openEntityModelSelectScreen(Object vehicle) {
        invokeClient("openEntityModelSelectScreen", new Class<?>[]{Object.class}, vehicle);
    }

    public static boolean isLeftControlDown() {
        return FMLEnvironment.dist == Dist.CLIENT
            && com.portofino.realtrainmodunofficial.client.ClientHooksClient.isLeftControlDown();
    }

    public static void openChangeOffsetScreen(Object blockEntity) {
        invokeClient("openChangeOffsetScreen", new Class<?>[]{Object.class}, blockEntity);
    }

    public static void openMarkerItemScreen() {
        invokeClient("openMarkerItemScreen", new Class<?>[]{});
    }

    public static void openRailMarkerScreen(Object marker) {
        invokeClient("openRailMarkerScreen", new Class<?>[]{Object.class}, marker);
    }

    public static void openMachineConfigScreen(BlockPos pos) {
        invokeClient("openMachineConfigScreen", new Class<?>[]{BlockPos.class}, pos);
    }

    /** AppleExtended の設定画面 */
    public static void openAppleScreen(Object blockEntity) {
        invokeClient("openAppleScreen", new Class<?>[]{Object.class}, blockEntity);
    }

    public static void openTrainModelSelectScreen(Object blockEntity) {
        invokeClient("openTrainModelSelectScreen", new Class<?>[]{Object.class}, blockEntity);
    }

    public static void playAttachedTrainSound(Object train, String sound, boolean loop) {
        invokeClient("playAttachedTrainSound", new Class<?>[]{Object.class, String.class, boolean.class}, train, sound, loop);
    }

    public static void openEntityConfigScreen(Object entity) {
        invokeClient("openEntityConfigScreen", new Class<?>[]{Object.class}, entity);
    }

    public static void openSpeakerScreen(BlockPos pos) {
        invokeClient("openSpeakerScreen", new Class<?>[]{BlockPos.class}, pos);
    }

    public static void openSignboardScreen(BlockPos pos) {
        invokeClient("openSignboardScreen", new Class<?>[]{BlockPos.class}, pos);
    }

    public static void openDetectorConfigScreen(BlockPos pos) {
        invokeClient("openDetectorConfigScreen", new Class<?>[]{BlockPos.class}, pos);
    }

    public static void openRailroadSignScreen(BlockPos pos) {
        invokeClient("openRailroadSignScreen", new Class<?>[]{BlockPos.class}, pos);
    }

    public static void toggleCamera() {
        invokeClient("toggleCamera", new Class<?>[]{});
    }

    public static void openCameraScreen() {
        invokeClient("openCameraScreen", new Class<?>[]{});
    }

    public static void showScriptErrorMessage(String message) {
        invokeClient("showScriptErrorMessage", new Class<?>[]{String.class}, message);
    }

    public static void invalidateRailMesh(Level level, int x, int y, int z) {
        invokeClient("invalidateRailMesh",
            new Class<?>[]{Level.class, int.class, int.class, int.class},
            level, x, y, z);
    }

    public static void refreshRailBallast(Level level, int x0, int y0, int z0, int x1, int y1, int z1) {
        invokeClient("refreshRailBallast",
            new Class<?>[]{Level.class, int.class, int.class, int.class, int.class, int.class, int.class},
            level, x0, y0, z0, x1, y1, z1);
    }

    /** もうすぐ描く物 */
    public static void warmModel(Object definition) {
        if (definition != null) invokeClient("warmModel", new Class<?>[]{Object.class}, definition);
    }

    /** 区画の外まで伸びる物が読み込まれた */
    public static void placed(net.minecraft.world.level.block.entity.BlockEntity tile, Object drawn) {
        if (tile.getLevel() != null && tile.getLevel().isClientSide())
            invokeClient("placed", new Class<?>[]{net.minecraft.world.level.block.entity.BlockEntity.class, Object.class}, tile, drawn);
    }

    private static volatile Class<?> hooksClass;
    private static final java.util.Map<String, java.lang.reflect.Method> METHOD_CACHE =
        new java.util.concurrent.ConcurrentHashMap<>();

    private static void invokeClient(String methodName, Class<?>[] parameterTypes, Object... args) {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            return;
        }
        try {
            java.lang.reflect.Method method = resolveClientMethod(methodName, parameterTypes);
            method.invoke(null, args);
        } catch (ReflectiveOperationException e) {
            RealTrainModUnofficial.LOGGER.warn("Client hook {} failed", methodName, e);
        }
    }

    private static java.lang.reflect.Method resolveClientMethod(String methodName, Class<?>[] parameterTypes)
            throws ReflectiveOperationException {
        String key = methodName + "/" + parameterTypes.length;
        java.lang.reflect.Method cached = METHOD_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        Class<?> hooks = hooksClass;
        if (hooks == null) {
            hooks = Class.forName(CLIENT_HOOKS_CLASS);
            hooksClass = hooks;
        }
        java.lang.reflect.Method method = hooks.getMethod(methodName, parameterTypes);
        METHOD_CACHE.put(key, method);
        return method;
    }
}
