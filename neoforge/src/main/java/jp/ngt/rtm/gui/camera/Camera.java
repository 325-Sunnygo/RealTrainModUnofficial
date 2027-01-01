package jp.ngt.rtm.gui.camera;

import com.portofino.realtrainmodunofficial.client.camera.RtmCamera;
import net.minecraft.client.Minecraft;

/** カメラの倍率・残像・ピント */
public final class Camera {
    public static final Camera INSTANCE = new Camera();

    private Camera() {
    }

    public void off() {
        RtmCamera.INSTANCE.close();
    }

    /** 効果は RtmCamera が描く */
    public void render(Object minecraft, Object event, int width, int height) {
        RtmCamera.INSTANCE.setActive(true);
    }

    public void updateKeyState() {
        RtmCamera.INSTANCE.tick(Minecraft.getInstance());
    }

    /** 設定の画角への倍率 */
    public float getFov() {
        double fov = Minecraft.getInstance().options.fov().get();
        return (float) (RtmCamera.INSTANCE.computeFov(fov) / fov);
    }
}
