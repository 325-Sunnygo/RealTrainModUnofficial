package com.portofino.realtrainmodunofficial.client.render;

import com.portofino.realtrainmodunofficial.client.ShaderCompat;
import com.portofino.realtrainmodunofficial.client.SodiumCompat;
import com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer;
import com.portofino.realtrainmodunofficial.client.render.gpu.Extent;
import com.portofino.realtrainmodunofficial.mixin.LevelRendererAccessor;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** 画面に写る物だけ動かして描く。写らないと言い切れない物は必ず描く */
public final class Sight {
    /** 写らない物も動かす間隔 (tick)。形が変わっていたら気付く */
    private static final int REFRESH = 20;
    private static final double MARGIN = .5;
    /** まだ描いていない物を探す広さ */
    private static final double UNKNOWN = 32;
    /** 調べるセクションの上限 */
    private static final int SECTIONS = 512;
    private static final AABB EVERYWHERE = new AABB(-1e9, -1e9, -1e9, 1e9, 1e9, 1e9);

    private static final LongOpenHashSet sections = new LongOpenHashSet();
    private static Object sodium;
    private static Level level;
    private static Vec3 eye;
    private static long tick;
    private static boolean watching, listed;

    private Sight() {}

    static void begin(Vec3 camera) {
        level = Minecraft.getInstance().level;
        eye = camera;
        watching = level != null && RailwayRenderer.meshing();
        if (!watching) return;
        tick = Scene.tick();
        sodium = SodiumCompat.terrain();
        listed = false;
    }

    static void end() { watching = false; }

    /** 影と鏡は別の所から見ている */
    public static boolean watching() {
        return watching && !MirrorRenderer.rendering() && !ShaderCompat.shadowPass();
    }

    /** x y z: 物の位置。box: まだ描いていない時の範囲 */
    public static boolean visible(Drawn drawn, double x, double y, double z, AABB box) {
        Placed.met(drawn);
        if (!watching()) return true;
        Extent extent = drawn.extent;
        if (!extent.known())
            return sees(box.minX - UNKNOWN, box.minY - UNKNOWN, box.minZ - UNKNOWN, box.maxX + UNKNOWN, box.maxY + UNKNOWN, box.maxZ + UNKNOWN);
        if ((tick + System.identityHashCode(drawn)) % REFRESH == 0) return true;
        double minX = x + extent.minX() - MARGIN, minY = y + extent.minY() - MARGIN, minZ = z + extent.minZ() - MARGIN;
        double maxX = x + extent.maxX() + MARGIN, maxY = y + extent.maxY() + MARGIN, maxZ = z + extent.maxZ() + MARGIN;
        return sees(minX, minY, minZ, maxX, maxY, maxZ) && open(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /** 影と鏡で使う範囲。画面では visible で調べる */
    public static AABB bounds(Drawn drawn, BlockPos pos, AABB box) {
        if (watching()) return EVERYWHERE;
        Extent extent = drawn.extent;
        if (!extent.known()) return box.inflate(UNKNOWN);
        return new AABB(extent.minX(), extent.minY(), extent.minZ(), extent.maxX(), extent.maxY(), extent.maxZ()).inflate(MARGIN).move(pos);
    }

    /** 動く物。always: 測った範囲に足す物 */
    public static boolean visible(Drawn drawn, double x, double y, double z, AABB always, double reach) {
        Extent extent = drawn.extent;
        AABB box = extent.known() ? always.minmax(new AABB(x + extent.minX(), y + extent.minY(), z + extent.minZ(),
            x + extent.maxX(), y + extent.maxY(), z + extent.maxZ()).inflate(reach)) : always.inflate(UNKNOWN);
        return sees(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ)
            && (!extent.known() || open(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
    }

    /** 影を描いている時、光から見えるか */
    static boolean lit(Drawn drawn, BlockPos pos, Vec3 camera) {
        Extent extent = drawn.extent;
        double x = pos.getX() - camera.x, y = pos.getY() - camera.y, z = pos.getZ() - camera.z;
        return RailwayRenderer.sees((float) (x + extent.minX()), (float) (y + extent.minY()), (float) (z + extent.minZ()),
            (float) (x + extent.maxX()), (float) (y + extent.maxY()), (float) (z + extent.maxZ()));
    }

    /** この箱に収まっているか */
    public static boolean within(Drawn drawn, BlockPos pos) {
        Extent extent = drawn.extent;
        if (!extent.known()) return false;
        int x = pos.getX() & 15, y = pos.getY() & 15, z = pos.getZ() & 15;
        return x + extent.minX() >= 0 && y + extent.minY() >= 0 && z + extent.minZ() >= 0
            && x + extent.maxX() <= 16 && y + extent.maxY() <= 16 && z + extent.maxZ() <= 16;
    }

    /** ブロックの中央が見る距離の中か */
    public static boolean near(BlockPos pos, Vec3 camera, int distance) {
        double x = pos.getX() + .5 - camera.x, y = pos.getY() + .5 - camera.y, z = pos.getZ() + .5 - camera.z;
        return x * x + y * y + z * z < (double) distance * distance;
    }

    private static boolean sees(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return RailwayRenderer.sees((float) (minX - eye.x), (float) (minY - eye.y), (float) (minZ - eye.z),
            (float) (maxX - eye.x), (float) (maxY - eye.y), (float) (maxZ - eye.z));
    }

    /** 地形に隠れていないか */
    private static boolean open(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        if (minY < level.getMinBuildHeight() || maxY > level.getMaxBuildHeight()) return true;
        int x0 = SectionPos.posToSectionCoord(minX), y0 = SectionPos.posToSectionCoord(minY), z0 = SectionPos.posToSectionCoord(minZ);
        int x1 = SectionPos.posToSectionCoord(maxX), y1 = SectionPos.posToSectionCoord(maxY), z1 = SectionPos.posToSectionCoord(maxZ);
        if ((long) (x1 - x0 + 1) * (y1 - y0 + 1) * (z1 - z0 + 1) > SECTIONS) return true;
        if (sodium != null) return SodiumCompat.visible(sodium, minX, minY, minZ, maxX, maxY, maxZ);
        if (!listed) list();
        if (sections.isEmpty()) return true;
        for (int sx = x0; sx <= x1; sx++)
            for (int sz = z0; sz <= z1; sz++)
                for (int sy = y0; sy <= y1; sy++)
                    if (sections.contains(SectionPos.asLong(sx, sy, sz))) return true;
        return false;
    }

    private static void list() {
        listed = true;
        sections.clear();
        for (var section : ((LevelRendererAccessor) Minecraft.getInstance().levelRenderer).rtmu$visibleSections())
            sections.add(SectionPos.asLong(section.getOrigin()));
    }
}
