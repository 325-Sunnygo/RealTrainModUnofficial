package jp.ngt.rtm.modelpack.cfg;

import java.util.List;

/** 入力画面の検査の結果 */
public record DataFormValidationResult(List<ValidatedDataFormValue> values, String error) {
    public DataFormValidationResult() {
        this(List.of(), null);
    }

    static DataFormValidationResult invalid(String error) {
        return new DataFormValidationResult(List.of(), error);
    }

    public boolean isValid() {
        return this.error == null;
    }

    public List<ValidatedDataFormValue> getValues() {
        return this.values;
    }

    public String getError() {
        return this.error;
    }

    public List<ValidatedDataFormValue> component1() {
        return this.values;
    }

    public String component2() {
        return this.error;
    }

    public DataFormValidationResult copy(List<ValidatedDataFormValue> values, String error) {
        return new DataFormValidationResult(values, error);
    }
}
