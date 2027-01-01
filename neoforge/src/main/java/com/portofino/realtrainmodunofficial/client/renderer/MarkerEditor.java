package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.platform.InputConstants;
import com.portofino.realtrainmodunofficial.network.MarkerAnchorPayload;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.rtm.rail.TileEntityLargeRailBase;
import jp.ngt.rtm.rail.TileEntityLargeRailCore;
import jp.ngt.rtm.rail.TileEntityMarker;
import jp.ngt.rtm.rail.util.MarkerState;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.rail.util.RailPosition;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** マーカーの線を動かす */
final class MarkerEditor {
    private static final double FIT_RANGE_SQ = 4.0D;
    private static final float CANT_LIMIT = 80.0F;

    /** 1.7.10 式。番号キーで選ぶ */
    public enum Anchor {
        NONE("None", 0x000000),
        HORIZONTIAL("Horizontial", 0x00FF20),
        VERTICAL("Vertical", 0xFF8800),
        CANT("Cant", 0xFF00FF);

        static final Anchor[] VALUES = values();
        final String label;
        public final int color;
        /** LWJGL 2 の番号 */
        public final int key = this.ordinal() == 0 ? 11 : this.ordinal() + 1;

        Anchor(String name, int color) {
            this.label = "key=" + this.ordinal() + " " + name;
            this.color = color;
        }

        static Anchor of(TileEntityMarker marker) {
            return marker.editMode < VALUES.length ? VALUES[marker.editMode] : NONE;
        }

        /** 選んでいない線は暗く */
        public int getColor(Anchor selected) {
            return selected == this || selected == NONE ? this.color : this.color >> 1 & 0x7F7F7F;
        }
    }

    /** 1.12.2 式。右クリックでつかむ */
    public enum Handle {
        NONE(0x000000),
        HORIZONTIAL(0x00FF20),
        VERTICAL(0xFF8800),
        CANT_EDGE(0xFF00FF),
        CANT_CENTER(0xFF00FF),
        HEIGHT(0xFF1000),
        CONST_LIMIT_HP(0x1060FF),
        CONST_LIMIT_HN(0x1060FF),
        CONST_LIMIT_WP(0x1060FF),
        CONST_LIMIT_WN(0x1060FF);

        private static final Handle[] VALUES = values();
        public final int color;

        Handle(int color) {
            this.color = color;
        }

        public int getColor() {
            return this.color;
        }

        static Handle of(TileEntityMarker marker) {
            return VALUES[marker.editMode];
        }
    }

    /** 1 本の線。to の側に点が付く */
    record Line(Handle handle, Vec3 from, Vec3 to) {
    }

    /** 端から見ている所まで */
    private record Aim(double dx, double dy, double dz, boolean opposite) {
        float yaw() {
            return (float) Math.toDegrees(Math.atan2(this.dx, this.dz));
        }

        float pitch() {
            return (float) Math.toDegrees(Math.atan2(this.dy, NGTMath.firstSqrt(this.dx * this.dx + this.dz * this.dz)));
        }

        float length() {
            return (float) Math.sqrt(this.dx * this.dx + this.dz * this.dz);
        }
    }

    /** 押したままの右クリック */
    private static boolean clicking;

    private MarkerEditor() {
    }

    /** 右クリックの押し始めだけ true */
    static boolean clicked() {
        var mouse = Minecraft.getInstance().mouseHandler;
        if (!mouse.isMouseGrabbed()) {
            return false;
        }
        boolean first = mouse.isRightPressed() && !clicking;
        clicking = mouse.isRightPressed();
        return first;
    }

    /** レンチでつかんだ端を動かす */
    static void follow(TileEntityMarker marker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.mouseHandler.isMouseGrabbed()) {
            for (Anchor anchor : Anchor.VALUES) {
                if (InputConstants.isKeyDown(mc.getWindow().getWindow(), GLFW.GLFW_KEY_0 + anchor.ordinal())) {
                    marker.editMode = anchor.ordinal();
                    break;
                }
            }
        }

        Anchor anchor = Anchor.of(marker);
        if (anchor == Anchor.NONE || !marker.followMouseMoving || mc.player == null || !mc.player.equals(marker.followingPlayer)) {
            return;
        }
        Aim aim = aim(marker, 1.0D);
        if (aim == null) {
            return;
        }
        RailPosition rp = marker.getMarkerRP();
        RailPosition neighbor = marker.fitNeighbor ? neighborRail(marker) : null;
        switch (anchor) {
            case HORIZONTIAL -> turnHorizontal(rp, aim, neighbor);
            case VERTICAL -> turnVertical(rp, aim, neighbor);
            default -> {
                rp.cantEdge = neighbor != null ? -neighbor.cantEdge : Mth.wrapDegrees(aim.yaw() - rp.anchorYaw);
                RailMap[] maps = marker.getRailMaps();
                if (maps != null) {
                    RailPosition start = maps[0].getStartRP();
                    RailPosition end = maps[0].getEndRP();
                    start.cantCenter = end.cantCenter = (start.cantEdge + end.cantEdge) * 0.5F;
                }
            }
        }
        marker.getCoreMarker().updateRailMap();
    }

    /** つかんだ線を動かす。光らせる線を返す */
    static Handle drag(TileEntityMarker marker, List<Line> lines) {
        Handle handle = Handle.of(marker);
        var player = Minecraft.getInstance().player;
        if (handle == Handle.NONE) {
            handle = pick(lines);
            if (handle != Handle.NONE && clicked()) {
                marker.editMode = handle.ordinal();
                marker.startPlayerPitch = player.getXRot();
                marker.startPlayerYaw = player.getYHeadRot();
                marker.startMarkerHeight = marker.getMarkerRP().height;
            }
            return handle;
        }
        if (clicked()) {
            marker.editMode = 0;
            MarkerAnchorPayload.send(marker.getCoreMarker());
            return handle;
        }
        if (marker.getRailMaps() != null && move(marker, handle,
                player.getXRot() - marker.startPlayerPitch, player.getYHeadRot() - marker.startPlayerYaw)) {
            marker.onChangeRailShape();
        }
        return handle;
    }

    private static boolean move(TileEntityMarker marker, Handle handle, float pitch, float yaw) {
        if (!marker.getState(handle.ordinal() < Handle.CONST_LIMIT_HP.ordinal() ? MarkerState.LINE1 : MarkerState.LINE2)) {
            return false;
        }
        RailPosition rp = marker.getMarkerRP();
        RailPosition start = marker.getRailMaps()[0].getStartRP();
        RailPosition end = marker.getRailMaps()[0].getEndRP();
        RailPosition neighbor = marker.getState(MarkerState.FIT_NEIGHBOR) ? neighborRail(marker) : null;
        switch (handle) {
            case HEIGHT -> {
                int height = Mth.clamp(marker.startMarkerHeight + (int) -pitch, 0, 15);
                if (height == rp.height) {
                    return false;
                }
                rp.setHeight((byte) height);
            }
            case CANT_EDGE -> {
                rp.cantEdge = neighbor != null ? -neighbor.cantEdge : Mth.clamp(pitch, -CANT_LIMIT, CANT_LIMIT);
                setCantCenter(rp, start, end, (start.cantEdge - end.cantEdge) * 0.5F);
            }
            case CANT_CENTER -> setCantCenter(rp, start, end, Mth.clamp(pitch, -CANT_LIMIT, CANT_LIMIT));
            case CONST_LIMIT_HP -> start.constLimitHP = end.constLimitHP = Math.max(3.0F - pitch / 10.0F, 1.9F);
            case CONST_LIMIT_HN -> start.constLimitHN = end.constLimitHN = Math.min(-pitch / 10.0F, 0.0F);
            case CONST_LIMIT_WP -> start.constLimitWP = end.constLimitWP = Math.max(1.5F - yaw / 10.0F, 0.49F);
            case CONST_LIMIT_WN -> start.constLimitWN = end.constLimitWN = Math.min(-1.5F - yaw / 10.0F, -0.49F);
            default -> {
                Aim aim = aim(marker, marker.getState(MarkerState.ANCHOR21) ? 2.0D / 3.0D : 1.0D);
                if (aim == null) {
                    return false;
                }
                if (handle == Handle.HORIZONTIAL) {
                    turnHorizontal(rp, aim, neighbor);
                } else {
                    turnVertical(rp, aim, neighbor);
                }
            }
        }
        return true;
    }

    private static void setCantCenter(RailPosition rp, RailPosition start, RailPosition end, float cant) {
        start.cantCenter = end.cantCenter = rp.cantCenter == start.cantCenter ? cant : -cant;
    }

    private static void turnHorizontal(RailPosition rp, Aim aim, RailPosition neighbor) {
        rp.anchorYaw = neighbor != null ? Mth.wrapDegrees(neighbor.anchorYaw + 180.0F) : aim.yaw();
        rp.anchorLengthHorizontal = aim.length();
    }

    private static void turnVertical(RailPosition rp, Aim aim, RailPosition neighbor) {
        rp.anchorPitch = neighbor != null ? -neighbor.anchorPitch
                : aim.opposite() ? aim.pitch() : Mth.wrapDegrees(aim.yaw() - rp.anchorYaw);
        rp.anchorLengthVertical = aim.length();
    }

    /** 相手の端が近ければそこに合わせる */
    private static Aim aim(TileEntityMarker marker, double scale) {
        HitResult hit = Minecraft.getInstance().player.pick(128.0D, 1.0F, true);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        Vec3 point = hit.getLocation();
        RailPosition opposite = oppositeRail(marker);
        boolean fit = opposite != null
                && NGTMath.getDistanceSq(point.x, point.z, opposite.posX, opposite.posZ) <= FIT_RANGE_SQ;
        if (fit) {
            point = new Vec3(opposite.posX, opposite.posY, opposite.posZ);
        }
        RailPosition rp = marker.getMarkerRP();
        Aim aim = new Aim((point.x - rp.posX) * scale, (point.y - rp.posY) * scale, (point.z - rp.posZ) * scale, fit);
        return aim.dx() == 0.0D || aim.dz() == 0.0D ? null : aim;
    }

    private static RailPosition oppositeRail(TileEntityMarker marker) {
        if (marker.getRailMaps() == null) {
            return null;
        }
        RailPosition rp = marker.getMarkerRP();
        for (RailMap map : marker.getRailMaps()) {
            if (map.getStartRP().equals(rp)) {
                return map.getEndRP();
            } else if (map.getEndRP().equals(rp)) {
                return map.getStartRP();
            }
        }
        return null;
    }

    /** 隣のレールの端 */
    private static RailPosition neighborRail(TileEntityMarker marker) {
        RailPosition rp = marker.getMarkerRP();
        int[] pos = rp.getNeighborPos();
        TileEntityLargeRailCore core = marker.getLevel().getBlockEntity(new BlockPos(pos[0], pos[1], pos[2]))
                instanceof TileEntityLargeRailBase rail ? rail.getRailCore() : null;
        if (core == null || core.getAllRailMaps() == null) {
            return null;
        }
        RailPosition nearest = null;
        double best = Double.MAX_VALUE;
        for (RailMap map : core.getAllRailMaps()) {
            for (RailPosition end : new RailPosition[]{map.getStartRP(), map.getEndRP()}) {
                double distance = NGTMath.getDistanceSq(rp.posX, rp.posZ, end.posX, end.posZ);
                if (distance < best) {
                    best = distance;
                    nearest = end;
                }
            }
        }
        return nearest;
    }

    /** 画面中央に掛かる最初の線 */
    private static Handle pick(List<Line> lines) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 look = new Vec3(camera.getLookVector());
        double range = viewHeight() * 0.01D;
        for (Line line : lines) {
            if (aimError(camera.getPosition(), look, line.from(), line.to()) <= range) {
                return line.handle();
            }
        }
        return Handle.NONE;
    }

    /** 距離 1 の所での画面の高さ */
    static double viewHeight() {
        return Math.tan(Math.toRadians(Minecraft.getInstance().options.fov().get()) * 0.5D) * 2.0D;
    }

    /** 視線と線のずれ (距離 1 あたり) */
    private static double aimError(Vec3 eye, Vec3 look, Vec3 from, Vec3 to) {
        Vec3 line = to.subtract(from);
        Vec3 offset = eye.subtract(from);
        double along = look.dot(line);
        double t = (line.dot(offset) - along * look.dot(offset)) / Math.max(line.lengthSqr() - along * along, 1.0E-9D);
        Vec3 near = from.add(line.scale(Mth.clamp(t, 0.0D, 1.0D))).subtract(eye);
        double depth = near.dot(look);
        return depth <= 0.0D ? Double.MAX_VALUE : near.subtract(look.scale(depth)).length() / depth;
    }
}
