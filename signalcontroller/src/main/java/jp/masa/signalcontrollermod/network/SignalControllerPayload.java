package jp.masa.signalcontrollermod.network;

import jp.masa.signalcontrollermod.SignalControllerMod;
import jp.masa.signalcontrollermod.SignalType;
import jp.masa.signalcontrollermod.TileEntitySignalController;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/** SignalControllerMod (masa300) : set GUI → serverreflect… */
public record SignalControllerPayload(BlockPos pos, String signalType,
                                      boolean above, boolean last, boolean repeat, boolean reducedSpeed,
                                      List<BlockPos> nextSignal, List<BlockPos> displayPos)
        implements CustomPacketPayload {

    public static final Type<SignalControllerPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SignalControllerMod.MODID, "signal_controller"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SignalControllerPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.pos());
                buf.writeUtf(p.signalType());
                int flags = (p.above() ? 1 : 0) | (p.last() ? 2 : 0) | (p.repeat() ? 4 : 0) | (p.reducedSpeed() ? 8 : 0);
                buf.writeByte(flags);
                buf.writeVarInt(p.nextSignal().size());
                p.nextSignal().forEach(buf::writeBlockPos);
                buf.writeVarInt(p.displayPos().size());
                p.displayPos().forEach(buf::writeBlockPos);
            },
            buf -> {
                BlockPos pos = buf.readBlockPos();
                String type = buf.readUtf();
                int flags = buf.readByte();
                int n = readCount(buf);
                List<BlockPos> next = new ArrayList<>();
                for (int i = 0; i < n; i++) {
                    next.add(buf.readBlockPos());
                }
                int d = readCount(buf);
                List<BlockPos> disp = new ArrayList<>();
                for (int i = 0; i < d; i++) {
                    disp.add(buf.readBlockPos());
                }
                return new SignalControllerPayload(pos, type,
                        (flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, (flags & 8) != 0, next, disp);
            });

    private static final int MAX_POSITIONS = 1024;

    private static int readCount(RegistryFriendlyByteBuf buf) {
        int count = buf.readVarInt();
        if (count < 0 || count > MAX_POSITIONS) {
            throw new io.netty.handler.codec.DecoderException("Too many signal positions: " + count);
        }
        return count;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(SignalControllerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (player.distanceToSqr(payload.pos().getX(), payload.pos().getY(), payload.pos().getZ()) > 64.0D * 64.0D) {
                return;
            }
            if (!(player.level().getBlockEntity(payload.pos()) instanceof TileEntitySignalController controller)) {
                return;
            }
            controller.setSignalType(SignalType.getType(payload.signalType()));
            controller.setAbove(payload.above());
            controller.setLast(payload.last());
            controller.setRepeat(payload.repeat());
            controller.setReducedSpeed(payload.reducedSpeed());
            controller.getNextSignal().clear();
            controller.getNextSignal().addAll(payload.nextSignal());
            controller.getDisplayPos().clear();
            controller.getDisplayPos().addAll(payload.displayPos());
            controller.syncToClient();
        });
    }
}
