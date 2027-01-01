package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.rtm.modelpack.state.DataMap;

import java.util.Arrays;

/** JSON の共通部分 */
public abstract class ResourceConfig {
    public short version;

    public boolean useCustomColor;

    public String tags;

    public DMInitValue[] defaultValues;
    @Deprecated
    public String defaultData;

    public abstract String getName();

    public void init() {
        if (this.defaultValues == null && this.defaultData != null) {
            String[][] array = DataMap.convertArg(this.defaultData);
            this.defaultValues = Arrays.stream(array).map(data -> {
                DMInitValue dmiv = new DMInitValue();
                dmiv.key = data[0];
                dmiv.type = data[1];
                dmiv.value = data[2];
                return dmiv;
            }).toArray(DMInitValue[]::new);
        }
    }

    protected String fixSoundPath(String path) {
        if (path == null || path.length() == 0) {
            return null;
        } else if (!path.contains(":")) {
            return "rtm:" + path; // ドメインを省くと rtm
        }
        return path;
    }

    public static class DMInitValue {
        public String type;
        public String key;
        public String value;
        public String elementType;
        public String[] values;
        public Integer minItems;
        public Integer maxItems;
        public String[] suggestions;
        public double[] minmax;
        public String[] pattern;

        public DMInitValue() {
        }

        public DMInitValue(ResourceConfig outer) {
        }
    }
}
