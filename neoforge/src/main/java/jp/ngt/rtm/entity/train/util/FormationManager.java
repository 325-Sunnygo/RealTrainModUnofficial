package jp.ngt.rtm.entity.train.util;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import net.minecraft.nbt.CompoundTag;

import java.util.HashMap;
import java.util.Map;

/** 編成の一覧 */
public final class FormationManager {
    private static final FormationManager SERVER = new FormationManager(false);
    private static final FormationManager CLIENT = new FormationManager(true);

    private final boolean isRemote;
    private final Map<Long, Formation> formationMap = new HashMap<>();

    public FormationManager(boolean par1) {
        this.isRemote = par1;
    }

    public static FormationManager getInstance() {
        return SERVER;
    }

    public static FormationManager getInstance(boolean remote) {
        return remote ? CLIENT : SERVER;
    }

    public Map<Long, Formation> getFormations() {
        return this.formationMap;
    }

    public Formation getFormation(long id) {
        return this.formationMap.get(id);
    }

    public void setFormation(long id, Formation formation) {
        this.formationMap.put(id, formation);
    }

    public void removeFormation(long id) {
        this.formationMap.remove(id);
    }

    public int clearFormations() {
        int count = this.formationMap.size();
        this.formationMap.clear();
        return count;
    }

    public long getNewFormationId() {
        long id = System.currentTimeMillis();
        while (this.formationMap.containsKey(id)) {
            ++id;
        }
        return id;
    }

    public Formation createNewFormation(EntityTrainBase par1) {
        return this.createNewFormation(par1, this.getNewFormationId(), (byte) 0, (byte) 0, 1);
    }

    public Formation createNewFormation(EntityTrainBase par1, long id, byte pos, byte dir, int size) {
        Formation formation = new Formation(id, size, this.isRemote);
        formation.join(par1, pos, dir);
        return formation;
    }

    /** 保存した場所へ戻す。無いか塞がっていれば 1 両で始める */
    public void restore(EntityTrainBase train, CompoundTag saved) {
        long id = saved.getLong("FormationId");
        byte pos = saved.getByte("EntryPos");
        byte dir = saved.getByte("EntryDir");
        int size = saved.getInt("FormationSize");
        Formation formation = this.getFormation(id);
        if (pos < 0 || pos >= size || formation != null && (formation.size() != size || formation.get(pos) != null)) {
            this.createNewFormation(train);
        } else if (formation == null) {
            this.createNewFormation(train, id, pos, dir, size);
        } else {
            formation.join(train, pos, dir);
        }
    }
}
