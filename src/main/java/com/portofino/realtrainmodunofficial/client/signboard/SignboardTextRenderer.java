package com.portofino.realtrainmodunofficial.client.signboard;

import com.portofino.realtrainmodunofficial.client.signboard.tt.StationTimeTable;
import com.portofino.realtrainmodunofficial.signboard.SignboardAnimeType;
import com.portofino.realtrainmodunofficial.signboard.SignboardText;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** SignboardText rendering/ (clientdedicated) */
public final class SignboardTextRenderer {
    private static final Map<SignboardText, SignboardTextRenderer> CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final float TO_SEC = 0.001F;
    /** height(px) UV width calculate */
    private static final float IMAGE_SIZE = SignboardText.IMAGE_SIZE;

    /** display '|' mode train string + */
    private FontImage[] images = new FontImage[0];
    /** images key */
    private String builtKey = "";
    /** images set */
    private String builtTtSetting = "";
    /** images FontImage cache */
    private int builtGeneration = -1;
    private StationTimeTable stationTimeTable;

    private int index;
    private long prevTime;
    private float prevMinU;

    private SignboardTextRenderer() {
    }

    /** frame inner return */
    public static Frame frameFor(SignboardText text, String ttSetting) {
        return CACHE.computeIfAbsent(text, k -> new SignboardTextRenderer()).nextFrame(text, ttSetting);
    }

    private Frame nextFrame(SignboardText text, String ttSetting) {
        rebuildIfNeeded(text, ttSetting);
        FontImage image = current(text);
        if (image == null || !image.isReady()) {
            return Frame.HIDDEN;
        }

        float minU = 0.0F;
        float maxU = 1.0F;
        float quadWidth = text.width;
        long time = System.currentTimeMillis();
        float difSec = (time - prevTime) * TO_SEC;
        boolean visible = true;

        if (text.animeType == SignboardAnimeType.SCROLL) {
            // Legacy behavior.
            float u = prevMinU + difSec / Math.max(0.001F, text.animeSpeed);
            minU = u % 1.0F;
            float tw = IMAGE_SIZE * text.width / text.size / image.getWidth();
            maxU = minU + tw;
            prevTime = time;
            prevMinU = minU;
        } else if (text.animeType == SignboardAnimeType.FLASH) {
            // Legacy behavior.
            if (difSec >= text.animeSpeed) {
                visible = false;
                if (difSec >= text.animeSpeed * 2.0F) {
                    prevTime = time;
                }
            }
        } else {
            if (text.animeType == SignboardAnimeType.SWITCH && difSec >= text.animeSpeed && images.length > 0) {
                index = (index + 1) % images.length;
                prevTime = time;
                image = current(text);
                if (image == null || !image.isReady()) {
                    return Frame.HIDDEN;
                }
            }
            // Legacy behavior.
            int tw = (int) (IMAGE_SIZE * text.width / text.size);
            maxU = (float) tw / image.getWidth();
            if (maxU > 1.0F) {
                maxU = 1.0F;
                quadWidth = text.size * image.getWidth() / image.getHeight();
            }
        }

        return new Frame(image, minU, maxU, quadWidth, visible);
    }

    private FontImage current(SignboardText text) {
        if (images.length == 0) {
            return null;
        }
        if (stationTimeTable != null) {
            // mode: departure train offset
            int idx = stationTimeTable.getMatchTrainIndex(stationTimeTable.track) + text.getTimeTableOffset();
            if (idx >= images.length) {
                idx = images.length - 1;
            }
            if (idx < 0) {
                idx = 0;
            }
            return images[idx];
        }
        return images[Math.floorMod(index, images.length)];
    }

    private void rebuildIfNeeded(SignboardText text, String ttSetting) {
        String key = text.appearanceKey();
        String tt = ttSetting == null ? "" : ttSetting;
        int generation = FontImage.generation();
        if (key.equals(builtKey) && tt.equals(builtTtSetting) && generation == builtGeneration && images.length > 0) {
            return;
        }
        builtKey = key;
        builtTtSetting = tt;
        builtGeneration = generation;
        index = 0;
        prevTime = System.currentTimeMillis();
        prevMinU = 0.0F;

        if (text.isTimeTableMode()) {
            StationTimeTable stt = StationTimeTable.parse(tt);
            this.stationTimeTable = stt;
            int col = text.getTimeTableColumn();
            int size = stt.getSize();
            FontImage[] built = new FontImage[size + 1];
            for (int i = 0; i < size; i++) {
                String s = stt.getData(i, col);
                built[i] = FontImage.create(s, text.font, text.style, text.color, SignboardText.IMAGE_SIZE);
            }
            // Legacy behavior.
            built[size] = FontImage.create(" ", text.font, text.style, text.color, SignboardText.IMAGE_SIZE);
            this.images = built;
        } else {
            this.stationTimeTable = null;
            String[] parts = text.splitTexts();
            FontImage[] built = new FontImage[parts.length];
            for (int i = 0; i < parts.length; i++) {
                built[i] = FontImage.create(parts[i], text.font, text.style, text.color, SignboardText.IMAGE_SIZE);
            }
            this.images = built;
        }
    }

    /** frame inner */
    public record Frame(FontImage image, float minU, float maxU, float width, boolean visible) {
        static final Frame HIDDEN = new Frame(null, 0.0F, 1.0F, 0.0F, false);

        public boolean shouldDraw() {
            return visible && image != null && image.isReady();
        }
    }
}
