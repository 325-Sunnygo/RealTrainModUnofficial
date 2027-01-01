package jp.ngt.rtm;

import com.portofino.realtrainmodunofficial.registry.RtmAdvancements;

/** 本家の実績。func_71064_a(addStat) に渡せる */
public record RTMAchievement(String name) {
    public static final RTMAchievement startIronMaking = new RTMAchievement(RtmAdvancements.START_IRON_MAKING);
    public static final RTMAchievement getSteel = new RTMAchievement(RtmAdvancements.GET_STEEL);
    public static final RTMAchievement startIronMaking2 = new RTMAchievement(RtmAdvancements.START_IRON_MAKING_2);
    public static final RTMAchievement buildConverter = new RTMAchievement(RtmAdvancements.BUILD_CONVERTER);
    public static final RTMAchievement layRail = new RTMAchievement(RtmAdvancements.LAY_RAIL);
    public static final RTMAchievement rideTrain = new RTMAchievement(RtmAdvancements.RIDE_TRAIN);
    public static final RTMAchievement accidentsWillHappen = new RTMAchievement(RtmAdvancements.ACCIDENTS_WILL_HAPPEN);

    public static final String ACHIEVEMENT_PAGE_NAME = "Real Train Mod";
    public static final java.util.List<RTMAchievement> achievementList = java.util.List.of(
        startIronMaking, getSteel, startIronMaking2, buildConverter, layRail, rideTrain, accidentsWillHappen);

    public void grant(Object player) {
        RtmAdvancements.grant(player, this.name);
    }
}
