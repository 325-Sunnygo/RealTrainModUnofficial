package com.portofino.realtrainmodunofficial.entity;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import jp.ngt.rtm.entity.train.parts.EntityFloor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.List;

/** (EntityFloor) rear */
@EventBusSubscriber(modid = RealTrainModUnofficial.MODID)
public final class SeatCleanup {
    /** interval (tick) 5 seconds 1 */
    private static final int INTERVAL = 100;

    private static int counter;

    private SeatCleanup() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (++counter < INTERVAL) {
            return;
        }
        counter = 0;
        for (ServerLevel level : event.getServer().getAllLevels()) {
            sweep(level);
        }
    }

    private static void sweep(ServerLevel level) {
        List<? extends EntityFloor> orphans = level.getEntities(
                EntityTypeTest.forClass(EntityFloor.class), EntityFloor::isOrphan);
        for (EntityFloor floor : orphans) {
            floor.discard();
        }
    }
}
