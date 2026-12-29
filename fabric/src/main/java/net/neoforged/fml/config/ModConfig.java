package net.neoforged.fml.config;

/** 登録された設定。値の保存先は本体が扱う RTM.cfg。 */
public record ModConfig(Type type, Object spec) {
    public enum Type { COMMON, CLIENT, SERVER, STARTUP }

    public Object getSpec() {
        return spec;
    }
}
