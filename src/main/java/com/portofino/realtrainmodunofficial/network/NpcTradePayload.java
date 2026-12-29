package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.menu.NpcMenu;
import io.netty.buffer.ByteBuf;
import jp.ngt.rtm.entity.npc.EntityNPC;
import jp.ngt.rtm.entity.npc.Menu;
import jp.ngt.rtm.entity.npc.MenuEntry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** 開いている NPC 画面での売買。menu は持ち主がお品書きを書き換えるときだけ使う。 */
public record NpcTradePayload(int action, int index, int count, String menu) implements CustomPacketPayload {
    public static final int TRADE = 0;
    public static final int SET_MENU = 1;

    public static final Type<NpcTradePayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "npc_trade"));

    public static final StreamCodec<ByteBuf, NpcTradePayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, NpcTradePayload::action,
        ByteBufCodecs.VAR_INT, NpcTradePayload::index,
        ByteBufCodecs.VAR_INT, NpcTradePayload::count,
        ByteBufCodecs.STRING_UTF8, NpcTradePayload::menu,
        NpcTradePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(NpcTradePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)
                    || !(player.containerMenu instanceof NpcMenu container) || !container.stillValid(player)) {
                return;
            }
            EntityNPC npc = container.findNpc(player.level());
            if (payload.action() == SET_MENU) {
                if (npc.isOwnedBy(player)) {
                    npc.setMenu(payload.menu());
                }
                return;
            }
            Menu menu = new Menu(npc.getMenu(), npc.getRole(), player.registryAccess());
            if (npc.getRole() == EntityNPC.Role.BUYER) {
                container.sell(player, menu);
            } else if (npc.getRole() == EntityNPC.Role.SALESPERSON) {
                MenuEntry entry = menu.get(payload.index());
                if (entry != null && payload.count() > 0 && payload.count() <= entry.maxCount) {
                    container.buy(player, entry, payload.count());
                }
            }
        });
    }
}
