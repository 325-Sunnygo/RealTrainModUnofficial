package jp.ngt.ngtlib.io;

/** 進み具合を受け取る */
public interface IProgressWatcher {
    void setMaxValue(int id, int value, String label);

    void addMaxValue(int id, int value);

    void setValue(int id, int value, String label);

    void addValue(int id, String label);

    void setText(int id, String label);

    void finish();
}
