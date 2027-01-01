package jp.ngt.rtm.render;

import jp.ngt.ngtlib.renderer.GLHelper;
import jp.ngt.ngtlib.renderer.GLRecorder;
import jp.ngt.ngtlib.renderer.LegacyRenderState;
import jp.ngt.ngtlib.renderer.model.GroupObject;
import jp.ngt.ngtlib.renderer.model.PolygonModel;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/** 部品 */
public class Parts {
    public final String[] objNames;
    /** 無ければ null */
    private final Set<String> names;
    private GroupObject[] objs;
    protected boolean ignoreCollision;

    public Parts(String... names) {
        this.objNames = names == null ? new String[0] : names;
        Set<String> set = new LinkedHashSet<>(Arrays.asList(this.objNames));
        set.remove(null);
        this.names = this.objNames.length == 0 ? null : GLRecorder.sharedNames(set);
    }

    public void init(PartsRenderer renderer) {
    }

    /** 無い名前は null */
    public GroupObject[] getObjects(Object model) {
        if (this.objs == null) {
            this.objs = new GroupObject[this.objNames.length];
            if (model instanceof PolygonModel polygons) {
                for (int i = 0; i < this.objs.length; i++) {
                    for (GroupObject group : polygons.getGroupObjects()) {
                        if (group.name.equals(this.objNames[i])) {
                            this.objs[i] = group;
                            break;
                        }
                    }
                }
            }
        }
        return this.objs;
    }

    public boolean containsName(String name) {
        return this.names != null && this.names.contains(name);
    }

    /** 名前が無ければ全部描く (本家) */
    public void render(PartsRenderer renderer) {
        GLRecorder recorder = GLRecorder.active();
        if (recorder == null) return;
        PolygonModel model = renderer.getPolygonModel();
        boolean smoothing = renderer.smoothing();
        if (model.getGroupObjects().isEmpty()) {
            model.renderOnly(smoothing, this.objNames);
            return;
        }
        boolean smooth = smoothing && !GLHelper.isCompiling();
        if (smooth) recorder.state().shade(LegacyRenderState.SMOOTH);
        recorder.partsRef(this);
        recorder.renderGroups(this.names, model, this.ignoreMatId(renderer) ? GLRecorder.ANY : renderer.currentMatId);
        if (smooth) recorder.state().shade(LegacyRenderState.FLAT);
    }

    /** 1.12.2: 当たり判定に入れない印 */
    public void ignoreCollision(boolean ignore) {
        this.ignoreCollision = ignore;
    }

    public boolean isCollisionIgnored() {
        return this.ignoreCollision;
    }

    public boolean ignoreMatId(PartsRenderer renderer) {
        return false;
    }
}
