package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import com.portofino.realtrainmodunofficial.network.MarkerAnchorPayload;
import jp.ngt.rtm.rail.TileEntityMarker;
import jp.ngt.rtm.rail.util.MarkerState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** マーカーの上の板 (1.12.2 式) */
public final class MarkerPanel {
    public static final MarkerState[] BUTTONS = {MarkerState.ANCHOR21, MarkerState.LINE2, MarkerState.LINE1,
        MarkerState.GRID, MarkerState.DISTANCE, MarkerState.FIT_NEIGHBOR};

    private MarkerPanel() {
    }

    /** 見ているボタン。無ければ -1 */
    public static int pick(Vec3 eye, Vec3 look, Vec3 origin, float yaw) {
        double angle = Math.toRadians(180 - yaw);
        Vec3 right = new Vec3(Math.cos(angle), 0, -Math.sin(angle));
        Vec3 normal = right.cross(new Vec3(0, 1, 0));
        double facing = look.dot(normal);
        double distance = Math.abs(facing) < 1.0E-8D ? -1.0D : origin.subtract(eye).dot(normal) / facing;
        if (distance < 0.0D) {
            return -1;
        }
        Vec3 point = eye.add(look.scale(distance)).subtract(origin);
        for (int i = 0; i < BUTTONS.length; i++) {
            if (Math.abs(point.dot(right)) <= 1.4D && point.y >= bottom(i) && point.y <= bottom(i) + 0.5D) {
                return i;
            }
        }
        return -1;
    }

    /** 表示はこの画面だけ。限界線だけ送る (本家) */
    public static void press(TileEntityMarker marker, int button) {
        marker.flipState(BUTTONS[button]);
        if (BUTTONS[button] == MarkerState.LINE2) {
            MarkerAnchorPayload.send(marker);
        }
        Minecraft.getInstance().player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 1.0F);
    }

    /** 板の下端 */
    public static Vec3 origin(TileEntityMarker marker) {
        double height = marker.getState(MarkerState.LINE1) ? 1.0D : 0.5D;
        if (marker.getState(MarkerState.LINE2)) {
            height = Math.max(height, marker.getMarkerRP().constLimitHP);
        }
        return marker.getBlockPos().getBottomCenter().add(0.0D, height, 0.0D);
    }

    static void render(TileEntityMarker marker, PoseStack pose, MultiBufferSource buffer, Font font) {
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        float yaw = camera.getYRot();
        Vec3 origin = origin(marker);
        int hovered = pick(camera.getPosition(), new Vec3(camera.getLookVector()), origin, yaw);
        if (hovered >= 0 && MarkerEditor.clicked()) {
            press(marker, hovered);
        }

        pose.pushPose();
        pose.translate(0.5D, origin.y - marker.getBlockPos().getY(), 0.5D);
        pose.mulPose(new Quaternionf().rotationY((180.0F - yaw) * Mth.DEG_TO_RAD));
        VertexConsumer quads = RailwayRenderer.colors(buffer, RenderType.debugQuads(), false);
        quad(quads, pose, -1.5F, 0.5F, 3.0F, 3.7F, 0.0F, 0xB000FFFF);
        for (int i = 0; i < BUTTONS.length; i++) {
            quad(quads, pose, -1.4F, bottom(i), 2.8F, 0.5F, 0.01F, i == hovered ? 0xFF00C300 : 0xFF00F000);
        }
        for (int i = 0; i < BUTTONS.length; i++) {
            pose.pushPose();
            pose.translate(-1.35D, bottom(i) + 0.5D, 0.025D);
            pose.scale(0.05F, -0.05F, 0.05F);
            font.drawInBatch(marker.getStateString(BUTTONS[i]), 0, 0, 0xFFFFFFFF, false, pose.last().pose(), RailwayRenderer.buffers(buffer),
                    Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            pose.popPose();
        }
        pose.popPose();
    }

    private static float bottom(int button) {
        return 0.6F + 0.6F * button;
    }

    private static void quad(VertexConsumer out, PoseStack pose, float x, float y, float width, float height, float z, int color) {
        var matrix = pose.last().pose();
        out.addVertex(matrix, x, y, z).setColor(color);
        out.addVertex(matrix, x + width, y, z).setColor(color);
        out.addVertex(matrix, x + width, y + height, z).setColor(color);
        out.addVertex(matrix, x, y + height, z).setColor(color);
    }
}
