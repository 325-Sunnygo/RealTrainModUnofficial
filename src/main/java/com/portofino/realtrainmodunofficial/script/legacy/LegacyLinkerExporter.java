package com.portofino.realtrainmodunofficial.script.legacy;

import jdk.dynalink.linker.GuardingDynamicLinker;
import jdk.dynalink.linker.GuardingDynamicLinkerExporter;

import java.util.List;

/** Nashorn が起動時に ServiceLoader で見つける、旧メソッド名のリンカー */
public final class LegacyLinkerExporter extends GuardingDynamicLinkerExporter {
    @Override
    public List<GuardingDynamicLinker> get() {
        return List.of(new LegacyLinker());
    }
}
