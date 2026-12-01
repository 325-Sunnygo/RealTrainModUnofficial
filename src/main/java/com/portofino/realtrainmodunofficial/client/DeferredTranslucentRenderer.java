package com.portofino.realtrainmodunofficial.client;

/** rendering vehicle/ */
public final class DeferredTranslucentRenderer {

    private static Object currentVehicle;

    private DeferredTranslucentRenderer() {
    }

    /** vehiclerendering start/end call (finally null return ) */
    public static void setCurrentVehicle(Object entity) {
        currentVehicle = entity;
    }

    /** rendering vehicle ( null) */
    public static Object currentVehicle() {
        return currentVehicle;
    }
}
