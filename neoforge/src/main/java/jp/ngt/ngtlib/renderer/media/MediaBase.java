package jp.ngt.ngtlib.renderer.media;

import jp.ngt.ngtlib.renderer.GL11Facade;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/** 画面に映す物 (1.12.2) */
public abstract class MediaBase {
    private static final Map<MediaType, Map<String, MediaBase>> ALL_MEDIA = new EnumMap<>(MediaType.class);

    public abstract void render(float width, float height, boolean fitAspectRatio);

    public abstract void exit();

    public void bindTexture(int texture) {
        GL11Facade.glBindTexture(GL11Facade.GL_TEXTURE_2D, texture);
    }

    /** 出せない種類なら null */
    public static MediaBase getMedia(MediaType type, String key) {
        return ALL_MEDIA.computeIfAbsent(type, t -> new HashMap<>()).computeIfAbsent(key, k -> switch (type) {
            case PICTURE -> Picture.create(k);
            case EBB -> new ElectricBulletinBoard(k);
            // カメラと X は外部の物が要る。画面の取り込みは今の Minecraft ではできない
            case CAMERA, CAPTURE, TWEET, MAP -> null;
        });
    }

    public static void clear() {
        ALL_MEDIA.values().forEach(map -> map.values().forEach(MediaBase::exit));
        ALL_MEDIA.clear();
    }

    public enum MediaType {
        PICTURE,
        CAMERA,
        CAPTURE,
        TWEET,
        MAP,
        EBB
    }
}
