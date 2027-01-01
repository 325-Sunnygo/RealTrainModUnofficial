package jp.ngt.rtm.modelpack.cfg;

import jp.ngt.rtm.modelpack.state.DataEntry;

/** 検査に通った値 */
public record ValidatedDataFormValue(String key, DataEntry<?> entry) {
    public String getKey() {
        return this.key;
    }

    public DataEntry<?> getEntry() {
        return this.entry;
    }

    public String component1() {
        return this.key;
    }

    public DataEntry<?> component2() {
        return this.entry;
    }

    public ValidatedDataFormValue copy(String key, DataEntry<?> entry) {
        return new ValidatedDataFormValue(key, entry);
    }
}
