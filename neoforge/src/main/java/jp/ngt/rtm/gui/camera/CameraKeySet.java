package jp.ngt.rtm.gui.camera;

/** 値を上げ下げする 2 つのキー */
public class CameraKeySet {
    public static final CameraKeySet ZOOM = new CameraKeySet(CameraKey.ZOOM_IN, CameraKey.ZOOM_OUT, 1.0F, 30.0F, 0.05F);
    public static final CameraKeySet SENSITIVITY = new CameraKeySet(CameraKey.SENSIT_UP, CameraKey.SENSIT_DOWN, 0.0F, 1.0F, 0.01F);
    public static final CameraKeySet FOCUS = new CameraKeySet(CameraKey.FOCUS_IN, CameraKey.FOCUS_OUT, 0.0F, 1.0F, 0.005F);
    public static int PREV_KEY;

    private final CameraKey up, down;
    private final float min, max, increment;

    public CameraKeySet(CameraKey up, CameraKey down, float min, float max, float increment) {
        this.up = up;
        this.down = down;
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    public float updateValue(float value) {
        if (this.up.isDown()) {
            value = Math.min(value + this.increment, this.max);
        }
        if (this.down.isDown()) {
            value = Math.max(value - this.increment, this.min);
        }
        return value;
    }
}
