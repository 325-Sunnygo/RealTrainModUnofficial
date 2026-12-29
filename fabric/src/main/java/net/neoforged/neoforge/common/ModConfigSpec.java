package net.neoforged.neoforge.common;

import java.util.List;
import java.util.function.Supplier;

/** 設定項目の入れ物。値の範囲確認と保存は本体の RTMConfigOptions (RTM.cfg) が行う。 */
public final class ModConfigSpec {
    private ModConfigSpec() {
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
        public Builder comment(String... comment) {
            return this;
        }

        public Builder push(String path) {
            return this;
        }

        public Builder pop() {
            return this;
        }

        public <T> ConfigValue<T> define(List<String> path, T value) {
            return new ConfigValue<>(value);
        }

        public <T extends Comparable<? super T>> ConfigValue<T> defineInRange(List<String> path, T value, double min, double max) {
            return new ConfigValue<>(value);
        }

        public ModConfigSpec build() {
            return new ModConfigSpec();
        }
    }
}
