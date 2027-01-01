package jp.ngt.rtm.entity.util;

import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/** 当たり判定の面 (1.12.2) */
public final class ColFace {
    private static final double EXPAND = 0.125D, THICKNESS = 0.25D;

    public Vec3[] vertices;
    public Vec3 normal;
    /** 隙間を塞ぐために広げた角 */
    public Vec3[] vtxExpanded;
    public Vec3 center;
    /** デバッグ表示の色。負なら出さない */
    public int color = -1;

    /** 扇形に並ぶ三角を 1 つの面にする */
    public void setData(Face face) {
        this.vertices = new Vec3[face.vertices.length / 3 + 2];
        for (int i = 0; i < this.vertices.length; i++) {
            this.vertices[i] = face.vertices[i < 2 ? i : i + (i - 2) * 2].toVec();
        }
        this.normal = face.faceNormal.toVec();
        this.init();
    }

    public void init() {
        int count = this.vertices.length;
        this.vtxExpanded = new Vec3[count];
        Vec3 sum = Vec3.ZERO;
        for (int i = 0; i < count; i++) {
            Vec3 before = this.vertices[i], corner = this.vertices[(i + 1) % count], after = this.vertices[(i + 2) % count];
            this.vtxExpanded[(i + 1) % count] = corner.add(corner.sub(before).normalize().multi(EXPAND))
                .add(corner.sub(after).normalize().multi(EXPAND));
            sum = sum.add(before);
        }
        this.center = sum.multi(1.0D / count);
    }

    private ColFace turn(java.util.function.UnaryOperator<Vec3> rotation) {
        ColFace face = this.copy();
        for (int i = 0; i < face.vertices.length; i++) {
            face.vertices[i] = rotation.apply(face.vertices[i]);
        }
        return face;
    }

    public ColFace rotateAroundX(float rotation) {
        return this.turn(vec -> vec.rotateAroundX(rotation));
    }

    public ColFace rotateAroundY(float rotation) {
        return this.turn(vec -> vec.rotateAroundY(rotation));
    }

    public ColFace copy() {
        ColFace face = new ColFace();
        face.vertices = this.vertices.clone();
        face.normal = this.normal;
        return face;
    }

    /** 表から面に下ろした点。面の外なら ZERO */
    public Vec3 getCollisionVec(Vec3 sphereCenter, float r) {
        this.color = -1;
        Vec3 origin = this.vertices[0];
        Vec3 toCenter = sphereCenter.sub(origin);
        double height = toCenter.dotProduct(this.normal);
        if (height <= 0.0D) {
            return Vec3.ZERO;
        }
        Vec3 foot = origin.add(toCenter.sub(this.normal.multi(height)));
        int count = this.vtxExpanded.length;
        for (int i = 0; i < count; i++) {
            Vec3 start = this.vtxExpanded[i];
            if (this.normal.dotProduct(this.vtxExpanded[(i + 1) % count].sub(start).crossProduct(foot.sub(start))) <= 0.0D) {
                return Vec3.ZERO;
            }
        }
        this.color = 0;
        return foot;
    }

    /** 薄い面には厚みを付ける */
    public AABB toBox(Entity myself) {
        double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE}, max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (Vec3 vertex : this.vertices) {
            double[] at = {vertex.getX(), vertex.getY(), vertex.getZ()};
            for (int i = 0; i < 3; i++) {
                min[i] = Math.min(min[i], at[i]);
                max[i] = Math.max(max[i], at[i]);
            }
        }
        double[] direction = {this.normal.getX(), this.normal.getY(), this.normal.getZ()};
        for (int i = 0; i < 3; i++) {
            if (max[i] - min[i] < THICKNESS) {
                if (direction[i] >= 0.0D) {
                    min[i] -= direction[i] * THICKNESS;
                } else {
                    max[i] -= direction[i] * THICKNESS;
                }
            }
        }
        double offsetY = myself instanceof EntityVehicleBase vehicle ? vehicle.getVehicleYOffset() : 0.0D;
        return new AABB(min[0], min[1], min[2], max[0], max[1], max[2]).move(myself.getX(), myself.getY() + offsetY, myself.getZ());
    }

    /** 線で描く */
    public void renderFrame(NGTTessellator tessellator, boolean mustRender) {
        int shown = mustRender ? Math.max(this.color, 0) : this.color;
        if (shown < 0) {
            return;
        }
        tessellator.setColorRGBA_I(shown, 0xFF);
        for (int i = 0; i < this.vertices.length; i++) {
            Vec3 from = this.vertices[i], to = this.vertices[(i + 1) % this.vertices.length];
            tessellator.addVertex(from.getX(), from.getY(), from.getZ());
            tessellator.addVertex(to.getX(), to.getY(), to.getZ());
        }
    }

    public void renderNormal(NGTTessellator tessellator) {
        Vec3 tip = this.center.add(this.normal.multi(EXPAND));
        tessellator.setColorRGBA_I(0x00FFFF, 0xFF);
        tessellator.addVertex(this.center.getX(), this.center.getY(), this.center.getZ());
        tessellator.addVertex(tip.getX(), tip.getY(), tip.getZ());
    }

    public void addColor(int value) {
        this.color = jp.ngt.ngtlib.util.ColorUtil.add(this.color, value);
    }
}
