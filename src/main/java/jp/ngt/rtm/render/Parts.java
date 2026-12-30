package jp.ngt.rtm.render;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/** jp.ngt.rtm.render.Parts script for : */
public class Parts {
    public final String[] objNames;
    private final String[] names;
    private final Set<String> nameSet;
    // ( ) name Set GLRecorder play IdentityHashMa…
    private final Set<String> normalizedNames;
    private jp.ngt.ngtlib.renderer.model.GroupObject[] objs;
    /** ActionParts.id: registerParts 1 */
    public int id;

    /** (ActionParts) instanceof check */
    public boolean isActionParts() {
        return false;
    }

    public Parts(String... names) {
        this.names = names != null ? names : new String[0];
        this.objNames = this.names;
        this.nameSet = new LinkedHashSet<>(Arrays.asList(this.names));
        Set<String> normalized = new LinkedHashSet<>();
        for (String name : this.names) {
            if (name != null) {
                normalized.add(name.trim().toLowerCase(java.util.Locale.ROOT));
            }
        }
        this.normalizedNames = java.util.Collections.unmodifiableSet(normalized);
    }

    public String[] getNames() {
        return this.names;
    }

    /** objNames compatibility (script directlyreference ) */
    public String[] getObjNames() {
        return this.names;
    }

    public void init(PartsRenderer renderer) {
    }

    /** getObjects(IModelNGT) compatibility — PolygonModel fromgroup */
    public jp.ngt.ngtlib.renderer.model.GroupObject[] getObjects(Object model) {
        if (this.objs == null) {
            if (model instanceof jp.ngt.ngtlib.renderer.model.PolygonModel pm) {
                this.objs=new jp.ngt.ngtlib.renderer.model.GroupObject[this.names.length];
                for(int i=0;i<this.names.length;i++) {
                    for(var group:pm.getGroupObjects()) if(this.names[i].equals(group.name)) { this.objs[i]=group; break; }
                }
            } else {
                this.objs = new jp.ngt.ngtlib.renderer.model.GroupObject[0];
            }
        }
        return this.objs;
    }

    public boolean containsName(String objName) {
        return objName != null && this.nameSet.contains(objName);
    }

    public void render(PartsRenderer renderer) {
        // name Set 1 (play cache …
        renderer.recordRenderPartsSet(this.normalizedNames, this);
    }

    public void render(Object renderer) {
        if (renderer instanceof PartsRenderer pr) {
            this.render(pr);
        }
    }

    /** originalignoreMatId: materialID ignore false */
    /** (1.12.2) 当たり判定から外す指定。設置物と車両の判定は箱で行うので影響しない */
    public void ignoreCollision(boolean ignore) {
    }

    public boolean ignoreMatId(PartsRenderer renderer) {
        return false;
    }

}
