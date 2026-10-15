/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.item.EntityArmorStand
 *  net.minecraft.entity.passive.EntityPig
 *  net.minecraft.init.Blocks
 *  net.minecraft.scoreboard.IScoreObjectiveCriteria
 *  net.minecraft.scoreboard.ScoreObjective
 *  net.minecraft.scoreboard.ScorePlayerTeam
 *  net.minecraft.scoreboard.Scoreboard
 *  net.minecraft.scoreboard.Team$EnumVisible
 *  net.minecraft.util.BlockPos
 *  net.minecraft.world.World
 */
package com.furiah.visuals.core;

import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.init.Blocks;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

final class UiNametagTest {
    private static final int FIRST_ID = -7100;
    private static final List<Integer> SPAWNED = new ArrayList<Integer>();
    private static final List<BlockPos> WALL = new ArrayList<BlockPos>();
    private static int nextId = -7100;

    private UiNametagTest() {
    }

    private static Scoreboard board() {
        return Minecraft.func_71410_x().field_71441_e.func_96441_U();
    }

    private static double[] at(Minecraft mc, double right, double ahead) {
        double yaw = Math.toRadians(mc.field_71439_g.field_70177_z);
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double rx = -Math.cos(yaw);
        double rz = -Math.sin(yaw);
        return new double[]{mc.field_71439_g.field_70165_t + fx * ahead + rx * right, mc.field_71439_g.field_70163_u, mc.field_71439_g.field_70161_v + fz * ahead + rz * right};
    }

    private static void add(Minecraft mc, Entity e) {
        int id = nextId--;
        mc.field_71441_e.func_73027_a(id, e);
        SPAWNED.add(id);
    }

    private static EntityOtherPlayerMP player(Minecraft mc, String name, double right, double ahead) {
        double[] p = UiNametagTest.at(mc, right, ahead);
        EntityOtherPlayerMP e = new EntityOtherPlayerMP((World)mc.field_71441_e, new GameProfile(UUID.nameUUIDFromBytes(("fvnt:" + name).getBytes(StandardCharsets.UTF_8)), name));
        float yaw = mc.field_71439_g.field_70177_z + 180.0f;
        e.func_70080_a(p[0], p[1], p[2], yaw, 0.0f);
        e.field_70759_as = e.field_70758_at = yaw;
        e.field_70761_aq = e.field_70760_ar = yaw;
        UiNametagTest.add(mc, (Entity)e);
        return e;
    }

    private static void team(String player, String team, String prefix, Team.EnumVisible visible) {
        Scoreboard sb = UiNametagTest.board();
        ScorePlayerTeam t = sb.func_96508_e(team);
        if (t == null) {
            t = sb.func_96527_f(team);
        }
        t.func_96666_b(prefix);
        if (visible != null) {
            t.func_178772_a(visible);
        }
        sb.func_151392_a(player, team);
    }

    static void setup(Minecraft mc) {
        UiNametagTest.clear(mc);
        UiNametagTest.player(mc, "NetherNova", -2.4, 5.5);
        UiNametagTest.team("NetherNova", "fvntRed", "\u00a7c[RED] ", null);
        UiNametagTest.player(mc, "AuroraSky", 0.0, 7.0);
        UiNametagTest.team("AuroraSky", "fvntBlue", "\u00a79[BLUE] ", null);
        UiNametagTest.player(mc, "MossyMoth", 2.4, 5.5).func_70095_a(true);
        UiNametagTest.player(mc, "Ghosty", 4.2, 8.0).func_82142_c(true);
        UiNametagTest.player(mc, "Hidden", -4.2, 8.0);
        UiNametagTest.team("Hidden", "fvntHidden", "\u00a77", Team.EnumVisible.NEVER);
        double[] h = UiNametagTest.at(mc, -1.2, 9.5);
        EntityArmorStand stand = new EntityArmorStand((World)mc.field_71441_e, h[0], h[1] + 0.6, h[2]);
        stand.func_82142_c(true);
        stand.func_96094_a("\u00a76\u00a7lDAILY REWARDS");
        stand.func_174805_g(true);
        UiNametagTest.add(mc, (Entity)stand);
        double[] g = UiNametagTest.at(mc, 1.6, 9.5);
        EntityPig pig = new EntityPig((World)mc.field_71441_e);
        pig.func_70107_b(g[0], g[1], g[2]);
        pig.func_96094_a("Buddy");
        pig.func_174805_g(true);
        UiNametagTest.add(mc, (Entity)pig);
    }

    static void crowd(Minecraft mc, int count) {
        UiNametagTest.clear(mc);
        int perRow = 8;
        for (int i = 0; i < count; ++i) {
            int row = i / perRow;
            int col = i % perRow;
            String name = "Player" + (i < 10 ? "0" : "") + i;
            UiNametagTest.player(mc, name, ((double)col - (double)(perRow - 1) / 2.0) * 1.6, 5.0 + (double)row * 2.6);
            UiNametagTest.team(name, i % 2 == 0 ? "fvntRed" : "fvntBlue", i % 2 == 0 ? "\u00a7c[RED] " : "\u00a79[BLUE] ", null);
        }
    }

    static void wall(Minecraft mc, boolean on) {
        if (on) {
            for (double right = -4.0; right <= 4.0; right += 0.5) {
                double[] p = UiNametagTest.at(mc, right, 3.0);
                for (int dy = 0; dy < 3; ++dy) {
                    BlockPos pos = new BlockPos(p[0], p[1] + (double)dy, p[2]);
                    if (!mc.field_71441_e.func_175623_d(pos)) continue;
                    mc.field_71441_e.func_175656_a(pos, Blocks.field_150348_b.func_176223_P());
                    WALL.add(pos);
                }
            }
        } else {
            for (BlockPos pos : WALL) {
                mc.field_71441_e.func_175698_g(pos);
            }
            WALL.clear();
        }
    }

    static void score(boolean on) {
        Scoreboard sb = UiNametagTest.board();
        ScoreObjective o = sb.func_96518_b("fvntbelow");
        if (o != null) {
            sb.func_96519_k(o);
        }
        if (on) {
            o = sb.func_96535_a("fvntbelow", IScoreObjectiveCriteria.field_96641_b);
            o.func_96681_a("\u00a7c\u2764");
            for (String name : new String[]{"NetherNova", "AuroraSky", "MossyMoth"}) {
                sb.func_96529_a(name, o).func_96647_c(12 + name.length());
            }
            sb.func_96530_a(2, o);
        }
    }

    static void clear(Minecraft mc) {
        if (mc.field_71441_e == null) {
            return;
        }
        for (int id : SPAWNED) {
            if (mc.field_71441_e.func_73045_a(id) == null) continue;
            mc.field_71441_e.func_73028_b(id);
        }
        SPAWNED.clear();
        nextId = -7100;
        UiNametagTest.wall(mc, false);
        UiNametagTest.score(false);
        Scoreboard sb = UiNametagTest.board();
        for (String t : new String[]{"fvntRed", "fvntBlue", "fvntHidden"}) {
            ScorePlayerTeam team = sb.func_96508_e(t);
            if (team == null) continue;
            sb.func_96511_d(team);
        }
    }
}

