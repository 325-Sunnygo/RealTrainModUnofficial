package jp.ngt.rtm.block.tileentity;

import com.portofino.realtrainmodunofficial.client.mirror.MirrorGeometry;
import com.portofino.realtrainmodunofficial.client.mirror.MirrorRenderer;
import jp.ngt.ngtlib.block.BlockUtil;
import jp.ngt.ngtlib.block.EnumFace;
import jp.ngt.ngtlib.math.Vec3;
import jp.ngt.ngtlib.util.NGTUtilClient;
import jp.ngt.rtm.block.BlockMirror.MirrorType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** 同じ平面の鏡の集まり。鏡像は MirrorRenderer が作る */
public class MirrorObject {
    public static final List<MirrorObject> MIRROR_OBJECTS = new ArrayList<>();

    private final List<MirrorComponent> components = new ArrayList<>();
    /** 鏡の向こうから見る目 */
    private final Entity viewer;
    public MirrorType type;
    public EnumFace face;
    public Vec3 facePos;
    public float top;
    public float bottom;
    public float left;
    public float right;
    public float depth;
    private boolean skipRender;

    private MirrorObject(Level world, EnumFace face, Vec3 facePos, MirrorType type) {
        this.face = face;
        this.facePos = facePos;
        this.type = type;
        this.viewer = EntityType.MARKER.create(world);
    }

    public static void add(Object world, MirrorComponent component, EnumFace face, MirrorType type) {
        Vec3 pos = component.getMirrorPos(face);
        MirrorObject found = null;
        for (MirrorObject object : MIRROR_OBJECTS) {
            if (object.face == face && object.viewer.level() == BlockUtil.toLevel(world) && same(object.facePos, pos)) {
                found = object;
                break;
            }
        }
        if (found == null) {
            found = new MirrorObject(BlockUtil.toLevel(world), face, pos, type);
            MIRROR_OBJECTS.add(found);
        }
        found.components.add(component);
        component.mirrorObject = found;
    }

    private static boolean same(Vec3 a, Vec3 b) {
        return a.getX() == b.getX() && a.getY() == b.getY() && a.getZ() == b.getZ();
    }

    public static void remove(MirrorComponent component) {
        MirrorObject object = component.mirrorObject;
        if (object != null && object.components.remove(component) && object.components.isEmpty()) {
            MIRROR_OBJECTS.remove(object);
        }
        component.mirrorObject = null;
    }

    public static void onTick(Object renderer) {
        MIRROR_OBJECTS.forEach(MirrorObject::update);
    }

    /** 今の目の位置で計算し直す */
    void update() {
        Entity eye = Minecraft.getInstance().getCameraEntity();
        if (eye == null) {
            return;
        }
        double x = eye.getX() - this.facePos.getX();
        double y = eye.getEyeY() - this.facePos.getY();
        double z = eye.getZ() - this.facePos.getZ();
        double distance = x * this.face.normal[0] + y * this.face.normal[1] + z * this.face.normal[2];
        this.depth = Math.abs((float) distance);
        float yaw = switch (this.face) {
            case BACK -> 180.0F;
            case LEFT -> 90.0F;
            case RIGHT -> -90.0F;
            default -> 0.0F;
        };
        float pitch = this.face == EnumFace.BOTTOM ? -90.0F : this.face == EnumFace.TOP ? 90.0F : 0.0F;
        this.viewer.moveTo(x * this.face.flip[0] + this.facePos.getX(), y * this.face.flip[1] + this.facePos.getY(),
            z * this.face.flip[2] + this.facePos.getZ(), yaw, pitch);
        this.top = this.bottom = this.left = this.right = 0.0F;
        boolean hidden = true;
        for (MirrorComponent component : this.components) {
            component.update(this, eye);
            hidden &= component.skipRender();
        }
        this.skipRender = distance <= 0.0D || hidden;
        MirrorGeometry.View view = MirrorRenderer.view(Direction.from3DDataValue(this.face.dir), this.plane());
        if (view != null) {
            this.top = view.top();
            this.bottom = view.bottom();
            this.left = view.left();
            this.right = view.right();
        }
        if (!this.skipRender) {
            this.components.forEach(component -> component.updateFrustrum(this.top, this.bottom, this.left, this.right));
        }
    }

    /** 面の向きに沿った座標 */
    private double plane() {
        return this.facePos.getX() * this.face.normal[0] + this.facePos.getY() * this.face.normal[1] + this.facePos.getZ() * this.face.normal[2];
    }

    public void setSize(float t, float b, float l, float r) {
        this.top = Math.max(this.top, t);
        this.bottom = Math.min(this.bottom, b);
        this.left = Math.min(this.left, l);
        this.right = Math.max(this.right, r);
    }

    public static float getEyeHeight(Object viewer) {
        return 0.0F;
    }

    public Entity getViewer() {
        return this.viewer;
    }

    public boolean skipRender() {
        return this.skipRender;
    }

    /** まだ写っていなければ何もしない */
    public void bindTexture() {
        var texture = MirrorRenderer.texture(Direction.from3DDataValue(this.face.dir), this.plane());
        if (texture != null) {
            NGTUtilClient.bindTexture(texture);
        }
    }

    public void unbindTexture() {
        com.mojang.blaze3d.systems.RenderSystem.bindTexture(0);
    }
}
