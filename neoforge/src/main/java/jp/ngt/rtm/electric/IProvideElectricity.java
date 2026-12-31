package jp.ngt.rtm.electric;

/** 信号を出せる物 */
public interface IProvideElectricity {
    int getElectricity();

    void setElectricity(int x, int y, int z, int level);
}
