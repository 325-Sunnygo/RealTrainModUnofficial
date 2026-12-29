package jp.apple.appleextended;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/** 編成エディタの保存 (画面 → サーバー)。export なら編成アイテムを渡す。 */
public record TrainPlacerPayload(BlockPos pos, List<FormationCar> cars, String name, boolean export)
        implements CustomPacketPayload {
    public static final int MAX_NAME = 32;
    public static final Type<TrainPlacerPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("artpe", "train_placer"));
    public static final StreamCodec<ByteBuf, TrainPlacerPayload> STREAM_CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC, TrainPlacerPayload::pos,
        FormationCar.LIST_CODEC, TrainPlacerPayload::cars,
        ByteBufCodecs.stringUtf8(MAX_NAME), TrainPlacerPayload::name,
        ByteBufCodecs.BOOL, TrainPlacerPayload::export,
        TrainPlacerPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void handle(TrainPlacerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (!AppleExtended.canEdit(player, payload.pos)
                    || !(player.level().getBlockEntity(payload.pos) instanceof TrainPlacerBlockEntity placer)) {
                return;
            }
            placer.setCars(payload.cars);
            List<FormationCar> selected = payload.cars.stream().filter(car -> !car.model().isEmpty()).toList();
            if (payload.export && !selected.isEmpty()) {
                ItemStack stack = FormationItem.create(selected, payload.name);
                if (!player.getInventory().add(stack)) {
                    player.drop(stack, false);
                }
            }
        });
    }
}
