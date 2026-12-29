package jp.apple.appleextended;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

/** 編成の 1 両。model が空なら未選択。 */
public record FormationCar(String model, boolean reversed) {
    public static final int MAX_CARS = 20;
    public static final FormationCar EMPTY = new FormationCar("", false);
    static final StreamCodec<ByteBuf, List<FormationCar>> LIST_CODEC = StreamCodec.composite(
        ByteBufCodecs.stringUtf8(256), FormationCar::model,
        ByteBufCodecs.BOOL, FormationCar::reversed,
        FormationCar::new).apply(ByteBufCodecs.list(MAX_CARS));

    static ListTag save(List<FormationCar> cars) {
        ListTag list = new ListTag();
        for (int i = 0; i < cars.size(); i++) {
            CompoundTag tag = new CompoundTag();
            tag.putString("model", cars.get(i).model);
            tag.putInt("index", i);
            tag.putInt("dir", cars.get(i).reversed ? 1 : 0);
            list.add(tag);
        }
        return list;
    }

    static List<FormationCar> load(CompoundTag tag) {
        List<FormationCar> cars = new ArrayList<>();
        ListTag list = tag.getList("formations", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(list.size(), MAX_CARS); i++) {
            CompoundTag car = list.getCompound(i);
            cars.add(new FormationCar(car.getString("model"), car.getInt("dir") == 1));
        }
        return cars;
    }
}
