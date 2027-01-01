package jp.ngt.rtm.entity.npc;

/** 出る時も動きは同じ */
public class NPCAILeaveStation extends NPCAIEnterStation {
    public NPCAILeaveStation(EntityNPC npc, float moveSpeed) {
        super(npc, moveSpeed);
    }
}
