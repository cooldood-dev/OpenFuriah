/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.MovementInput
 *  net.minecraft.world.World
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.Combat;
import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.fx.trail.TrailAnchor;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuMemory;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.trails.PlayerTrail;
import com.furiah.visuals.module.trails.TrailStyle;
import com.furiah.visuals.module.trails.TrailStyleBase;
import com.furiah.visuals.module.trails.TrailsModule;
import com.furiah.visuals.module.trails.styles.AfterimageStyle;
import com.furiah.visuals.module.trails.styles.CometStyle;
import com.furiah.visuals.module.trails.styles.EmbersStyle;
import com.furiah.visuals.module.trails.styles.FootprintsStyle;
import com.furiah.visuals.module.trails.styles.HelixStyle;
import com.furiah.visuals.module.trails.styles.IconsStyle;
import com.furiah.visuals.module.trails.styles.LightWallStyle;
import com.furiah.visuals.module.trails.styles.RibbonStyle;
import com.furiah.visuals.module.trails.styles.SmokeStyle;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Setting;
import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovementInput;
import net.minecraft.world.World;

final class TrailsSelfTest {
    private static int step;
    private static int phase;
    private static final TestInput INPUT;
    private static MovementInput original;
    private static int limitBefore;
    private static int viewBefore;
    private static boolean vsyncBefore;
    private static Density.Mode densityBefore;
    private static float lengthBefore;
    private static int ticks;
    private static boolean wasInAir;
    private static String notes;
    private static Shot[] shots;
    private static int shot;
    private static double startX;
    private static double startY;
    private static double startZ;
    private static boolean miscBefore;
    private static boolean armorBefore;
    private static int piecesBefore;
    private static final int RUNNER_ID = -5100;
    private static EntityOtherPlayerMP[] runnerEntities;
    private static double[] runnerAngle;
    private static double[] runnerX;
    private static double[] runnerZ;
    private static double[] runnerRadius;
    private static double runnerY;

    private TrailsSelfTest() {
    }

    private static TrailsModule trails() {
        return (TrailsModule)FuriahsVisuals.instance.getModules().get("trails");
    }

    private static RibbonStyle ribbon() {
        return (RibbonStyle)TrailsSelfTest.trails().getStyle(TrailStyle.RIBBON);
    }

    private static CometStyle comet() {
        return (CometStyle)TrailsSelfTest.trails().getStyle(TrailStyle.COMET);
    }

    private static void walk(float forward, float turn) {
        TrailsSelfTest.INPUT.forward = forward;
        TrailsSelfTest.INPUT.turn = turn;
    }

    private static void stop() {
        TrailsSelfTest.INPUT.forward = 0.0f;
        TrailsSelfTest.INPUT.turn = 0.0f;
        TrailsSelfTest.INPUT.jumpOn = false;
        TrailsSelfTest.INPUT.sneakOn = false;
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        if (p != null) {
            p.func_70031_b(false);
        }
    }

    private static String f2(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    private static String f3(double v) {
        return String.format(Locale.ROOT, "%.3f", v);
    }

    private static String state() {
        TrailsModule m = TrailsSelfTest.trails();
        PlayerTrail p = m.selfForTest();
        if (p == null) {
            return "no trail yet";
        }
        PlayerTrail.StyleState s = p.styleOf(m.style.get());
        return "growing " + p.growing + ", speed " + TrailsSelfTest.f2(p.speed) + " blocks/s, strength " + (s == null ? "-" : TrailsSelfTest.f2(s.alpha)) + ", retract " + (s == null ? "-" : TrailsSelfTest.f2(s.retract)) + ", length " + (s == null ? "-" : TrailsSelfTest.f2(Math.max(s.length[0], s.length[1]))) + " blocks, points " + m.drawnPointsForTest() + ", head gap " + TrailsSelfTest.f3(m.headGapForTest()) + ", longest step " + TrailsSelfTest.f3(m.longestSegmentForTest());
    }

    private static PlayerTrail.StyleState styleState() {
        TrailsModule m = TrailsSelfTest.trails();
        PlayerTrail p = m.selfForTest();
        return p == null ? null : p.styleOf(m.style.get());
    }

    private static float length() {
        PlayerTrail.StyleState s = TrailsSelfTest.styleState();
        return s == null ? 0.0f : Math.max(s.length[0], s.length[1]);
    }

    static int step(Minecraft mc) {
        TrailsModule m = TrailsSelfTest.trails();
        EntityPlayerSP p = mc.field_71439_g;
        int s = step++;
        switch (s) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/gamerule sendCommandFeedback false");
                SelfTest.command(mc, "/gamerule doDaylightCycle false");
                SelfTest.command(mc, "/time set 6000");
                SelfTest.command(mc, "/weather clear");
                SelfTest.command(mc, "/fill ~-14 ~-1 ~-14 ~14 ~-1 ~14 minecraft:stone");
                SelfTest.command(mc, "/fill ~-14 ~ ~-14 ~14 ~4 ~14 minecraft:air");
                limitBefore = mc.field_71474_y.field_74350_i;
                vsyncBefore = mc.field_71474_y.field_74352_v;
                viewBefore = mc.field_71474_y.field_74320_O;
                mc.field_71474_y.field_74352_v = false;
                mc.field_71474_y.field_74350_i = 260;
                mc.field_71474_y.field_74320_O = 1;
                SelfTest.aim(mc, 0.0f, 25.0f);
                original = p.field_71158_b;
                p.field_71158_b = INPUT;
                TrailsSelfTest.stop();
                m.resetToDefaults();
                m.setEnabled(true);
                SelfTest.report("trails: on, " + m.style.get().displayName() + ", anchor " + m.getSelectedStyle().anchor().displayName() + ", standing: " + TrailsSelfTest.state() + " (expected not growing, no points)");
                if ("trails_others".equals(System.getProperty("furiahsvisuals.selftest.only"))) {
                    step = 240;
                }
                return 20;
            }
            case 1: {
                mc.field_71456_v.func_146158_b().func_146231_a();
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 50;
            }
            case 2: {
                SelfTest.report("trails: walking in a circle: " + TrailsSelfTest.state() + " (expected growing, about 4.3 blocks/s, a length about 4 blocks, head gap 0, steps under 0.3)");
                SelfTest.screenshot(mc, "trails_01_ribbon_walk");
                p.func_70031_b(true);
                return 40;
            }
            case 3: {
                SelfTest.report("trails: sprinting: " + TrailsSelfTest.state() + " (expected about 5.6 blocks/s and a longer trail)");
                SelfTest.screenshot(mc, "trails_02_ribbon_sprint");
                TrailsSelfTest.stop();
                phase = 0;
                ticks = 0;
                notes = "";
                return 1;
            }
            case 4: {
                PlayerTrail.StyleState st;
                PlayerTrail me = m.selfForTest();
                ++ticks;
                if (me != null && !me.growing && notes.isEmpty()) {
                    notes = "stopped growing after " + ticks + " ticks";
                }
                if ((st = TrailsSelfTest.styleState()) != null && st.alpha > 0.0f && ticks < 60) {
                    --step;
                    return 0;
                }
                SelfTest.report("trails: Fade out: " + notes + ", gone after " + ticks + " ticks; " + TrailsSelfTest.state() + " (expected stopping within about 5 ticks and gone 8 ticks later, no points)");
                TrailsSelfTest.walk(1.0f, 4.5f);
                step = 100;
                return 30;
            }
            case 100: {
                TrailsSelfTest.stop();
                return 5;
            }
            case 101: {
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 5;
            }
            case 102: {
                PlayerTrail.StyleState st = TrailsSelfTest.styleState();
                SelfTest.report("trails: walking again right after a short stop: " + TrailsSelfTest.state() + "; the old part " + (st != null && st.hasGhost() ? "fading on its own, strength " + TrailsSelfTest.f2(st.ghostAlpha) : "gone") + " (expected growing, the old part fading)");
                SelfTest.screenshot(mc, "trails_02b_ribbon_restart");
                return 10;
            }
            case 103: {
                PlayerTrail.StyleState st = TrailsSelfTest.styleState();
                SelfTest.report("trails: 0.5 s later: the old part " + (st != null && st.hasGhost() ? "still there" : "gone") + " (expected gone)");
                TrailsSelfTest.ribbonStyle().whenStop.set(TrailStyleBase.WhenStop.RETRACT);
                step = 5;
                return 20;
            }
            case 5: {
                lengthBefore = TrailsSelfTest.length();
                TrailsSelfTest.stop();
                ticks = 0;
                notes = "";
                return 1;
            }
            case 6: {
                PlayerTrail.StyleState st = TrailsSelfTest.styleState();
                if (st != null && st.retract > 0.0f && st.retract < 1.0f && ++ticks % 3 == 0) {
                    notes = notes + TrailsSelfTest.f2(TrailsSelfTest.length()) + " ";
                }
                if ((st == null || st.retract < 1.0f) && ticks < 60) {
                    --step;
                    return 0;
                }
                SelfTest.report("trails: Retract: from " + TrailsSelfTest.f2(lengthBefore) + " blocks: " + notes + "-> gone after " + ticks + " ticks; " + TrailsSelfTest.state() + " (expected the length shrinking to nothing in 0.5 s once stopped)");
                TrailsSelfTest.ribbonStyle().whenStop.set(TrailStyleBase.WhenStop.FREEZE);
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 30;
            }
            case 7: {
                lengthBefore = TrailsSelfTest.length();
                TrailsSelfTest.stop();
                return 12;
            }
            case 8: {
                PlayerTrail.StyleState st = TrailsSelfTest.styleState();
                SelfTest.report("trails: Freeze, 0.6 s after stopping: " + TrailsSelfTest.state() + "; strength " + (st == null ? "-" : TrailsSelfTest.f2(st.alpha)) + " (expected not growing, still drawn where it was: length near " + TrailsSelfTest.f2(lengthBefore) + ", fading over its Length)");
                SelfTest.screenshot(mc, "trails_02c_ribbon_freeze");
                return 30;
            }
            case 9: {
                SelfTest.report("trails: Freeze, 2.1 s after stopping: " + TrailsSelfTest.state() + " (expected no points: faded over its Length)");
                TrailsSelfTest.ribbonStyle().whenStop.set(TrailStyleBase.WhenStop.FADE);
                TrailsSelfTest.walk(1.0f, 0.0f);
                TrailsSelfTest.INPUT.jumpOn = true;
                return 14;
            }
            case 10: {
                SelfTest.report("trails: jumping: the trail rises " + TrailsSelfTest.f2(m.heightForTest()) + " blocks (expected about 1.2: the arc)");
                SelfTest.screenshot(mc, "trails_03_ribbon_jump");
                TrailsSelfTest.INPUT.jumpOn = false;
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 45;
            }
            case 11: {
                SelfTest.command(mc, "/tp @p ~12 ~ ~");
                return 2;
            }
            case 12: {
                SelfTest.report("trails: right after a teleport of 12 blocks: " + TrailsSelfTest.state() + " (expected the longest step under 0.5 blocks: nothing joins the two places); longest at " + m.longestWhereForTest());
                return 10;
            }
            case 13: {
                SelfTest.report("trails: 0.5 s after the teleport: " + TrailsSelfTest.state() + " (expected growing again, longest step under 0.5 blocks); longest at " + m.longestWhereForTest());
                SelfTest.command(mc, "/tp @p ~-12 ~ ~");
                return 30;
            }
            case 14: {
                m.moveWalking.set(false);
                return 30;
            }
            case 15: {
                SelfTest.report("trails: Walking off, walking: " + TrailsSelfTest.state() + " (expected not growing, no points)");
                m.moveWalking.set(true);
                m.moveAir.set(false);
                TrailsSelfTest.INPUT.jumpOn = true;
                ticks = 0;
                phase = 0;
                wasInAir = false;
                return 1;
            }
            case 16: {
                boolean air;
                ++ticks;
                PlayerTrail me = m.selfForTest();
                boolean bl = air = !p.field_70122_E;
                if (me != null && air && wasInAir && me.growing) {
                    ++phase;
                }
                wasInAir = air;
                if (ticks < 40) {
                    --step;
                    return 0;
                }
                SelfTest.report("trails: In the Air off, jumping for 2 s: growing in the air on " + phase + " ticks (expected 0)");
                m.moveAir.set(true);
                TrailsSelfTest.INPUT.jumpOn = false;
                m.minSpeed.set(5.0);
                return 30;
            }
            case 17: {
                SelfTest.report("trails: Minimum Speed 5, walking: " + TrailsSelfTest.state() + " (expected not growing)");
                p.func_70031_b(true);
                return 30;
            }
            case 18: {
                SelfTest.report("trails: Minimum Speed 5, sprinting: " + TrailsSelfTest.state() + " (expected growing)");
                p.func_70031_b(false);
                m.minSpeed.set(1.0);
                TrailsSelfTest.INPUT.sneakOn = true;
                return 30;
            }
            case 19: {
                SelfTest.report("trails: Sneaking off, sneaking: " + TrailsSelfTest.state() + " (expected not growing)");
                m.moveSneaking.set(true);
                return 30;
            }
            case 20: {
                PlayerTrail me = m.selfForTest();
                SelfTest.report("trails: Sneaking on, sneaking: " + TrailsSelfTest.state() + "; sneak dim " + (me == null ? "-" : TrailsSelfTest.f2(me.sneakForTest())) + " (expected growing at about 1.3 blocks/s, sneak dim 1: half as strong and 3/4 as wide)");
                SelfTest.screenshot(mc, "trails_04_ribbon_sneak");
                TrailsSelfTest.INPUT.sneakOn = false;
                m.moveSneaking.set(false);
                m.firstPerson.set(false);
                mc.field_71474_y.field_74320_O = 0;
                return 20;
            }
            case 21: {
                SelfTest.report("trails: first person, My Trail in First Person off: " + TrailsSelfTest.state() + " (expected growing, no points)");
                mc.field_71474_y.field_74320_O = 1;
                return 3;
            }
            case 22: {
                SelfTest.report("trails: back in F5: " + TrailsSelfTest.state() + " (expected points at once)");
                m.firstPerson.set(true);
                mc.field_71474_y.field_74320_O = 0;
                SelfTest.aim(mc, p.field_70177_z, 70.0f);
                return 20;
            }
            case 23: {
                SelfTest.report("trails: first person (on), looking down: " + TrailsSelfTest.state() + " (expected points: only past the near-camera fade)");
                SelfTest.screenshot(mc, "trails_05_first_person_down");
                mc.field_71474_y.field_74320_O = 1;
                SelfTest.aim(mc, p.field_70177_z, 25.0f);
                m.calm.set(true);
                Combat.fightForTest(true);
                return 15;
            }
            case 24: {
                SelfTest.report("trails: Calm in Combat, fighting for 0.75 s: strength " + TrailsSelfTest.f2(m.calmForTest()) + " (expected 0.25)");
                Combat.fightForTest(false);
                return 15;
            }
            case 25: {
                SelfTest.report("trails: Calm in Combat, 0.75 s after the fight: strength " + TrailsSelfTest.f2(m.calmForTest()) + " (expected 1)");
                m.calm.set(false);
                TrailsSelfTest.ribbon().orientation.set(RibbonStyle.Orientation.FLAT);
                TrailsSelfTest.ribbon().size.set(0.5);
                return 30;
            }
            case 26: {
                SelfTest.screenshot(mc, "trails_06_ribbon_flat");
                TrailsSelfTest.ribbon().orientation.set(RibbonStyle.Orientation.UPRIGHT);
                TrailsSelfTest.ribbon().twist.set(50.0);
                return 30;
            }
            case 27: {
                SelfTest.screenshot(mc, "trails_07_ribbon_upright_twist");
                TrailsSelfTest.ribbon().orientation.set(RibbonStyle.Orientation.FACING);
                TrailsSelfTest.ribbon().twist.set(0.0);
                TrailsSelfTest.ribbon().bands.set(3.0);
                TrailsSelfTest.ribbon().color.setMode(ColorSetting.Mode.CHROMA);
                return 30;
            }
            case 28: {
                SelfTest.report("trails: three bands, Chroma: " + TrailsSelfTest.state());
                SelfTest.screenshot(mc, "trails_08_ribbon_bands_chroma");
                TrailsSelfTest.ribbon().bands.set(1.0);
                TrailsSelfTest.ribbon().anchor.set(TrailAnchor.HANDS);
                return 30;
            }
            case 29: {
                SelfTest.report("trails: Hands (two trails): " + TrailsSelfTest.state() + " (expected about twice the points)");
                SelfTest.screenshot(mc, "trails_09_ribbon_hands");
                TrailsSelfTest.ribbon().anchor.reset();
                TrailsSelfTest.ribbon().size.reset();
                TrailsSelfTest.ribbon().color.setMode(ColorSetting.Mode.GLOBAL);
                TrailsSelfTest.ribbon().glint.set(true);
                return 30;
            }
            case 30: {
                SelfTest.screenshot(mc, "trails_10_ribbon_glint");
                TrailsSelfTest.ribbon().glint.set(false);
                m.style.set(TrailStyle.COMET);
                return 50;
            }
            case 31: {
                SelfTest.report("trails: Comet, walking in a circle: " + TrailsSelfTest.state() + "; sparkles " + TrailsSelfTest.trails().piecesForTest(TrailStyle.COMET) + " (expected some)");
                SelfTest.screenshot(mc, "trails_11_comet");
                p.func_70031_b(true);
                return 30;
            }
            case 32: {
                SelfTest.report("trails: Comet, sprinting: " + TrailsSelfTest.state() + "; sparkles " + TrailsSelfTest.trails().piecesForTest(TrailStyle.COMET));
                SelfTest.screenshot(mc, "trails_12_comet_sprint");
                mc.field_71474_y.field_74320_O = 2;
                return 20;
            }
            case 33: {
                SelfTest.screenshot(mc, "trails_13_comet_front");
                mc.field_71474_y.field_74320_O = 1;
                p.func_70031_b(false);
                TrailsSelfTest.stop();
                return 30;
            }
            case 34: {
                SelfTest.report("trails: Comet, stopped: " + TrailsSelfTest.state() + "; sparkles " + TrailsSelfTest.trails().piecesForTest(TrailStyle.COMET) + " (expected not growing)");
                m.style.set(TrailStyle.RIBBON);
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 60;
            }
            case 35: {
                SelfTest.report("trails: cost while walking (Ribbon, a 1 s trail): " + TrailsSelfTest.f3(m.renderMillisForTest()) + " ms a frame (CPU), FPS " + Minecraft.func_175610_ah() + "; " + TrailsSelfTest.state());
                m.style.set(TrailStyle.COMET);
                return 60;
            }
            case 36: {
                SelfTest.report("trails: cost while walking (Comet, picked again): " + TrailsSelfTest.f3(m.renderMillisForTest()) + " ms a frame (CPU), FPS " + Minecraft.func_175610_ah() + "; sparkles " + TrailsSelfTest.trails().piecesForTest(TrailStyle.COMET) + "; " + TrailsSelfTest.state() + " (expected a trail and sparkles)");
                m.style.set(TrailStyle.RIBBON);
                TrailsSelfTest.stop();
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 37: {
                densityBefore = MenuPrefs.VIEW_THEME.get();
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("trails");
                return 25;
            }
            case 38: {
                SelfTest.screenshot(mc, "trails_14_page");
                SelfTest.report("trails: starting look: " + SelfTest.screen(mc).lookForTest(-1));
                SelfTest.report("trails: Subtle: " + SelfTest.screen(mc).lookForTest(0));
                SelfTest.report("trails: Intense: " + SelfTest.screen(mc).lookForTest(2));
                SelfTest.report("trails: Balanced: " + SelfTest.screen(mc).lookForTest(1));
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                return 20;
            }
            case 39: {
                SelfTest.screenshot(mc, "trails_15_page_compact");
                SelfTest.screen(mc).densityForTest(Density.Mode.DENSE);
                return 20;
            }
            case 40: {
                SelfTest.screenshot(mc, "trails_16_page_dense");
                SelfTest.screen(mc).densityForTest(densityBefore);
                m.style.set(TrailStyle.COMET);
                return 20;
            }
            case 41: {
                SelfTest.screenshot(mc, "trails_17_page_comet");
                m.style.set(TrailStyle.RIBBON);
                SelfTest.report("trails: the cards' figures have recorded " + m.cardSamplesForTest(TrailStyle.RIBBON) + " (Ribbon) and " + m.cardSamplesForTest(TrailStyle.COMET) + " (Comet) points of path (expected some each); the previews draw in " + TrailsSelfTest.f3(m.previewMillisForTest()) + " ms");
                SelfTest.report("trails: the big preview starts on " + (m.previewDayForTest() ? "Day" : "Dark") + " (expected Dark); the slate backdrop for Brushstroke " + m.drawsDarkForTest(TrailStyle.BRUSHSTROKE) + ", Wraith " + m.drawsDarkForTest(TrailStyle.WRAITH) + ", Rose Path " + m.drawsDarkForTest(TrailStyle.ROSE_PATH) + " (expected true each), Ribbon " + m.drawsDarkForTest(TrailStyle.RIBBON) + " (expected false)");
                m.previewButtonForTest(false, 4);
                m.previewButtonForTest(false, 2);
                return 25;
            }
            case 42: {
                SelfTest.screenshot(mc, "trails_18_preview_day_orbit");
                SelfTest.report("trails: Day pressed: the big preview is on " + (m.previewDayForTest() ? "Day" : "Dark") + ", remembered as " + (MenuMemory.previewDay(m.getId()) ? "Day" : "Dark") + " (expected Day, Day)");
                m.previewButtonForTest(false, 3);
                m.previewButtonForTest(false, 1);
                m.previewButtonForTest(true, 1);
                return 25;
            }
            case 43: {
                SelfTest.screenshot(mc, "trails_19_preview_behind_sprint");
                m.previewButtonForTest(true, 4);
                return 25;
            }
            case 44: {
                SelfTest.screenshot(mc, "trails_20_preview_stop");
                m.previewButtonForTest(false, 0);
                m.previewButtonForTest(false, 3);
                m.previewButtonForTest(true, 0);
                m.combine.set(true);
                SelfTest.report("trails: Combine Styles on: " + m.combinedOn() + " style(s) switched on (expected 1, the picked one); Comet's switch: " + m.togglePill(TrailStyle.COMET) + " (expected true)");
                return 30;
            }
            case 45: {
                SelfTest.screenshot(mc, "trails_21_page_combine");
                boolean off = m.togglePill(TrailStyle.COMET);
                boolean last = m.togglePill(TrailStyle.RIBBON);
                SelfTest.report("trails: Comet's switch again: " + off + " (expected true: off), then Ribbon's: " + last + " (expected false: the last one stays on)");
                m.togglePill(TrailStyle.COMET);
                mc.func_147108_a(null);
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 45;
            }
            case 46: {
                SelfTest.report("trails: Ribbon and Comet together, walking: " + m.runningCount() + " styles running (expected 2); " + TrailsSelfTest.state() + "; sparkles " + TrailsSelfTest.trails().piecesForTest(TrailStyle.COMET) + " (expected about twice the points)");
                SelfTest.screenshot(mc, "trails_22_world_combine");
                TrailsSelfTest.stop();
                m.combine.set(false);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 47: {
                SelfTest.screen(mc).selectModuleForTest("trails");
                SelfTest.screen(mc).searchForTest("ribbon");
                return 6;
            }
            case 48: {
                SelfTest.report("trails: search 'ribbon': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("sparkle");
                return 6;
            }
            case 49: {
                SelfTest.report("trails: search 'sparkle': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("sneaking");
                return 6;
            }
            case 50: {
                SelfTest.report("trails: search 'sneaking': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("orbit");
                return 6;
            }
            case 51: {
                SelfTest.report("trails: search 'orbit': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("");
                mc.func_147108_a(null);
                step = 200;
                return 10;
            }
            case 200: {
                shots = TrailsSelfTest.shots(m);
                shot = 0;
                mc.field_71474_y.field_74320_O = 2;
                SelfTest.aim(mc, p.field_70177_z, -30.0f);
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 5;
            }
            case 201: {
                Shot sh = shots[shot];
                TrailsSelfTest.resetStyle(m.getSelectedStyle());
                m.style.set(sh.style);
                if (sh.setup != null) {
                    sh.setup.run();
                }
                p.func_70031_b(sh.sprint);
                TrailsSelfTest.INPUT.jumpOn = sh.jump;
                TrailsSelfTest.walk(1.0f, 4.5f);
                return sh.wait;
            }
            case 202: {
                Shot sh = shots[shot];
                SelfTest.report("trails: " + sh.label + ": " + TrailsSelfTest.state() + "; pieces " + m.piecesForTest(sh.style) + " (all styles " + m.worldFrameForTest().allPieces() + "); cost " + TrailsSelfTest.f3(m.renderMillisForTest()) + " ms a frame (CPU), FPS " + Minecraft.func_175610_ah() + (sh.check != null ? "; " + sh.check.get() : ""));
                SelfTest.screenshot(mc, "trails_" + sh.file);
                if (++shot < shots.length) {
                    step = 201;
                }
                return 1;
            }
            case 203: {
                TrailsSelfTest.resetStyle(m.getSelectedStyle());
                TrailsSelfTest.INPUT.jumpOn = false;
                mc.field_71474_y.field_74320_O = 1;
                TrailsSelfTest.stop();
                SelfTest.command(mc, "/fill ~-14 ~-1 ~-14 ~14 ~-1 ~14 minecraft:stone");
                SelfTest.command(mc, "/fill ~-14 ~ ~-14 ~14 ~4 ~14 minecraft:air");
                SelfTest.aim(mc, -90.0f, 30.0f);
                m.style.set(TrailStyle.FOOTPRINTS);
                return 10;
            }
            case 204: {
                startX = Math.floor(p.field_70165_t) + 0.5;
                startY = p.field_70163_u;
                startZ = Math.floor(p.field_70161_v) + 0.5;
                SelfTest.command(mc, "/tp @p " + TrailsSelfTest.f2(startX) + " " + TrailsSelfTest.f2(startY) + " " + TrailsSelfTest.f2(startZ) + " -90 30");
                SelfTest.command(mc, "/fill ~1 ~ ~-1 ~3 ~ ~1 minecraft:stone_slab 0");
                SelfTest.command(mc, "/fill ~4 ~ ~-1 ~5 ~ ~1 minecraft:carpet 0");
                SelfTest.command(mc, "/fill ~6 ~ ~-1 ~7 ~ ~1 minecraft:snow_layer 0");
                SelfTest.command(mc, "/fill ~8 ~ ~-1 ~8 ~ ~1 minecraft:stone_stairs 0");
                SelfTest.command(mc, "/fill ~9 ~ ~-1 ~9 ~ ~1 minecraft:stone_stairs 1");
                TrailsSelfTest.footprints().length.set(5.0);
                return 10;
            }
            case 205: {
                m.worldFrameForTest().clearPieces(TrailStyle.FOOTPRINTS);
                TrailsSelfTest.walk(1.0f, 0.0f);
                return 55;
            }
            case 206: {
                TrailsSelfTest.stop();
                SelfTest.report("trails: Footprints over slabs, carpets, snow layers and stairs: " + TrailsSelfTest.footprints().printsForTest(m.worldFrameForTest()) + " (expected every print on the surface, none over air; heights 0, 0.5, 0.063, 0.125 and the stairs' 0.5 and 1)");
                SelfTest.aim(mc, 90.0f, 40.0f);
                return 10;
            }
            case 207: {
                SelfTest.screenshot(mc, "trails_70_footprints_lane");
                SelfTest.command(mc, "/tp @p " + TrailsSelfTest.f2(startX) + " " + TrailsSelfTest.f2(startY) + " " + TrailsSelfTest.f2(startZ) + " -90 30");
                SelfTest.command(mc, "/fill ~-4 ~-1 ~-4 ~-2 ~-1 ~4 minecraft:water");
                return 5;
            }
            case 208: {
                SelfTest.aim(mc, 0.0f, 30.0f);
                SelfTest.command(mc, "/tp @p ~-3 ~ ~-3");
                m.worldFrameForTest().clearPieces(TrailStyle.FOOTPRINTS);
                TrailsSelfTest.walk(0.6f, 0.0f);
                return 25;
            }
            case 209: {
                SelfTest.report("trails: Footprints wading through water: in water " + p.func_70090_H() + "; " + TrailsSelfTest.footprints().printsForTest(m.worldFrameForTest()) + " (expected no prints)");
                TrailsSelfTest.stop();
                SelfTest.command(mc, "/fill " + (int)Math.floor(startX - 4.0) + " " + (int)Math.floor(startY - 1.0) + " " + (int)Math.floor(startZ - 4.0) + " " + (int)Math.floor(startX - 2.0) + " " + (int)Math.floor(startY - 1.0) + " " + (int)Math.floor(startZ + 4.0) + " minecraft:stone");
                SelfTest.command(mc, "/tp @p " + TrailsSelfTest.f2(startX) + " " + TrailsSelfTest.f2(startY) + " " + TrailsSelfTest.f2(startZ) + " 90 30");
                return 10;
            }
            case 210: {
                m.worldFrameForTest().clearPieces(TrailStyle.FOOTPRINTS);
                TrailsSelfTest.walk(1.0f, 0.0f);
                TrailsSelfTest.INPUT.jumpOn = true;
                return 40;
            }
            case 211: {
                SelfTest.report("trails: Footprints while jumping along: " + TrailsSelfTest.footprints().printsForTest(m.worldFrameForTest()) + " (expected fewer prints than walking, all on the surface)");
                TrailsSelfTest.INPUT.jumpOn = false;
                TrailsSelfTest.stop();
                TrailsSelfTest.resetStyle(TrailsSelfTest.footprints());
                SelfTest.command(mc, "/tp @p " + TrailsSelfTest.f2(startX) + " " + TrailsSelfTest.f2(startY) + " " + TrailsSelfTest.f2(startZ) + " -90 30");
                return 5;
            }
            case 212: {
                int bx = (int)Math.floor(startX);
                int by = (int)Math.floor(startY);
                int bz = (int)Math.floor(startZ);
                SelfTest.command(mc, "/fill " + (bx + 11) + " " + (by - 4) + " " + (bz - 1) + " " + (bx + 13) + " " + (by - 4) + " " + (bz + 1) + " minecraft:stone");
                SelfTest.command(mc, "/fill " + (bx + 11) + " " + (by - 3) + " " + (bz - 1) + " " + (bx + 13) + " " + (by - 1) + " " + (bz + 1) + " minecraft:air");
                m.style.set(TrailStyle.LIGHT_WALL);
                TrailsSelfTest.lightWall().length.set(5.0);
                TrailsSelfTest.lightWall().maxLength.set(30.0);
                TrailsSelfTest.lightWall().whenStop.set(TrailStyleBase.WhenStop.FREEZE);
                TrailsSelfTest.walk(1.0f, 0.0f);
                return 62;
            }
            case 213: {
                TrailsSelfTest.stop();
                SelfTest.report("trails: Light Wall over the lane and down a 3-block drop: " + TrailsSelfTest.lightWall().wallPiecesForTest() + " pieces (expected 2: the steps of up to a block bend, the drop starts a new piece); " + TrailsSelfTest.state());
                SelfTest.command(mc, "/tp @p " + TrailsSelfTest.f2(startX - 2.0) + " " + TrailsSelfTest.f2(startY) + " " + TrailsSelfTest.f2(startZ + 2.5) + " -125 25");
                return 8;
            }
            case 214: {
                SelfTest.screenshot(mc, "trails_71_lightwall_lane");
                SelfTest.command(mc, "/tp @p " + TrailsSelfTest.f2(startX) + " " + TrailsSelfTest.f2(startY) + " " + TrailsSelfTest.f2(startZ) + " -90 30");
                TrailsSelfTest.resetStyle(TrailsSelfTest.lightWall());
                m.style.set(TrailStyle.AFTERIMAGE);
                TrailsSelfTest.afterimage().spacing.set(0.4);
                SelfTest.aim(mc, 0.0f, 25.0f);
                TrailsSelfTest.walk(1.0f, 4.5f);
                p.func_70031_b(true);
                return 60;
            }
            case 215: {
                SelfTest.report("trails: Afterimage, Spacing 0.4, Max 4, sprinting 3 s: " + TrailsSelfTest.afterimage().ghostsForTest(m.worldFrameForTest(), p.func_145782_y()) + " (expected 4 of them yours, none over armor)");
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.chest minecraft:diamond_chestplate");
                return 30;
            }
            case 216: {
                SelfTest.report("trails: Afterimage wearing a chestplate: " + TrailsSelfTest.afterimage().ghostsForTest(m.worldFrameForTest(), p.func_145782_y()) + " (expected 4 shaped over armor)");
                SelfTest.screenshot(mc, "trails_72_afterimage_armor");
                MiscModule misc = TrailsSelfTest.misc();
                miscBefore = misc.isEnabled();
                armorBefore = misc.armorOn.get();
                misc.setEnabled(true);
                misc.armorOn.set(true);
                misc.hideForTest(1, true, true);
                return 30;
            }
            case 217: {
                SelfTest.report("trails: Afterimage, the chestplate hidden by Misc's Hide armor: " + TrailsSelfTest.afterimage().ghostsForTest(m.worldFrameForTest(), p.func_145782_y()) + " (expected none shaped over armor)");
                SelfTest.screenshot(mc, "trails_73_afterimage_hide_armor");
                MiscModule misc = TrailsSelfTest.misc();
                misc.hideForTest(1, true, false);
                misc.armorOn.set(armorBefore);
                misc.setEnabled(miscBefore);
                SelfTest.command(mc, "/replaceitem entity @p slot.armor.chest minecraft:air");
                mc.field_71474_y.field_74320_O = 0;
                SelfTest.aim(mc, p.field_70177_z, 10.0f);
                return 40;
            }
            case 218: {
                SelfTest.report("trails: Afterimage in first person, sprinting in a circle: " + TrailsSelfTest.afterimage().ghostsForTest(m.worldFrameForTest(), p.func_145782_y()) + " (the screenshot: none in your face)");
                SelfTest.screenshot(mc, "trails_74_afterimage_first_person");
                mc.field_71474_y.field_74320_O = 1;
                SelfTest.aim(mc, p.field_70177_z, 25.0f);
                TrailsSelfTest.resetStyle(TrailsSelfTest.afterimage());
                m.style.set(TrailStyle.EMBERS);
                return 40;
            }
            case 219: {
                piecesBefore = ((EmbersStyle)m.getStyle(TrailStyle.EMBERS)).burstsForTest();
                TrailsSelfTest.stop();
                return 10;
            }
            case 220: {
                SelfTest.report("trails: Embers, stopping from a sprint: " + (((EmbersStyle)m.getStyle(TrailStyle.EMBERS)).burstsForTest() - piecesBefore) + " burst(s) of extra sparks (expected 1)");
                SelfTest.screenshot(mc, "trails_75_embers_stop_burst");
                m.style.set(TrailStyle.SPEED_LINES);
                TrailsSelfTest.walk(1.0f, 4.5f);
                p.func_70031_b(true);
                return 40;
            }
            case 221: {
                piecesBefore = m.piecesForTest(TrailStyle.SPEED_LINES);
                TrailsSelfTest.INPUT.jumpOn = true;
                return 40;
            }
            case 222: {
                SelfTest.report("trails: Speed Lines, lines alive sprinting " + piecesBefore + ", sprint-jumping " + m.piecesForTest(TrailStyle.SPEED_LINES) + " (expected about twice as many)");
                TrailsSelfTest.INPUT.jumpOn = false;
                p.func_70031_b(false);
                return 30;
            }
            case 223: {
                SelfTest.report("trails: Speed Lines, walking (Only While Sprinting): lines " + m.piecesForTest(TrailStyle.SPEED_LINES) + " (expected none left)");
                m.style.set(TrailStyle.RIBBON);
                m.combine.set(true);
                m.togglePill(TrailStyle.EMBERS);
                m.togglePill(TrailStyle.ICONS);
                SelfTest.report("trails: Combine Styles, Ribbon + Embers + Icons: " + m.combinedOn() + " on (expected 3); a fourth: " + m.togglePill(TrailStyle.SMOKE) + " (expected false: at most 3)");
                p.func_70031_b(true);
                return 50;
            }
            case 224: {
                SelfTest.report("trails: Ribbon + Embers + Icons, sprinting: " + m.runningCount() + " running; " + TrailsSelfTest.state() + "; pieces " + m.worldFrameForTest().allPieces() + "; cost " + TrailsSelfTest.f3(m.renderMillisForTest()) + " ms a frame (CPU), FPS " + Minecraft.func_175610_ah());
                SelfTest.screenshot(mc, "trails_76_combine_pieces");
                TrailsSelfTest.stop();
                m.combine.set(false);
                for (TrailStyle t : TrailStyle.values()) {
                    m.getStyle((TrailStyle)t).on.reset();
                }
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 225: {
                SelfTest.screen(mc).selectModuleForTest("trails");
                return 30;
            }
            case 226: {
                SelfTest.screenshot(mc, "trails_77_page_cards");
                StringBuilder b = new StringBuilder();
                for (TrailStyle t : TrailStyle.values()) {
                    b.append(t.displayName()).append(' ').append(m.cardSamplesForTest(t)).append(", ");
                }
                SelfTest.report("trails: the cards' recorded points: " + b + "previews " + TrailsSelfTest.f3(m.previewMillisForTest()) + " ms");
                m.style.set(TrailStyle.AFTERIMAGE);
                m.previewButtonForTest(true, 1);
                return 40;
            }
            case 227: {
                SelfTest.screenshot(mc, "trails_78_preview_afterimage");
                m.style.set(TrailStyle.FOOTPRINTS);
                m.previewButtonForTest(true, 0);
                return 50;
            }
            case 228: {
                SelfTest.screenshot(mc, "trails_79_preview_footprints");
                m.style.set(TrailStyle.ICONS);
                return 40;
            }
            case 229: {
                SelfTest.screenshot(mc, "trails_80_preview_icons");
                m.style.set(TrailStyle.SPEED_LINES);
                return 30;
            }
            case 230: {
                SelfTest.screenshot(mc, "trails_81_preview_speedlines_walk_note");
                SelfTest.report("trails: the previews draw in " + TrailsSelfTest.f3(m.previewMillisForTest()) + " ms");
                m.style.set(TrailStyle.RIBBON);
                SelfTest.screen(mc).searchForTest("snowflake");
                return 6;
            }
            case 231: {
                SelfTest.report("trails: search 'snowflake': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("glitch");
                return 6;
            }
            case 232: {
                SelfTest.report("trails: search 'glitch': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("");
                mc.func_147108_a(null);
                step = 240;
                return 10;
            }
            case 240: {
                TrailsSelfTest.resetStyle(m.getSelectedStyle());
                m.style.set(TrailStyle.RIBBON);
                TrailsSelfTest.stop();
                mc.field_71474_y.field_74320_O = 1;
                SelfTest.aim(mc, 0.0f, 40.0f);
                SelfTest.command(mc, "/fill ~-20 ~-1 ~-20 ~20 ~-1 ~20 minecraft:stone");
                SelfTest.command(mc, "/fill ~-20 ~ ~-20 ~20 ~4 ~20 minecraft:air");
                m.showFor.set(TrailsModule.ShowFor.ALL);
                TestDummy.spawnQuietly(mc);
                TestDummy.runAround(mc, Long.MAX_VALUE, true);
                return 60;
            }
            case 241: {
                SelfTest.report("trails: Show For All players, the dummy running circles around you: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + "; " + m.othersForTest() + " (expected picked, may show, growing, no team color)");
                SelfTest.screenshot(mc, "trails_90_others_dummy");
                SelfTest.command(mc, "/scoreboard teams add fvred");
                SelfTest.command(mc, "/scoreboard teams option fvred color red");
                SelfTest.command(mc, "/scoreboard teams join fvred Dummy");
                m.otherColor.set(TrailsModule.OtherColor.TEAM);
                return 30;
            }
            case 242: {
                SelfTest.report("trails: Other Players' Color: Team color, the dummy in a red team: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected team color #FF5555)");
                SelfTest.screenshot(mc, "trails_91_others_team_color");
                SelfTest.command(mc, "/scoreboard teams join fvred " + p.func_70005_c_());
                m.skipTeammates.set(true);
                return 20;
            }
            case 243: {
                SelfTest.report("trails: Skip Teammates, you and the dummy both in the red team: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected not picked: fading out or gone)");
                m.skipTeammates.set(false);
                SelfTest.command(mc, "/scoreboard teams leave " + p.func_70005_c_());
                SelfTest.command(mc, "/scoreboard teams remove fvred");
                m.otherColor.reset();
                return 30;
            }
            case 244: {
                m.showFor.set(TrailsModule.ShowFor.ONLY_ME);
                return 8;
            }
            case 245: {
                SelfTest.report("trails: Show For Only me, 0.4 s later: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected no trail: faded out within 0.3 s and dropped)");
                m.showFor.set(TrailsModule.ShowFor.OTHERS);
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 30;
            }
            case 246: {
                SelfTest.report("trails: Show For Only others, walking: your trail's strength " + TrailsSelfTest.f2(m.selfShownForTest()) + ", points " + m.drawnPointsForTest() + " (expected 0 and 0); the dummy: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected picked)");
                TrailsSelfTest.stop();
                m.showFor.set(TrailsModule.ShowFor.ALL);
                TestDummy.runAround(p.field_70165_t + 12.0, p.field_70161_v, 2.0, Long.MAX_VALUE, false);
                m.maxDistance.set(8.0);
                return 70;
            }
            case 247: {
                SelfTest.report("trails: Max Distance 8, the dummy circling 12 blocks away: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected no trail)");
                m.maxDistance.reset();
                return 40;
            }
            case 248: {
                SelfTest.report("trails: Max Distance 32, the dummy 12 blocks away: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected picked, growing)");
                SelfTest.command(mc, "/fill ~6 ~ ~-7 ~6 ~5 ~7 minecraft:stone");
                ticks = 0;
                phase = -1;
                piecesBefore = -1;
                return 1;
            }
            case 249: {
                ++ticks;
                PlayerTrail o = m.otherForTest(TrailsSelfTest.dummyId());
                if (o != null && !o.growing && phase < 0) {
                    phase = ticks;
                }
                if ((o == null || m.otherStateForTest(TrailsSelfTest.dummyId()).contains("strength 0.00")) && piecesBefore < 0) {
                    piecesBefore = ticks;
                }
                if (piecesBefore < 0 && ticks < 60) {
                    --step;
                    return 0;
                }
                SelfTest.report("trails: Fair play, the dummy behind a wall: its trail stopped growing after " + TrailsSelfTest.f2((double)phase / 20.0) + " s and was gone after " + TrailsSelfTest.f2((double)piecesBefore / 20.0) + " s (expected about 0.5 to 0.75 s, then within 0.5 s more)");
                SelfTest.screenshot(mc, "trails_92_others_fair_play_wall");
                SelfTest.command(mc, "/fill ~6 ~ ~-7 ~6 ~5 ~7 minecraft:air");
                return 30;
            }
            case 250: {
                SelfTest.report("trails: Fair play, the wall gone: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected picked, may show, growing)");
                TestDummy.runAround(p.field_70165_t + 20.0, p.field_70161_v, 2.0, Long.MAX_VALUE, false);
                return 70;
            }
            case 251: {
                SelfTest.report("trails: Detail for Others, the dummy 20 blocks away: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected reduced true)");
                TestDummy.runAround(mc, Long.MAX_VALUE, true);
                return 50;
            }
            case 252: {
                EntityOtherPlayerMP d = TestDummy.get();
                SelfTest.report("trails: the dummy back near: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected reduced false)");
                if (d != null) {
                    d.func_82142_c(true);
                }
                return 8;
            }
            case 253: {
                SelfTest.report("trails: the dummy invisible, 0.4 s later: " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected may not show, strength 0: faded within 0.3 s)");
                EntityOtherPlayerMP d = TestDummy.get();
                if (d != null) {
                    d.func_82142_c(false);
                }
                TrailsSelfTest.runners(mc, p, 7);
                ticks = 0;
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 1;
            }
            case 254: {
                TrailsSelfTest.moveRunners();
                if (++ticks < 70) {
                    --step;
                    return 0;
                }
                SelfTest.report("trails: Ribbon, you and 8 others running: " + m.othersForTest() + "; cost " + TrailsSelfTest.f3(m.renderMillisForTest()) + " ms a frame (CPU), FPS " + Minecraft.func_175610_ah() + " (expected 8 picked; under 0.6 ms)");
                SelfTest.screenshot(mc, "trails_93_others_nine_ribbon");
                m.style.set(TrailStyle.AFTERIMAGE);
                ticks = 0;
                return 0;
            }
            case 255: {
                TrailsSelfTest.moveRunners();
                if (++ticks < 70) {
                    --step;
                    return 0;
                }
                SelfTest.report("trails: Afterimage, you and 8 others running: " + m.othersForTest() + "; ghosts " + m.piecesForTest(TrailStyle.AFTERIMAGE) + " (at most 24); cost " + TrailsSelfTest.f3(m.renderMillisForTest()) + " ms a frame (CPU) (expected under 0.6 ms); " + TrailsSelfTest.afterimage().passMillisForTest());
                SelfTest.screenshot(mc, "trails_94_others_nine_afterimage");
                m.style.set(TrailStyle.EMBERS);
                ticks = 0;
                return 0;
            }
            case 256: {
                TrailsSelfTest.moveRunners();
                if (++ticks < 70) {
                    --step;
                    return 0;
                }
                SelfTest.report("trails: Embers, you and 8 others running: " + m.othersForTest() + "; pieces " + m.piecesForTest(TrailStyle.EMBERS) + "; cost " + TrailsSelfTest.f3(m.renderMillisForTest()) + " ms a frame (CPU)");
                m.style.set(TrailStyle.RIBBON);
                m.maxPlayers.set(4.0);
                ticks = 0;
                return 0;
            }
            case 257: {
                TrailsSelfTest.moveRunners();
                if (++ticks < 40) {
                    --step;
                    return 0;
                }
                SelfTest.report("trails: Max Players 4: " + m.othersForTest() + " (expected 3 picked, the nearest; the rest fading out or gone)");
                m.maxPlayers.reset();
                TrailsSelfTest.removeRunners(mc);
                TrailsSelfTest.stop();
                m.showFor.set(TrailsModule.ShowFor.ONLY_ME);
                TestDummy.remove(mc, false);
                m.runTest();
                return 50;
            }
            case 258: {
                SelfTest.report("trails: Test button (Show For Only me), 2 s in: the dummy " + (TestDummy.get() != null ? "is there" : "is missing") + ", running " + TestDummy.isRunning() + "; " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected there, running, picked, growing)");
                SelfTest.screenshot(mc, "trails_95_test_button");
                return 120;
            }
            case 259: {
                SelfTest.report("trails: Test button, 8 s in: the dummy running " + TestDummy.isRunning() + "; " + m.otherStateForTest(TrailsSelfTest.dummyId()) + " (expected not running; no trail or fading)");
                TestDummy.remove(mc, false);
                m.otherColor.set(TrailsModule.OtherColor.TEAM);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 260: {
                SelfTest.screen(mc).selectModuleForTest("trails");
                m.previewButtonForTest(false, 5);
                return 40;
            }
            case 261: {
                SelfTest.screenshot(mc, "trails_96_preview_other_player");
                m.previewButtonForTest(false, 5);
                m.otherColor.reset();
                m.showFor.reset();
                mc.func_147108_a(null);
                step = 270;
                return 10;
            }
            case 270: {
                m.sprintBurst.set(true);
                m.style.set(TrailStyle.RIBBON);
                p.func_70031_b(false);
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 20;
            }
            case 271: {
                p.func_70031_b(true);
                return 3;
            }
            case 272: {
                SelfTest.report("trails: Sprint Burst, right after sprinting started: " + m.extrasForTest() + " (expected 9 pieces and 1 ring)");
                SelfTest.screenshot(mc, "trails_97_sprint_burst");
                p.func_70031_b(false);
                return 6;
            }
            case 273: {
                p.func_70031_b(true);
                return 3;
            }
            case 274: {
                SelfTest.report("trails: Sprint Burst, sprinting again 0.45 s later: " + m.extrasForTest() + " (expected no new burst: once a second at most)");
                m.sprintBurst.reset();
                TrailsSelfTest.stop();
                startX = Math.floor(p.field_70165_t);
                startY = Math.floor(p.field_70163_u + 0.01);
                startZ = Math.floor(p.field_70161_v);
                SelfTest.command(mc, "/fill " + TrailsSelfTest.pool(0, 1, 4, "minecraft:stone"));
                SelfTest.command(mc, "/fill " + TrailsSelfTest.pool(0, 1, 3, "minecraft:water"));
                m.bubbles.set(true);
                TrailsSelfTest.walk(0.5f, 4.0f);
                return 40;
            }
            case 275: {
                SelfTest.report("trails: Bubbles Underwater, in water " + p.func_70090_H() + ": " + m.extrasForTest() + " (expected bubbles)");
                SelfTest.screenshot(mc, "trails_98_bubbles");
                TrailsSelfTest.stop();
                m.bubbles.reset();
                SelfTest.command(mc, "/fill " + TrailsSelfTest.pool(0, 1, 4, "minecraft:air"));
                return 10;
            }
            case 276: {
                m.lighting.set(TrailsModule.Lighting.LIT);
                SelfTest.command(mc, "/time set 18000");
                TrailsSelfTest.walk(1.0f, 4.5f);
                return 40;
            }
            case 277: {
                SelfTest.report("trails: Lit by the world at midnight: the light where you are " + TrailsSelfTest.f2(m.selfLightForTest()) + " (expected well under 1: dark)");
                SelfTest.screenshot(mc, "trails_99_lit_midnight");
                m.lighting.reset();
                return 20;
            }
            case 278: {
                SelfTest.report("trails: Emissive at midnight: the light " + TrailsSelfTest.f2(m.selfLightForTest()) + " (expected 1)");
                SelfTest.screenshot(mc, "trails_99b_emissive_midnight");
                SelfTest.command(mc, "/time set 6000");
                m.style.set(TrailStyle.FOOTPRINTS);
                TrailsSelfTest.footprints().shape.set(FootprintsStyle.Shape.CUSTOM);
                TrailsSelfTest.footprints().image.set("furiah-missing-test.png");
                return 40;
            }
            case 279: {
                SelfTest.report("trails: Footprints with a missing custom image: warned about " + TrailsSelfTest.footprints().image.warnedForTest() + " (expected furiah-missing-test.png, once); prints " + m.piecesForTest(TrailStyle.FOOTPRINTS) + " (expected some: shoe prints)");
                TrailsSelfTest.resetStyle(TrailsSelfTest.footprints());
                TrailsSelfTest.stop();
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 15;
            }
            case 280: {
                SelfTest.screen(mc).selectModuleForTest("trails");
                SelfTest.screen(mc).searchForTest("frost");
                return 10;
            }
            case 281: {
                SelfTest.report("trails: search 'frost': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("bubbles");
                return 6;
            }
            case 282: {
                SelfTest.report("trails: search 'bubbles': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("lit by the world");
                return 6;
            }
            case 283: {
                SelfTest.report("trails: search 'lit by the world': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("");
                m.openSwingTrailsForTest();
                return 22;
            }
            case 284: {
                SelfTest.report("trails: the Weapon Swing Trails row: the menu shows " + SelfTest.screen(mc).pageForTest() + ", pulsing " + SelfTest.screen(mc).pulseForTest() + " (expected weapons, Swing Trail)");
                SelfTest.screenshot(mc, "trails_100_swing_trail_link");
                mc.func_147108_a(null);
                return 10;
            }
        }
        p.field_71158_b = original;
        TrailsSelfTest.stop();
        TrailsSelfTest.removeRunners(mc);
        TestDummy.remove(mc, false);
        m.resetToDefaults();
        m.setEnabled(false);
        mc.field_71474_y.field_74350_i = limitBefore;
        mc.field_71474_y.field_74352_v = vsyncBefore;
        mc.field_71474_y.field_74320_O = viewBefore;
        SelfTest.report("trails: done");
        return -1;
    }

    private static TrailStyleBase ribbonStyle() {
        return TrailsSelfTest.trails().getStyle(TrailStyle.RIBBON);
    }

    private static FootprintsStyle footprints() {
        return (FootprintsStyle)TrailsSelfTest.trails().getStyle(TrailStyle.FOOTPRINTS);
    }

    private static AfterimageStyle afterimage() {
        return (AfterimageStyle)TrailsSelfTest.trails().getStyle(TrailStyle.AFTERIMAGE);
    }

    private static LightWallStyle lightWall() {
        return (LightWallStyle)TrailsSelfTest.trails().getStyle(TrailStyle.LIGHT_WALL);
    }

    private static MiscModule misc() {
        return (MiscModule)FuriahsVisuals.instance.getModules().get("misc");
    }

    private static int dummyId() {
        return -4343;
    }

    private static String pool(int from, int to, int half, String block) {
        int x = (int)startX;
        int y = (int)startY;
        int z = (int)startZ;
        return x - half + " " + (y + from) + " " + (z - half) + " " + (x + half) + " " + (y + to) + " " + (z + half) + " " + block;
    }

    static void runners(Minecraft mc, EntityPlayerSP p, int n) {
        TrailsSelfTest.removeRunners(mc);
        runnerEntities = new EntityOtherPlayerMP[n];
        runnerAngle = new double[n];
        runnerX = new double[n];
        runnerZ = new double[n];
        runnerRadius = new double[n];
        runnerY = p.field_70163_u;
        for (int i = 0; i < n; ++i) {
            double around = (double)i * Math.PI * 2.0 / (double)n;
            double far = 4.0 + (double)(i % 5) * 2.2;
            TrailsSelfTest.runnerX[i] = p.field_70165_t + Math.sin(around) * far;
            TrailsSelfTest.runnerZ[i] = p.field_70161_v + Math.cos(around) * far;
            TrailsSelfTest.runnerRadius[i] = 1.5 + (double)(i % 3) * 0.5;
            TrailsSelfTest.runnerAngle[i] = i;
            EntityOtherPlayerMP e = new EntityOtherPlayerMP((World)mc.field_71441_e, new GameProfile(UUID.nameUUIDFromBytes(("furiahsvisuals:runner-" + i).getBytes(StandardCharsets.UTF_8)), "Runner" + i));
            e.func_70080_a(runnerX[i] + Math.sin(runnerAngle[i]) * runnerRadius[i], runnerY, runnerZ[i] + Math.cos(runnerAngle[i]) * runnerRadius[i], 0.0f, 0.0f);
            e.field_70122_E = true;
            mc.field_71441_e.func_73027_a(-5100 - i, (Entity)e);
            TrailsSelfTest.runnerEntities[i] = e;
        }
    }

    static void moveRunners() {
        for (int i = 0; i < runnerEntities.length; ++i) {
            EntityOtherPlayerMP e = runnerEntities[i];
            int n = i;
            runnerAngle[n] = runnerAngle[n] + 0.27999999999999997 / runnerRadius[i];
            double x = runnerX[i] + Math.sin(runnerAngle[i]) * runnerRadius[i];
            double z = runnerZ[i] + Math.cos(runnerAngle[i]) * runnerRadius[i];
            float yaw = (float)Math.toDegrees(Math.atan2(-Math.cos(runnerAngle[i]), -Math.sin(runnerAngle[i])));
            e.func_180426_a(x, runnerY, z, yaw, 0.0f, 3, false);
            e.func_70034_d(yaw);
            e.func_70031_b(true);
            e.field_70122_E = true;
        }
    }

    static void removeRunners(Minecraft mc) {
        for (int i = 0; i < runnerEntities.length; ++i) {
            if (mc.field_71441_e == null || mc.field_71441_e.func_73045_a(-5100 - i) != runnerEntities[i]) continue;
            mc.field_71441_e.func_73028_b(-5100 - i);
        }
        runnerEntities = new EntityOtherPlayerMP[0];
    }

    private static void resetStyle(TrailStyleBase st) {
        for (Setting s : st.getSettings()) {
            s.reset();
        }
    }

    private static void allIcons(IconsStyle ic) {
        for (IconsStyle.Icon i : IconsStyle.Icon.values()) {
            if (i == IconsStyle.Icon.CUSTOM || ic.icons.includes(i)) continue;
            ic.icons.toggle(i);
        }
    }

    private static Shot[] shots(TrailsModule m) {
        FootprintsStyle fp = TrailsSelfTest.footprints();
        AfterimageStyle ai = TrailsSelfTest.afterimage();
        EmbersStyle em = (EmbersStyle)m.getStyle(TrailStyle.EMBERS);
        SmokeStyle sm = (SmokeStyle)m.getStyle(TrailStyle.SMOKE);
        LightWallStyle lw = TrailsSelfTest.lightWall();
        HelixStyle hx = (HelixStyle)m.getStyle(TrailStyle.HELIX);
        IconsStyle ic = (IconsStyle)m.getStyle(TrailStyle.ICONS);
        Supplier<String> prints = () -> fp.printsForTest(m.worldFrameForTest());
        Supplier<String> ghosts = () -> ai.ghostsForTest(m.worldFrameForTest(), Minecraft.func_71410_x().field_71439_g.func_145782_y());
        Supplier<String> sorted = () -> "drawn far to near " + sm.sortedForTest(m.worldFrameForTest());
        Supplier<String> wall = () -> lw.wallPiecesForTest() + " wall piece(s)";
        return new Shot[]{new Shot("Footprints, walking in a circle", "30_footprints", TrailStyle.FOOTPRINTS, false, false, 60, null, prints), new Shot("Footprints, Frost", "31_footprints_frost", TrailStyle.FOOTPRINTS, false, false, 50, () -> fp.variant.set(FootprintsStyle.Variant.FROST), prints), new Shot("Footprints, Ripples, bare feet", "32_footprints_ripples", TrailStyle.FOOTPRINTS, false, false, 50, () -> {
            fp.variant.set(FootprintsStyle.Variant.RIPPLES);
            fp.shape.set(FootprintsStyle.Shape.BARE);
        }, prints), new Shot("Footprints, Scorch, paws", "33_footprints_scorch", TrailStyle.FOOTPRINTS, false, false, 50, () -> {
            fp.variant.set(FootprintsStyle.Variant.SCORCH);
            fp.shape.set(FootprintsStyle.Shape.PAW);
        }, prints), new Shot("Afterimage, sprinting", "34_afterimage", TrailStyle.AFTERIMAGE, true, false, 40, null, ghosts), new Shot("Afterimage, Outline", "35_afterimage_outline", TrailStyle.AFTERIMAGE, true, false, 30, () -> ai.mode.set(AfterimageStyle.Mode.OUTLINE), ghosts), new Shot("Afterimage, Hologram", "36_afterimage_hologram", TrailStyle.AFTERIMAGE, true, false, 30, () -> ai.mode.set(AfterimageStyle.Mode.HOLOGRAM), ghosts), new Shot("Afterimage, Glitch", "37_afterimage_glitch", TrailStyle.AFTERIMAGE, true, false, 30, () -> ai.mode.set(AfterimageStyle.Mode.GLITCH), ghosts), new Shot("Embers, Sparks", "38_embers_sparks", TrailStyle.EMBERS, false, false, 40, null, null), new Shot("Embers, Embers", "39_embers_embers", TrailStyle.EMBERS, false, false, 40, () -> em.variant.set(EmbersStyle.Variant.EMBERS), null), new Shot("Embers, Flames", "40_embers_flames", TrailStyle.EMBERS, false, false, 40, () -> em.variant.set(EmbersStyle.Variant.FLAMES), null), new Shot("Smoke", "41_smoke", TrailStyle.SMOKE, false, false, 50, null, sorted), new Shot("Smoke, Mist", "42_smoke_mist", TrailStyle.SMOKE, false, false, 40, () -> sm.variant.set(SmokeStyle.Variant.MIST), sorted), new Shot("Smoke, Ink", "43_smoke_ink", TrailStyle.SMOKE, false, false, 40, () -> sm.variant.set(SmokeStyle.Variant.INK), sorted), new Shot("Light Wall", "44_lightwall", TrailStyle.LIGHT_WALL, false, false, 50, null, wall), new Shot("Light Wall, Both, scan lines, dashed", "45_lightwall_both", TrailStyle.LIGHT_WALL, false, false, 40, () -> {
            lw.variant.set(LightWallStyle.Variant.BOTH);
            lw.scan.set(true);
            lw.dashed.set(true);
        }, wall), new Shot("Light Wall, Rise with Jumps, jumping", "46_lightwall_rise", TrailStyle.LIGHT_WALL, false, true, 30, () -> lw.rise.set(true), wall), new Shot("Helix", "47_helix", TrailStyle.HELIX, false, false, 50, null, null), new Shot("Helix, 3 strands, rungs", "48_helix_rungs", TrailStyle.HELIX, false, false, 40, () -> {
            hx.strands.set(3.0);
            hx.rungs.set(true);
        }, null), new Shot("Lightning", "49_lightning", TrailStyle.LIGHTNING, false, false, 40, null, null), new Shot("Stardust", "50_stardust", TrailStyle.STARDUST, false, false, 50, null, null), new Shot("Speed Lines, sprinting", "51_speedlines", TrailStyle.SPEED_LINES, true, false, 40, null, null), new Shot("Speed Lines, sprint-jumping", "52_speedlines_jump", TrailStyle.SPEED_LINES, true, true, 30, null, null), new Shot("Icons, hearts", "53_icons", TrailStyle.ICONS, false, false, 50, null, null), new Shot("Icons, every icon", "54_icons_all", TrailStyle.ICONS, false, false, 50, () -> TrailsSelfTest.allIcons(ic), null), new Shot("Icons, every icon, Tint off", "55_icons_untinted", TrailStyle.ICONS, false, false, 40, () -> {
            TrailsSelfTest.allIcons(ic);
            ic.tintIcons.set(false);
        }, null)};
    }

    static {
        INPUT = new TestInput();
        notes = "";
        runnerEntities = new EntityOtherPlayerMP[0];
    }

    private static final class Shot {
        final String label;
        final String file;
        final TrailStyle style;
        final boolean sprint;
        final boolean jump;
        final int wait;
        final Runnable setup;
        final Supplier<String> check;

        Shot(String label, String file, TrailStyle style, boolean sprint, boolean jump, int wait, Runnable setup, Supplier<String> check) {
            this.label = label;
            this.file = file;
            this.style = style;
            this.sprint = sprint;
            this.jump = jump;
            this.wait = wait;
            this.setup = setup;
            this.check = check;
        }
    }

    static final class TestInput
    extends MovementInput {
        float forward;
        boolean jumpOn;
        boolean sneakOn;
        float turn;

        TestInput() {
        }

        public void func_78898_a() {
            EntityPlayerSP p;
            this.field_78902_a = 0.0f;
            this.field_78900_b = this.forward;
            this.field_78901_c = this.jumpOn;
            this.field_78899_d = this.sneakOn;
            if (this.field_78899_d) {
                this.field_78900_b *= 0.3f;
            }
            if ((p = Minecraft.func_71410_x().field_71439_g) != null && this.turn != 0.0f) {
                p.field_70177_z += this.turn;
                p.field_70759_as = p.field_70177_z;
            }
        }
    }
}

