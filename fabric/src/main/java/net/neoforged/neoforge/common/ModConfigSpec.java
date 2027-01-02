package net.neoforged.neoforge.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** 設定項目の入れ物 */
public final class ModConfigSpec {
    private final Values values;

    private ModConfigSpec(Values values) {
        this.values = values;
    }

    public Values getValues() {
        return this.values;
    }

    /** 経路 → 項目 */
    public static final class Values {
        private final Map<List<String>, ConfigValue<?>> byPath = new HashMap<>();

        @SuppressWarnings("unchecked")
        public <T> T get(List<String> path) {
            return (T) this.byPath.get(path);
        }
    }

    public boolean isLoaded() {
        return true;
    }

    public void save() {
    }

    public static class ConfigValue<T> implements Supplier<T> {
        private volatile T value;

        ConfigValue(T value) {
            this.value = value;
        }

        @Override
        public T get() {
            return value;
        }

        public void set(T value) {
            this.value = value;
        }
    }

    public static class Builder {
        private final Values values = new Values();
        private final List<String> pushed = new ArrayList<>();

        public Builder comment(String... comment) {
            return this;
        }

        public Builder push(String path) {
            this.pushed.add(path);
            return this;
        }

        public Builder pop() {
            this.pushed.remove(this.pushed.size() - 1);
            return this;
        }

        public <T> ConfigValue<T> define(List<String> path, T value) {
            ConfigValue<T> defined = new ConfigValue<>(value);
            List<String> full = new ArrayList<>(this.pushed);
            full.addAll(path);
            this.values.byPath.put(List.copyOf(full), defined);
            return defined;
        }

        public <T extends Comparable<? super T>> ConfigValue<T> defineInRange(List<String> path, T value, double min, double max) {
            return this.define(path, value);
        }

        public ModConfigSpec build() {
            return new ModConfigSpec(this.values);
        }
    }
}
