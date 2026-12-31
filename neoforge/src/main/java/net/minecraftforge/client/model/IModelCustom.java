package net.minecraftforge.client.model;

/** 旧 Forge のモデル */
public interface IModelCustom {
    String getType();

    void renderAll();

    void renderOnly(String... groupNames);

    void renderPart(String partName);

    void renderAllExcept(String... excludedGroupNames);
}
