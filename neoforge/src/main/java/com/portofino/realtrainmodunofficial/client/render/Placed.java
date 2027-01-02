package com.portofino.realtrainmodunofficial.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;

/**
 * 区画の外まで伸びる物の一覧。Minecraft は、まだ見ていない区画とそこにある物を描かない。
 * 伸びてきた線路や架線が消えないように、残りをここで描く (本家は全部描く)
 */
public final class Placed {
    /** 広さのまだ分からない物を 1 回に描く数 */
    private static final int FRESH = 12;
    /** 外れた物を忘れる間隔 */
    private static final int SWEEP = 64;

    private record Item(BlockEntity tile, Drawn drawn) {
        boolean gone() { return tile.isRemoved() || tile.getLevel() != Minecraft.getInstance().level; }
    }

    private static final ArrayList<Item> items = new ArrayList<>();
    private static int pass;

    private Placed() {}

    public static void add(BlockEntity tile, Drawn drawn) { items.add(new Item(tile, drawn)); }

    public static void clear() { items.clear(); }

    /** Minecraft から渡された */
    public static void met(Drawn drawn) { drawn.pass = pass; }

    /** 画面か影を描き始める */
    static void begin() {
        if (MirrorRenderer.rendering()) return;
        if (++pass % SWEEP == 0) items.removeIf(Item::gone);
    }

    /** Minecraft が描き終えた後 */
    static void drawRest() {
        if (items.isEmpty() || MirrorRenderer.rendering() || !RailwayRenderer.meshing()) return;
        var mc = Minecraft.getInstance();
        var camera = mc.gameRenderer.getMainCamera().getPosition();
        float partialTick = mc.getTimer().getGameTimeDeltaPartialTick(false);
        var buffer = mc.renderBuffers().bufferSource();
        var pose = new PoseStack();
        boolean main = Sight.watching();
        int fresh = 0;
        for (int i = 0; i < items.size(); i++) {
            // 後ろの物も順番が回るように
            Item item = items.get((i + pass) % items.size());
            Drawn drawn = item.drawn;
            if (drawn.pass == pass || item.gone()) continue;
            var pos = item.tile.getBlockPos();
            boolean known = drawn.extent.known();
            // 区画に収まる物は、区画が見えてからでいい
            if (known ? Sight.within(drawn, pos) : !main || fresh == FRESH) continue;
            if (!main && !Sight.lit(drawn, pos, camera)) continue;
            pose.pushPose();
            pose.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
            mc.getBlockEntityRenderDispatcher().render(item.tile, partialTick, pose, buffer);
            pose.popPose();
            if (!known && drawn.extent.known()) fresh++;
        }
    }
}
