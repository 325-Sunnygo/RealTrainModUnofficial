package jp.ngt.rtm.entity.train.util;

import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.TrainState.TrainStateType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

/** 編成 */
public class Formation {
    public final long id;
    public FormationEntry[] entries;

    final boolean isRemote;
    public byte getDirection() { return this.direction; }
    private EntityTrainBase controlCar;
    private byte direction;
    private float speed;

    public Formation(long par1, int par2) {
        this(par1, par2, false);
    }

    public Formation(long par1, int par2, boolean remote) {
        this.id = par1;
        this.entries = new FormationEntry[par2];
        this.isRemote = remote;
        FormationManager.getInstance(remote).setFormation(par1, this);
    }

    public static Formation readFromNBT(CompoundTag nbt, Level world, boolean withEntries) {
        long fid = nbt.getLong("FormationId");
        int num = nbt.getInt("Size");
        Formation formation = new Formation(fid, num, world.isClientSide);
        formation.direction = nbt.getByte("Direction");

        if (withEntries) {
            ListTag tagList = nbt.getList("Entries", 10);
            for (int i = 0, size = tagList.size(); i < size; i++) {
                CompoundTag tag = tagList.getCompound(i);
                FormationEntry entry = FormationEntry.readFromNBT(tag, world);
                if (entry != null) {
                    formation.setEntry(entry, i);
                    entry.train.setFormation(formation);
                }
            }
        }

        return formation;
    }

    public static Formation readFromNBT(Object nbt, Object world, boolean withEntries) {
        return readFromNBT(jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt), jp.ngt.ngtlib.block.BlockUtil.toLevel(world), withEntries);
    }

    /** 車両まで読むのは画面側だけ (本家) */
    public static Formation readFromNBT(Object nbt, boolean withEntries) {
        if (withEntries) {
            return readFromNBT(nbt, jp.ngt.ngtlib.util.NGTUtil.getClientWorld(), true);
        }
        CompoundTag tag = jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt);
        Formation formation = new Formation(tag.getLong("FormationId"), tag.getInt("Size"));
        formation.direction = tag.getByte("Direction");
        return formation;
    }

    public void writeToNBT(Object nbt, boolean withEntries) {
        this.writeToNBT(jp.ngt.mccompat.nbt.NBTTagCompound.unwrap(nbt), withEntries);
    }

    public void writeToNBT(CompoundTag nbt, boolean withEntries) {
        FormationEntry[] ents = this.entries;
        nbt.putLong("FormationId", this.id);
        nbt.putInt("Size", ents.length);
        nbt.putByte("Direction", this.direction);

        if (withEntries) {
            ListTag tagList = new ListTag();
            for (int i = 0, len = ents.length; i < len; i++) {
                FormationEntry entry = ents[i];
                if (entry != null) {
                    CompoundTag tag = new CompoundTag();
                    entry.writeToNBT(tag);
                    tagList.add(tag);
                }
            }
            nbt.put("Entries", tagList);
        }
    }

    public int size() {
        return this.entries.length;
    }

    public FormationEntry get(int par1) {
        return this.entries[par1];
    }

    public Stream<EntityTrainBase> getTrainStream() {
        return this.getFormationEntryStream().map(entry -> entry.train);
    }

    public Stream<FormationEntry> getFormationEntryStream() {
        return Arrays.stream(this.entries).filter(Objects::nonNull);
    }

    private void setEntry(FormationEntry entry, int par2) {
        this.entries[par2] = entry;
    }

    public FormationEntry getEntry(EntityTrainBase par1) {
        FormationEntry[] ents = this.entries;
        for (int i = 0, len = ents.length; i < len; i++) {
            FormationEntry entry = ents[i];
            if (entry != null && entry.train == par1) {
                return entry;
            }
        }
        return null;
    }

    public void setTrain(EntityTrainBase par1, int par3, int par5) {
        this.setEntry(new FormationEntry(par1, par3, par5), par3);
        this.sendPacket();
    }

    public void setFormationData(EntityTrainBase par1, byte par3, byte par5) {
        FormationEntry entry = this.getEntry(par1);
        if (entry == null) {
            this.setTrain(par1, par3, par5);
        } else {
            entry.entryId = par3;
            entry.dir = par5;
        }
    }

    private void reallocation() {
        FormationEntry[] ents = this.entries;
        for (int i = 0, len = ents.length; i < len; i++) {
            FormationEntry entry = ents[i];
            if (entry != null) {
                entry.updateFormationData(this, i);
            }
        }
        this.sendPacket();
    }

    private void reverse() {
        NGTUtil.reverse(this.entries);
        // 向きも逆になる
        for (FormationEntry entry : this.entries) {
            if (entry != null) {
                entry.dir ^= 1;
            }
        }
    }

    private void addAll(FormationEntry[] par1) {
        FormationEntry[] old = this.entries;
        FormationEntry[] merged = new FormationEntry[old.length + par1.length];
        System.arraycopy(old, 0, merged, 0, old.length);
        System.arraycopy(par1, 0, merged, old.length, par1.length);
        this.entries = merged;
    }

    private void trim(int start, int end) {
        int len = end - start + 1;
        FormationEntry[] array = new FormationEntry[len];
        System.arraycopy(this.entries, start, array, 0, len);
        this.entries = array;
    }

    public void connectTrain(EntityTrainBase par1, EntityTrainBase par2, int par3, int par4, Formation par5) {
        FormationEntry entry = this.getEntry(par1);
        if (entry == null) {
            return;
        }

        if (par3 == entry.dir) {
            this.reverse();
        }

        entry = par5.getEntry(par2);
        if (entry == null) {
            return;
        }

        if (par4 != entry.dir) {
            par5.reverse();
        }

        this.addAll(par5.entries);
        this.reallocation();

        this.speed = 0.0F;
        FormationEntry[] ents = this.entries;
        for (int i = 0, len = ents.length; i < len; i++) {
            FormationEntry e = ents[i];
            if (e != null && e.train != null) {
                EntityTrainBase train = e.train;
                train.setEBNotch();
                train.setSpeed_NoSync(0.0F);
                train.setTrainStateData(TrainStateType.State_Direction.id, TrainState.Direction_Center.data);
            }
        }

        FormationManager.getInstance(this.isRemote).removeFormation(par5.id);
    }

    public void onRemovedTrain(EntityTrainBase par1) {
        FormationEntry[] ents = this.entries;
        if (ents.length <= 1) {
            FormationManager.getInstance(this.isRemote).removeFormation(this.id);
            return;
        }

        FormationEntry entry = this.getEntry(par1);
        if (entry == null) {
            return;
        }

        if (entry.entryId == 0) {
            this.trim(1, ents.length - 1);
        } else if (entry.entryId == ents.length - 1) {
            this.trim(0, ents.length - 2);
        } else {
            int split = entry.entryId + 1;
            int size = ents.length - split;
            Formation formation = new Formation(FormationManager.getInstance(this.isRemote).getNewFormationId(), size, this.isRemote);
            FormationEntry[] newEntries = formation.entries;
            for (int i = 0; i < size; i++) {
                newEntries[i] = ents[split + i];
            }
            this.trim(0, entry.entryId - 1);
            formation.reallocation();
        }

        this.reallocation();
    }

    public void onDisconnectedTrain(EntityTrainBase par1, int par2) {
        FormationEntry entry = this.getEntry(par1);
        if (entry == null) {
            return;
        }

        boolean b0 = (par2 == entry.dir);
        int i0 = b0 ? entry.entryId : entry.entryId + 1;
        FormationEntry[] ents = this.entries;
        int size = ents.length - i0;
        Formation formation = new Formation(FormationManager.getInstance(this.isRemote).getNewFormationId(), size, this.isRemote);
        FormationEntry[] newEntries = formation.entries;
        for (int i = 0; i < size; i++) {
            newEntries[i] = ents[i0 + i];
        }
        formation.reallocation();

        this.trim(0, i0 - 1);
        this.reallocation();
    }

    private EntityTrainBase getControlCar() {
        EntityTrainBase cc = this.controlCar;
        if (cc == null || !cc.isControlCar()) {
            FormationEntry[] ents = this.entries;
            EntityTrainBase found = null;
            for (int i = 0, len = ents.length; i < len; i++) {
                FormationEntry entry = ents[i];
                if (entry != null && entry.train != null && entry.train.isControlCar()) {
                    found = entry.train;
                    break;
                }
            }
            this.controlCar = found != null ? found : cc;
            cc = this.controlCar;
        }
        return cc;
    }

    public int getNotch() {
        EntityTrainBase cc = this.getControlCar();
        return cc == null ? 0 : cc.getNotch();
    }

    public void setSpeed(float par1) {
        if (par1 == this.speed) {
            return;
        }

        FormationEntry[] ents = this.entries;
        for (int i = 0, len = ents.length; i < len; i++) {
            FormationEntry entry = ents[i];
            if (entry != null && entry.train != null) {
                entry.train.setSpeed_NoSync(par1);
            }
        }
        this.speed = par1;
    }

    public void setTrainDirection(byte par1, EntityTrainBase par2) {
        if (par2.getTrainDirection() != par1) {
            this.setSpeed(-par2.getSpeed());
        }

        FormationEntry entry = this.getEntry(par2);
        if (entry == null) {
            return;
        }

        byte dir = (byte) (par1 ^ entry.dir);
        this.direction = dir;
        FormationEntry[] ents = this.entries;
        for (int i = 0, len = ents.length; i < len; i++) {
            FormationEntry e = ents[i];
            if (e != null && e.train != null) {
                e.train.setTrainDirection_NoSync((byte) (dir ^ e.dir));
            }
        }
    }

    public void setTrainStateData(int id, byte data, EntityTrainBase par2) {
        FormationEntry[] ents = this.entries;
        int len = ents.length;

        if (id == TrainStateType.State_Direction.id) {
            if (data == TrainState.Direction_Front.data || data == TrainState.Direction_Back.data) {
                this.controlCar = par2;
                par2.setTrainStateData_NoSync(id, (par2.getCabDirection() == par2.getTrainDirection()) ? data : (byte) (data ^ 2));
                par2.setTrainDirection(par2.getCabDirection());
            }

            for (int i = 0; i < len; i++) {
                FormationEntry e = ents[i];
                if (e != null && e.train != null) {
                    EntityTrainBase train = e.train;
                    if (train == par2) {
                        train.setTrainStateData_NoSync(id, data);
                    } else if (train.getTrainStateData(TrainStateType.State_Direction.id) != TrainState.Direction_Center.data) {
                        train.setTrainStateData_NoSync(id, TrainState.Direction_Center.data);
                    }
                }
            }
        } else if (id == TrainStateType.State_Door.id) {
            int stateR = data & 1;
            int stateL = (data >> 1) & 1;
            for (int i = 0; i < len; i++) {
                FormationEntry e = ents[i];
                if (e == null || e.train == null) {
                    continue;
                }
                int data2 = (e.train.getTrainDirection() == 0) ? (stateL << 1 | stateR) : (stateR << 1 | stateL);
                e.train.setTrainStateData_NoSync(id, (byte) data2);
            }
        } else {
            for (int i = 0; i < len; i++) {
                FormationEntry entry = ents[i];
                if (entry != null && entry.train != null) {
                    entry.train.setTrainStateData_NoSync(id, data);
                }
            }
        }
    }

    public boolean containBogie(EntityBogie bogie) {
        FormationEntry[] ents = this.entries;
        for (int i = 0, len = ents.length; i < len; i++) {
            FormationEntry entry = ents[i];
            if (entry != null && entry.train != null) {
                EntityTrainBase train = entry.train;
                if (train.getBogie(0) == bogie || train.getBogie(1) == bogie) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 画面側: 空の編成は捨てる */
    public void forgetTrain(EntityTrainBase train) {
        boolean empty = true;
        for (int i = 0; i < this.entries.length; i++) {
            FormationEntry entry = this.entries[i];
            if (entry != null && entry.train == train) {
                this.entries[i] = null;
            } else if (entry != null) {
                empty = false;
            }
        }
        FormationManager manager = FormationManager.getInstance(this.isRemote);
        if (empty && manager.getFormation(this.id) == this) {
            manager.removeFormation(this.id);
        }
    }

    /** 毎 tick エンティティの同期データで送っている */
    public void sendPacket() {
    }

    public boolean isFrontCar(EntityTrainBase train) {
        FormationEntry[] ents = this.entries;
        FormationEntry fe = (this.direction == 0) ? ents[0] : ents[ents.length - 1];
        return fe != null && fe.train == train;
    }

    public void updateTrainMovement() {
        FormationEntry[] ents = this.entries;
        int len = ents.length;
        byte dir = this.direction;
        float spd = this.speed;
        EntityTrainBase prevTrain = null;
        for (int i = 0; i < len; i++) {
            int index = (dir == 0) ? i : (len - i - 1);
            FormationEntry e = ents[index];
            if (e != null) {
                EntityTrainBase train = e.train;
                if (train.existBogies()) {
                    train.bogieController.moveTrainWithBogie(train, prevTrain, spd, false);
                }
                prevTrain = train;
            }
        }
        // 全車が動いた後に送る
        for (FormationEntry e : ents) {
            if (e != null && e.train != null) {
                e.train.sendMotion();
            }
        }
    }
}
