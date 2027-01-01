package jp.ngt.mccompat.forge;

/** 旧 Property。設定 1 つ */
@SuppressWarnings("unused")
public final class Property {
    final char type;
    String comment = "";
    private final String name, fallback;
    private String value;
    private boolean changed;

    Property(char type, String name, String value, String fallback) {
        this.type = type;
        this.name = name;
        this.value = value;
        this.fallback = fallback;
    }

    public String getName() { return this.name; }
    public String getString() { return this.value; }
    public String getDefault() { return this.fallback; }
    public boolean hasChanged() { return this.changed; }
    void saved() { this.changed = false; }
    public boolean getBoolean() { return Boolean.parseBoolean(this.value); }
    public boolean getBoolean(boolean otherwise) { return this.value.equalsIgnoreCase("true") || !this.value.equalsIgnoreCase("false") && otherwise; }
    public int getInt() { return this.getInt(Integer.parseInt(this.fallback)); }
    public double getDouble() { return this.getDouble(Double.parseDouble(this.fallback)); }

    public int getInt(int otherwise) {
        try {
            return Integer.parseInt(this.value);
        } catch (NumberFormatException e) {
            return otherwise;
        }
    }

    public double getDouble(double otherwise) {
        try {
            return Double.parseDouble(this.value);
        } catch (NumberFormatException e) {
            return otherwise;
        }
    }

    /** 整数の設定は小数を付けずに残す */
    public void set(Object value) {
        String text = this.type == 'I' && value instanceof Number number ? String.valueOf(number.intValue()) : String.valueOf(value);
        this.changed |= !text.equals(this.value);
        this.value = text;
    }

    public void setValue(Object value) { this.set(value); }
}
