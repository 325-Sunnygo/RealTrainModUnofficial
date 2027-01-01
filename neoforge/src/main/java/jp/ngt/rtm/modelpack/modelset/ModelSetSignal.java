package jp.ngt.rtm.modelpack.modelset;

import jp.ngt.rtm.modelpack.cfg.SignalConfig;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 信号機の ModelSet */
public class ModelSetSignal extends ModelSetBase<SignalConfig> {
    private static final Pattern SIGNAL = Pattern.compile("S\\((.+?)\\)");
    private static final Pattern INTERVAL = Pattern.compile("I\\((.+?)\\)");
    private static final Pattern PARTS = Pattern.compile("P\\((.+?)\\)");

    public final int maxSignalLevel;

    public ModelSetSignal() {
        super();
        this.maxSignalLevel = 0;
    }

    public ModelSetSignal(SignalConfig config) {
        super(config);
        if (config.maxSignalLevel == 0) {
            config.maxSignalLevel = config.lights == null ? 6
                : Arrays.stream(parseLightParts(config.lights)).mapToInt(light -> light.signalLevel).filter(level -> level >= 0).max().orElse(0);
        }
        this.maxSignalLevel = config.maxSignalLevel;
    }

    @Override public SignalConfig getDummyConfig() { return SignalConfig.getDummyConfig(); }

    /** 番号の順 */
    public static LightParts[] parseLightParts(String[] lines) {
        return Arrays.stream(lines).map(line -> new LightParts(Integer.parseInt(find(line, SIGNAL)),
            Integer.parseInt(find(line, INTERVAL)), find(line, PARTS).split(" "))).sorted().toArray(LightParts[]::new);
    }

    private static String find(String line, Pattern pattern) {
        Matcher matcher = pattern.matcher(line);
        return matcher.find() ? matcher.group(1) : "";
    }

    public static class LightParts implements Comparable<LightParts> {
        public final int signalLevel;
        public final int interval;
        public final String[] parts;

        public LightParts(int signalLevel, int interval, String[] parts) {
            this.signalLevel = signalLevel;
            this.interval = interval;
            this.parts = parts;
        }

        @Override public int compareTo(LightParts other) { return this.signalLevel - other.signalLevel; }
    }
}
