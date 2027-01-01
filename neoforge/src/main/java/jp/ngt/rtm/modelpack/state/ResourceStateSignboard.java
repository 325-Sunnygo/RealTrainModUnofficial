package jp.ngt.rtm.modelpack.state;

import com.portofino.realtrainmodunofficial.client.signboard.tt.StationTimeTable;
import jp.ngt.rtm.block.tt.SignboardText;
import jp.ngt.rtm.modelpack.ResourceType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/** 看板の絵と文字 (1.12.2) */
public class ResourceStateSignboard extends ResourceState {
    public final List<SignboardText> texts = new ArrayList<>();
    private StationTimeTable timeTable = StationTimeTable.parse(null);

    public ResourceStateSignboard(ResourceType type, Object entity) {
        super(type, entity);
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);
        if (nbt.contains("TimeTableSetting")) {
            this.setTTSetting(nbt.getString("TimeTableSetting"));
        }
        this.texts.clear();
        for (Tag text : nbt.getList("Texts", Tag.TAG_COMPOUND)) {
            this.texts.add(SignboardText.readFromNBT(text, this.timeTable));
        }
    }

    @Override
    public CompoundTag writeToNBT(boolean all) {
        CompoundTag nbt = super.writeToNBT(all);
        ListTag list = new ListTag();
        this.texts.forEach(text -> list.add(text.save()));
        nbt.put("Texts", list);
        nbt.putString("TimeTableSetting", this.getTTSetting());
        return nbt;
    }

    public void setTTSetting(String setting) {
        // 書いていない物は今のまま
        this.timeTable = StationTimeTable.parse(this.getTTSetting() + "," + setting);
    }

    public String getTTSetting() {
        return this.timeTable.getSetting();
    }

    public StationTimeTable geTimeTable() {
        return this.timeTable;
    }
}
