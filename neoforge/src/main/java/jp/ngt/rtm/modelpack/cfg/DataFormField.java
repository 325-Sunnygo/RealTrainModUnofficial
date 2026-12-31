package jp.ngt.rtm.modelpack.cfg;

/** 設定画面の 1 項目 */
public class DataFormField {
    public String key = "";
    public String label = "";
    /** あれば説明文だけ */
    public String text = "";
    public int row;
    public int column;
    public int columnSpan = 1;
    public int rowSpan = 1;

    public String resolvedKey() { return this.key == null ? "" : this.key; }
    public String resolvedLabel() { return this.label == null || this.label.isEmpty() ? this.resolvedKey() : this.label; }
    public String resolvedText() { return this.text == null ? "" : this.text; }
    public boolean isTextElement() { return this.text != null && !this.text.isEmpty(); }
}
