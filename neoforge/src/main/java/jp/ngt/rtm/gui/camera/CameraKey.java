package jp.ngt.rtm.gui.camera;

import jp.ngt.mccompat.input.Keyboard;

/** カメラのキー */
public enum CameraKey {
    ZOOM_IN(Keyboard.KEY_X, 'X'),
    ZOOM_OUT(Keyboard.KEY_Z, 'Z'),
    SENSIT_UP(Keyboard.KEY_V, 'V'),
    SENSIT_DOWN(Keyboard.KEY_C, 'C'),
    FOCUS_IN(Keyboard.KEY_N, 'N'),
    FOCUS_OUT(Keyboard.KEY_B, 'B'),
    FOCUS_MODE(Keyboard.KEY_M, 'M'),
    DEBUG(Keyboard.KEY_K, 'K');

    public final int key;
    public final char chara;

    CameraKey(int key, char chara) {
        this.key = key;
        this.chara = chara;
    }

    public boolean isDown() {
        return Keyboard.isKeyDown(this.key);
    }

    /** 押した時に 1 回だけ */
    public boolean isPressed() {
        if (CameraKeySet.PREV_KEY != this.key) {
            if (this.isDown()) {
                CameraKeySet.PREV_KEY = this.key;
                return true;
            }
        } else if (!this.isDown()) {
            CameraKeySet.PREV_KEY = 0;
        }
        return false;
    }
}
