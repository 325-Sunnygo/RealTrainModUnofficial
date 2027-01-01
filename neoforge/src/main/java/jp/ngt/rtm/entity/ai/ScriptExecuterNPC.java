package jp.ngt.rtm.entity.ai;

import jp.ngt.rtm.modelpack.ScriptExecuter;

/** NPC のスクリプト。攻撃を止めるかは本家も常に true */
public class ScriptExecuterNPC extends ScriptExecuter {
    public boolean onAttackedFrom(Object selector, Object attacker) {
        return true;
    }

    public boolean attackEntity(Object selector, Object target) {
        return true;
    }
}
