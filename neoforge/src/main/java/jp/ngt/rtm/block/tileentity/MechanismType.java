package jp.ngt.rtm.block.tileentity;

/** 機構の種類 (1.12.2) */
public enum MechanismType {
    POWER(true),
    TRANSMISSION(true),
    GEAR(false),
    PULLEY(false);

    public final boolean useRS;

    MechanismType(boolean useRS) {
        this.useRS = useRS;
    }
}
