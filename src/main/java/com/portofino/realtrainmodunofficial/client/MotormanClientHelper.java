package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.client.screen.MotormanScreen;
import net.minecraft.client.Minecraft;

/** driving (EntityMotorman) clientprocessing */
public final class MotormanClientHelper {

    private MotormanClientHelper() {
    }

    /** */
    public static void openMacroScreen(int entityId) {
        Minecraft.getInstance().setScreen(new MotormanScreen(entityId));
    }
}
