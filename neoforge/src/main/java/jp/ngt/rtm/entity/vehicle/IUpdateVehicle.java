package jp.ngt.rtm.entity.vehicle;

/** 車両と一緒に動く物 (走行音) */
public interface IUpdateVehicle {
    void update();

    void onModelChanged();
}
