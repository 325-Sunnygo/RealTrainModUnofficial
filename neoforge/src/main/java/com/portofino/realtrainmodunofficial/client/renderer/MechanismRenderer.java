package com.portofino.realtrainmodunofficial.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.portofino.realtrainmodunofficial.client.render.Brush;
import com.portofino.realtrainmodunofficial.client.render.MaterialPass;
import com.portofino.realtrainmodunofficial.client.render.MeshDraw;
import com.portofino.realtrainmodunofficial.client.render.PackModel;
import com.portofino.realtrainmodunofficial.client.render.PackModels;
import com.portofino.realtrainmodunofficial.client.render.Placed;
import com.portofino.realtrainmodunofficial.client.render.RailwayRenderer;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import jp.ngt.rtm.block.tileentity.MechanismType;
import jp.ngt.rtm.block.tileentity.TileEntityMechanism;
import jp.ngt.rtm.modelpack.cfg.MechanismConfig;
import jp.ngt.rtm.modelpack.cfg.WireConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

/** 機構とベルト (本家 RenderMechanism) */
public class MechanismRenderer implements BlockEntityRenderer<TileEntityMechanism> {
    public MechanismRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TileEntityMechanism tile, float partialTick, PoseStack pose, MultiBufferSource buffer, int light, int overlay) {
        Placed.met(tile.drawn);
        updateRotation(tile);
        var definition = tile.getDefinition();
        PackModel model = definition == null ? null : PackModels.of(definition);
        if (model == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5D, 0.5D, 0.5D);
        if (tile.getMechanismType() == MechanismType.PULLEY) {
            if (tile.getPulleySource() != null) {
                this.renderWire(tile, partialTick, new Brush(pose, buffer, light, overlay));
            }
            if (Minecraft.getInstance().getDebugOverlay().showDebugScreen()) {
                renderWirePos(tile, pose, buffer);
            }
        }
        rotateBySide(pose, tile.getSide());
        pose.mulPose(Axis.YP.rotationDegrees(NGTMath.wrapAngle(tile.getDir() * 90.0F)));
        pose.translate(0.0D, -0.5D, 0.0D);
        model.drawObject(tile, definition.getModel().culling(), partialTick, new Brush(pose, buffer, light, overlay), true);
        pose.popPose();
    }

    /** 実時間で回す */
    private static void updateRotation(TileEntityMechanism tile) {
        long time = System.currentTimeMillis();
        int dif = tile.prevTime <= 0 ? 0 : (int) (time - tile.prevTime);
        tile.prevTime = time;
        for (int i = 0; i < tile.rotations.length; ++i) {
            tile.rotations[i] = NGTMath.wrapAngle(tile.rotations[i] + (float) (360.0D * tile.getOutputRaw(i) * (dif / 60000.0D)));
        }
        MechanismConfig cfg = tile.getMechanismConfig();
        if (cfg.type == MechanismType.PULLEY) {
            double length = tile.wirePosDst.sub(tile.wirePosSrc).length();
            if (length > 0.0D) {
                double move = tile.wireMove - tile.getOutputRaw(1) * cfg.radius * Math.PI / 30.0D * dif / 1000.0D;
                tile.wireMove = (float) ((move < 0.0D ? move + length : move) % length);
            }
        }
    }

    private static void rotateBySide(PoseStack pose, Direction side) {
        if (side == Direction.UP) {
            return;
        }
        pose.mulPose(Axis.XP.rotationDegrees(side == Direction.DOWN ? 180.0F : 90.0F));
        float roll = switch (side) {
            case NORTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> -90.0F;
            default -> 0.0F;
        };
        if (roll != 0.0F) {
            pose.mulPose(Axis.ZP.rotationDegrees(roll));
        }
    }

    private void renderWire(TileEntityMechanism tile, float partialTick, Brush brush) {
        var wire = InstalledObjectBlockEntityRenderer.resolveWireDefinition(tile.getWireState().getResourceName());
        PackModel model = wire == null ? null : PackModels.of(wire);
        if (model == null || !(wire.getModelSet().getConfig() instanceof WireConfig cfg) || cfg.sectionLength <= 0.0F) {
            return;
        }
        Vec3 dst = tile.wirePosDst, src = tile.wirePosSrc;
        if (tile.isConnectedToPlayer()) {
            Player player = Minecraft.getInstance().player;
            if (player == null || player.getId() != tile.getPulleySource().getX()) {
                return;
            }
            // 手に持っている間は持ち主まで
            src = new Vec3(Mth.lerp(partialTick, player.xOld, player.getX()) - (tile.getX() + 0.5D),
                Mth.lerp(partialTick, player.yOld, player.getY()) + 1.0D - (tile.getY() + 0.5D),
                Mth.lerp(partialTick, player.zOld, player.getZ()) - (tile.getZ() + 0.5D));
            Vec3 normal = tile.getPulleyNormal();
            Vec3 flat = src.sub(new Vec3(src.getX() * normal.getX(), src.getY() * normal.getY(), src.getZ() * normal.getZ()));
            float radius = tile.getMechanismConfig().radius;
            float angle = (float) NGTMath.toDegrees(Math.acos(radius / flat.length()));
            dst = flat.normalize().multi(radius).rotateAroundVec(normal, tile.invertWirePos ? angle : -angle);
        }
        Vec3 line = dst.sub(src);
        if (!(line.length() > 0.0D)) {
            return;
        }
        try (var state = LegacyRenderState.use(MaterialPass.SOLID.state(model.spec.culling(), model.spec.smoothing()))) {
            float section = cfg.sectionLength;
            double move = this.renderStraight(tile, model, src, line, section, brush);
            if (!tile.wirePosDstOpposite.equals(Vec3.ZERO)) {
                this.renderArc(tile, model, section, section - move, brush);
            }
        }
    }

    /** @return 1 節の中で進んだ長さ */
    private double renderStraight(TileEntityMechanism tile, PackModel model, Vec3 src, Vec3 line, float section, Brush brush) {
        PoseStack pose = brush.pose;
        pose.pushPose();
        pose.translate(src.getX(), src.getY(), src.getZ());
        pose.mulPose(Axis.YP.rotationDegrees(line.getYaw() + 180.0F));
        pose.mulPose(Axis.XP.rotationDegrees(line.getPitch() - 90.0F));
        double length = line.length(), move = tile.wireMove % section;
        if (move > 0.0D) {
            length += section;
            pose.translate(0.0D, move - section, 0.0D);
        }
        int split = Mth.floor(length / section);
        pose.scale(1.0F, (float) (length / split / section), 1.0F);
        for (int i = 0; i < split; ++i) {
            MeshDraw.draw(model.mesh, null, model.texture(), 0, brush);
            pose.translate(0.0F, section, 0.0F);
        }
        pose.popPose();
        return move;
    }

    /** 滑車に巻き付いた所 */
    private void renderArc(TileEntityMechanism tile, PackModel model, float section, double move, Brush brush) {
        PoseStack pose = brush.pose;
        float radius = tile.getMechanismConfig().radius;
        float angle = tile.wirePosDst.getAngle360(tile.wirePosDstOpposite, tile.getPulleyNormal()) + 180.0F;
        double circumference = 2.0D * Math.PI * radius, arc = circumference * (angle / 360.0D);
        float first = tile.wirePosAngle;
        if (move > 0.0D) {
            arc += section;
            first += (float) (360.0D * ((move - section) / circumference));
        }
        float step = (float) (360.0D * (section / circumference));
        pose.pushPose();
        rotateBySide(pose, tile.getSide());
        pose.mulPose(Axis.YP.rotationDegrees(first + step * 0.5F));
        for (int i = Mth.floor(arc / section); i > 0; --i) {
            pose.pushPose();
            pose.translate(radius, 0.0F, -section * 0.5F);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            MeshDraw.draw(model.mesh, null, model.texture(), 0, brush);
            pose.popPose();
            pose.mulPose(Axis.YP.rotationDegrees(step));
        }
        pose.popPose();
    }

    /** F3 の間だけ接点を見せる (本家) */
    private static void renderWirePos(TileEntityMechanism tile, PoseStack pose, MultiBufferSource buffer) {
        VertexConsumer out = RailwayRenderer.lines(buffer, RenderType.lines(), 5.0F, false);
        line(out, pose, tile.wirePosSrc, 0xFFFF0000);
        line(out, pose, tile.wirePosDst, 0xFF00FF00);
        line(out, pose, tile.wirePosDstOpposite, 0xFF0000FF);
        pose.pushPose();
        rotateBySide(pose, tile.getSide());
        pose.mulPose(Axis.YP.rotationDegrees(tile.wirePosAngle));
        line(out, pose, new Vec3(0.0D, 0.0D, 3.0D), 0xFFFF00FF);
        pose.popPose();
    }

    private static void line(VertexConsumer out, PoseStack pose, Vec3 end, int color) {
        double length = end.length();
        if (!(length > 0.0D)) {
            return;
        }
        float x = (float) end.getX(), y = (float) end.getY(), z = (float) end.getZ(), n = (float) (1.0D / length);
        var last = pose.last();
        out.addVertex(last, 0.0F, 0.0F, 0.0F).setColor(color).setNormal(last, x * n, y * n, z * n);
        out.addVertex(last, x, y, z).setColor(color).setNormal(last, x * n, y * n, z * n);
    }

    /** ベルトとリフトは遠くまで伸びる (本家) */
    @Override
    public @NotNull AABB getRenderBoundingBox(TileEntityMechanism tile) {
        return tile.getPulleySource() == null ? new AABB(tile.getBlockPos()).inflate(4.0D) : AABB.INFINITE;
    }

    @Override
    public boolean shouldRenderOffScreen(TileEntityMechanism tile) {
        return tile.getPulleySource() != null;
    }

    @Override
    public int getViewDistance() {
        return Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
    }
}
