package jp.ngt.rtm.event;

import jp.ngt.ngtlib.renderer.GL11Facade;
import jp.ngt.ngtlib.renderer.GLHelper;
import jp.ngt.rtm.ClientProxy;
import net.minecraft.client.Minecraft;

/** 暗視装置で見た生き物の色。スクリプトで生き物を描く時に使う */
public final class RTMEventHandlerClient {
    private static final int NVD_VIEW = 3;

    public RTMEventHandlerClient(Object minecraft) {
    }

    public void renderEntityPre(Object entity, Object renderer, double x, double y, double z) {
        if (glows(entity)) {
            GLHelper.disableLighting();
            GL11Facade.glColor4f(1.0D, 0.5D, 0.4D, 1.0D);
            GLHelper.setLightmapMaxBrightness();
        }
    }

    public void renderEntityPost(Object entity, Object renderer, double x, double y, double z) {
        if (glows(entity)) {
            GLHelper.enableLighting();
        }
    }

    private static boolean glows(Object entity) {
        return entity != Minecraft.getInstance().player && ClientProxy.getViewMode() == NVD_VIEW;
    }
}
