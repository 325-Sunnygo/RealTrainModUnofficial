package jp.ngt.rtm.render;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLHelper;
import jp.ngt.ngtlib.renderer.model.Face;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.VecAccuracy;

import java.util.Arrays;
import java.util.Objects;

/** 押せる部品 */
public class ActionParts extends Parts {
    private static final float OUTLINE_THICKNESS = 0.005F;

    public final ActionType behavior;
    public int id;
    private GroupObject[] outlineModels = new GroupObject[0];

    public ActionParts(ActionType behavior, String... objNames) {
        super(objNames);
        this.behavior = behavior;
    }

    @Override
    public void init(PartsRenderer renderer) {
        super.init(renderer);
        this.outlineModels = Arrays.stream(this.getObjects(renderer.getPolygonModel()))
            .filter(Objects::nonNull).map(ActionParts::outline).toArray(GroupObject[]::new);
    }

    /** 少し膨らませた形 */
    private static GroupObject outline(GroupObject source) {
        GroupObject group = source.copy("outline");
        group.smoothingAngle = 180.0F;
        group.calcVertexNormals(VecAccuracy.MEDIUM);
        for (Face face : group.faces) {
            for (int i = 0; i < face.vertices.length; i++) {
                face.vertices[i] = face.vertices[i].add(face.vertexNormals[i].copy(VecAccuracy.MEDIUM).expand(OUTLINE_THICKNESS));
            }
            face.calculateFaceNormal(VecAccuracy.MEDIUM);
        }
        return group;
    }

    @Override
    public void render(PartsRenderer renderer) {
        if (renderer.currentPass == RenderPass.PICK.id) {
            GL11Facade.glLoadName(this.id);
        }
        super.render(renderer);
        if (renderer.currentPass != RenderPass.LIGHT.id) return;
        // 枠はフレームごとに変わる
        PartsRenderer.markTimeAccessed();
        if (this == renderer.hovered()) {
            this.renderOutline(PartsRenderer.rightDown() ? 0xFF8800 : 0xFFFFFF);
        }
    }

    private void renderOutline(int color) {
        GL11Facade.glPushMatrix();
        GL11Facade.glCullFace(1028);
        GLHelper.disableLighting();
        GL11Facade.glDisable(GL11Facade.GL_TEXTURE_2D);
        GLHelper.setColor(color, 255);
        for (GroupObject group : this.outlineModels) group.render(false);
        GLHelper.setColor(0xFFFFFF, 255);
        GL11Facade.glEnable(GL11Facade.GL_TEXTURE_2D);
        GLHelper.enableLighting();
        GL11Facade.glCullFace(1029);
        GL11Facade.glPopMatrix();
    }

    @Override
    public boolean ignoreMatId(PartsRenderer renderer) {
        return renderer.currentPass == RenderPass.PICK.id;
    }
}
