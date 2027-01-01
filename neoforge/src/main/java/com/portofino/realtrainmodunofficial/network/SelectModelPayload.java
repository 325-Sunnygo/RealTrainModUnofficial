package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import com.portofino.realtrainmodunofficial.compat.LegacyItemStackBridge;
import io.netty.buffer.ByteBuf;
import jp.ngt.rtm.item.ItemRail;
import jp.ngt.rtm.rail.util.RailProperty;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** アイテムのモデル選択 (C→S) */
public record SelectModelPayload(String modelId, String dataMapValue, String customName, int color,boolean autoSplit)
        implements CustomPacketPayload {
    public static final Type<SelectModelPayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "select_model")
    );
    public static final StreamCodec<ByteBuf, SelectModelPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        SelectModelPayload::modelId,
        ByteBufCodecs.STRING_UTF8,
        SelectModelPayload::dataMapValue,
        ByteBufCodecs.STRING_UTF8,
        SelectModelPayload::customName,
        ByteBufCodecs.INT,
        SelectModelPayload::color,
        ByteBufCodecs.BOOL,
        SelectModelPayload::autoSplit,
        SelectModelPayload::new
    );

    public SelectModelPayload(String modelId,String dataMapValue,String customName,int color) {this(modelId,dataMapValue,customName,color,true);}

    public SelectModelPayload(String modelId) {
        this(modelId, "", "", 0xFFFFFF);
    }

    public SelectModelPayload(String modelId, String dataMapValue) {
        this(modelId, dataMapValue, "", 0xFFFFFF);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(SelectModelPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            String safeModelId = payload.modelId() == null ? "" : payload.modelId();
            String safeDataMap = payload.dataMapValue() == null ? "" : payload.dataMapValue();
            String safeName = payload.customName() == null ? "" : payload.customName();
            int color = payload.color();

            com.portofino.realtrainmodunofficial.vehicle.ServerVehicleSelection.set(player.getUUID(), safeModelId);

            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                if (stack.getItem() instanceof com.portofino.realtrainmodunofficial.item.ModelSelectableItem) {
                    RailProperty rail = stack.getItem() instanceof ItemRail ? ItemRail.getProperty(stack) : null;
                    LegacyItemStackBridge.setSelectedModelData(stack, safeModelId, safeDataMap, safeName, color);
                    if (stack.getItem() instanceof ItemRail) {
                        RailProperty before = rail == null ? ItemRail.getDefaultProperty() : rail; // 道床はそのまま
                        ItemRail.writePropToItem(new RailProperty(safeModelId, before.block, before.blockMetadata,
                            before.blockHeight, payload.autoSplit()), stack);
                    }
                    break;
                }
            }
        });
    }
}
