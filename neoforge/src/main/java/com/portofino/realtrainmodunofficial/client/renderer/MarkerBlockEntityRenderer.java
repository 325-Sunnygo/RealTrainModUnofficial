package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import com.portofino.realtrainmodunofficial.client.renderer.MarkerEditor.Anchor;
import com.portofino.realtrainmodunofficial.client.renderer.MarkerEditor.Handle;
import com.portofino.realtrainmodunofficial.client.renderer.MarkerEditor.Line;
import jp.ngt.rtm.RTMConfig;
import jp.ngt.rtm.rail.BlockMarker;
import jp.ngt.rtm.rail.TileEntityMarker;
import jp.ngt.rtm.rail.util.MarkerState;
import jp.ngt.rtm.rail.util.RailMap;
import jp.ngt.rtm.rail.util.RailPosition;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/** レールマーカー */
public class MarkerBlockEntityRenderer implements BlockEntityRenderer<TileEntityMarker> {
    private static final int LINE_COLOR = 0x004000;
    private static final int LENGTH_COLOR = 0x00EE00;

    private final Font font;

    public MarkerBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.font = ctx.getFont();
    }

    @Override
    public void render(TileEntityMarker marker, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        if (!(marker.getBlockState().getBlock() instanceof BlockMarker block) || marker.getMarkerRP() == null) {
            return;
        }
        if (RTMConfig.use1122Marker) {
            this.renderPanelStyle(marker, block, pose, buffer);
        } else if (marker.displayDistance) {
            this.renderWrenchStyle(marker, block, pose, buffer);
        }
    }

    /** 1.7.10 式。レンチで切り替える */
    private void renderWrenchStyle(TileEntityMarker marker, BlockMarker block, PoseStack pose, MultiBufferSource buffer) {
        if (marker.getDisplayMode() == 1) {
            this.renderGrid(marker, pose, buffer);
        }
        if (marker.getDisplayMode() == 2) {
            this.renderLine(marker, pose, buffer);
            if (marker.getCoreMarker() != null) {
                MarkerEditor.follow(marker);
                this.renderAnchor(marker, pose, buffer);
            }
        }
        this.renderDistanceMark(marker, block, pose, buffer);
    }

    /** 1.12.2 式。板のボタンで切り替える */
    private void renderPanelStyle(TileEntityMarker marker, BlockMarker block, PoseStack pose, MultiBufferSource buffer) {
        if (block.markerType == 0 || block.markerType == 1) {
            MarkerPanel.render(marker, pose, buffer, this.font);
        }
        if (marker.getState(MarkerState.GRID)) {
            this.renderGrid(marker, pose, buffer);
        }
        if (marker.getState(MarkerState.LINE1)) {
            this.renderLine(marker, pose, buffer);
        }
        if ((marker.getState(MarkerState.LINE1) || marker.getState(MarkerState.LINE2)) && marker.getCoreMarker() != null) {
            this.renderHandles(marker, pose, buffer);
        }
        if (marker.getState(MarkerState.DISTANCE)) {
            this.renderDistanceMark(marker, block, pose, buffer);
        }
    }

    private void renderAnchor(TileEntityMarker marker, PoseStack pose, MultiBufferSource buffer) {
        RailPosition rp = marker.getMarkerRP();
        BlockPos origin = marker.getBlockPos();
        Anchor selected = Anchor.of(marker);
        pose.pushPose();
        pose.translate(rp.posX - origin.getX(), rp.posY - origin.getY(), rp.posZ - origin.getZ());

        VertexConsumer lines = lines(buffer, thin());
        pose.pushPose();
        pose.mulPose(new Quaternionf().rotationY(rp.anchorYaw * Mth.DEG_TO_RAD));
        line(lines, pose, 0, 0, 0, 0, 0, rp.anchorLengthHorizontal, Anchor.HORIZONTIAL.getColor(selected));
        pose.pushPose();
        pose.mulPose(new Quaternionf().rotationX(-rp.anchorPitch * Mth.DEG_TO_RAD));
        line(lines, pose, 0, 0, 0, 0, 0, rp.anchorLengthVertical, Anchor.VERTICAL.getColor(selected));
        pose.popPose();
        pose.mulPose(new Quaternionf().rotationZ(rp.cantEdge * Mth.DEG_TO_RAD));
        line(lines, pose, 1, 0, 0, -1, 0, 0, Anchor.CANT.getColor(selected));
        pose.popPose();

        this.faceCamera(pose, 0.03F);
        for (Anchor anchor : Anchor.VALUES) {
            this.text(anchor.label, 0, -10 * (anchor.ordinal() + 1), anchor.getColor(selected), pose, buffer);
        }
        pose.popPose();
    }

    private void renderHandles(TileEntityMarker marker, PoseStack pose, MultiBufferSource buffer) {
        RailPosition rp = marker.getMarkerRP();
        Vec3 origin = Vec3.atLowerCornerOf(marker.getBlockPos());
        List<Line> handles = handles(marker);
        Handle active = MarkerEditor.drag(marker, handles);
        VertexConsumer lines = lines(buffer, Minecraft.getInstance().getWindow().getHeight() * 0.01F);
        for (Line handle : handles) {
            line(lines, pose, handle.from().subtract(origin), handle.to().subtract(origin), color(handle, active));
        }
        VertexConsumer points = RailwayRenderer.colors(buffer, RenderType.debugQuads(), false);
        for (Line handle : handles) {
            point(points, pose, handle.to(), origin, color(handle, active));
        }

        if (marker.getState(MarkerState.LINE1)) {
            pose.pushPose();
            pose.translate(rp.posX - origin.x, rp.posY - origin.y, rp.posZ - origin.z);
            this.faceCamera(pose, 0.04F);
            this.text(String.valueOf(rp.height), 3, -34, Handle.HEIGHT.color, pose, buffer);
            this.text(String.valueOf(rp.anchorYaw), 3, -28, Handle.HORIZONTIAL.color, pose, buffer);
            this.text(String.valueOf(rp.anchorPitch), 3, -22, Handle.VERTICAL.color, pose, buffer);
            this.text(String.valueOf(rp.cantEdge), 3, -16, Handle.CANT_EDGE.color, pose, buffer);
            this.text(String.valueOf(rp.cantCenter), 3, -10, Handle.CANT_CENTER.color, pose, buffer);
            pose.popPose();
        }
    }

    /** つかめる線。先の物ほど優先 */
    private static List<Line> handles(TileEntityMarker marker) {
        List<Line> list = new ArrayList<>();
        RailPosition rp = marker.getMarkerRP();
        Vec3 base = new Vec3(rp.posX, rp.posY, rp.posZ);
        Vec3 side = direction(rp.anchorYaw + 90.0F, 0.0F);
        if (marker.getState(MarkerState.LINE2) && marker.isCoreMarker()) {
            Vec3 left = base.add(side.scale(rp.constLimitWP));
            Vec3 right = base.add(side.scale(rp.constLimitWN));
            list.add(new Line(Handle.CONST_LIMIT_WP, left.add(0, rp.constLimitHN, 0), left.add(0, rp.constLimitHP, 0)));
            list.add(new Line(Handle.CONST_LIMIT_WN, right.add(0, rp.constLimitHP, 0), right.add(0, rp.constLimitHN, 0)));
            list.add(new Line(Handle.CONST_LIMIT_HP, left.add(0, rp.constLimitHP, 0), right.add(0, rp.constLimitHP, 0)));
            list.add(new Line(Handle.CONST_LIMIT_HN, right.add(0, rp.constLimitHN, 0), left.add(0, rp.constLimitHN, 0)));
        }
        if (marker.getState(MarkerState.LINE1)) {
            list.add(new Line(Handle.HEIGHT, base, base.add(0.0D, 1.0D, 0.0D)));
            list.add(new Line(Handle.HORIZONTIAL, base, base.add(direction(rp.anchorYaw, 0.0F).scale(rp.anchorLengthHorizontal))));
            list.add(new Line(Handle.VERTICAL, base, base.add(direction(rp.anchorYaw, rp.anchorPitch).scale(rp.anchorLengthVertical))));
            cant(list, Handle.CANT_EDGE, base, direction(rp.anchorYaw + 90.0F, rp.cantEdge));
            RailMap[] maps = marker.getRailMaps();
            if (marker.isCoreMarker() && maps != null && maps.length == 1) {
                int split = Math.max(1, (int) (maps[0].getLength() * 2.0F));
                double[] pos = maps[0].getRailPos(split, split / 2);
                cant(list, Handle.CANT_CENTER, new Vec3(pos[1], maps[0].getRailHeight(split, split / 2), pos[0]),
                        direction(maps[0].getRailYaw(split, split / 2) + 90.0F, rp.cantCenter));
            }
        }
        return list;
    }

    private static void cant(List<Line> list, Handle handle, Vec3 center, Vec3 side) {
        list.add(new Line(handle, center, center.add(side)));
        list.add(new Line(handle, center, center.subtract(side)));
    }

    private static Vec3 direction(float yaw, float pitch) {
        double flat = Mth.cos(pitch * Mth.DEG_TO_RAD);
        return new Vec3(flat * Mth.sin(yaw * Mth.DEG_TO_RAD), Mth.sin(pitch * Mth.DEG_TO_RAD), flat * Mth.cos(yaw * Mth.DEG_TO_RAD));
    }

    private static int color(Line line, Handle active) {
        int color = line.handle().color;
        return line.handle() != active ? color
                : (color >> 16 & 0xFF) * 0xC0 / 0xFF << 16 | (color >> 8 & 0xFF) * 0xC0 / 0xFF << 8 | (color & 0xFF) * 0xC0 / 0xFF;
    }

    private void renderGrid(TileEntityMarker marker, PoseStack pose, MultiBufferSource buffer) {
        if (marker.getGrid() == null) {
            return;
        }
        VertexConsumer lines = lines(buffer, thin());
        BlockPos origin = marker.getBlockPos();
        for (int[] cell : marker.getGrid()) {
            for (int axis = 0; axis < 3; axis++) {
                for (int corner = 0; corner < 4; corner++) {
                    float[] from = {cell[0] - origin.getX(), cell[1] - origin.getY(), cell[2] - origin.getZ()};
                    from[(axis + 1) % 3] += corner & 1;
                    from[(axis + 2) % 3] += corner >> 1;
                    float[] to = from.clone();
                    to[axis]++;
                    line(lines, pose, from[0], from[1], from[2], to[0], to[1], to[2], 0x000000);
                }
            }
        }
    }

    /** 線形と長さ */
    private void renderLine(TileEntityMarker marker, PoseStack pose, MultiBufferSource buffer) {
        RailMap[] maps = marker.getRailMaps();
        if (maps == null) {
            return;
        }
        Vec3 origin = Vec3.atLowerCornerOf(marker.getBlockPos());
        VertexConsumer lines = lines(buffer, thin());
        for (RailMap map : maps) {
            int split = Math.max(1, (int) (map.getLength() * 2.0F));
            Vec3 from = null;
            for (int i = 0; i <= split; i++) {
                double[] pos = map.getRailPos(split, i);
                Vec3 to = new Vec3(pos[1], map.getRailHeight(split, i), pos[0]).subtract(origin);
                if (from != null) {
                    line(lines, pose, from, to, LINE_COLOR);
                }
                from = to;
            }
        }
        for (RailMap map : maps) {
            int split = Math.max(1, (int) (map.getLength() * 4.0D));
            double[] pos = map.getRailPos(split, split / 2);
            String length = String.valueOf((float) Math.round(map.getLength() * 10000) / 10000);
            pose.pushPose();
            pose.translate(pos[1] - origin.x, (map.getStartRP().posY + map.getEndRP().posY) / 2 - origin.y, pos[0] - origin.z);
            this.faceCamera(pose, 0.05F);
            this.text(length, -this.font.width(length) / 2, -10, LENGTH_COLOR, pose, buffer);
            pose.popPose();
        }
    }

    /** 10 m ごとの目印 */
    private void renderDistanceMark(TileEntityMarker marker, BlockMarker block, PoseStack pose, MultiBufferSource buffer) {
        int color = block.getColor();
        int count = RTMConfig.markerDisplayDistance / 10;
        boolean real = RTMConfig.markerDistanceMoreRealPosition;
        float yaw = BlockMarker.getMarkerDir(marker.getBlockState()) * 45.0F;
        pose.pushPose();
        pose.translate(0.5D, 0.0625D, 0.5D);
        pose.mulPose(new Quaternionf().rotationY(yaw * Mth.DEG_TO_RAD));
        VertexConsumer quads = RailwayRenderer.colors(buffer, RenderType.debugQuads(), false);
        for (int i = 1; i < count; i++) {
            float z = i * 10.0F;
            for (float x = -z; x <= z; x += z) {
                if (real) {
                    square(quads, pose, x, z - 0.5F, 0.4F, 0.1F, color);
                    square(quads, pose, x, z - 0.5F, 0.1F, 0.4F, color);
                } else {
                    square(quads, pose, x, z, 0.4F, 0.4F, color);
                }
            }
        }
        for (int i = 1; i <= count; i++) {
            float z = i * 10.0F;
            String distance = i * 10 + "m";
            for (float x = -z; x <= z; x += z) {
                pose.pushPose();
                pose.translate(x, 0.0F, real ? z - 0.5F : z);
                pose.mulPose(new Quaternionf().rotationY(-yaw * Mth.DEG_TO_RAD));
                this.faceCamera(pose, 0.25F);
                this.text(distance, -this.font.width(distance) / 2, -10, color, pose, buffer);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    /** 左右だけカメラに向ける */
    private void faceCamera(PoseStack pose, float scale) {
        float yaw = Minecraft.getInstance().gameRenderer.getMainCamera().getYRot();
        pose.mulPose(new Quaternionf().rotationY((180.0F - yaw) * Mth.DEG_TO_RAD));
        pose.scale(scale, -scale, scale);
    }

    private void text(String text, int x, int y, int color, PoseStack pose, MultiBufferSource buffer) {
        this.font.drawInBatch(text, x, y, 0xFF000000 | color, false, pose.last().pose(), RailwayRenderer.buffers(buffer),
                Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }

    /** 本家の幅 1 の線 */
    private static float thin() {
        var window = Minecraft.getInstance().getWindow();
        return Math.max(1.0F, (float) window.getWidth() / window.getScreenWidth());
    }

    private static VertexConsumer lines(MultiBufferSource buffer, float width) {
        return RailwayRenderer.lines(buffer, LineType.of(width), width, false);
    }

    private static void line(VertexConsumer out, PoseStack pose, Vec3 from, Vec3 to, int color) {
        line(out, pose, (float) from.x, (float) from.y, (float) from.z, (float) to.x, (float) to.y, (float) to.z, color);
    }

    private static void line(VertexConsumer out, PoseStack pose, float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        float length = Mth.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0));
        if (length == 0.0F) {
            return;
        }
        float nx = (x1 - x0) / length;
        float ny = (y1 - y0) / length;
        float nz = (z1 - z0) / length;
        PoseStack.Pose last = pose.last();
        out.addVertex(last, x0, y0, z0).setColor(0xFF000000 | color).setNormal(last, nx, ny, nz);
        out.addVertex(last, x1, y1, z1).setColor(0xFF000000 | color).setNormal(last, nx, ny, nz);
    }

    /** 線の太さの 3 倍の四角 */
    private static void point(VertexConsumer out, PoseStack pose, Vec3 center, Vec3 origin, int color) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        double depth = center.subtract(camera.getPosition()).dot(new Vec3(camera.getLookVector()));
        double size = depth * MarkerEditor.viewHeight() * 0.015D;
        Vec3 left = new Vec3(camera.getLeftVector()).scale(size);
        Vec3 up = new Vec3(camera.getUpVector()).scale(size);
        Matrix4f matrix = pose.last().pose();
        Vec3 pos = center.subtract(origin);
        for (Vec3 corner : new Vec3[]{left.add(up), left.subtract(up), left.add(up).reverse(), up.subtract(left)}) {
            out.addVertex(matrix, (float) (pos.x + corner.x), (float) (pos.y + corner.y), (float) (pos.z + corner.z))
                    .setColor(0xFF000000 | color);
        }
    }

    private static void square(VertexConsumer out, PoseStack pose, float x, float z, float sizeX, float sizeZ, int color) {
        Matrix4f matrix = pose.last().pose();
        out.addVertex(matrix, x - sizeX, 0.0F, z + sizeZ).setColor(0xFF000000 | color);
        out.addVertex(matrix, x - sizeX, 0.0F, z - sizeZ).setColor(0xFF000000 | color);
        out.addVertex(matrix, x + sizeX, 0.0F, z - sizeZ).setColor(0xFF000000 | color);
        out.addVertex(matrix, x + sizeX, 0.0F, z + sizeZ).setColor(0xFF000000 | color);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityMarker marker) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(TileEntityMarker marker) {
        return AABB.INFINITE;
    }

    /** 影 mod の時だけ使う線 */
    private static final class LineType extends RenderType {
        private static final Map<Integer, RenderType> TYPES = new HashMap<>();

        private LineType(String name, VertexFormat format, VertexFormat.Mode mode, int size, boolean crumbling, boolean sort,
                         Runnable setup, Runnable clear) {
            super(name, format, mode, size, crumbling, sort, setup, clear);
        }

        static RenderType of(float width) {
            return TYPES.computeIfAbsent(Math.round(width), pixels -> create("rtmu_marker_lines_" + pixels,
                    DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 1536, false, false,
                    CompositeState.builder()
                            .setShaderState(RENDERTYPE_LINES_SHADER)
                            .setLineState(new LineStateShard(OptionalDouble.of(pixels)))
                            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setOutputState(ITEM_ENTITY_TARGET)
                            .setWriteMaskState(COLOR_DEPTH_WRITE)
                            .setCullState(NO_CULL)
                            .createCompositeState(false)));
        }
    }
}
