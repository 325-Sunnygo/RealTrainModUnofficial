package com.portofino.realtrainmodunofficial.client.render;

import com.logisticscraft.occlusionculling.DataProvider;
import com.logisticscraft.occlusionculling.OcclusionCullingInstance;
import com.logisticscraft.occlusionculling.util.Vec3d;
import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** 壁に隠れた車両を別スレッドで調べる */
public final class VehicleVisibility {
    private static final int REACH = 128;
    private static final int MAX_REQUESTS = 96;
    private static final int MAX_AGE = 3;
    private record Request(int id, AABB bounds, Vec3 eye) {}
    private record Results(ClientLevel level, int frame, Map<Integer, Request> hidden) {}
    private static final Map<Integer, Request> requests = new HashMap<>();
    private static final Worker worker = new Worker();
    private static CompletableFuture<Results> pending;
    private static Results latest;
    private static int frame;

    private VehicleVisibility() {}

    public static void clear() {
        requests.clear();
        latest = null;
        pending = null;
    }

    static void beginFrame() {
        frame++;
        requests.clear();
        if (pending != null && pending.isDone()) {
            latest = pending.isCompletedExceptionally() ? null : pending.getNow(null);
            pending = null;
        }
        if (latest != null && (latest.level != Minecraft.getInstance().level || frame - latest.frame > MAX_AGE))
            latest = null;
    }

    public static boolean visible(Entity entity, AABB bounds, double x, double y, double z) {
        if (ShaderCompat.shadowPass() || MirrorRenderer.rendering()) return true;
        var mc = Minecraft.getInstance();
        if (mc.level == null || entity.level() != mc.level || mc.player == null) return true;
        var ridden = mc.player.getVehicle();
        if (entity == ridden) return true;
        var eye = new Vec3(x, y, z);
        double distance = bounds.distanceToSqr(eye);
        if (distance < 64 || distance > REACH * REACH || bounds.getSize() > 48) return true;
        int id = entity.getId();
        if (requests.size() < MAX_REQUESTS) requests.putIfAbsent(id, new Request(id, bounds, eye));
        if (latest == null) return true;
        Request previous = latest.hidden.get(id);
        if (previous == null || previous.eye.distanceToSqr(eye) > .0625) return true;
        AABB expanded = previous.bounds.inflate(.5);
        return bounds.minX < expanded.minX || bounds.minY < expanded.minY || bounds.minZ < expanded.minZ
            || bounds.maxX > expanded.maxX || bounds.maxY > expanded.maxY || bounds.maxZ > expanded.maxZ;
    }

    static void schedule() {
        if (pending != null || requests.isEmpty() || MirrorRenderer.rendering() || ShaderCompat.shadowPass()) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        var batch = List.copyOf(requests.values());
        int submitted = frame;
        pending = CompletableFuture.supplyAsync(() -> worker.check(level, submitted, batch),
            net.minecraft.Util.backgroundExecutor());
    }

    private static final class Worker implements DataProvider {
        private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        private OcclusionCullingInstance culling;
        private ClientLevel level;
        private LevelChunk chunk;

        synchronized Results check(ClientLevel level, int submitted, List<Request> batch) {
            if (culling == null) culling = new OcclusionCullingInstance(REACH, this);
            culling.resetCache();
            this.level = level;
            var hidden = new HashMap<Integer, Request>();
            try {
                for (Request request : batch) {
                    AABB box = request.bounds;
                    Vec3 eye = request.eye;
                    boolean visible = culling.isAABBVisible(new Vec3d(box.minX, box.minY, box.minZ),
                        new Vec3d(box.maxX, box.maxY, box.maxZ), new Vec3d(eye.x, eye.y, eye.z));
                    if (!visible) hidden.put(request.id, request);
                }
                return new Results(level, submitted, hidden);
            } finally {
                chunk = null;
                this.level = null;
            }
        }

        @Override public boolean prepareChunk(int x, int z) {
            if (chunk == null || chunk.getPos().x != x || chunk.getPos().z != z)
                chunk = level.getChunkSource().getChunk(x, z, ChunkStatus.FULL, false);
            return chunk != null;
        }

        @Override public boolean isOpaqueFullCube(int x, int y, int z) {
            pos.set(x, y, z);
            return chunk.getBlockState(pos).isSolidRender(level, pos);
        }
    }
}
