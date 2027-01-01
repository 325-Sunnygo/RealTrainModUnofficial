package jp.ngt.rtm.entity;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** 前に無かった物だけを返す */
public class EntryTracker<T> {
    private Set<T> active = Set.of();

    public Set<T> update(Collection<? extends T> currentValues) {
        Set<T> current = new LinkedHashSet<>(currentValues);
        Set<T> entered = new LinkedHashSet<>(current);
        entered.removeAll(this.active);
        this.active = current;
        return entered;
    }

    public void clear() {
        this.active = Set.of();
    }
}
