package jp.ngt.rtm.gui;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.world.entity.player.Player;

/** 運転台を開いている間の openContainer */
public final class ContainerTrainControlPanel {
    public final EntityTrainBase train;
    public final Player player;

    public ContainerTrainControlPanel(EntityTrainBase train, Player player) {
        this.train = train;
        this.player = player;
    }

    /** 1.12.2 の名前 */
    public EntityTrainBase getVehicle() {
        return this.train;
    }
}
