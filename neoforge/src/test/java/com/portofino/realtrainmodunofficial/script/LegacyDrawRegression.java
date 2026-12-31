package com.portofino.realtrainmodunofficial.script;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.model.*;
import jp.ngt.rtm.render.ModelObject;
import jp.ngt.rtm.render.Parts;
import jp.ngt.rtm.render.PartsRenderer;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

/** モデル・画像の行・記録の確認 (本家の決まり) */
public final class LegacyDrawRegression {
    private static int checks;

    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }

    /** 材質 a, b, c。部品 Body (a と c)、Door (b) */
    private static final String MQO = """
        Metasequoia Document
        Format Text Ver 1.0
        Material 3 {
        \t"a" col(1 1 1 1)
        \t"b" col(1 1 1 1)
        \t"c" col(1 1 1 1)
        }
        Object "Body" {
        \tvertex 4 {
        \t\t0 0 0
        \t\t100 0 0
        \t\t100 100 0
        \t\t0 100 0
        \t}
        \tface 2 {
        \t\t3 V(0 1 2) M(0) UV(0 0 1 0 1 1)
        \t\t3 V(0 2 3) M(2) UV(0 0 1 1 0 1)
        \t}
        }
        Object "Door" {
        \tvertex 3 {
        \t\t0 0 0
        \t\t100 0 0
        \t\t100 0 0
        \t}
        \tface 1 {
        \t\t3 V(0 1 2) M(1) UV(0 0 1 0 1 1)
        \t}
        }
        Eof
        """;

    public static void main(String[] args) {
        PolygonModel model = ModelLoader.parse(MQO.getBytes(StandardCharsets.UTF_8), "test.mqo");
        check(model.groupObjects.size() == 2 && model.getMaterials().size() == 3, "groups and materials");
        Face body = model.groupObjects.get(0).faces.get(0), door = model.groupObjects.get(1).faces.get(0);
        check(Math.abs(body.faceNormal.z) == 1F, "face normal");
        // 面積が無ければ向きは NaN。0 にも上向きにもしない (本家)
        check(Float.isNaN(door.faceNormal.x), "degenerate face keeps NaN normal");

        rows(model);
        passes();
        outline(model);
        recorder(model);
        System.out.println("Legacy model/texture-row/recorder regressions: " + checks + " passed");
    }

    /** 本家 ModelObject の画像の行の読み方 */
    private static void rows(PolygonModel model) {
        // 行の数が材質と同じなら、行は材質の番号で引く (名前ではない)
        var object = new ModelObject(model, new String[][]{
            {"a", "a.png", "Light"}, {"b", "b.png", "AlphaBlend"}, {"c", "c.png", "", "x.png", "y.png"}});
        check(object.textures.length == 3 && object.light && object.alphaBlend && object.useTexture, "flags");
        check(object.textures[0].subTextures.length == 3 && object.textures[0].subTextures[1].getResourcePath().equals("a_light1.png"), "light names");
        check(object.textures[1].doAlphaBlend && object.textures[1].subTextures == null, "alpha row");
        check(object.textures[2].subTextures.length == 2 && object.textures[2].subTextures[1].getResourcePath().equals("y.png"), "explicit light names");
        check(!object.textures[2].doLighting, "explicit names without Light do not set the flag");

        // 数が違えば最初の材質 1 つだけ、行 0 を使う
        var single = new ModelObject(model, new String[][]{{"default", "d.png", "AlphaBlend"}});
        long filled = java.util.Arrays.stream(single.textures).filter(java.util.Objects::nonNull).count();
        check(filled <= 2 && single.alphaBlend && !single.light, "row count mismatch draws one material");
        check(single.textures[0] != null, "slot 0 always exists");
        for (TextureSet set : single.textures) {
            if (set != null && set.material.texture.getResourcePath().equals("d.png")) check(set.doAlphaBlend, "row 0 options");
        }

        // 1.12.2 の OneTex: 灯の画像を作らず元の画像で光らせる
        var one = new ModelObject(model, new String[][]{{"a", "a.png", "Light OneTex"}, {"b", "b.png"}, {"c", "c.png"}});
        check(one.light && one.textures[0].subTextures == null && one.textures[0].texture(2).getResourcePath().equals("a.png"), "OneTex");
        check(one.textures[1].texture(2) == null, "no light on plain rows");

        // 材質の無いモデルは default の 1 つ
        var plain = new ModelObject(new PolygonModel(), new String[][]{{"default", "p.png"}});
        check(plain.textures.length == 1 && plain.textures[0].material.texture.getResourcePath().equals("p.png"), "material-less model");
    }

    /** パスごとの画像 (本家 renderWithTexture) */
    private static void passes() {
        var material = new Material((byte) 0, new jp.ngt.mccompat.ResourceLocation("t.png"));
        var plain = new TextureSet(material, 0, false);
        check(plain.texture(0) == material.texture && plain.texture(1) == null && plain.texture(2) == null, "plain passes");
        var glass = new TextureSet(material, 0, true);
        check(glass.texture(1) == material.texture, "alpha pass");
        var lamp = new TextureSet(material, 3, false);
        check(lamp.texture(2).getResourcePath().equals("t_light0.png") && lamp.texture(4).getResourcePath().equals("t_light2.png")
            && lamp.texture(5) == null, "light passes");
    }

    private static void outline(PolygonModel model) {
        int[] loads = {0};
        PolygonModel outline = model.outline(() -> {
            loads[0]++;
            return model;
        });
        check(outline.groupObjects.size() == 2 && outline.groupObjects.get(0).name.equals("Body") && loads[0] == 0, "outline is lazy");
        check(outline.getMaterials().size() == 3 && outline.sizeBox[3] == model.sizeBox[3], "outline keeps materials and size");
        check(outline.groupObjects.get(0).faces.size() == 2 && loads[0] == 1, "faces load on demand");
        // 書き換えても元は変わらない
        outline.groupObjects.get(1).faces.remove(0);
        check(model.groupObjects.get(1).faces.size() == 1 && outline.groupObjects.get(1).faces.isEmpty(), "copy on write");
        PolygonModel copy = model.deepCopy();
        check(copy.groupObjects.get(0).faces.get(0) != model.groupObjects.get(0).faces.get(0)
            && copy.groupObjects.get(0).faces.get(0).vertices[1].x == model.groupObjects.get(0).faces.get(0).vertices[1].x, "deep copy");
    }

    private static void recorder(PolygonModel model) {
        PolygonModel shown = model.outline(() -> model);
        var object = new ModelObject(shown, new String[][]{{"a", "a.png"}, {"b", "b.png"}, {"c", "c.png"}});
        var renderer = new PartsRenderer();
        object.renderer = renderer;
        renderer.init(null, object);
        Parts body = new Parts("Body"), nothing = new Parts("Missing"), all = new Parts();
        var recorder = new GLRecorder();
        GLRecorder.activate(recorder);
        try {
            recorder.started();
            renderer.currentMatId = 2;
            body.render(renderer);
            all.render(renderer);
            nothing.render(renderer);
            check(!recorder.leaks(), "plain parts leave no state");
            List<GLRecorder.Cmd> commands = recorder.getCommands().stream().filter(c -> c.op == GLRecorder.Op.RENDER_GROUPS).toList();
            check(commands.size() == 3 && commands.get(0).a == 2 && commands.get(0).model == shown, "parts record the current material");
            check(Set.of("Body").equals(commands.get(0).payload) && commands.get(1).payload == null, "no names means every group");
            // 丸ごと描く時は全部の材質を今の画像で
            shown.renderAll(false);
            GLRecorder.Cmd whole = recorder.getCommands().get(recorder.getCommands().size() - 1);
            check(whole.op == GLRecorder.Op.RENDER_GROUPS && whole.a == GLRecorder.ANY && whole.payload == null, "renderAll uses the shared mesh");
            shown.renderOnly(false, "body", "DOOR", "none");
            long found = recorder.getCommands().stream().filter(c -> c.op == GLRecorder.Op.RENDER_GROUPS && c.a == GLRecorder.ANY).count();
            check(found == 3, "renderOnly ignores case and skips unknown names");

            // 状態を残すスクリプトは次の材質へ持ち越す (本家は戻さない)
            GL11Facade.glColor4f(1.0D, 0.5D, 0.5D, 1.0D);
            check(recorder.leaks(), "colour change leaks");
            var next = new GLRecorder();
            next.follow(recorder);
            check(!next.leaks() && next.state().currentColor()[1] == 0.5F, "next material starts from the leaked state");
            GLRecorder.activate(next);
            GL11Facade.glDisable(GL11Facade.GL_LIGHTING);
            check(next.leaks(), "state change leaks");
            GL11Facade.glEnable(GL11Facade.GL_LIGHTING);
            check(!next.leaks(), "restored state does not leak");
            GL11Facade.glPushMatrix();
            GL11Facade.glTranslatef(1, 0, 0);
            check(next.leaks(), "unbalanced matrix leaks");
            GL11Facade.glPopMatrix();
            check(!next.leaks(), "balanced matrix does not leak");
        } finally {
            GLRecorder.deactivate();
        }
    }
}
