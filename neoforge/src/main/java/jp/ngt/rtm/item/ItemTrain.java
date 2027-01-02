package jp.ngt.rtm.item;

import jp.ngt.rtm.modelpack.cfg.TrainConfig;

/** 列車のアイテム */
public abstract class ItemTrain extends ItemWithModel {
    protected ItemTrain(Properties properties) {
        super(properties);
    }

    @Override
    public String getModelType(Object stack) {
        return TrainConfig.TYPE;
    }

    /** 1.12.2: レールの上の位置と向き */
    public static PosRotation computePosRotation(jp.ngt.rtm.rail.util.RailMap map, int x, int z, float yaw) {
        return computePosRotation(map, 128, x + 0.5D, z + 0.5D, yaw);
    }

    protected static PosRotation computePosRotation(jp.ngt.rtm.rail.util.RailMap map, int split, double x, double z, float yaw) {
        int index = jp.ngt.rtm.entity.train.util.LegacyBogieSearch.nearestIndex(map, split, 0, split, 0, x, z);
        float railYaw = net.minecraft.util.Mth.wrapDegrees(map.getRailYaw(split, index));
        float fixed = jp.ngt.rtm.entity.train.EntityBogie.fixBogieYaw(yaw, railYaw);
        double[] pos = map.getRailPos(split, index);
        return new PosRotation(fixed, jp.ngt.rtm.entity.train.EntityBogie.fixBogiePitch(map.getRailPitch(split, index), railYaw, fixed),
            pos[1], map.getRailHeight(split, index), pos[0]);
    }

    /** 同じレールに他の車両があれば知らせて false */
    public static boolean checkObstacle(TrainConfig config, Object player, Object world, int x, int y, int z, jp.ngt.rtm.rail.util.RailMap map) {
        net.minecraft.world.level.Level level = jp.ngt.ngtlib.block.BlockUtil.toLevel(world);
        net.minecraft.world.entity.player.Player user = jp.ngt.mccompat.PlayerCompat.unwrap(player);
        double range = config.trainDistance + 4.0D;
        var area = new net.minecraft.world.phys.AABB(x - range, y - 4, z - range, x + range + 1.0D, y + 8, z + range + 1.0D);
        for (var entity : level.getEntities(user, area, target -> target instanceof jp.ngt.rtm.entity.train.EntityTrainBase
                || target instanceof jp.ngt.rtm.entity.train.EntityBogie || target instanceof jp.ngt.rtm.entity.train.parts.EntityVehiclePart)) {
            if (entity.distanceToSqr(x, y, z) < range * range && map.equals(jp.ngt.rtm.rail.TileEntityLargeRailBase
                    .getRailMapFromCoordinates(level, user, entity.getX(), entity.getY(), entity.getZ()))) {
                jp.ngt.ngtlib.io.NGTLog.sendChatMessage(user, "message.train.obstacle", entity.toString());
                return false;
            }
        }
        return true;
    }

    /** 1.12.2: 編成をアイテムにする */
    public static net.minecraft.world.item.ItemStack convertFormationAsItem(jp.ngt.rtm.entity.train.EntityTrainBase train) {
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        train.getFormation().getFormationEntryStream().forEach(entry -> {
            var car = entry.train;
            var at = new jp.ngt.ngtlib.math.Vec3(car.getX() - train.getX(), car.getY() - train.getY(), car.getZ() - train.getZ()).rotateAroundY(-train.getYRot());
            list.add(new TrainSet(car.getModelName(), entry.entryId, at.getX(), at.getY(), at.getZ(), car.getYRot() - train.getYRot(),
                car.getXRot() - train.getXRot(), entry.dir).writeToNBT().tag);
        });
        var stack = new net.minecraft.world.item.ItemStack(jp.apple.appleextended.AppleExtended.FORMATION_ITEM.get());
        var tag = new net.minecraft.nbt.CompoundTag();
        tag.put("formations", list);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
        return stack;
    }

    public static java.util.List<TrainSet> getFormationFromItem(Object item) {
        var data = jp.ngt.mccompat.ItemStackCompat.unwrap(item).get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        java.util.List<TrainSet> cars = new java.util.ArrayList<>();
        if (data != null) {
            for (var car : data.copyTag().getList("formations", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
                cars.add(TrainSet.readFromNBT(car));
            }
        }
        return cars;
    }

    public static class PosRotation {
        public final float yaw, pitch;
        public final double posX, posY, posZ;

        public PosRotation(float yaw, float pitch, double posX, double posY, double posZ) {
            this.yaw = yaw;
            this.pitch = pitch;
            this.posX = posX;
            this.posY = posY;
            this.posZ = posZ;
        }
    }

    /** 編成の 1 両。位置は先頭から */
    public static class TrainSet {
        public String modelName;
        public int index, dir;
        public double posX, posY, posZ;
        public float yaw, pitch;

        public TrainSet(String model, int index, double x, double y, double z, float yaw, float pitch) {
            this(model, index, x, y, z, yaw, pitch, 0);
        }

        public TrainSet(String model, int index, double x, double y, double z, float yaw, float pitch, int dir) {
            this.modelName = model;
            this.index = index;
            this.posX = x;
            this.posY = y;
            this.posZ = z;
            this.yaw = yaw;
            this.pitch = pitch;
            this.dir = dir;
        }

        public static TrainSet readFromNBT(Object nbt) {
            var tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
            return new TrainSet(tag.getString("model"), tag.getInt("index"), tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"),
                tag.getFloat("yaw"), tag.getFloat("pitch"), tag.getInt("dir"));
        }

        public jp.ngt.mccompat.nbt.NBTTagCompound writeToNBT() {
            var tag = new net.minecraft.nbt.CompoundTag();
            tag.putString("model", this.modelName);
            tag.putInt("index", this.index);
            tag.putDouble("x", this.posX);
            tag.putDouble("y", this.posY);
            tag.putDouble("z", this.posZ);
            tag.putFloat("yaw", this.yaw);
            tag.putFloat("pitch", this.pitch);
            tag.putInt("dir", this.dir);
            return new jp.ngt.mccompat.nbt.NBTTagCompound(tag);
        }
    }
}
