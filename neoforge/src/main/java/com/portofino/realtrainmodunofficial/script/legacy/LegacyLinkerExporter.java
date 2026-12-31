package com.portofino.realtrainmodunofficial.script.legacy;

import jdk.dynalink.linker.GuardingDynamicLinker;
import jdk.dynalink.linker.GuardingDynamicLinkerExporter;

import java.util.List;

/** Nashorn へ LegacyLinker を渡す */
public final class LegacyLinkerExporter extends GuardingDynamicLinkerExporter {
    @Override
    public List<GuardingDynamicLinker> get() {
        return List.of(new LegacyLinker());
    }
}
