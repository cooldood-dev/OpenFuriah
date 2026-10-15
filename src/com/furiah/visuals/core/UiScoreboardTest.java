/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.scoreboard.IScoreObjectiveCriteria
 *  net.minecraft.scoreboard.ScoreObjective
 *  net.minecraft.scoreboard.ScorePlayerTeam
 *  net.minecraft.scoreboard.Scoreboard
 */
package com.furiah.visuals.core;

import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;

final class UiScoreboardTest {
    private static final String OBJECTIVE = "fvtest";
    private static final String[][] LINES = new String[][]{{"\u00a7701/10/26", " \u00a78m12A", "9"}, {"", "", "8"}, {"Kills: ", "\u00a7a12", "7"}, {"Deaths: ", "\u00a7c3", "6"}, {"", "", "5"}, {"Coins: ", "\u00a76340", "4"}, {"Map: ", "\u00a7bGlacier", "3"}, {"", "", "2"}, {"\u00a7ewww.furiah", ".net", "1"}};

    private UiScoreboardTest() {
    }

    private static Scoreboard board() {
        return Minecraft.func_71410_x().field_71441_e.func_96441_U();
    }

    private static String entry(int i) {
        return "\u00a7" + Integer.toHexString(i % 16) + "\u00a7r" + (i >= 16 ? "\u00a7r" : "");
    }

    static void setup() {
        Scoreboard sb = UiScoreboardTest.board();
        ScoreObjective o = sb.func_96518_b(OBJECTIVE);
        if (o != null) {
            sb.func_96519_k(o);
        }
        o = sb.func_96535_a(OBJECTIVE, IScoreObjectiveCriteria.field_96641_b);
        o.func_96681_a("\u00a7e\u00a7lFURIAH TEST");
        for (int i = 0; i < LINES.length; ++i) {
            UiScoreboardTest.line(sb, o, i, LINES[i][0], LINES[i][1], Integer.parseInt(LINES[i][2]));
        }
        sb.func_96530_a(1, o);
    }

    private static void line(Scoreboard sb, ScoreObjective o, int i, String prefix, String suffix, int score) {
        String team = OBJECTIVE + i;
        ScorePlayerTeam t = sb.func_96508_e(team);
        if (t == null) {
            t = sb.func_96527_f(team);
        }
        t.func_96666_b(prefix);
        t.func_96662_c(suffix);
        sb.func_151392_a(UiScoreboardTest.entry(i), team);
        sb.func_96529_a(UiScoreboardTest.entry(i), o).func_96647_c(score);
    }

    static void suffix(int i, String suffix) {
        ScorePlayerTeam t = UiScoreboardTest.board().func_96508_e(OBJECTIVE + i);
        if (t != null) {
            t.func_96662_c(suffix);
        }
    }

    static void add(String prefix, String suffix, int score) {
        Scoreboard sb = UiScoreboardTest.board();
        ScoreObjective o = sb.func_96518_b(OBJECTIVE);
        if (o != null) {
            UiScoreboardTest.line(sb, o, 20, prefix, suffix, score);
        }
    }

    static void remove(int i) {
        Scoreboard sb = UiScoreboardTest.board();
        ScoreObjective o = sb.func_96518_b(OBJECTIVE);
        if (o != null) {
            sb.func_178822_d(UiScoreboardTest.entry(i), o);
        }
    }

    static void clear() {
        Scoreboard sb = UiScoreboardTest.board();
        ScoreObjective o = sb.func_96518_b(OBJECTIVE);
        if (o != null) {
            sb.func_96519_k(o);
        }
    }

    static String title() {
        ScoreObjective o = UiScoreboardTest.board().func_96518_b(OBJECTIVE);
        return o == null ? "" : o.func_96678_d();
    }
}

