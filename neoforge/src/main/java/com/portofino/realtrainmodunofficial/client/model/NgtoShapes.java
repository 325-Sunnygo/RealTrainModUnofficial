package com.portofino.realtrainmodunofficial.client.model;

import jp.ngt.ngtlib.block.NGTObject;
import jp.ngt.ngtlib.renderer.model.PolygonModel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** NGTObject の形。原点は角 */
public final class NgtoShapes {
    private static final int LIMIT = 256;

    private record Key(NGTObject ngto, boolean sculpture) {
        @Override public boolean equals(Object other) { return other instanceof Key key && key.ngto == this.ngto && key.sculpture == this.sculpture; }
        @Override public int hashCode() { return System.identityHashCode(this.ngto) * 2 + (this.sculpture ? 1 : 0); }
    }

    private record Shape(PolygonModel model, ModelMesh mesh, int version) {}

    private static final Map<Key, Shape> SHAPES = new LinkedHashMap<>(64, 0.75F, true);

    private NgtoShapes() {
    }

    public static PolygonModel model(NGTObject ngto, boolean sculpture) {
        Key key = new Key(ngto, sculpture);
        Shape known = SHAPES.get(key);
        if (known != null && known.version == ngto.version()) return known.model;
        if (known != null) known.mesh.close();
        var geometry = sculpture ? NgtoModelGeometry.sculpture(ngto) : NgtoModelGeometry.build(ngto, 1.0F, false);
        PolygonModel model = NgtoModelGeometry.model(geometry == null ? List.of()
            : List.of(new NgtoModelGeometry.Part("default", geometry.opaque(), geometry.translucent())), "default.ngto");
        ModelMesh mesh = new ModelMesh(() -> model, false);
        ModelShapes.show(model, mesh);
        SHAPES.put(key, new Shape(model, mesh, ngto.version()));
        if (SHAPES.size() > LIMIT) {
            var oldest = SHAPES.entrySet().iterator();
            oldest.next().getValue().mesh.close();
            oldest.remove();
        }
        return model;
    }

    static void clear() {
        SHAPES.values().forEach(shape -> shape.mesh.close());
        SHAPES.clear();
    }
}
