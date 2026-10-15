/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemArmor
 *  net.minecraft.item.ItemStack
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.PresetManager;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.fx.physics.RigidBox;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.module.Module;
import com.furiah.visuals.module.hit.HitContext;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitMeasurer;
import com.furiah.visuals.module.kill.KillContext;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillHooks;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.styles.SliceStyle;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.Setting;
import com.furiah.visuals.setting.SliderSetting;
import com.furiah.visuals.setting.StringListSetting;
import com.furiah.visuals.setting.TextSetting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

final class KillSelfTest {
    private static final int X0 = 5000;
    private static final int Z0 = 5000;
    private static final int GROUND = 4;
    private static int step;
    private static int kills;
    private static int styleIndex;
    private static double[] restA;
    private static final HitMeasurer MEASURER;
    private static float fourSetup;
    private static int previewIndex;
    private static final float TOUR_YAW = 110.6f;
    private static long tourStart;
    private static float tourExpected;
    private static float tourSetup;
    private static KillFx tourFx;
    private static String tourExtra;
    private static long tourGc;
    private static Stop[] stops;
    private static String presetSaved;

    private KillSelfTest() {
    }

    private static KillEffectsModule kill() {
        return FuriahsVisuals.instance.getKillEffects();
    }

    private static void shot(Minecraft mc, String name) {
        SelfTest.screenshot(mc, "kill_" + name);
    }

    private static void report(String line) {
        SelfTest.report("Kill Effects: " + line);
    }

    private static void tp(Minecraft mc, double x, double y, double z, float yaw, float pitch) {
        SelfTest.command(mc, String.format(Locale.ROOT, "/tp @p %.2f %.2f %.2f %.1f %.1f", x, y, z, Float.valueOf(yaw), Float.valueOf(pitch)));
        SelfTest.aim(mc, yaw, pitch);
    }

    private static void dummyHome() {
        TestDummy.place(5000.5, 4.0, 4997.5, 0.0f);
    }

    private static KillFx newest() {
        List<KillFx> list = KillSelfTest.kill().getEffectsForTest();
        return list.isEmpty() ? null : list.get(list.size() - 1);
    }

    private static String state() {
        KillEffectsModule k = KillSelfTest.kill();
        KillContext c = k.getLastKill();
        Object[] objectArray = new Object[5];
        objectArray[0] = k.getKillCount();
        objectArray[1] = k.getActiveEffectCount();
        Object object = objectArray[2] = c == null ? "-" : c.method;
        objectArray[3] = c == null ? "" : (c.crit ? " crit" : "");
        objectArray[4] = k.getLastSkip();
        return String.format(Locale.ROOT, "kills %d, effects %d, last %s%s, skip '%s'", objectArray);
    }

    private static double[] bodyCentre(KillFx fx) {
        fx.applyRagdoll();
        BodyProxy.Part b = fx.parts[1];
        return new double[]{b.x, b.y, b.z};
    }

    private static String physics(KillFx fx) {
        if (fx == null || !fx.hasRagdoll()) {
            return "no ragdoll";
        }
        double minY = Double.MAX_VALUE;
        for (RigidBox b : fx.ragdoll().parts) {
            for (int i = 0; i < 8; ++i) {
                minY = Math.min(minY, b.corner(i, 1));
            }
        }
        double[] c = KillSelfTest.bodyCentre(fx);
        double dx = c[0] - fx.ctx.feetX;
        double dz = c[2] - fx.ctx.feetZ;
        double len = Math.sqrt(dx * dx + dz * dz);
        double hl = Math.sqrt(fx.ctx.dirX * fx.ctx.dirX + fx.ctx.dirZ * fx.ctx.dirZ);
        double along = len < 1.0E-6 || hl < 1.0E-6 ? 0.0 : (dx * fx.ctx.dirX + dz * fx.ctx.dirZ) / (len * hl);
        double tilt = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, -fx.ragdoll().parts[1].rot[4]))));
        return String.format(Locale.ROOT, "asleep %s (settled at %.2f s), moved %.2f blocks, along the hit %.2f, body tilted %.0f deg, lowest part %.3f above the ground", fx.ragdoll().asleep(), Float.valueOf(fx.settledAt), len, along, tilt, minY - 4.0);
    }

    private static HitContext hitOnDummy(Minecraft mc) {
        EntityOtherPlayerMP d = TestDummy.get();
        return d == null ? null : MEASURER.measure(mc, mc.field_71439_g, (Entity)d, GameClock.nanos());
    }

    private static Module module(String id) {
        return FuriahsVisuals.instance.getModules().get(id);
    }

    static int step(Minecraft mc) {
        KillEffectsModule k = KillSelfTest.kill();
        switch (step++) {
            case 0: {
                for (String id : new String[]{"target_aura", "hit_effect", "landing_impact", "glow", "particles", "dynamic_skies", "watermark", "ambience"}) {
                    Module m = KillSelfTest.module(id);
                    if (m == null) continue;
                    m.setEnabled(false);
                }
                mc.field_71474_y.field_74319_N = false;
                mc.field_71474_y.field_74320_O = 0;
                mc.field_71474_y.field_74350_i = 120;
                mc.field_71474_y.field_74352_v = false;
                SelfTest.command(mc, "/gamerule sendCommandFeedback false");
                SelfTest.command(mc, "/weather clear");
                SelfTest.command(mc, "/time set 6000");
                k.resetToDefaults();
                k.setEnabled(true);
                SelfTest.stopFlying(mc);
                KillSelfTest.tp(mc, 5000.5, 4.0, 5000.5, 180.0f, 12.0f);
                return 60;
            }
            case 1: {
                TestDummy.spawnQuietly(mc);
                KillSelfTest.dummyHome();
                SelfTest.aim(mc, 180.0f, 12.0f);
                String only = String.valueOf(System.getProperty("furiahsvisuals.selftest.only"));
                if (only.startsWith("kill-from=")) {
                    step = Integer.parseInt(only.substring("kill-from=".length()));
                }
                return 25;
            }
            case 2: {
                kills = k.getKillCount();
                k.testKill(mc, false);
                return 2;
            }
            case 3: {
                KillSelfTest.report("test kill (Ragdoll): " + KillSelfTest.state());
                return 2;
            }
            case 4: {
                KillSelfTest.shot(mc, "ragdoll_1");
                return 6;
            }
            case 5: {
                KillSelfTest.shot(mc, "ragdoll_2");
                return 16;
            }
            case 6: {
                KillSelfTest.shot(mc, "ragdoll_3");
                KillSelfTest.report("while it plays: real body hidden for " + k.getHiddenFrames() + " frames, " + KillHooks.poofsSkipped() + " death puff(s) skipped, dummy " + (TestDummy.get() == null ? "gone" : "still there (dying)"));
                return 24;
            }
            case 7: {
                KillSelfTest.report("after 2.5 s: " + KillSelfTest.physics(KillSelfTest.newest()));
                KillSelfTest.shot(mc, "ragdoll_4_settled");
                return 16;
            }
            case 8: {
                EntityOtherPlayerMP d = TestDummy.get();
                KillSelfTest.report("after 3.3 s: dummy " + (d == null ? "missing" : "back, health " + d.func_110143_aJ() + ", hidden " + k.hidesPlayer((EntityPlayer)d)) + "; " + KillSelfTest.state());
                KillSelfTest.shot(mc, "ragdoll_5_linger_and_respawn");
                return 70;
            }
            case 9: {
                KillSelfTest.report("after 6.8 s: " + KillSelfTest.state());
                KillSelfTest.shot(mc, "ragdoll_6_gone");
                return 5;
            }
            case 10: {
                kills = k.getKillCount();
                k.chatForTest("\u00a7eDummy \u00a77was slain by \u00a7a" + mc.field_71439_g.func_70005_c_());
                return 2;
            }
            case 11: {
                KillSelfTest.report("chat kill: +" + (k.getKillCount() - kills) + " (" + KillSelfTest.state() + "), dummy hidden " + (TestDummy.get() != null && k.hidesPlayer((EntityPlayer)TestDummy.get())) + ", matched '" + k.getLastChatMatch() + "'");
                kills = k.getKillCount();
                k.chatForTest("Dummy was slain by " + mc.field_71439_g.func_70005_c_());
                return 2;
            }
            case 12: {
                KillSelfTest.report("same chat kill again at once: +" + (k.getKillCount() - kills) + " (" + k.getLastSkip() + ")");
                return 70;
            }
            case 13: {
                kills = k.getKillCount();
                k.chatForTest("Dummy was slain by " + mc.field_71439_g.func_70005_c_() + "2");
                return 2;
            }
            case 14: {
                KillSelfTest.report("a kill message naming someone else as the killer: +" + (k.getKillCount() - kills));
                kills = k.getKillCount();
                TestDummy.get().func_70606_j(6.0f);
                k.creditForTest((EntityPlayer)TestDummy.get(), KillSelfTest.hitOnDummy(mc));
                return 3;
            }
            case 15: {
                TestDummy.remove(mc, false);
                return 3;
            }
            case 16: {
                KillSelfTest.report("vanished at 3 hearts right after a hit: +" + (k.getKillCount() - kills) + " (" + KillSelfTest.state() + ")");
                TestDummy.spawnQuietly(mc);
                KillSelfTest.dummyHome();
                return 70;
            }
            case 17: {
                ((SliderSetting)KillSelfTest.setting("credit")).set(2.0);
                kills = k.getKillCount();
                k.creditForTest((EntityPlayer)TestDummy.get(), KillSelfTest.hitOnDummy(mc));
                return 3;
            }
            case 18: {
                TestDummy.place(5030.5, 4.0, 5000.5, 0.0f);
                return 3;
            }
            case 19: {
                KillSelfTest.report("full-health teleport right after a hit: +" + (k.getKillCount() - kills) + " (" + k.getLastSkip() + ")");
                KillSelfTest.dummyHome();
                return 70;
            }
            case 20: {
                kills = k.getKillCount();
                TestDummy.kill(mc);
                return 3;
            }
            case 21: {
                KillSelfTest.report("someone else's kill, My Kills: +" + (k.getKillCount() - kills) + " (" + k.getLastSkip() + ")");
                return 70;
            }
            case 22: {
                k.showFor.set(KillEffectsModule.ShowFor.EVERY_DEATH);
                KillSelfTest.dummyHome();
                kills = k.getKillCount();
                TestDummy.kill(mc);
                return 3;
            }
            case 23: {
                KillSelfTest.report("someone else's kill, Every Death: +" + (k.getKillCount() - kills) + " (" + KillSelfTest.state() + ")");
                k.showFor.set(KillEffectsModule.ShowFor.MY_KILLS);
                ((SliderSetting)KillSelfTest.setting("credit")).set(8.0);
                return 70;
            }
            case 24: {
                KillSelfTest.dummyHome();
                kills = k.getKillCount();
                k.testKill(mc, false);
                return 2;
            }
            case 25: {
                k.chatForTest("Dummy was slain by " + mc.field_71439_g.func_70005_c_());
                return 2;
            }
            case 26: {
                KillSelfTest.report("death, then its chat message: +" + (k.getKillCount() - kills) + " (" + k.getLastSkip() + ")");
                return 75;
            }
            case 27: {
                HitEffectModule hit = (HitEffectModule)KillSelfTest.module("hit_effect");
                hit.setEnabled(true);
                KillSelfTest.dummyHome();
                SelfTest.aim(mc, 180.0f, 12.0f);
                return 5;
            }
            case 28: {
                TestDummy.simulateClick(mc);
                return 0;
            }
            case 29: {
                HitEffectModule hit = (HitEffectModule)KillSelfTest.module("hit_effect");
                KillSelfTest.report("hit effect playing before the kill: " + hit.getActiveEffectCount());
                TestDummy.kill(mc);
                return 2;
            }
            case 30: {
                HitEffectModule hit = (HitEffectModule)KillSelfTest.module("hit_effect");
                KillSelfTest.report("killing blow: " + KillSelfTest.state() + "; hit effects right after: " + hit.getActiveEffectCount());
                return 5;
            }
            case 31: {
                HitEffectModule hit = (HitEffectModule)KillSelfTest.module("hit_effect");
                KillSelfTest.report("hit effects 0.25 s later: " + hit.getActiveEffectCount());
                hit.setEnabled(false);
                return 70;
            }
            case 32: {
                KillSelfTest.dummyHome();
                KillSelfTest.tp(mc, 5003.5, 4.0, 4997.5, 90.0f, 14.0f);
                return 20;
            }
            case 33: {
                KillFx.traceNext = true;
                k.testKill(mc, false);
                return 50;
            }
            case 34: {
                KillSelfTest.report("from the side (east): " + KillSelfTest.physics(KillSelfTest.newest()) + ", hit dir " + KillSelfTest.dir(KillSelfTest.newest()));
                KillSelfTest.shot(mc, "direction_side");
                return 70;
            }
            case 35: {
                mc.field_71439_g.field_71075_bZ.field_75100_b = true;
                mc.field_71439_g.func_71016_p();
                KillSelfTest.tp(mc, 5000.5, 6.6, 4999.3, 180.0f, 55.0f);
                return 20;
            }
            case 36: {
                KillSelfTest.dummyHome();
                KillFx.traceNext = true;
                k.testKill(mc, true);
                return 50;
            }
            case 37: {
                KillSelfTest.report("crit from above: " + KillSelfTest.physics(KillSelfTest.newest()) + ", hit dir " + KillSelfTest.dir(KillSelfTest.newest()) + ", " + KillSelfTest.state());
                KillSelfTest.shot(mc, "direction_crit_above");
                SelfTest.stopFlying(mc);
                KillSelfTest.tp(mc, 5000.5, 4.0, 5000.5, 180.0f, 12.0f);
                return 70;
            }
            case 38: {
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d minecraft:stone", 4997, 4, 4995, 5003, 7, 4995));
                KillSelfTest.dummyHome();
                ((SliderSetting)KillSelfTest.setting("ragdoll.fling")).set(3.0);
                return 20;
            }
            case 39: {
                k.testKill(mc, true);
                return 55;
            }
            case 40: {
                KillFx fx = KillSelfTest.newest();
                double minZ = 1.0E9;
                if (fx != null && fx.hasRagdoll()) {
                    for (RigidBox b : fx.ragdoll().parts) {
                        for (int i = 0; i < 8; ++i) {
                            minZ = Math.min(minZ, b.corner(i, 2));
                        }
                    }
                }
                KillSelfTest.report(String.format(Locale.ROOT, "strong crit fling into a wall: deepest corner %.3f blocks past the wall's face (<= 0 is right), %s", 4996.0 - minZ, KillSelfTest.physics(fx)));
                KillSelfTest.shot(mc, "wall");
                ((SliderSetting)KillSelfTest.setting("ragdoll.fling")).set(1.0);
                SelfTest.command(mc, String.format(Locale.ROOT, "/fill %d %d %d %d %d %d minecraft:air", 4997, 4, 4995, 5003, 7, 4995));
                return 70;
            }
            case 41: {
                mc.field_71474_y.field_74350_i = 30;
                KillSelfTest.dummyHome();
                SelfTest.aim(mc, 180.0f, 12.0f);
                return 20;
            }
            case 42: {
                k.testKill(mc, false);
                return 52;
            }
            case 43: {
                restA = KillSelfTest.bodyCentre(KillSelfTest.newest());
                KillSelfTest.report("at 30 FPS: " + KillSelfTest.physics(KillSelfTest.newest()));
                mc.field_71474_y.field_74350_i = 240;
                return 70;
            }
            case 44: {
                KillSelfTest.dummyHome();
                SelfTest.aim(mc, 180.0f, 12.0f);
                return 20;
            }
            case 45: {
                k.testKill(mc, false);
                return 52;
            }
            case 46: {
                double[] b = KillSelfTest.bodyCentre(KillSelfTest.newest());
                KillSelfTest.report(String.format(Locale.ROOT, "at 240 FPS: %s; resting place differs from 30 FPS by %.3f blocks", KillSelfTest.physics(KillSelfTest.newest()), Math.sqrt(KillSelfTest.sq(b[0] - restA[0]) + KillSelfTest.sq(b[1] - restA[1]) + KillSelfTest.sq(b[2] - restA[2]))));
                mc.field_71474_y.field_74350_i = 120;
                return 70;
            }
            case 47: {
                styleIndex = 0;
                KillSelfTest.tp(mc, 5004.5, 4.0, 4999.5, 110.6f, 8.0f);
                return 20;
            }
            case 48: {
                if (styleIndex >= KillSelfTest.tour().length) {
                    step = 60;
                    return 1;
                }
                KillSelfTest.applyTour(styleIndex);
                TestDummy.place(5000.5, 4.0, 4997.5, KillSelfTest.tour()[KillSelfTest.styleIndex].facing);
                SelfTest.aim(mc, 110.6f, 8.0f);
                return 15;
            }
            case 49: {
                tourStart = GameClock.nanos();
                tourGc = KillSelfTest.gcMillis();
                k.resetCostForTest();
                KillFx.traceNext = KillSelfTest.tour()[KillSelfTest.styleIndex].style == KillStyle.SLICE && KillSelfTest.tour()[KillSelfTest.styleIndex].crit;
                k.testKill(mc, KillSelfTest.tour()[KillSelfTest.styleIndex].crit);
                return 3;
            }
            case 50: {
                KillFx fx;
                tourFx = fx = KillSelfTest.newest();
                tourExpected = fx == null ? -1.0f : fx.realSeconds();
                tourSetup = k.getLastSetupMillis();
                tourExtra = fx != null && fx.style.getType() == KillStyle.SLICE ? ", cut into " + SliceStyle.piecesForTest(fx) + " pieces" : "";
                long gc = KillSelfTest.gcMillis() - tourGc;
                if (gc > 0L) {
                    tourExtra = tourExtra + ", a garbage collection took " + gc + " ms around the kill";
                }
                KillSelfTest.shot(mc, KillSelfTest.tourName() + "_1");
                return 6;
            }
            case 51: {
                KillSelfTest.shot(mc, KillSelfTest.tourName() + "_2");
                return 9;
            }
            case 52: {
                KillSelfTest.shot(mc, KillSelfTest.tourName() + "_3");
                return 14;
            }
            case 53: {
                KillSelfTest.shot(mc, KillSelfTest.tourName() + "_4");
                return 20;
            }
            case 54: {
                KillSelfTest.shot(mc, KillSelfTest.tourName() + "_5");
                return 5;
            }
            case 55: {
                if (k.getActiveEffectCount() > 0 && GameClock.nanos() - tourStart < 25000000000L) {
                    step = 55;
                    return 2;
                }
                KillSelfTest.report(String.format(Locale.ROOT, "%s: played %.2f s (its timeline %.2f s), setup %.2f ms, drawing %.2f ms/frame on average, %.2f at its busiest%s", KillSelfTest.tourName(), (double)(GameClock.nanos() - tourStart) / 1.0E9, Float.valueOf(tourExpected), Float.valueOf(tourSetup), Float.valueOf(k.averageCostForTest()), Float.valueOf(k.peakCostForTest()), tourExtra));
                KillSelfTest.report(String.format(Locale.ROOT, "%s: the effect itself ran %.3f s of game time to its own time %.3f s", KillSelfTest.tourName(), Float.valueOf(tourFx == null ? -1.0f : KillSelfTest.tourFx.age), Float.valueOf(tourFx == null ? -1.0f : KillSelfTest.tourFx.t)));
                tourFx = null;
                return 2;
            }
            case 56: {
                if (TestDummy.get() == null || TestDummy.isDead()) {
                    step = 56;
                    return 5;
                }
                ++styleIndex;
                step = 48;
                return 10;
            }
            case 60: {
                KillSelfTest.tp(mc, 5000.5, 4.0, 5000.5, 180.0f, 12.0f);
                k.style.set(KillStyle.RAGDOLL);
                KillSelfTest.module("watermark").setEnabled(true);
                k.pulse.set(true);
                FuriahsVisuals.instance.getReduceFlashing().set(false);
                return 30;
            }
            case 61: {
                if (!KillSelfTest.dummyReady()) {
                    step = 61;
                    return 5;
                }
                KillSelfTest.dummyHome();
                SelfTest.aim(mc, 180.0f, 12.0f);
                return 20;
            }
            case 62: {
                tourStart = GameClock.nanos();
                k.testKill(mc, false);
                return 2;
            }
            case 63: {
                KillFx fx = KillSelfTest.newest();
                KillSelfTest.report(String.format(Locale.ROOT, "slow-mo start: %.2f s after the kill the effect is at %.3f s of its own time", (double)(GameClock.nanos() - tourStart) / 1.0E9, Float.valueOf(fx == null ? -1.0f : fx.t)));
                KillSelfTest.report("add-ons: markers " + k.getMarkerCount() + ", screen pulse " + k.isPulsing() + ", streak " + k.getStreak());
                KillSelfTest.shot(mc, "addon_marker_pulse");
                return 12;
            }
            case 64: {
                KillSelfTest.report("screen pulse drawn in " + k.getPulseFrames() + " frames");
                KillSelfTest.report("island notice: '" + KillSelfTest.wm().currentNoticeForTest() + "'");
                KillSelfTest.shot(mc, "addon_island");
                return 5;
            }
            case 65: {
                if (!KillSelfTest.dummyReady()) {
                    step = 65;
                    return 5;
                }
                KillSelfTest.dummyHome();
                return 10;
            }
            case 66: {
                k.testKill(mc, false);
                return 8;
            }
            case 67: {
                KillSelfTest.report("second kill within 10 s: streak " + k.getStreak() + ", island '" + KillSelfTest.wm().currentNoticeForTest() + "'");
                KillSelfTest.shot(mc, "addon_island_streak");
                FuriahsVisuals.instance.getReduceFlashing().set(true);
                return 5;
            }
            case 68: {
                if (!KillSelfTest.dummyReady()) {
                    step = 68;
                    return 5;
                }
                KillSelfTest.dummyHome();
                return 10;
            }
            case 69: {
                k.testKill(mc, false);
                return 2;
            }
            case 70: {
                KillSelfTest.report("with Reduce Flashing on: screen pulse " + k.isPulsing());
                FuriahsVisuals.instance.getReduceFlashing().set(false);
                k.pulse.set(false);
                KillSelfTest.module("watermark").setEnabled(false);
                return 5;
            }
            case 71: {
                if (!KillSelfTest.dummyReady()) {
                    step = 71;
                    return 5;
                }
                KillSelfTest.dummyHome();
                KillSelfTest.dress(TestDummy.get());
                k.style.set(KillStyle.DISINTEGRATE);
                return 25;
            }
            case 72: {
                KillSelfTest.shot(mc, "body_real_dressed");
                k.testKill(mc, false);
                return 9;
            }
            case 73: {
                KillSelfTest.report("body copy: skin " + KillSelfTest.skinOf(KillSelfTest.newest()) + ", slim arms " + (KillSelfTest.newest() != null && KillSelfTest.newest().ctx.body.slim) + ", armor pieces " + KillSelfTest.armorOf(KillSelfTest.newest()) + ", held " + KillSelfTest.heldOf(KillSelfTest.newest()));
                KillSelfTest.shot(mc, "body_copy_dressed");
                return 5;
            }
            case 74: {
                if (!KillSelfTest.dummyReady()) {
                    step = 74;
                    return 5;
                }
                KillSelfTest.dummyHome();
                KillSelfTest.dress(TestDummy.get());
                k.showArmor.set(false);
                k.showItem.set(false);
                k.showCape.set(false);
                return 25;
            }
            case 75: {
                k.testKill(mc, false);
                return 9;
            }
            case 76: {
                KillSelfTest.shot(mc, "body_copy_toggles_off");
                k.showArmor.set(true);
                k.showItem.set(true);
                k.showCape.set(true);
                return 5;
            }
            case 77: {
                if (!KillSelfTest.dummyReady()) {
                    step = 77;
                    return 5;
                }
                KillSelfTest.dummyHome();
                k.style.set(KillStyle.RAGDOLL);
                return 20;
            }
            case 78: {
                k.testKill(mc, false);
                return 2;
            }
            case 79: {
                EntityOtherPlayerMP d = TestDummy.get();
                KillSelfTest.report("dying dummy before moving: hidden " + (d != null && k.hidesPlayer((EntityPlayer)d)));
                TestDummy.place(5005.5, 4.0, 4997.5, 0.0f);
                return 1;
            }
            case 80: {
                EntityOtherPlayerMP d = TestDummy.get();
                KillSelfTest.report("dying dummy moved 5 blocks: hidden " + (d != null && k.hidesPlayer((EntityPlayer)d)));
                return 75;
            }
            case 81: {
                if (!KillSelfTest.dummyReady()) {
                    step = 81;
                    return 5;
                }
                KillSelfTest.dummyHome();
                kills = k.getKillCount();
                k.chatForTest("\u00a7cDummy \u00a77was spooked by \u00a79" + mc.field_71439_g.func_70005_c_() + "\u00a77. \u00a7b\u00a7lFINAL KILL!");
                return 3;
            }
            case 82: {
                KillSelfTest.report("'... was spooked by me. FINAL KILL!': +" + (k.getKillCount() - kills) + " (" + KillSelfTest.state() + ")");
                return 70;
            }
            case 83: {
                k.style.set(KillStyle.BLACK_HOLE);
                KillSelfTest.fourAt(k, 0);
                return 30;
            }
            case 84: {
                KillSelfTest.report(String.format(Locale.ROOT, "four Black Holes at once: %d playing, drawing %.2f ms/frame on average, %.2f at the busiest, setup at most %.2f ms", k.getActiveEffectCount(), Float.valueOf(k.averageCostForTest()), Float.valueOf(k.peakCostForTest()), Float.valueOf(fourSetup)));
                KillSelfTest.shot(mc, "four_at_once_black_hole");
                return 80;
            }
            case 85: {
                k.style.set(KillStyle.DISINTEGRATE);
                KillSelfTest.fourAt(k, 1);
                return 36;
            }
            case 86: {
                KillSelfTest.report(String.format(Locale.ROOT, "four Disintegrates at once: %d playing, drawing %.2f ms/frame on average, %.2f at the busiest, setup at most %.2f ms", k.getActiveEffectCount(), Float.valueOf(k.averageCostForTest()), Float.valueOf(k.peakCostForTest()), Float.valueOf(fourSetup)));
                KillSelfTest.shot(mc, "four_at_once_disintegrate");
                return 80;
            }
            case 87: {
                k.style.set(KillStyle.RAGDOLL);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 88: {
                SelfTest.screen(mc).selectModuleForTest("kill_effects");
                return 40;
            }
            case 89: {
                KillSelfTest.shot(mc, "menu_page");
                SelfTest.screen(mc).scrollForTest(420.0f);
                return 25;
            }
            case 90: {
                KillSelfTest.shot(mc, "menu_page_scrolled");
                SelfTest.screen(mc).showSettingsForTest(true);
                return 25;
            }
            case 91: {
                SelfTest.screen(mc).scrollSettingsForTest(420.0f);
                return 25;
            }
            case 92: {
                KillSelfTest.shot(mc, "menu_settings_reduce_flashing");
                SelfTest.screen(mc).selectModuleForTest("kill_effects");
                previewIndex = 0;
                return 20;
            }
            case 93: {
                KillStyle[] shown = new KillStyle[]{KillStyle.RAGDOLL, KillStyle.BEAM, KillStyle.SHOCKWAVE, KillStyle.FIREWORK, KillStyle.TOMBSTONE, KillStyle.SLICE};
                if (previewIndex >= shown.length) {
                    mc.func_147108_a(null);
                    step = 100;
                    return 10;
                }
                k.style.set(shown[previewIndex]);
                step = 94;
                return 38;
            }
            case 94: {
                KillStyle[] shown = new KillStyle[]{KillStyle.RAGDOLL, KillStyle.BEAM, KillStyle.SHOCKWAVE, KillStyle.FIREWORK, KillStyle.TOMBSTONE, KillStyle.SLICE};
                KillSelfTest.shot(mc, "menu_preview_" + shown[previewIndex].name().toLowerCase(Locale.ROOT));
                ++previewIndex;
                step = 93;
                return 2;
            }
            case 100: {
                KillSelfTest.tp(mc, 5000.5, 4.0, 5000.5, 180.0f, 12.0f);
                k.randomStyle.set(true);
                StringBuilder picked = new StringBuilder();
                for (int i = 0; i < 4; ++i) {
                    k.copyKillForTest(4998.1 + (double)i * 1.6, 4.0, 4996.5, 0.0f, -40 - i, false);
                    KillFx fx = KillSelfTest.newest();
                    picked.append(fx == null ? "-" : fx.style.getType().name()).append(' ');
                }
                KillSelfTest.report("random style each kill: " + picked.toString().trim());
                k.randomStyle.set(false);
                return 5;
            }
            case 101: {
                kills = k.getKillCount();
                k.copyKillForTest(5000.5, 4.0, 4994.5, 0.0f, -50, false);
                KillSelfTest.report("a fifth kill while four play: +" + (k.getKillCount() - kills) + " (" + k.getLastSkip() + ")");
                return 150;
            }
            case 102: {
                k.style.set(KillStyle.SOUL_ASCEND);
                k.markerIcon.set(KillEffectsModule.MarkerIcon.X);
                k.copyKillForTest(4999.3, 4.0, 4996.5, 0.0f, -60, false);
                k.markerIcon.set(KillEffectsModule.MarkerIcon.CROWN);
                k.copyKillForTest(5001.7, 4.0, 4996.5, 0.0f, -61, false);
                return 14;
            }
            case 103: {
                KillSelfTest.shot(mc, "addon_marker_x_crown");
                k.markerIcon.set(KillEffectsModule.MarkerIcon.SKULL);
                return 90;
            }
            case 104: {
                k.copyKillForTest(5000.5, 4.0, 4960.5, 0.0f, -70, false);
                KillFx fx = KillSelfTest.newest();
                KillSelfTest.report("a kill 40 blocks away: simplified (LOD) " + (fx != null && fx.lod));
                return 20;
            }
            case 105: {
                if (!KillSelfTest.dummyReady()) {
                    step = 105;
                    return 5;
                }
                KillSelfTest.dummyHome();
                kills = k.getKillCount();
                SelfTest.command(mc, "/furiah dummy kill crit");
                return 4;
            }
            case 106: {
                KillSelfTest.report("/furiah dummy kill crit: +" + (k.getKillCount() - kills) + " (" + KillSelfTest.state() + ")");
                return 60;
            }
            case 107: {
                Module amb = KillSelfTest.module("ambience");
                int changed = 0;
                int total = 0;
                for (Module m : new Module[]{k, amb}) {
                    if (m == null) continue;
                    for (Setting s : m.getSettings()) {
                        if (!s.isSaved() || s.getId().equals("enabled")) continue;
                        ++total;
                        if (!KillSelfTest.changeForTest(s)) continue;
                        ++changed;
                    }
                }
                presetSaved = KillSelfTest.sectionsJson();
                PresetManager pm = FuriahsVisuals.instance.getPresets();
                PresetManager.Preset old = pm.find("Kill Self-Test");
                if (old != null) {
                    pm.delete(old);
                }
                String made = pm.create("Kill Self-Test");
                k.resetToDefaults();
                if (amb != null) {
                    amb.resetToDefaults();
                }
                String reset = KillSelfTest.sectionsJson();
                String loaded = pm.load(pm.find("Kill Self-Test"));
                String back = KillSelfTest.sectionsJson();
                KillSelfTest.report(String.format(Locale.ROOT, "preset: %d of %d Kill Effects and Ambience settings changed, saved (%s); reset to defaults they differ from it: %s; after loading it (%s) every one is back: %s", changed, total, made == null ? "ok" : made, !reset.equals(presetSaved), loaded == null ? "ok" : loaded, back.equals(presetSaved)));
                pm.delete(pm.find("Kill Self-Test"));
                k.resetToDefaults();
                if (amb != null) {
                    amb.resetToDefaults();
                }
                return 5;
            }
        }
        return -1;
    }

    private static void fourAt(KillEffectsModule k, int round) {
        k.resetCostForTest();
        fourSetup = 0.0f;
        for (int i = 0; i < 4; ++i) {
            double x = 4998.1 + (double)i * 1.6;
            k.copyKillForTest(x, 4.0, 4996.5, 0.0f, -20 - i - round * 4, false);
            fourSetup = Math.max(fourSetup, k.getLastSetupMillis());
        }
    }

    private static boolean dummyReady() {
        return TestDummy.get() != null && !TestDummy.isDead();
    }

    private static WaterMarkModule wm() {
        return FuriahsVisuals.instance.getWaterMark();
    }

    private static void dress(EntityOtherPlayerMP d) {
        if (d == null) {
            return;
        }
        d.func_70062_b(0, new ItemStack(Items.field_151048_u));
        d.func_70062_b(1, new ItemStack((Item)Items.field_151167_ab));
        d.func_70062_b(2, new ItemStack((Item)Items.field_151022_W));
        ItemStack chest = new ItemStack((Item)Items.field_151027_R);
        ((ItemArmor)chest.func_77973_b()).func_82813_b(chest, 0x3366CC);
        d.func_70062_b(3, chest);
        d.func_70062_b(4, new ItemStack((Item)Items.field_151169_ag));
    }

    private static String skinOf(KillFx fx) {
        return fx == null || fx.ctx.body.skin == null ? "-" : fx.ctx.body.skin.toString();
    }

    private static int armorOf(KillFx fx) {
        int n = 0;
        if (fx != null) {
            for (ItemStack s : fx.ctx.body.armor) {
                n += s != null ? 1 : 0;
            }
        }
        return n;
    }

    private static String heldOf(KillFx fx) {
        return fx == null || fx.ctx.body.held == null ? "nothing" : fx.ctx.body.held.func_82833_r();
    }

    private static long gcMillis() {
        long sum = 0L;
        for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) {
            sum += Math.max(0L, b.getCollectionTime());
        }
        return sum;
    }

    private static Stop[] tour() {
        if (stops == null) {
            ArrayList<Stop> list = new ArrayList<Stop>();
            String only = String.valueOf(System.getProperty("furiahsvisuals.selftest.style"));
            for (KillStyle s : KillStyle.values()) {
                if (!"null".equals(only) && !s.name().equalsIgnoreCase(only)) continue;
                if (s.name().equals("BEAM")) {
                    list.add(new Stop(s, "PILLAR", false));
                    list.add(new Stop(s, "LIGHTNING", false));
                    list.add(new Stop(s, "ORBITAL", true));
                } else {
                    list.add(new Stop(s, null, false));
                }
                if (s.name().equals("SLICE") || s.name().equals("RAGDOLL")) {
                    list.add(new Stop(s, null, true));
                }
                if (!s.name().equals("SLICE")) continue;
                list.add(new Stop(s, null, true, 45.0f));
            }
            stops = list.toArray(new Stop[0]);
        }
        return stops;
    }

    private static void applyTour(int i) {
        Stop st = KillSelfTest.tour()[i];
        KillSelfTest.kill().style.set(st.style);
        if (st.variant != null) {
            KillSelfTest.setting("beam.variant").fromJson((JsonElement)new JsonPrimitive(st.variant));
        }
    }

    private static String tourName() {
        Stop st = KillSelfTest.tour()[styleIndex];
        return "style_" + st.style.name().toLowerCase(Locale.ROOT) + (st.variant != null ? "_" + st.variant.toLowerCase(Locale.ROOT) : "") + (st.crit ? "_crit" : "") + (st.facing != 0.0f ? "_turned" : "");
    }

    private static double sq(double v) {
        return v * v;
    }

    private static String dir(KillFx fx) {
        return fx == null ? "-" : String.format(Locale.ROOT, "(%.2f, %.2f, %.2f)", fx.ctx.dirX, fx.ctx.dirY, fx.ctx.dirZ);
    }

    private static Setting setting(String id) {
        for (Setting s : KillSelfTest.kill().getSettings()) {
            if (!s.getId().equals(id)) continue;
            return s;
        }
        throw new IllegalArgumentException("no Kill Effects setting " + id);
    }

    private static String sectionsJson() {
        JsonObject modules = FuriahsVisuals.instance.getConfig().snapshot().getAsJsonObject("modules");
        return String.valueOf(modules.get("kill_effects")) + String.valueOf(modules.get("ambience"));
    }

    private static boolean changeForTest(Setting s) {
        String before = s.toJson().toString();
        if (s instanceof BooleanSetting) {
            ((BooleanSetting)s).toggle();
        } else if (s instanceof SliderSetting) {
            SliderSetting sl;
            sl.set((sl = (SliderSetting)s).get() < sl.getMax() - sl.getStep() * 0.5 ? sl.getMax() : sl.getMin());
        } else if (s instanceof ModeSetting) {
            ModeSetting m = (ModeSetting)s;
            m.setIndex((m.getIndex() + 1) % m.getValues().length);
        } else if (s instanceof ColorSetting) {
            ColorSetting c;
            c.setMode((c = (ColorSetting)s).getMode() == ColorSetting.Mode.GRADIENT ? ColorSetting.Mode.STATIC : ColorSetting.Mode.GRADIENT);
            c.setColorA(-12944427);
            c.setColorB(-1487241);
        } else if (s instanceof StringListSetting) {
            StringListSetting l = (StringListSetting)s;
            if (l.get().size() > 1) {
                l.remove(l.get().get(0));
            } else {
                l.add("{victim} was sliced by {me}");
            }
        } else if (s instanceof TextSetting) {
            TextSetting t;
            t.set((t = (TextSetting)s).get().isEmpty() ? "Test" : "");
        }
        return !before.equals(s.toJson().toString());
    }

    static {
        MEASURER = new HitMeasurer();
        tourExtra = "";
    }

    private static final class Stop {
        final KillStyle style;
        final String variant;
        final boolean crit;
        final float facing;

        Stop(KillStyle style, String variant, boolean crit) {
            this(style, variant, crit, 0.0f);
        }

        Stop(KillStyle style, String variant, boolean crit, float facing) {
            this.style = style;
            this.variant = variant;
            this.crit = crit;
            this.facing = facing;
        }
    }
}

