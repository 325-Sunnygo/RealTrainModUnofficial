package com.portofino.realtrainmodunofficial.signboard;

/** 看板の文字の動き */
public enum SignboardAnimeType {
    NONE,
    SCROLL,
    SWITCH,
    FLASH,
    FLAP;

    public static SignboardAnimeType byOrdinal(int ordinal) {
        SignboardAnimeType[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : SWITCH;
    }
}
