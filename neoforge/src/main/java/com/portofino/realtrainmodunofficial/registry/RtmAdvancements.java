package com.portofino.realtrainmodunofficial.registry;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** 本家の実績 */
public final class RtmAdvancements {
    public static final String START_IRON_MAKING = "start_iron_making", GET_STEEL = "get_steel", START_IRON_MAKING_2 = "start_iron_making2",
        BUILD_CONVERTER = "build_converter", LAY_RAIL = "lay_rail", RIDE_TRAIN = "ride_train", ACCIDENTS_WILL_HAPPEN = "accidents_will_happen";

    private RtmAdvancements() {
    }

    /** サーバーのプレイヤーでなければ何もしない */
    public static void grant(Object player, String name) {
        if (!(player instanceof ServerPlayer target)) {
            return;
        }
        AdvancementHolder holder = target.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "rtm/" + name));
        if (holder != null) {
            for (String criterion : target.getAdvancements().getOrStartProgress(holder).getRemainingCriteria()) {
                target.getAdvancements().award(holder, criterion);
            }
        }
    }
}
