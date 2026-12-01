package jp.ngt.rtm.electric;

/** jp.ngt.rtm.electric.IProvideElectricity */
public interface IProvideElectricity {
    /** send signal get */
    int getElectricity();

    /** signalreceive */
    void setElectricity(int x, int y, int z, int level);
}
