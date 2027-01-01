package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.client.screen.SelectTextureScreen;
import com.portofino.realtrainmodunofficial.client.screen.ModelSelectScreen;
import com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectCategory;
import com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry;
import com.portofino.realtrainmodunofficial.network.SelectModelPayload;
import com.portofino.realtrainmodunofficial.item.TrainItem;
import com.portofino.realtrainmodunofficial.rail.RailRegistry;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Comparator;

/** 選択画面を開く */
@OnlyIn(Dist.CLIENT)
public final class ClientItemHelper {

    private ClientItemHelper() {}

    private static void commitSelection(ItemStack stack, ModelSelectScreen.SelectionResult selection) {
        PacketDistributor.sendToServer(new SelectModelPayload(
            selection.modelId(), selection.dataMapValue(), selection.customName(), selection.color(),selection.autoSplit()));
        prewarmModels(selection.modelId());
    }

    private static final java.util.concurrent.ExecutorService MODEL_PREWARM =
        java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "RTMU-Model-Prewarm");
            t.setDaemon(true);
            return t;
        });

    private static void prewarmModels(String ids) {
        if (ids == null || ids.isBlank()) return;
        for (String part : ids.split(",")) {
            String id = part.trim();
            if (id.isEmpty()) continue;
            MODEL_PREWARM.submit(() -> {
                try {
                    VehicleDefinition def = VehicleRegistry.getById(id);
                    if (def == null) return;
                    com.portofino.realtrainmodunofficial.client.model.ModelShapes.warm(def.getModel());
                } catch (Throwable t) {
                    com.portofino.realtrainmodunofficial.RealTrainModUnofficial.LOGGER.warn(
                        "[RTMU] model prewarm failed: {}", id, t);
                }
            });
        }
    }

    private static ItemStack findHeldSelectableStack() {
        Player p = Minecraft.getInstance().player;
        if (p == null) {
            return ItemStack.EMPTY;
        }
        ItemStack main = p.getMainHandItem();
        if (isSelectable(main)) {
            return main;
        }
        ItemStack off = p.getOffhandItem();
        if (isSelectable(off)) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    private static boolean isSelectable(ItemStack s) {
        return s.getItem() instanceof com.portofino.realtrainmodunofficial.item.ModelSelectableItem;
    }

    public static void openRailSelectScreen(Player player, ItemStack stack) {
        List<ModelSelectScreen.ModelInfo> infos = RailRegistry.getAll().stream()
            .map(ModelSelectScreen.ModelInfo::of)
            .toList();
        Minecraft.getInstance().setScreen(new ModelSelectScreen(
            Component.translatable("screen.realtrainmodunofficial.select_rail"),
            infos,
            selection -> commitSelection(stack, selection),
            LegacyItemStackBridge.getSelectedModelId(stack),
            LegacyItemStackBridge.getSelectedDataMap(stack),
            LegacyItemStackBridge.getSelectedCustomName(stack),
            LegacyItemStackBridge.getSelectedColor(stack)
        ).withRailOptions(jp.ngt.rtm.item.ItemRail.getProperty(stack)==null || jp.ngt.rtm.item.ItemRail.getProperty(stack).autoSplit));
    }

    public static void openEntityModelSelectScreen(Object vehicleObj) {
        if (vehicleObj instanceof jp.ngt.rtm.entity.EntityInstalledObject installed) {
            var definition = com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry
                    .getById(installed.getModelId());
            if (definition == null) {
                return;
            }
            var category = definition.getCategory();
            List<ModelSelectScreen.ModelInfo> installedInfos =
                    com.portofino.realtrainmodunofficial.installedobject.InstalledObjectRegistry
                            .getByCategory(category).stream()
                            .map(ModelSelectScreen.ModelInfo::of)
                            .toList();
            var state = installed.getResourceState();
            Minecraft.getInstance().setScreen(new ModelSelectScreen(
                    Component.translatable(getInstalledObjectTitleKey(category)),
                    installedInfos,
                    selection -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                            new com.portofino.realtrainmodunofficial.network.ChangeEntityModelPayload(
                                    installed.getId(),
                                    selection.modelId(),
                                    selection.dataMapValue() == null ? "" : selection.dataMapValue(),
                                    selection.customName() == null ? "" : selection.customName(),
                                    selection.color())),
                    installed.getModelId(),
                    state == null ? "" : state.getArg(),
                    "",
                    state == null ? 0xFFFFFF : state.color));
            return;
        }
        if (vehicleObj instanceof com.portofino.realtrainmodunofficial.entity.CarEntity car) {
            openVehicleModelScreen(car.getId(), car.getVehicleId(), car.getResourceState());
            return;
        }
        if (vehicleObj instanceof jp.ngt.rtm.entity.vehicle.EntityTrolley trolley) {
            openVehicleModelScreen(trolley.getId(), trolley.getVehicleId(), trolley.getResourceState());
            return;
        }
        if (!(vehicleObj instanceof jp.ngt.rtm.entity.vehicle.EntityVehicleBase<?> vehicle)) {
            return;
        }
        int entityId = vehicle.getId();
        jp.ngt.rtm.modelpack.state.ResourceState state = vehicle.getResourceState();
        String currentArg = state != null ? state.getArg() : "";
        int currentColor = state != null ? state.color : 0xFFFFFF;
        String currentName = "";

        List<ModelSelectScreen.ModelInfo> infos = getVisibleTrainModels();
        Minecraft.getInstance().setScreen(new ModelSelectScreen(
            Component.translatable("screen.realtrainmodunofficial.select_train"),
            infos,
            selection -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.portofino.realtrainmodunofficial.network.ChangeEntityModelPayload(
                    entityId,
                    selection.modelId(),
                    selection.dataMapValue() == null ? "" : selection.dataMapValue(),
                    selection.customName() == null ? "" : selection.customName(),
                    selection.color())),
            vehicle.getModelName(),
            currentArg,
            currentName,
            currentColor
        ));
    }

    /** 同じ種類のモデルだけ */
    private static void openVehicleModelScreen(int entityId, String vehicleId, jp.ngt.rtm.modelpack.state.ResourceState state) {
        int kind = com.portofino.realtrainmodunofficial.item.CarItem.kindOf(VehicleRegistry.getById(vehicleId));
        List<ModelSelectScreen.ModelInfo> infos = VehicleRegistry.getAll().stream()
            .filter(d -> isKind(d, kind))
            .sorted(Comparator.comparing(d -> safe(d.getDisplayName()), String.CASE_INSENSITIVE_ORDER))
            .map(ModelSelectScreen.ModelInfo::of).toList();
        Minecraft.getInstance().setScreen(new ModelSelectScreen(
            Component.translatable("screen.realtrainmodunofficial.select_car"), infos,
            selection -> PacketDistributor.sendToServer(new com.portofino.realtrainmodunofficial.network.ChangeEntityModelPayload(
                entityId, selection.modelId(), selection.dataMapValue() == null ? "" : selection.dataMapValue(),
                selection.customName() == null ? "" : selection.customName(), selection.color())),
            vehicleId, state.getArg(), "", state.color));
    }

    public static void openTrainSelectScreen(Player player, ItemStack stack) {
        openTrainSelectScreen(player, stack, TrainItem.Category.ELECTRIC);
    }

    public static void openTrainSelectScreen(Player player, ItemStack stack, TrainItem.Category category) {
        List<ModelSelectScreen.ModelInfo> infos = getVisibleTrainModels();
        infos = infos.stream()
            .filter(info -> TrainItem.accepts(category, VehicleRegistry.getById(info.id())))
            .toList();
        Minecraft.getInstance().setScreen(new ModelSelectScreen(
            Component.translatable("screen.realtrainmodunofficial.select_train"),
            infos,
            selection -> commitSelection(stack, selection),
            LegacyItemStackBridge.getSelectedModelId(stack),
            LegacyItemStackBridge.getSelectedDataMap(stack),
            LegacyItemStackBridge.getSelectedCustomName(stack),
            LegacyItemStackBridge.getSelectedColor(stack)
        ));
    }

    public static void openTrainSelectScreen() {
        List<ModelSelectScreen.ModelInfo> infos = getVisibleTrainModels();
        Minecraft.getInstance().setScreen(new ModelSelectScreen(
            Component.translatable("screen.realtrainmodunofficial.select_train"),
            infos,
            selection -> commitSelection(findHeldSelectableStack(), selection),
            null,
            ""
        ));
    }

    private static List<ModelSelectScreen.ModelInfo> getVisibleTrainModels() {
        return VehicleRegistry.getAll().stream()
            .filter(d -> d != null && d.getVehicleConfig() == null)
            .sorted(Comparator
                .comparing((VehicleDefinition d) -> safe(d.getVehicleType()), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(d -> safe(d.getDisplayName()), String.CASE_INSENSITIVE_ORDER))
            .map(ModelSelectScreen.ModelInfo::of)
            .toList();
    }

    /** 自動車・船・飛行機の別 */
    private static boolean isKind(VehicleDefinition def, int kind) {
        return def != null && def.getVehicleConfig() != null && com.portofino.realtrainmodunofficial.item.CarItem.kindOf(def) == kind;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    public static void openCarSelectScreen(Player player, ItemStack stack) {
        int kind = jp.ngt.mccompat.LegacyItemForms.damage(stack);
        List<ModelSelectScreen.ModelInfo> infos = VehicleRegistry.getAll().stream()
            .filter(d -> isKind(d, kind))
            .sorted(Comparator.comparing(d -> safe(d.getDisplayName()), String.CASE_INSENSITIVE_ORDER))
            .map(ModelSelectScreen.ModelInfo::of)
            .toList();
        Minecraft.getInstance().setScreen(new ModelSelectScreen(
            Component.translatable("screen.realtrainmodunofficial.select_car"),
            infos,
            selection -> PacketDistributor.sendToServer(new SelectModelPayload(
                selection.modelId(), selection.dataMapValue(), selection.customName(), selection.color())),
            LegacyItemStackBridge.getSelectedModelId(stack),
            LegacyItemStackBridge.getSelectedDataMap(stack),
            LegacyItemStackBridge.getSelectedCustomName(stack),
            LegacyItemStackBridge.getSelectedColor(stack)
        ));
    }

    public static void openInstalledObjectSelectScreen(Player player, ItemStack stack, InstalledObjectCategory category) {
        if (category == InstalledObjectCategory.SIGNBOARD || category == InstalledObjectCategory.RAILROAD_SIGN
                || category == InstalledObjectCategory.FLAG) {
            Minecraft.getInstance().setScreen(new SelectTextureScreen(
                Component.translatable(getInstalledObjectTitleKey(category)), category,
                InstalledObjectRegistry.getByCategory(category),
                id -> PacketDistributor.sendToServer(new SelectModelPayload(id))));
            return;
        }
        List<ModelSelectScreen.ModelInfo> infos = InstalledObjectRegistry.getByCategory(category).stream()
            .map(ModelSelectScreen.ModelInfo::of)
            .toList();
        Minecraft.getInstance().setScreen(new ModelSelectScreen(
            Component.translatable(getInstalledObjectTitleKey(category)),
            infos,
            selection -> PacketDistributor.sendToServer(new SelectModelPayload(
                selection.modelId(), selection.dataMapValue(), selection.customName(), selection.color())),
            LegacyItemStackBridge.getSelectedModelId(stack),
            LegacyItemStackBridge.getSelectedDataMap(stack),
            LegacyItemStackBridge.getSelectedCustomName(stack),
            LegacyItemStackBridge.getSelectedColor(stack)
        ));
    }

    /** 置いてある物のモデルを選び直す */
    public static void openPlacedModelSelectScreen(net.minecraft.core.BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getBlockEntity(pos)
                instanceof com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity be)) {
            return;
        }
        mc.setScreen(new ModelSelectScreen(
            Component.translatable(getInstalledObjectTitleKey(be.getCategory())),
            InstalledObjectRegistry.getByCategory(be.getCategory()).stream().map(ModelSelectScreen.ModelInfo::of).toList(),
            selection -> PacketDistributor.sendToServer(
                new com.portofino.realtrainmodunofficial.network.SetObjectModelPayload(
                    pos, selection.modelId(), selection.dataMapValue(), selection.color() & 0xFFFFFF)),
            be.getDefinitionId(), "", "", be.getWireColor()));
    }

    public static void openRailroadSignScreen(
            com.portofino.realtrainmodunofficial.blockentity.InstalledObjectBlockEntity blockEntity) {
        net.minecraft.core.BlockPos pos = blockEntity.getBlockPos();
        Minecraft.getInstance().setScreen(new SelectTextureScreen(
            Component.translatable(getInstalledObjectTitleKey(blockEntity.getCategory())),
            blockEntity.getCategory(),
            InstalledObjectRegistry.getByCategory(blockEntity.getCategory()),
            id -> PacketDistributor.sendToServer(
                new com.portofino.realtrainmodunofficial.network.SetObjectModelPayload(pos, id))));
    }

    private static String getInstalledObjectTitleKey(InstalledObjectCategory category) {
        return switch (category) {
            case LIGHT -> "screen.realtrainmodunofficial.select_light";
            case SIGNBOARD -> "screen.realtrainmodunofficial.select_signboard";
            case INSULATOR -> "screen.realtrainmodunofficial.select_insulator";
            case PIPE -> "screen.realtrainmodunofficial.select_pipe";
            case OVERHEAD_LINE_POLE -> "screen.realtrainmodunofficial.select_overhead_line_pole";
            case WIRE -> "screen.realtrainmodunofficial.select_wire";
            case SIGNAL -> "screen.realtrainmodunofficial.select_signal";
            case CROSSING -> "screen.realtrainmodunofficial.select_crossing";
            case TICKET_GATE -> "screen.realtrainmodunofficial.select_ticket_gate";
            case SPEAKER -> "screen.realtrainmodunofficial.select_speaker";
            case TRAIN_DETECTOR -> "screen.realtrainmodunofficial.select_train_detector";
            case ATC -> "screen.realtrainmodunofficial.select_atc";
            case TRANSPONDER -> "screen.realtrainmodunofficial.select_transponder";
            case CONNECTOR_INPUT, CONNECTOR_OUTPUT -> "screen.realtrainmodunofficial.select_connector";
            case FLUORESCENT -> "screen.realtrainmodunofficial.select_fluorescent";
            case RAILROAD_SIGN -> "screen.realtrainmodunofficial.select_railroad_sign";
            case BUMPING_POST -> "screen.realtrainmodunofficial.select_bumping_post";
            case POINT -> "screen.realtrainmodunofficial.select_point_machine";
            case TICKET_VENDOR -> "screen.realtrainmodunofficial.select_ticket_vendor";
            case PLANT -> "screen.realtrainmodunofficial.select_plant";
            case STAIR -> "screen.realtrainmodunofficial.select_stair";
            case SCAFFOLD -> "screen.realtrainmodunofficial.select_scaffold";
            case FLAG -> "screen.realtrainmodunofficial.select_flag";
            case MECHANISM -> "screen.realtrainmodunofficial.select_mechanism";
        };
    }
    public static void openCargoModelScreen(int entityId, boolean offHand) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        com.portofino.realtrainmodunofficial.cargo.CargoDefinition.Kind kind;
        String current = "";
        if (entityId >= 0) {
            if (!(mc.level != null
                    && mc.level.getEntity(entityId) instanceof jp.ngt.rtm.entity.train.parts.EntityCargoWithModel cargo)) {
                return;
            }
            kind = cargo instanceof jp.ngt.rtm.entity.train.parts.EntityArtillery
                ? com.portofino.realtrainmodunofficial.cargo.CargoDefinition.Kind.FIREARM
                : com.portofino.realtrainmodunofficial.cargo.CargoDefinition.Kind.CONTAINER;
            current = cargo.getModelId();
        } else {
            net.minecraft.world.item.ItemStack stack = mc.player.getItemInHand(
                offHand ? net.minecraft.world.InteractionHand.OFF_HAND : net.minecraft.world.InteractionHand.MAIN_HAND);
            if (!(stack.getItem() instanceof jp.ngt.rtm.item.ItemCargo)) {
                return;
            }
            kind = jp.ngt.rtm.item.ItemCargo.kindOf(jp.ngt.rtm.item.ItemCargo.getVariant(stack));
            current = jp.ngt.rtm.item.ItemCargo.getModelId(stack);
        }

        List<ModelSelectScreen.ModelInfo> infos = new java.util.ArrayList<>();
        for (var def : com.portofino.realtrainmodunofficial.cargo.CargoRegistry.getByKind(kind)) {
            infos.add(ModelSelectScreen.ModelInfo.of(def));
        }
        final int id = entityId;
        final boolean off = offHand;
        Minecraft.getInstance().setScreen(new ModelSelectScreen(
            Component.translatable(kind == com.portofino.realtrainmodunofficial.cargo.CargoDefinition.Kind.FIREARM
                ? "screen.realtrainmodunofficial.select_firearm"
                : "screen.realtrainmodunofficial.select_container"),
            infos,
            selection -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.portofino.realtrainmodunofficial.network.CargoModelPayload(id, off, selection.modelId())),
            current, ""));
    }
    public static void openNpcModelScreen(int entityId, boolean offHand) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        String current = "";
        if (entityId >= 0) {
            if (!(mc.level != null && mc.level.getEntity(entityId) instanceof jp.ngt.rtm.entity.npc.EntityNPC npc)) {
                return;
            }
            current = npc.getModelId();
        } else {
            net.minecraft.world.item.ItemStack stack = mc.player.getItemInHand(
                offHand ? net.minecraft.world.InteractionHand.OFF_HAND : net.minecraft.world.InteractionHand.MAIN_HAND);
            if (!(stack.getItem() instanceof com.portofino.realtrainmodunofficial.item.NpcItem)) {
                return;
            }
            current = com.portofino.realtrainmodunofficial.item.NpcItem.getModelId(stack);
        }
        List<ModelSelectScreen.ModelInfo> infos = new java.util.ArrayList<>();
        for (var def : com.portofino.realtrainmodunofficial.npc.NpcRegistry.getAll()) {
            infos.add(ModelSelectScreen.ModelInfo.of(def));
        }
        final int id = entityId;
        final boolean off = offHand;
        Minecraft.getInstance().setScreen(new ModelSelectScreen(
            Component.translatable("screen.realtrainmodunofficial.select_npc"),
            infos,
            selection -> net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.portofino.realtrainmodunofficial.network.CargoModelPayload(id, off, selection.modelId())),
            current, ""));
    }
}
