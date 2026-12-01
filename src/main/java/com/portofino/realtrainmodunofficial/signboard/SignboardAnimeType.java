package com.portofino.realtrainmodunofficial.signboard;

/** jp.ngt.rtm.block.tt.SignboardText.AnimeType */
public enum SignboardAnimeType {
    /** display */
    NONE,
    /** animeSpeed seconds 1 */
    SCROLL,
    /** '|' multiple animeSpeed seconds */
    SWITCH,
    /** animeSpeed seconds */
    FLASH,
    /** implementation ( ) NONE same */
    FLAP;

    public static SignboardAnimeType byOrdinal(int ordinal) {
        SignboardAnimeType[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : SWITCH;
    }
}
