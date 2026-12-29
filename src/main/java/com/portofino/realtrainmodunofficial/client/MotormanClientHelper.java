package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.client.screen.MotormanScreen;
import net.minecraft.client.Minecraft;

/** driving (EntityMotorman) clientprocessing */
public final class MotormanClientHelper {

    private MotormanClientHelper() {
    }

    /** しゃがみ右クリック */
    public static void openSkinScreen(jp.ngt.rtm.entity.npc.EntityMotorman motorman) {
        Minecraft.getInstance().setScreen(new com.portofino.realtrainmodunofficial.client.screen.MotormanSkinScreen(motorman));
    }

    /** */
    public static void openMacroScreen(int entityId) {
        MotormanScreen.open(entityId);
    }
}
