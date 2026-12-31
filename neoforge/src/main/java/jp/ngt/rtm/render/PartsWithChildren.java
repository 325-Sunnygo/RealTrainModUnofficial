package jp.ngt.rtm.render;

import java.util.ArrayList;
import java.util.List;

/** 子を持つ部品 */
public class PartsWithChildren extends Parts {
    public final List<Parts> childParts = new ArrayList<>();

    public PartsWithChildren(String... names) {
        super(names);
    }

    public void addParts(Parts parts) {
        this.childParts.add(parts);
    }

    @Override
    public void init(PartsRenderer renderer) {
        super.init(renderer);
        this.childParts.forEach(parts -> parts.init(renderer));
    }
}
