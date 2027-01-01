package jp.ngt.ngtlib.event;

import jp.ngt.ngtlib.renderer.GLHelper;

/** 画像が変わったらディスプレイリストを作り直す */
public final class NGTEventHandlerClient {
    public static final NGTEventHandlerClient INSTANCE = new NGTEventHandlerClient();

    private NGTEventHandlerClient() {
    }

    public void onChangeTexture() {
        GLHelper.initGLList();
    }
}
