package net.minecraftforge.client.model;

import net.minecraft.resources.ResourceLocation;

/** 旧 Forge のモデル読み込み */
public final class AdvancedModelLoader {

    private AdvancedModelLoader() {
    }

    public static IModelCustom loadModel(ResourceLocation resource) {
        return NOOP;
    }

    public static void registerModelHandler(Object modelHandler) {
    }

    private static final IModelCustom NOOP = new IModelCustom() {
        @Override public String getType() { return "stub"; }
        @Override public void renderAll() { }
        @Override public void renderOnly(String... groupNames) { }
        @Override public void renderPart(String partName) { }
        @Override public void renderAllExcept(String... excludedGroupNames) { }
    };
}
