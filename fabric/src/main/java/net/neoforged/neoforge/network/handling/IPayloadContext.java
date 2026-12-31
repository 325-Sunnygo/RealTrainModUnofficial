package net.neoforged.neoforge.network.handling;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/** 受信の情報 */
public interface IPayloadContext {
    /** S→C なら自分、C→S なら送信者 */
    Player player();

    /** メインスレッドで実行 */
    void enqueueWork(Runnable work);

    /** 送り返す */
    void reply(CustomPacketPayload payload);
}
