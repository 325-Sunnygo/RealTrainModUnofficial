package com.portofino.realtrainmodunofficial.script;

/** script importPackage fromreference class (JS frommethodcall) */
public final class LegacyPackageIndexHelper {
    public String[] classesOf(String pkg) {
        String[] classes = LegacyPackageIndex.PACKAGES.get(pkg);
        return classes == null ? new String[0] : classes;
    }
}
