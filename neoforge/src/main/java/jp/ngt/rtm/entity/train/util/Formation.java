package jp.ngt.rtm.entity.train.util;

import com.portofino.realtrainmodunofficial.world.TrainChunkLoader;
import jp.ngt.ngtlib.math.NGTMath;
import jp.ngt.ngtlib.util.NGTUtil;
import jp.ngt.rtm.entity.train.EntityBogie;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.entity.train.util.TrainState.TrainStateType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

/** 編成。全車が揃っている時だけ動く */
public class Formation {
    public final long id;
    /** まだ読み込まれていない車両は null */
    public FormationEntry[] entries;

    final boolean isRemote;
    private EntityTrainBase controlCar;
    /** 0 なら entries[0] が先頭。車両の向きは direction ^ dir */
    private byte direction;
    private float speed;
    private long tickedAt = Long.MIN_VALUE;
    private long renewedAt = -TrainChunkLoader.RENEW;

    public Formation(long par1, int par2) {
        this(par1, par2, false);
    }

    public Formation(long par1, int par2, boolean remote) {
        this.id = par1;
        this.entries = new FormationEntry[par2];
        this.isRemote = remote;
        this.manager().setFormation(par1, this);
    }

    private FormationManager manager() {
        return FormationManager.getInstance(this.isRemote);
    }

    public static Formation readFromNBT(CompoundTag nbt, Level world, boolean withEntries) {
        Formation formation = new Formation(nbt.getLong("FormationId"), nbt.getInt("Size"), world.isClientSide);
        formation.direction = nbt.getByte("Direction");

        if (withEntries) {
            for (var tag : nbt.getList("Entries", 10)) {
                FormationEntry entry = FormationEntry.readFromNBT((CompoundTag) tag, world);
                if (entry != null && entry.entryId >= 0 && entry.entryId < formation.size()) {
                    formation.entries[entry.entryId] = entry;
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
        nbt.putLong("FormationId", this.id);
        nbt.putInt("Size", this.size());
        nbt.putByte("Direction", this.direction);

        if (withEntries) {
            ListTag tagList = new ListTag();
            this.getFormationEntryStream().forEach(entry -> {
                CompoundTag tag = new CompoundTag();
                entry.writeToNBT(tag);
                tagList.add(tag);
            });
            nbt.put("Entries", tagList);
        }
    }

    public int size() {
        return this.entries.length;
    }

    public FormationEntry get(int par1) {
        return this.entries[par1];
    }

    public byte getDirection() {
        return this.direction;
    }

    public Stream<EntityTrainBase> getTrainStream() {
        return this.getFormationEntryStream().map(entry -> entry.train);
    }

    public Stream<FormationEntry> getFormationEntryStream() {
        return Arrays.stream(this.entries).filter(Objects::nonNull);
    }

    public FormationEntry getEntry(EntityTrainBase par1) {
        for (FormationEntry entry : this.entries) {
            if (entry != null && entry.train == par1) {
                return entry;
            }
        }
        return null;
    }

    /** 全車が読み込まれているか */
    public boolean isComplete() {
        for (FormationEntry entry : this.entries) {
            if (entry == null) {
                return false;
            }
        }
        return true;
    }

    public void setTrain(EntityTrainBase par1, int par3, int par5) {
        this.entries[par3] = new FormationEntry(par1, par3, par5);
        par1.setFormation(this);
        this.sendPacket();
    }

    /** 読み込まれた車両が入る。最初の 1 両が向きを決め、後の車両は合わせる */
    void join(EntityTrainBase train, int pos, int dir) {
        if (this.getTrainStream().findAny().isEmpty()) {
            this.direction = (byte) (train.getTrainDirection() ^ dir);
        } else {
            train.setTrainDirection_NoSync((byte) (this.direction ^ dir));
            train.setSpeed_NoSync(this.speed);
        }
        this.renewedAt = -TrainChunkLoader.RENEW; // 次の車両をすぐ探す
        this.setTrain(train, pos, dir);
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
        for (int i = 0; i < this.entries.length; i++) {
            if (this.entries[i] != null) {
                this.entries[i].updateFormationData(this, i);
            }
        }
        if (this.getEntry(this.controlCar) == null) {
            this.controlCar = null;
        }
        this.sendPacket();
    }

    private void reverse() {
        NGTUtil.reverse(this.entries);
        this.direction ^= 1;
        this.getFormationEntryStream().forEach(entry -> entry.dir ^= 1);
    }

    /** from から to の手前までだけ残す */
    private void trim(int from, int to) {
        this.entries = Arrays.copyOfRange(this.entries, from, to);
        this.reallocation();
    }

    /** from から to の手前までを別の編成にする。運転する車両が無ければその場で止まる */
    private void split(int from, int to) {
        Formation part = new Formation(this.manager().getNewFormationId(), to - from, this.isRemote);
        System.arraycopy(this.entries, from, part.entries, 0, to - from);
        part.direction = this.direction;
        part.speed = this.speed;
        part.reallocation();
        if (part.getTrainStream().noneMatch(EntityTrainBase::isControlCar)) {
            part.setSpeed(0.0F);
        }
    }

    public void connectTrain(EntityTrainBase par1, EntityTrainBase par2, int par3, int par4, Formation par5) {
        FormationEntry entry = this.getEntry(par1);
        FormationEntry target = par5.getEntry(par2);
        if (entry == null || target == null) {
            return;
        }
        // par1 の後ろに par2 が続く並びにする
        if (par3 == entry.dir) {
            this.reverse();
        }
        if (par4 != target.dir) {
            par5.reverse();
        }

        int size = this.size();
        this.entries = Arrays.copyOf(this.entries, size + par5.size());
        System.arraycopy(par5.entries, 0, this.entries, size, par5.size());
        this.reallocation();
        this.manager().removeFormation(par5.id);

        this.speed = 0.0F;
        this.getTrainStream().forEach(train -> {
            train.setEBNotch();
            train.setSpeed_NoSync(0.0F);
        });
        this.setTrainStateData(TrainStateType.State_Direction.id, TrainState.Direction_Center.data, par1);
    }

    public void onRemovedTrain(EntityTrainBase par1) {
        FormationEntry entry = this.getEntry(par1);
        if (entry == null) {
            return;
        }
        if (this.size() == 1 || !this.isComplete()) {
            this.forgetTrain(par1);
        } else if (entry.entryId == 0) {
            this.trim(1, this.size());
        } else {
            if (entry.entryId + 1 < this.size()) {
                this.split(entry.entryId + 1, this.size());
            }
            this.trim(0, entry.entryId);
        }
    }

    public void onDisconnectedTrain(EntityTrainBase par1, int par2) {
        FormationEntry entry = this.getEntry(par1);
        if (entry == null || !this.isComplete()) {
            return;
        }
        int at = par2 == entry.dir ? entry.entryId : entry.entryId + 1;
        if (at > 0 && at < this.size()) {
            this.split(at, this.size());
            this.trim(0, at);
        }
    }

    /** 読み込みから外れた車両。また来たら同じ場所へ戻る */
    public void forgetTrain(EntityTrainBase train) {
        for (int i = 0; i < this.entries.length; i++) {
            if (this.entries[i] != null && this.entries[i].train == train) {
                this.entries[i] = null;
            }
        }
        if (this.getTrainStream().findAny().isEmpty() && this.manager().getFormation(this.id) == this) {
            this.manager().removeFormation(this.id);
        }
    }

    /** サーバーの毎 tick。どの車両から呼ばれても 1 回。1 両でも動いていれば、全車が在線を知らせる */
    public void tick(ServerLevel level) {
        long now = level.getGameTime();
        if (now != this.tickedAt) {
            this.tickedAt = now;
            for (FormationEntry entry : this.entries) {
                if (entry != null) {
                    entry.train.getBogie(0).markRail();
                    entry.train.getBogie(1).markRail();
                }
            }
            this.keepLoaded(level);
        }
    }

    /** 全車を読み込んでおく */
    public void keepLoaded(ServerLevel level) {
        long now = level.getGameTime();
        if (now - this.renewedAt < TrainChunkLoader.RENEW) {
            return;
        }
        this.renewedAt = now;
        this.getTrainStream().forEach(train -> train.loadChunks(true));
        if (!this.isComplete()) {
            this.findMissing(level);
        }
    }

    /** 居ない車両の所を読み込む。それでも来なければ、もう無いので居る車両だけの編成にする */
    private void findMissing(ServerLevel level) {
        int from = -1;
        for (int i = 0; i <= this.entries.length; i++) {
            if (i < this.entries.length && this.entries[i] != null) {
                if (from < 0) {
                    from = i;
                }
            } else if (from >= 0) {
                boolean head = from == 0 || isNeighborGone(level, this.entries[from], -1);
                boolean tail = i == this.entries.length || isNeighborGone(level, this.entries[i - 1], 1);
                if (head && tail) {
                    this.split(from, i);
                    Arrays.fill(this.entries, from, i, null);
                }
                from = -1;
            }
        }
        if (this.getTrainStream().findAny().isEmpty()) {
            this.manager().removeFormation(this.id);
        }
    }

    /** 隣が居るはずの所の周り 3x3 チャンクを見る */
    private static boolean isNeighborGone(ServerLevel level, FormationEntry entry, int step) {
        int side = step < 0 ? entry.dir : 1 - entry.dir;
        EntityBogie bogie = entry.train.getBogie(side); // 外を向いている
        var config = entry.train.getConfig();
        double distance = config.trainDistance * 2.0D - Math.abs(config.getBogiePos()[side][2]);
        int x = Mth.floor(bogie.getX() + NGTMath.sin(bogie.getYRot()) * distance) >> 4;
        int z = Mth.floor(bogie.getZ() + NGTMath.cos(bogie.getYRot()) * distance) >> 4;
        boolean loaded = true;
        for (int i = 0; i < 9; i++) {
            int chunkX = x + i % 3 - 1;
            int chunkZ = z + i / 3 - 1;
            TrainChunkLoader.hold(level, chunkX, chunkZ);
            loaded &= level.areEntitiesLoaded(ChunkPos.asLong(chunkX, chunkZ));
        }
        return loaded;
    }

    private EntityTrainBase getControlCar() {
        if (this.controlCar == null || !this.controlCar.isControlCar()) {
            this.controlCar = this.getTrainStream().filter(EntityTrainBase::isControlCar).findFirst().orElse(this.controlCar);
        }
        return this.controlCar;
    }

    public int getNotch() {
        EntityTrainBase cc = this.getControlCar();
        return cc == null ? 0 : cc.getNotch();
    }

    public void setSpeed(float par1) {
        if (par1 != this.speed) {
            this.speed = par1;
            this.getTrainStream().forEach(train -> train.setSpeed_NoSync(par1));
        }
    }

    /** その場で止めて非常ブレーキ */
    public void stop() {
        EntityTrainBase cc = this.getControlCar();
        if (cc != null) {
            cc.setEBNotch();
        }
        this.setSpeed(0.0F);
    }

    public void setTrainDirection(byte par1, EntityTrainBase par2) {
        if (par2.getTrainDirection() != par1) {
            this.setSpeed(-par2.getSpeed());
        }

        FormationEntry entry = this.getEntry(par2);
        if (entry == null) {
            return;
        }

        this.direction = (byte) (par1 ^ entry.dir);
        this.getFormationEntryStream().forEach(e -> e.train.setTrainDirection_NoSync((byte) (this.direction ^ e.dir)));
    }

    public void setTrainStateData(int id, byte data, EntityTrainBase par2) {
        if (id == TrainStateType.State_Direction.id) {
            if (data == TrainState.Direction_Front.data || data == TrainState.Direction_Back.data) {
                this.controlCar = par2;
                par2.setTrainStateData_NoSync(id, (par2.getCabDirection() == par2.getTrainDirection()) ? data : (byte) (data ^ 2));
                par2.setTrainDirection(par2.getCabDirection());
            }
            this.getTrainStream().forEach(train -> train.setTrainStateData_NoSync(id, train == par2 ? data : TrainState.Direction_Center.data));
        } else if (id == TrainStateType.State_Door.id) {
            int stateR = data & 1;
            int stateL = (data >> 1) & 1;
            this.getTrainStream().forEach(train -> train.setTrainStateData_NoSync(id,
                (byte) (train.getTrainDirection() == 0 ? stateL << 1 | stateR : stateR << 1 | stateL)));
        } else {
            this.getTrainStream().forEach(train -> train.setTrainStateData_NoSync(id, data));
        }
    }

    public boolean containBogie(EntityBogie bogie) {
        return this.getTrainStream().anyMatch(train -> train.getBogie(0) == bogie || train.getBogie(1) == bogie);
    }

    /** 編成の中の場所を画面側へ */
    public void sendPacket() {
        if (!this.isRemote) {
            this.getFormationEntryStream().forEach(entry -> entry.train.syncFormation(this, entry));
        }
    }

    public boolean isFrontCar(EntityTrainBase train) {
        FormationEntry front = this.entries[this.direction == 0 ? 0 : this.entries.length - 1];
        return front != null && front.train == train;
    }

    /** 連結したか、他の列車に当たっているか */
    private boolean isBlocked() {
        if (this.speed != 0.0F) {
            for (FormationEntry entry : this.entries) {
                if (entry.train.getBogie(0).updateCollision() || entry.train.getBogie(1).updateCollision()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 先頭から順に、前の車両との間隔を保って動かす */
    public void updateTrainMovement() {
        if (this.isComplete() && !this.isBlocked()) {
            EntityTrainBase prevTrain = null;
            for (int i = 0; i < this.entries.length; i++) {
                EntityTrainBase train = this.entries[this.direction == 0 ? i : this.entries.length - i - 1].train;
                if (train.bogieController.moveTrainWithBogie(train, prevTrain, this.speed, false) != BogieController.MotionState.MOVE
                        && this.speed != 0.0F) {
                    break; // レールが無い。後ろもそのまま
                }
                prevTrain = train;
            }
        }
        // 全車が動いた後に送る。座席は、自分では動かない車両の分もここで合わせる
        this.getTrainStream().forEach(train -> {
            train.updateFloorPositions();
            train.sendMotion();
            train.loadChunks(false);
        });
    }
}
