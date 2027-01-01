package jp.ngt.rtm.entity.util;

import jp.ngt.mccompat.AxisAlignedBB;
import jp.ngt.mccompat.EntityCompatUtil;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.NGTRenderer;
import jp.ngt.ngtlib.renderer.NGTTessellator;
import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.IModelNGT;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import jp.ngt.rtm.modelpack.cfg.ModelConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** モデルの面の当たり判定 (1.12.2)。JSON の collisionParts */
public final class CollisionObj {
    /** これより上を向く面は床 */
    private static final double FLOOR = Math.sin(Math.toRadians(45.0D));
    private static final float PLAYER_R = 0.5F;

    private final List<ColParts> partsList = new ArrayList<>();
    private AABB box;

    public CollisionObj() {
    }

    public CollisionObj(IModelNGT model, ModelConfig config) {
        List<String> names = config.collisionParts == null ? List.of() : Arrays.asList(config.collisionParts);
        boolean all = !names.isEmpty() && names.get(0).equals("-all");
        for (GroupObject group : model.getGroupObjects()) {
            if (!all && !names.contains(group.name)) {
                continue;
            }
            ColParts parts = new ColParts(group.name);
            for (Face face : group.faces) {
                // 下を向く面は要らない
                if (face.faceNormal != null && face.vertices.length >= 3 && face.faceNormal.getY() > -FLOOR) {
                    ColFace collision = new ColFace();
                    collision.setData(face);
                    parts.faces.add(collision);
                }
            }
            this.partsList.add(parts);
        }
    }

    /** status: 1 なら部品の終わり */
    public void addColFace(String partsName, ColFace face, byte status) {
        ColParts target = this.partsList.stream().filter(parts -> parts.name.equals(partsName)).findFirst().orElse(null);
        if (target == null) {
            target = new ColParts(partsName);
            this.partsList.add(target);
        }
        target.faces.add(face);
        this.box = null;
    }

    public boolean isEmpty() {
        return this.partsList.isEmpty();
    }

    /** 全体の大きさ。面が無ければ null */
    public AxisAlignedBB getSizeBox() {
        if (this.box == null) {
            for (ColParts parts : this.partsList) {
                for (ColFace face : parts.faces) {
                    for (Vec3 at : face.vertices) {
                        AABB point = new AABB(at.getX(), at.getY(), at.getZ(), at.getX(), at.getY(), at.getZ());
                        this.box = this.box == null ? point : this.box.minmax(point);
                    }
                }
            }
        }
        return this.box == null ? null : new AxisAlignedBB(this.box);
    }

    /** 触れている箱を list に足す */
    public void applyCollison(Object target, Object myself, Object playerAABB, List<Object> list, List<String> exclusionParts) {
        for (AABB hit : this.collect(EntityCompatUtil.unwrapEntity(target), EntityCompatUtil.unwrapEntity(myself), AxisAlignedBB.unwrap(playerAABB), exclusionParts)) {
            list.add(new AxisAlignedBB(hit));
        }
    }

    List<AABB> collect(Entity target, Entity myself, AABB area, List<String> exclusionParts) {
        List<AABB> boxes = new ArrayList<>(3);
        for (HitResult result : this.getCollisionPoints(local(target, myself), myself, exclusionParts)) {
            if (result != null) {
                AABB hit = result.face.toBox(myself);
                if (hit.intersects(area)) {
                    boxes.add(hit);
                }
            }
        }
        return boxes;
    }

    private static Vec3 local(Entity target, Entity myself) {
        double offsetY = myself instanceof EntityVehicleBase vehicle ? vehicle.getVehicleYOffset() : 0.0D;
        return new Vec3(target.getX() - myself.getX(), target.getY() + PLAYER_R - myself.getY() - offsetY, target.getZ() - myself.getZ());
    }

    /** x, 床, z のそれぞれで一番近い面。無ければ null */
    public HitResult[] getCollisionPoints(Vec3 at, Entity myself, List<String> exclusionParts) {
        at = at.rotateAroundX(-myself.getXRot()).rotateAroundY(-myself.getYRot());
        Vec3[] points = new Vec3[3];
        ColFace[] faces = new ColFace[3];
        double[] nearest = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        for (ColParts parts : this.partsList) {
            if (exclusionParts != null && excluded(exclusionParts, parts.name)) {
                continue;
            }
            for (ColFace face : parts.faces) {
                Vec3 hit = face.getCollisionVec(at, PLAYER_R);
                if (hit == Vec3.ZERO) {
                    continue;
                }
                double[] distance = {Math.abs(at.getX() - hit.getX()), Math.abs(at.getY() - hit.getY()), Math.abs(at.getZ() - hit.getZ())};
                double length = at.sub(hit).length();
                boolean floor = face.normal.getY() > FLOOR;
                for (int i = 0; i < 3; i++) {
                    if (floor == (i == 1) && distance[i] > length * 0.5D && distance[i] < nearest[i]) {
                        nearest[i] = distance[i];
                        points[i] = hit;
                        faces[i] = face;
                    }
                }
            }
        }
        HitResult[] results = new HitResult[3];
        for (int i = 0; i < 3; i++) {
            if (points[i] != null) {
                results[i] = new HitResult(points[i].rotateAroundY(myself.getYRot()).rotateAroundX(myself.getXRot()),
                    faces[i].rotateAroundY(myself.getYRot()).rotateAroundX(myself.getXRot()));
            }
        }
        return results;
    }

    /** 隠す部品の名前は小文字になっている */
    private static boolean excluded(List<String> names, String name) {
        return names.contains(name) || names.contains(name.toLowerCase(java.util.Locale.ROOT));
    }

    public static class HitResult {
        public final Vec3 point;
        public final ColFace face;

        public HitResult(Vec3 par1, ColFace par2) {
            this.point = par1;
            this.face = par2;
        }
    }

    /** 判定の面と当たっている箱を線で描く */
    public void checkAndRenderCollision(Object player, Object target, List<String> exclusionParts) {
        Entity viewer = EntityCompatUtil.unwrapEntity(player), myself = EntityCompatUtil.unwrapEntity(target);
        List<AABB> boxes = this.collect(viewer, myself, viewer.getBoundingBox(), exclusionParts);
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        GL11Facade.glDisable(GL11Facade.GL_LIGHTING);
        NGTTessellator tessellator = NGTTessellator.instance;
        tessellator.startDrawing(GL11Facade.GL_LINES);
        for (ColParts parts : this.partsList) {
            if (!excluded(exclusionParts, parts.name)) {
                for (ColFace face : parts.faces) {
                    face.renderFrame(tessellator, true);
                    face.renderNormal(tessellator);
                }
            }
        }
        tessellator.draw();
        GL11Facade.glPushMatrix();
        GL11Facade.glRotatef(myself.getXRot(), 1.0F, 0.0F, 0.0F);
        GL11Facade.glRotatef(-myself.getYRot(), 0.0F, 1.0F, 0.0F);
        for (AABB hit : boxes) {
            NGTRenderer.renderFrame((float) (hit.minX - myself.getX()), (float) (hit.minY - myself.getY()), (float) (hit.minZ - myself.getZ()),
                (float) hit.getXsize(), (float) hit.getYsize(), (float) hit.getZsize(), 0xA0A0A0, 0xFF);
        }
        GL11Facade.glPopMatrix();
        GL11Facade.glEnable(GL11Facade.GL_LIGHTING);
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
    }
}
