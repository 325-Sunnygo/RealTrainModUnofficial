package com.portofino.realtrainmodunofficial.network;

import com.portofino.realtrainmodunofficial.RealTrainModUnofficial;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.io.ByteArrayOutputStream;

/**
 * 1.7.10 の爆発は、吹き飛んだブロック 1 つごとに白煙と黒煙を散らす。1.21 では無くなったので砲弾の爆発だけ送る。
 * offsets は爆心のブロックからの差を 3 バイトずつ並べたもの。
 */
public record ExplosionSmokePayload(double x, double y, double z, float size, byte[] offsets) implements CustomPacketPayload {
    /** 1.7.10 の粒子はこれより遠いと出ない */
    private static final double PARTICLE_RANGE = 16.0D;

    public static final Type<ExplosionSmokePayload> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(RealTrainModUnofficial.MODID, "explosion_smoke"));

    public static final StreamCodec<ByteBuf, ExplosionSmokePayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.DOUBLE, ExplosionSmokePayload::x,
        ByteBufCodecs.DOUBLE, ExplosionSmokePayload::y,
        ByteBufCodecs.DOUBLE, ExplosionSmokePayload::z,
        ByteBufCodecs.FLOAT, ExplosionSmokePayload::size,
        ByteBufCodecs.BYTE_ARRAY, ExplosionSmokePayload::offsets,
        ExplosionSmokePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerLevel level, Explosion explosion) {
        Vec3 center = explosion.center();
        for (var player : level.players()) {
            Vec3 eye = player.getEyePosition();
            if (eye.distanceToSqr(center) > 64.0D * 64.0D) {
                continue;
            }
            // 見えない距離の分は送らない
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            BlockPos origin = BlockPos.containing(center);
            for (BlockPos pos : explosion.getToBlow()) {
                if (pos.closerToCenterThan(eye, PARTICLE_RANGE + 2.0D)) {
                    out.write(pos.getX() - origin.getX());
                    out.write(pos.getY() - origin.getY());
                    out.write(pos.getZ() - origin.getZ());
                }
            }
            if (out.size() > 0) {
                PacketDistributor.sendToPlayer(player, new ExplosionSmokePayload(
                    center.x, center.y, center.z, explosion.radius(), out.toByteArray()));
            }
        }
    }

    public static void handleOnClient(ExplosionSmokePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> payload.spawn(context.player()));
    }

    private void spawn(Player viewer) {
        Level level = viewer.level();
        RandomSource random = level.random;
        Vec3 eye = viewer.getEyePosition();
        BlockPos origin = BlockPos.containing(this.x, this.y, this.z);
        for (int i = 0; i + 2 < this.offsets.length; i += 3) {
            double px = origin.getX() + this.offsets[i] + random.nextFloat();
            double py = origin.getY() + this.offsets[i + 1] + random.nextFloat();
            double pz = origin.getZ() + this.offsets[i + 2] + random.nextFloat();
            Vec3 dir = new Vec3(px - this.x, py - this.y, pz - this.z);
            double dist = dir.length();
            double speed = 0.5D / (dist / this.size + 0.1D) * (random.nextFloat() * random.nextFloat() + 0.3F);
            Vec3 motion = dir.scale(speed / dist);
            Vec3 middle = new Vec3((px + this.x) / 2.0D, (py + this.y) / 2.0D, (pz + this.z) / 2.0D);
            if (middle.closerThan(eye, PARTICLE_RANGE)) {
                level.addParticle(ParticleTypes.POOF, middle.x, middle.y, middle.z, motion.x, motion.y, motion.z);
            }
            if (eye.distanceToSqr(px, py, pz) < PARTICLE_RANGE * PARTICLE_RANGE) {
                level.addParticle(ParticleTypes.SMOKE, px, py, pz, motion.x, motion.y, motion.z);
            }
        }
    }
}
