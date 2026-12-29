package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.client.screen.MotormanScreen;

/** driving (EntityMotorman) clientprocessing */
public final class MotormanClientHelper {

    private MotormanClientHelper() {
    }

    /** */
    public static void openMacroScreen(int entityId) {
        MotormanScreen.open(entityId);
    }
}
