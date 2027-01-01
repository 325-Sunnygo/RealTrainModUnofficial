package jp.ngt.rtm;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.world.item.CreativeModeTab;

/** 本家のクリエイティブタブ */
public final class CreativeTabRTM {
    public static final CreativeModeTab tabRailway = RealTrainModUnofficial.MAIN_TAB.get();
    public static final CreativeModeTab tabIndustry = RealTrainModUnofficial.INDUSTRY_TAB.get();
    public static final CreativeModeTab tabRTMTools = RealTrainModUnofficial.TOOLS_TAB.get();

    // 1.12.2 の名前
    public static final CreativeModeTab RAILWAY = tabRailway, INDUSTRY = tabIndustry, TOOLS = tabRTMTools;

    private CreativeTabRTM() {
    }
}
