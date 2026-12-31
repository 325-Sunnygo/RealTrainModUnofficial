package com.portofino.realtrainmodunofficial.client;

import com.portofino.realtrainmodunofficial.client.screen.MotormanScreen;

/** 運転士の画面を開く */
public final class MotormanClientHelper {

    private MotormanClientHelper() {
    }

    public static void openMacroScreen(int entityId) {
        MotormanScreen.open(entityId);
    }
}
