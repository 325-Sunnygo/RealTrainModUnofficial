package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.rtm.modelpack.state.DataMap;

import java.util.Arrays;

/** all config , JSON from load use */
public abstract class ResourceConfig {
    /** name priority for */
    public short version;

    public boolean useCustomColor;

    /** search fortag */
    public String tags;

    /** DataMap defaultvalue */
    public DMInitValue[] defaultValues;
    @Deprecated
    public String defaultData;

    /** Resource , */
    public abstract String getName();

    /** Config initialization */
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
            return "rtm:" + path;// ドメイン未指定のファイルパスがminecraftドメインと解釈されないように
        }
        return path;
    }

    public static class DMInitValue {
        public String type;
        public String key;
        public String value;
        /** List */
        public String elementType;
        /** List initial value */
        public String[] values;
        /** List count */
        public Integer minItems;
        public Integer maxItems;
        /** input */
        public String[] suggestions;
        /** [min, max] */
        public double[] minmax;
        /** [start, contains, end] */
        public String[] pattern;
    }
}
