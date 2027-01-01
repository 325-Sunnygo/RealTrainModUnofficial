package jp.ngt.rtm.network;

import jp.ngt.mccompat.forge.IMessage;
import jp.ngt.mccompat.forge.IMessageHandler;
import jp.ngt.mccompat.forge.MessageContext;
import jp.ngt.ngtlib.network.PacketCustom;
import jp.ngt.rtm.RTMEntity;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.vehicle.EntityVehicleBase;
import net.minecraft.world.entity.Entity;

/** 乗り物の位置 */
public class PacketVehicleMovement extends PacketCustom implements IMessageHandler<PacketVehicleMovement, IMessage> {
    public PacketVehicleMovement() {
    }

    public PacketVehicleMovement(Entity entity) {
        this(entity, false);
    }

    /** 1.12.2: onDead: 相手の画面から消す */
    public PacketVehicleMovement(Entity entity, boolean onDead) {
        super(entity);
        this.data.putBoolean("Dead", onDead);
        this.data.putLong("Tick", entity.tickCount);
        this.data.putByte("Type", (byte) (entity instanceof EntityVehicleBase<?> ? 2 : 0));
        this.data.putDouble("X", entity.getX());
        this.data.putDouble("Y", entity.getY());
        this.data.putDouble("Z", entity.getZ());
        this.data.putFloat("Yaw", entity.getYRot());
        this.data.putFloat("Pitch", entity.getXRot());
        if (entity instanceof EntityVehicleBase<?> vehicle) {
            this.data.putFloat("Roll", vehicle.getRoll());
            this.data.putFloat("Speed", vehicle.getSpeed());
        } else if (entity instanceof EntityBogie bogie) {
            this.data.putFloat("Roll", bogie.getRoll());
        }
    }

    private int scaled(String key, double scale) {
        return net.minecraft.util.Mth.floor(this.data.getDouble(key) * scale);
    }

    // 本家の値。位置は 32 倍
    public int getEntityId() { return this.data.getInt("EntityId"); }
    public int getTrainX() { return this.scaled("X", 32.0D); }
    public int getTrainY() { return this.scaled("Y", 32.0D); }
    public int getTrainZ() { return this.scaled("Z", 32.0D); }
    public float getTrainYaw() { return this.data.getFloat("Yaw"); }
    public float getTrainPitch() { return this.data.getFloat("Pitch"); }
    public float getTrainRoll() { return this.data.getFloat("Roll"); }
    public float getTrainSpeed() { return this.data.getFloat("Speed"); }
    public byte getType() { return this.data.getByte("Type"); }

    // 1.12.2 の値。位置は 256 倍で、消す時の Y は -1
    public int getVehicleX() { return this.scaled("X", 256.0D); }
    public int getVehicleY() { return this.data.getBoolean("Dead") ? -1 : this.scaled("Y", 256.0D); }
    public int getVehicleZ() { return this.scaled("Z", 256.0D); }
    public float getVehicleYaw() { return this.getTrainYaw(); }
    public float getVehiclePitch() { return this.getTrainPitch(); }
    public float getVehicleRoll() { return this.getTrainRoll(); }
    public float getVehicleSpeed() { return this.getTrainSpeed(); }
    public long getServerTick() { return this.data.getLong("Tick"); }

    @Override
    public IMessage onMessage(PacketVehicleMovement message, MessageContext ctx) {
        Entity entity = message.getEntity(ctx.level());
        if (entity == null) {
            return null;
        }
        if (message.data.getBoolean("Dead")) {
            entity.discard();
            return null;
        }
        entity.lerpTo(message.data.getDouble("X"), message.data.getDouble("Y"), message.data.getDouble("Z"),
            message.data.getFloat("Yaw"), message.data.getFloat("Pitch"), RTMEntity.FREQ_VEHICLE);
        if (entity instanceof EntityVehicleBase<?> vehicle) {
            vehicle.setRollAndSpeed(message.data.getFloat("Speed"), message.data.getFloat("Roll"));
        } else if (entity instanceof EntityBogie bogie) {
            bogie.setRoll(message.data.getFloat("Roll"));
        }
        return null;
    }
}
