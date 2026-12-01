package net.minecraftforge.client.model;

import net.minecraft.resources.ResourceLocation;

/** 1.7.10 Forge net.minecraftforge.client.model.Ad… */
public final class AdvancedModelLoader {

    private AdvancedModelLoader() {
    }

    public static IModelCustom loadModel(ResourceLocation resource) {
        return NOOP;
    }

    public static void registerModelHandler(Object modelHandler) {
        // Legacy behavior.
    }

    private static final IModelCustom NOOP = new IModelCustom() {
        @Override public String getType() { return "stub"; }
        @Override public void renderAll() { }
        @Override public void renderOnly(String... groupNames) { }
        @Override public void renderPart(String partName) { }
        @Override public void renderAllExcept(String... excludedGroupNames) { }
    };
}
