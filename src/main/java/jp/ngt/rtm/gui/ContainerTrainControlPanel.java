package jp.ngt.rtm.gui;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.world.entity.player.Player;

/** 運転台画面を開いている間の player.openContainer。RTMU の運転台はスロットを持たないので情報だけ。 */
public final class ContainerTrainControlPanel {
    public final EntityTrainBase train;
    public final Player player;

    public ContainerTrainControlPanel(EntityTrainBase train, Player player) {
        this.train = train;
        this.player = player;
    }
}
