package jp.ngt.rtm.modelpack.state;

/** 検査の結果 */
public record DataTypeValidationResult(DataEntry<?> entry, String error) {
    public DataTypeValidationResult() {
        this(null, null);
    }

    public boolean isValid() {
        return this.error == null;
    }

    public DataEntry<?> getEntry() {
        return this.entry;
    }

    public String getError() {
        return this.error;
    }

    public DataEntry<?> component1() {
        return this.entry;
    }

    public String component2() {
        return this.error;
    }

    public DataTypeValidationResult copy(DataEntry<?> entry, String error) {
        return new DataTypeValidationResult(entry, error);
    }
}
