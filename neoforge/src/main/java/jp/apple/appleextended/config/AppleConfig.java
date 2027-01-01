package jp.apple.appleextended.config;

import jp.ngt.ngtlib.io.NGTLog;
import jp.ngt.rtm.RTMConfig;
import net.neoforged.fml.loading.FMLPaths;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** AppleExtended の設定 (config/appleextended.cfg)。聞こえる距離は RTM.cfg と共通 */
public final class AppleConfig {
    public static final String CATEGORY_CONTROL = "control";
    public static final String CATEGORY_SECURITY = "security";
    public static final String CATEGORY_SOUND = "sound";
    public static final String CATEGORY_SOUND_RANGE = "sound_range";
    public static final String CATEGORY_RENDER = "render";

    /** A/D で段を送る間隔 [tick]。0 で使わない */
    public static int notchRepeatInterval = 1;
    public static boolean enableBlockChangeLog = true;
    public static boolean enableTrainSafety = true;
    public static boolean enableJointSound = true;
    public static boolean enableNotchSound = true;
    public static boolean enableCantCamera = true;
    public static boolean enableSmoothLight = true;
    public static boolean enableBodySway = true;

    /** オンオフの項目 1 つ */
    public record Flag(String name, String category, String comment, BooleanSupplier value, Consumer<Boolean> setter) {
    }

    public static final List<Flag> FLAGS = List.of(
        new Flag("enableBlockChangeLog", CATEGORY_SECURITY, "ブロックの設置と破壊を AppleLib/log に残す",
            () -> enableBlockChangeLog, value -> enableBlockChangeLog = value),
        new Flag("enableTrainSafety", CATEGORY_SECURITY, "レールを外れた列車を止めて運転士に知らせる",
            () -> enableTrainSafety, value -> enableTrainSafety = value),
        new Flag("enableJointSound", CATEGORY_SOUND, "ジョイント音",
            () -> enableJointSound, value -> enableJointSound = value),
        new Flag("enableNotchSound", CATEGORY_SOUND, "ノッチ操作の音",
            () -> enableNotchSound, value -> enableNotchSound = value),
        new Flag("enableCantCamera", CATEGORY_RENDER, "カントに合わせて視点を傾ける",
            () -> enableCantCamera, value -> enableCantCamera = value),
        new Flag("enableSmoothLight", CATEGORY_RENDER, "車体の前後で明るさをなめらかに変える",
            () -> enableSmoothLight, value -> enableSmoothLight = value),
        new Flag("enableBodySway", CATEGORY_RENDER, "車体の揺れ",
            () -> enableBodySway, value -> enableBodySway = value));

    private static Path path;

    static {
        init(FMLPaths.CONFIGDIR.get().resolve("appleextended.cfg").toFile());
    }

    private AppleConfig() {
    }

    public static float getRunningSoundRange() {
        return RTMConfig.trainRunningSoundRange;
    }

    public static float getCrossingSoundRange() {
        return RTMConfig.crossingGateSoundRange;
    }

    public static float getHornSoundRange() {
        return RTMConfig.trainHornSoundRange;
    }

    /** 本家の書き方で読む */
    public static void init(File file) {
        path = file.toPath();
        try {
            for (String line : Files.isRegularFile(path) ? Files.readAllLines(path) : List.<String>of()) {
                String text = line.trim();
                for (Flag flag : FLAGS) {
                    if (text.startsWith("B:" + flag.name + "=")) {
                        flag.setter.accept(!text.endsWith("=false"));
                    }
                }
                if (text.startsWith("I:notchRepeatInterval=")) {
                    try {
                        notchRepeatInterval = Math.clamp(Integer.parseInt(text.substring(text.indexOf('=') + 1).trim()), 0, 20);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (IOException e) {
            NGTLog.debug("[AppleConfig] %s", e);
        }
        save();
    }

    /** load: 先に読み直す */
    public static void sync(boolean load) {
        if (load) {
            init(path.toFile());
        } else {
            save();
        }
    }

    /** 中身が変わる時だけ書く */
    public static void save() {
        List<String> lines = new ArrayList<>(List.of(CATEGORY_CONTROL + " {",
            "    # A/D でノッチを送る間隔 [tick]。0 で使わない", "    I:notchRepeatInterval=" + notchRepeatInterval, "}"));
        String category = null;
        for (Flag flag : FLAGS) {
            if (!flag.category.equals(category)) {
                if (category != null) {
                    lines.add("}");
                }
                category = flag.category;
                lines.add("");
                lines.add(category + " {");
            }
            lines.add("    # " + flag.comment);
            lines.add("    B:" + flag.name + "=" + flag.value.getAsBoolean());
        }
        lines.add("}");
        try {
            if (!Files.isRegularFile(path) || !Files.readAllLines(path).equals(lines)) {
                Files.createDirectories(path.toAbsolutePath().getParent());
                Files.write(path, lines);
            }
        } catch (IOException e) {
            NGTLog.debug("[AppleConfig] %s", e);
        }
    }

    /** 設定で止めた音か */
    public static boolean isBlocked(String path) {
        return !enableJointSound && (path.contains("train.joint") || path.contains("train/joint"))
            || !enableNotchSound && (path.contains("train.lever") || path.contains("train/lever"));
    }
}
