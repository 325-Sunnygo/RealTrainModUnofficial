package com.portofino.realtrainmodunofficial.script;

import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

import java.util.Comparator;
import java.util.List;

/** 旧 Score (1 人ぶんの得点) */
public record ScoreCompat(Scoreboard scoreboard, Objective objective, String name) {
    public static final Comparator<ScoreCompat> field_96658_a = Comparator.comparingInt(ScoreCompat::func_96652_c).thenComparing(ScoreCompat::name, String.CASE_INSENSITIVE_ORDER.reversed());

    public ScoreAccess access() {
        return this.scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(this.name), this.objective, true);
    }

    public int func_96652_c() {
        return this.access().get();
    }

    public void func_96647_c(int value) {
        this.access().set(value);
    }

    public void func_96649_a(int value) {
        this.access().add(value);
    }

    public void func_96646_b(int value) {
        this.access().add(-value);
    }

    public void func_96648_a() {
        this.access().increment();
    }

    public Objective func_96645_d() {
        return this.objective;
    }

    public String func_96653_e() {
        return this.name;
    }

    public Scoreboard func_96650_f() {
        return this.scoreboard;
    }

    /** 読み取り専用の得点は Minecraft が数える */
    public void func_96651_a(List<?> players) {
    }
}
