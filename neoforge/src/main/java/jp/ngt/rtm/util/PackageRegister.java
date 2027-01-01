package jp.ngt.rtm.util;

/** スクリプトの importPackage 用 */
public class PackageRegister {
    public Package getPackage(String name) {
        return this.getClass().getClassLoader().getDefinedPackage(name);
    }
}
