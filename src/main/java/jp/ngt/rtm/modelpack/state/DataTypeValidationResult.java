package jp.ngt.rtm.modelpack.state;

public record DataTypeValidationResult(DataEntry<?> entry, String error) {
    public boolean isValid() {
        return this.error == null;
    }

    public DataEntry<?> getEntry() {
        return this.entry;
    }

    public String getError() {
        return this.error;
    }
}
