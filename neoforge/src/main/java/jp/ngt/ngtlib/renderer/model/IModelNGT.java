package jp.ngt.ngtlib.renderer.model;

import jp.ngt.ngtlib.io.FileType;

import java.util.List;
import java.util.Map;

/** モデル */
public interface IModelNGT {
    void renderAll(boolean smoothing);

    void renderOnly(boolean smoothing, String... groupNames);

    void renderPart(boolean smoothing, String partName);

    int getDrawMode();

    List<GroupObject> getGroupObjects();

    Map<String, Material> getMaterials();

    FileType getType();
}
