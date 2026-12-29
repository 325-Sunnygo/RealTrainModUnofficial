package com.portofino.realtrainmodunofficial.item;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficialComponents;
import com.portofino.realtrainmodunofficial.ClientHooks;
import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.rtm.rail.util.RailMap;
import com.portofino.realtrainmodunofficial.vehicle.VehicleDefinition;
import com.portofino.realtrainmodunofficial.vehicle.VehicleRegistry;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;

public class TrainItem extends Item {
    /** KaizPatchX customIconTexture for rendering */
    @Override
    public void initializeClient(java.util.function.Consumer<
            net.neoforged.neoforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private com.portofino.realtrainmodunofficial.client.renderer.CustomIconItemRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new com.portofino.realtrainmodunofficial.client.renderer.CustomIconItemRenderer();
                }
                return renderer;
            }
        });
    }

    private static final double PLACEMENT_OCCUPANCY_HALF_WIDTH = 0.45D;

    /** ItemTrain (0=DC/1=EC/2=FC/3=TC/127=TEST) */
    public enum Category {
        /** ( 0) */
        DIESEL("DC"),
        /** ( 1) */
        ELECTRIC("EC"),
        /** train ( 2) ★ "CC" (Cargo Car) */
        FREIGHT("CC", "FC"),
        /** ( 3) */
        TANKER("TC"),
        /** forvehicle ( 127) */
        TEST("TEST");

        /** trainType (multiple ) */
        public final String[] codes;

        Category(String... codes) {
            this.codes = codes;
        }

        boolean matches(String type) {
            for (String c : this.codes) {
                if (c.equals(type)) {
                    return true;
                }
            }
            return false;
        }
    }

    private final Category category;

    public TrainItem() {
        this(Category.ELECTRIC);
    }

    public TrainItem(Category category) {
        super(new Properties());
        this.category = category == null ? Category.ELECTRIC : category;
    }

    /** : 0.2seconds = 4 ticks */
    private static final int SPAWN_COOLDOWN_TICKS = 4;

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            boolean canSpawn = findNearestRailSpawn(level, context.getClickedPos(), context.getClickLocation(), player.getYRot()) != null;
            if (canSpawn) {
                // dedicatedserver (itemsync ): front client …
                ItemStack held = context.getItemInHand();
                String sel = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(held);
                if (sel != null && !sel.isBlank()) {
                    String dm = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedDataMap(held);
                    net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new com.portofino.realtrainmodunofficial.network.SelectModelPayload(sel, dm == null ? "" : dm));
                }
            }
            return canSpawn ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        // Comment translated.
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        // (CarItem) same getSelectedModelId
        String itemSel = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedModelId(stack);
        String serverSel = com.portofino.realtrainmodunofficial.vehicle.ServerVehicleSelection.get(player.getUUID());
        String selectedId = (itemSel == null || itemSel.isBlank()) ? serverSel : itemSel;

        // 複数選択 (カンマ区切り: "id1,id2,...") および単一選択の両方に対応 (AE 編成アイテム方式)
        java.util.List<VehicleDefinition> defs = resolveSelectedDefinitions(selectedId);
        if (defs.isEmpty()) {
            if (serverSel != null && !serverSel.isBlank()
                    && resolveSelectedDefinitions(serverSel).isEmpty()) {
                RealTrainModUnofficial.LOGGER.warn(
                    "[RTMU] selected train '{}' not found in registry", serverSel);
            }
            if (!level.isClientSide) {
                player.displayClientMessage(
                    Component.translatable("message.realtrainmodunofficial.train.no_model_selected"), true);
            }
            return InteractionResult.FAIL;
        }
        VehicleDefinition def = defs.get(0);
        // Legacy behavior.
        BlockPos cp = context.getClickedPos();
        RailMap rm0 = jp.ngt.rtm.rail.TileEntityLargeRailBase.getRailMapFromCoordinates(
                level, player, cp.getX(), cp.getY(), cp.getZ());
        if (rm0 == null) {
            player.displayClientMessage(Component.translatable("message.realtrainmodunofficial.train.must_be_on_rail"), true);
            return InteractionResult.FAIL;
        }

        // Legacy behavior.
        int r = 16;
        List<net.minecraft.world.entity.Entity> list = level.getEntities(player,
                new net.minecraft.world.phys.AABB(cp.getX() - r, cp.getY() - 4, cp.getZ() - r,
                        cp.getX() + r + 1, cp.getY() + 8, cp.getZ() + r + 1));
        for (net.minecraft.world.entity.Entity entity : list) {
            if (entity instanceof jp.ngt.rtm.entity.train.EntityTrainBase
                    || entity instanceof jp.ngt.rtm.entity.train.EntityBogie) {
                double distanceSq = entity.distanceToSqr(cp.getX(), cp.getY(), cp.getZ());
                float f0 = jp.ngt.rtm.modelpack.cfg.TrainConfigAdapter.get(def.getId()).trainDistance + 4.0F;
                RailMap rm1 = jp.ngt.rtm.rail.TileEntityLargeRailBase.getRailMapFromCoordinates(
                        level, player, entity.getX(), entity.getY(), entity.getZ());
                if (distanceSq < f0 * f0 && rm0.equals(rm1)) {
                    player.displayClientMessage(Component.translatable("message.realtrainmodunofficial.train.already_exists"), true);
                    return InteractionResult.FAIL;
                }
            }
        }

        String dataMap = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedDataMap(stack);
        String customName = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedCustomName(stack);
        int selectedColor = com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.getSelectedColor(stack);
        placeFormation(level, player, rm0, cp, defs.stream().map(car -> new Car(car, false)).toList(), train -> {
            if (dataMap != null && !dataMap.isBlank()) {
                train.getResourceState().setArg(dataMap, true);
            }
            if (customName != null && !customName.isBlank()) {
                train.getResourceState().setName(customName);
            }
            train.getResourceState().color = selectedColor;
        });

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge.clearSelection(stack);
            com.portofino.realtrainmodunofficial.vehicle.ServerVehicleSelection.set(player.getUUID(), "");
        }

        // RTMU original item …
        player.getCooldowns().addCooldown(this, SPAWN_COOLDOWN_TICKS);
        return InteractionResult.sidedSuccess(false);
    }

    /** 編成の 1 両。reversed は進行方向に対して後ろ向き。 */
    public record Car(VehicleDefinition definition, boolean reversed) {
    }

    /** 押した位置から後ろへ、レールに沿って並べて 1 つの編成にする。 */
    public static void placeFormation(Level level, Player player, RailMap rm0, BlockPos cp, java.util.List<Car> cars,
                                      java.util.function.Consumer<jp.ngt.rtm.entity.train.EntityTrain> setup) {
        int i0 = rm0.getNearlestPoint(128, cp.getX() + 0.5D, cp.getZ() + 0.5D);
        float yw0 = Mth.wrapDegrees(rm0.getRailYaw(128, i0));
        // Legacy behavior.
        float yaw = jp.ngt.rtm.entity.train.EntityBogie.fixBogieYaw(
                Mth.wrapDegrees(-player.getYRot()), yw0);
        float pitch = jp.ngt.rtm.entity.train.EntityBogie.fixBogiePitch(rm0.getRailPitch(128, i0), yw0, yaw);
        double posX = rm0.getRailPos(128, i0)[1];
        double posY = rm0.getRailHeight(128, i0) + jp.ngt.rtm.entity.train.EntityTrainBase.TRAIN_HEIGHT;
        double posZ = rm0.getRailPos(128, i0)[0];

        // AE 編成アイテム方式: 選択された全車両をレールに沿って連続配置し、1つの編成として連結
        double curX = posX;
        double curY = posY;
        double curZ = posZ;
        float curYaw = yaw;
        float curPitch = pitch;
        jp.ngt.rtm.entity.train.EntityTrain prevTrain = null;
        float prevHalfLen = 0.0F;

        for (int idx = 0; idx < cars.size(); idx++) {
            VehicleDefinition carDef = cars.get(idx).definition();
            boolean reversed = cars.get(idx).reversed();
            float curHalfLen = jp.ngt.rtm.modelpack.cfg.TrainConfigAdapter.get(carDef.getId()).trainDistance;
            if (curHalfLen <= 0.1F) {
                curHalfLen = 10.125F;
            }
            if (idx > 0) {
                // 前の車両の後方へ (prevHalfLen + curHalfLen) だけ 1m 刻みでレールを辿って正確にスナップ配置
                double remaining = prevHalfLen + curHalfLen;
                double traceX = curX;
                double traceY = curY;
                double traceZ = curZ;
                float traceYaw = curYaw;
                float tracePitch = curPitch;
                boolean onRail = true;

                while (remaining > 1.0E-3) {
                    double d = Math.min(1.0D, remaining);
                    // RTM の yaw = atan2(dx, dz) → 前方 (+sin, +cos)、後方 (-sin, -cos)
                    double rad = Math.toRadians(traceYaw);
                    double candX = traceX - Math.sin(rad) * d;
                    double candZ = traceZ - Math.cos(rad) * d;
                    RailMap nextRm = jp.ngt.rtm.rail.TileEntityLargeRailBase.getRailMapFromCoordinates(
                            level, player, candX, traceY, candZ);
                    if (nextRm == null) {
                        onRail = false;
                        break;
                    }
                    // 1 点の間隔が数 cm になる細かさで吸着させる (粗いと車間がずれる)
                    int split = Math.max(128, Mth.ceil(nextRm.getLength() * 32.0D));
                    int ni = nextRm.getNearlestPoint(split, candX, candZ);
                    float nyw = Mth.wrapDegrees(nextRm.getRailYaw(split, ni));
                    float nyaw = jp.ngt.rtm.entity.train.EntityBogie.fixBogieYaw(traceYaw, nyw);
                    float npitch = jp.ngt.rtm.entity.train.EntityBogie.fixBogiePitch(nextRm.getRailPitch(split, ni), nyw, nyaw);
                    traceX = nextRm.getRailPos(split, ni)[1];
                    traceY = nextRm.getRailHeight(split, ni) + jp.ngt.rtm.entity.train.EntityTrainBase.TRAIN_HEIGHT;
                    traceZ = nextRm.getRailPos(split, ni)[0];
                    traceYaw = nyaw;
                    tracePitch = npitch;
                    remaining -= d;
                }
                if (!onRail) {
                    break;
                }
                curX = traceX;
                curY = traceY;
                curZ = traceZ;
                curYaw = traceYaw;
                curPitch = tracePitch;
            }

            jp.ngt.rtm.entity.train.EntityTrain train =
                    new jp.ngt.rtm.entity.train.EntityTrain(jp.ngt.rtm.entity.RTMEntities.TRAIN.get(), level);
            train.moveTo(curX, curY, curZ, reversed ? Mth.wrapDegrees(curYaw + 180.0F) : curYaw, reversed ? -curPitch : curPitch);
            setup.accept(train);
            train.setModelName(carDef.getId());
            train.spawnTrain(level);
            train.onModelChanged();

            if (prevTrain != null && prevTrain.getFormation() != null && train.getFormation() != null) {
                // 前の車両の後ろ側と、この車両の前側 (逆向きの車両は前後が入れ替わる)
                prevTrain.getFormation().connectTrain(prevTrain, train, cars.get(idx - 1).reversed() ? 0 : 1,
                    reversed ? 1 : 0, train.getFormation());
            }
            prevTrain = train;
            prevHalfLen = curHalfLen;
        }
    }

    private java.util.List<VehicleDefinition> resolveSelectedDefinitions(String selectedId) {
        java.util.List<VehicleDefinition> result = new java.util.ArrayList<>();
        if (selectedId == null || selectedId.isBlank()) {
            return result;
        }
        String[] parts = selectedId.split(",");
        for (String raw : parts) {
            String id = raw == null ? "" : raw.trim();
            if (id.isEmpty()) continue;
            VehicleDefinition d = VehicleRegistry.getById(id);
            if (d != null && (parts.length > 1 || accepts(d))) {
                result.add(d);
            }
        }
        return result;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            if (!isLookingAtBlock(level, player)) {
                ClientHooks.openTrainSelectScreen(player, player.getItemInHand(hand), category);
            }
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    private static boolean isLookingAtBlock(Level level, Player player) {
        Vec3 start = player.getEyePosition(1.0F);
        Vec3 end = start.add(player.getViewVector(1.0F).scale(player.blockInteractionRange()));
        HitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.BLOCK;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String selectedId = stack.get(RealTrainModUnofficialComponents.SELECTED_MODEL_ID.get());
        if (selectedId != null && !selectedId.isBlank()) {
            String[] parts = selectedId.split(",");
            if (parts.length > 1) {
                VehicleDefinition first = VehicleRegistry.getById(parts[0].trim());
                String firstName = first != null ? first.getDisplayName() : parts[0].trim();
                tooltip.add(Component.literal("編成 (" + parts.length + "両): " + firstName + " ..."));
            } else {
                VehicleDefinition def = VehicleRegistry.getById(selectedId.trim());
                String name = def != null ? def.getDisplayName() : selectedId.trim();
                tooltip.add(Component.translatable("tooltip.realtrainmodunofficial.model.selected", name));
            }
        } else {
            tooltip.add(Component.translatable("tooltip.realtrainmodunofficial.model.none"));
        }
    }

    public Category getCategory() {
        return category;
    }

    public boolean accepts(VehicleDefinition definition) {
        return accepts(category, definition);
    }

    public static boolean accepts(Category category, VehicleDefinition definition) {
        if (definition == null || definition.isCarType()) {
            return false;
        }
        String type = safe(definition.getVehicleType()).toUpperCase(java.util.Locale.ROOT);
        Category c = category == null ? Category.ELECTRIC : category;
        if ("TEST".equals(type)) {
            // forvehicle for item
            return c == Category.TEST;
        }
        if (c == Category.TEST) {
            return false;
        }
        if (c.matches(type)) {
            return true;
        }
        // ★trainType / value
        boolean known = false;
        for (Category k : Category.values()) {
            if (k != Category.TEST && k.matches(type)) {
                known = true;
                break;
            }
        }
        return !known && c == Category.ELECTRIC;
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static RailSpawnData findNearestRailSpawn(Level level, BlockPos clickedPos, Vec3 clickedPoint, float preferredYaw) {
        RailMap clickedRailMap = getRailMapAt(level, clickedPos, clickedPoint);
        if (clickedRailMap != null) {
            return findNearestPointOnMap(clickedRailMap, clickedPoint, preferredYaw);
        }

        RailSpawnData best = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        int radius = 16;
        double cx = clickedPoint.x;
        double cy = clickedPoint.y;
        double cz = clickedPoint.z;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos p = clickedPos.offset(dx, dy, dz);
                    RailMap map = getRailMapAt(level, p, clickedPoint);
                    if (map == null) continue;
                    int max = getSpawnSplit(map);
                    for (int i = 0; i <= max; i++) {
                        double[] pos = map.getRailPos(max, i);
                        double x = pos[1];
                        double y = map.getRailHeight(max, i);
                        double z = pos[0];
                        double d2 = (x - cx) * (x - cx) + (y - cy) * (y - cy) + (z - cz) * (z - cz);
                        if (d2 < bestDistSq) {
                            bestDistSq = d2;
                            best = createSpawnData(map, max, i, preferredYaw);
                        }
                    }
                }
            }
        }
        // distance 2block front 8 block(64) inner rail …
        if (bestDistSq <= 4.0 && best != null) {
            return best;
        }
        // : block( check/ ) rail(ballastWidth=0 …
        return scanNearbyCoresForSpawn(level, clickedPos, clickedPoint, preferredYaw);
    }

    /** position chunk rail (LargeRailCoreBlockEntity)… */
    private static RailSpawnData scanNearbyCoresForSpawn(Level level, BlockPos clickedPos, Vec3 clickedPoint, float preferredYaw) {
        final int chunkRadius = 3; // ±3 チャンク(約 112 ブロック)を走査。コアは疎なので軽量。
        int baseChunkX = clickedPos.getX() >> 4;
        int baseChunkZ = clickedPos.getZ() >> 4;
        RailSpawnData best = null;
        double bestDistSq = 4.0; // 吸着しきい値(約2ブロック)
        java.util.Set<BlockPos> visitedCores = new java.util.HashSet<>();
        for (int cx = baseChunkX - chunkRadius; cx <= baseChunkX + chunkRadius; cx++) {
            for (int cz = baseChunkZ - chunkRadius; cz <= baseChunkZ + chunkRadius; cz++) {
                net.minecraft.world.level.chunk.ChunkAccess chunk = level.getChunk(cx, cz, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false);
                if (!(chunk instanceof net.minecraft.world.level.chunk.LevelChunk levelChunk)) {
                    continue;
                }
                for (net.minecraft.world.level.block.entity.BlockEntity be : levelChunk.getBlockEntities().values()) {
                    RailMap[] coreMaps = null;
                    BlockPos corePos = null;
                    if (be instanceof jp.ngt.rtm.rail.TileEntityLargeRailCore newCore && newCore.isLoaded()) {
                        // Legacy behavior.
                        coreMaps = newCore.getAllRailMaps();
                        corePos = newCore.getBlockPos();
                    }
                    if (coreMaps == null || corePos == null) {
                        continue;
                    }
                    if (!visitedCores.add(corePos)) {
                        continue;
                    }
                    for (RailMap map : coreMaps) {
                        if (map == null) continue;
                        int max = getSpawnSplit(map);
                        for (int i = 0; i <= max; i++) {
                            double[] pos = map.getRailPos(max, i);
                            double dx = pos[1] - clickedPoint.x;
                            double dy = map.getRailHeight(max, i) - clickedPoint.y;
                            double dz = pos[0] - clickedPoint.z;
                            double d2 = dx * dx + dy * dy + dz * dz;
                            if (d2 < bestDistSq) {
                                bestDistSq = d2;
                                best = createSpawnData(map, max, i, preferredYaw);
                            }
                        }
                    }
                }
            }
        }
        return best;
    }

    private static RailMap getRailMapAt(Level level, BlockPos pos, Vec3 targetPoint) {
        // Legacy behavior.
        if (level.getBlockEntity(pos) instanceof jp.ngt.rtm.rail.TileEntityLargeRailBase railBase) {
            jp.ngt.rtm.rail.TileEntityLargeRailCore core = railBase.getRailCore();
            if (core != null && core.isLoaded()) {
                return getNearestRailMapNew(core, targetPoint);
            }
        }
        return null;
    }

    private static RailMap getNearestRailMapNew(jp.ngt.rtm.rail.TileEntityLargeRailCore core, Vec3 targetPoint) {
        RailMap[] maps = core.getAllRailMaps();
        if (maps == null || maps.length == 0) return null;
        if (maps.length == 1) return maps[0];
        RailMap best = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        for (RailMap map : maps) {
            if (map == null) continue;
            int max = getSpawnSplit(map);
            for (int i = 0; i <= max; i++) {
                double[] posData = map.getRailPos(max, i);
                double x = posData[1];
                double y = map.getRailHeight(max, i);
                double z = posData[0];
                double d2 = (x - targetPoint.x) * (x - targetPoint.x) + (y - targetPoint.y) * (y - targetPoint.y) + (z - targetPoint.z) * (z - targetPoint.z);
                if (d2 < bestDistSq) {
                    bestDistSq = d2;
                    best = map;
                }
            }
        }
        return best;
    }

    private static RailSpawnData findNearestPointOnMap(RailMap map, Vec3 clickedPoint, float preferredYaw) {
        if (map == null) return null;
        RailSpawnData best = null;
        double bestDistSq = Double.POSITIVE_INFINITY;
        int max = getSpawnSplit(map);
        double cx = clickedPoint.x;
        double cy = clickedPoint.y;
        double cz = clickedPoint.z;
        for (int i = 0; i <= max; i++) {
            double[] pos = map.getRailPos(max, i);
            double x = pos[1];
            double y = map.getRailHeight(max, i);
            double z = pos[0];
            double d2 = (x - cx) * (x - cx) + (y - cy) * (y - cy) + (z - cz) * (z - cz);
            if (d2 < bestDistSq) {
                bestDistSq = d2;
                best = createSpawnData(map, max, i, preferredYaw);
            }
        }
        return best;
    }

    private static RailSpawnData createSpawnData(RailMap map, int max, int index, float preferredYaw) {
        double[] p = map.getRailPos(max, index);
        double x = p[1];
        double y = map.getRailHeight(max, index);
        double z = p[0];
        float yaw = choosePreferredRailYaw(map.getRailYaw(max, index), preferredYaw);
        return new RailSpawnData(map, max, index, x, y, z, yaw);
    }

    private static float choosePreferredRailYaw(float railYaw, float preferredYaw) {
        float forwardDiff = Math.abs(Mth.wrapDegrees(railYaw - preferredYaw));
        float reverseYaw = Mth.wrapDegrees(railYaw + 180.0F);
        float reverseDiff = Math.abs(Mth.wrapDegrees(reverseYaw - preferredYaw));
        return reverseDiff < forwardDiff ? reverseYaw : railYaw;
    }

    private static int getSpawnSplit(RailMap map) {
        if (map == null) {
            return 64;
        }
        return Math.max(96, RailMap.curveSplitForLength(map.getHorizontalPathLength()) * 6);
    }

    private record RailSpawnData(RailMap map, int split, int index, double x, double y, double z, float yaw) {
    }
}
