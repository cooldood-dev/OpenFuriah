/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiChat
 *  net.minecraft.client.gui.GuiScreen
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL15
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.core.TestDummy;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.module.motionblur.BlurStyle;
import com.furiah.visuals.module.motionblur.MotionBlurModule;
import com.furiah.visuals.render.GpuTimer;
import com.furiah.visuals.render.post.PostChain;
import com.furiah.visuals.render.post.PostFrame;
import java.nio.ByteBuffer;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

final class MotionBlurSelfTest {
    private static int step;
    private static final Probe BEFORE;
    private static final Probe AFTER;
    private static final GpuTimer TIMER;
    private static float turnPerTick;
    private static int limitBefore;
    private static boolean vsyncBefore;
    private static boolean cloudsBefore;
    private static int cloudsBeforeLevel;
    private static Density.Mode viewBefore;
    private static float measuredAt60;
    private static float measuredUnlimited;
    private static float measuredOff60;
    private static float measuredOffUnlimited;
    private static final float[] FRAMES_60;
    private static final float[] FRAMES_UNLIMITED;
    private static int frames60;
    private static int framesUnlimited;
    private static boolean waiting;
    private static int waitedTicks;
    private static long lastSpinNanos;
    private static float moveSpeed;
    private static float fovSpeed;
    private static float fovBefore;
    private static float dummyStep;
    private static double dummyStartX;
    private static int dummyDir;

    private MotionBlurSelfTest() {
    }

    private static MotionBlurModule blur() {
        return (MotionBlurModule)FuriahsVisuals.instance.getModules().get("motion_blur");
    }

    private static void measure(PostChain.Point point) {
        BEFORE.arm(point);
        AFTER.arm(point);
        waiting = true;
        waitedTicks = 0;
    }

    private static String result() {
        if (!MotionBlurSelfTest.AFTER.done || MotionBlurSelfTest.BEFORE.frame != MotionBlurSelfTest.AFTER.frame) {
            return "no frame measured";
        }
        float[] d = MotionBlurSelfTest.diff();
        return String.format(Locale.ROOT, "mean %.2f, max %.0f", Float.valueOf(d[0]), Float.valueOf(d[1]));
    }

    private static float[] diff() {
        long sum = 0L;
        int max = 0;
        int n = 230400;
        for (int i = 0; i < n; ++i) {
            for (int c = 0; c < 3; ++c) {
                int a = MotionBlurSelfTest.BEFORE.pixels.get(i * 4 + c) & 0xFF;
                int b = MotionBlurSelfTest.AFTER.pixels.get(i * 4 + c) & 0xFF;
                int d = Math.abs(a - b);
                sum += (long)d;
                max = Math.max(max, d);
            }
        }
        return new float[]{(float)sum / (float)(n * 3), max};
    }

    private static float mean() {
        return MotionBlurSelfTest.AFTER.done && MotionBlurSelfTest.BEFORE.frame == MotionBlurSelfTest.AFTER.frame ? MotionBlurSelfTest.diff()[0] : -1.0f;
    }

    private static float max() {
        return MotionBlurSelfTest.AFTER.done && MotionBlurSelfTest.BEFORE.frame == MotionBlurSelfTest.AFTER.frame ? MotionBlurSelfTest.diff()[1] : -1.0f;
    }

    static void frameStart() {
        MotionBlurSelfTest.spin();
    }

    private static void spin() {
        EntityOtherPlayerMP dummy;
        long now = System.nanoTime();
        float dt = lastSpinNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - lastSpinNanos) / 1.0E9f);
        lastSpinNanos = now;
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        if (p == null) {
            return;
        }
        if (turnPerTick != 0.0f) {
            float d = turnPerTick * 20.0f * dt;
            p.field_70177_z += d;
            p.field_70126_B += d;
        }
        if (fovSpeed != 0.0f) {
            Minecraft.func_71410_x().field_71474_y.field_74334_X += fovSpeed * dt;
        }
        Object object = dummy = dummyStep != 0.0f ? TestDummy.get() : null;
        if (dummy != null) {
            double dx;
            if (Double.isNaN(dummyStartX)) {
                dummyStartX = dummy.field_70165_t;
            }
            if (Math.abs(dummy.field_70165_t + (dx = (double)((float)dummyDir * dummyStep * dt)) - dummyStartX) > 2.0) {
                dummyDir = -dummyDir;
                dx = -dx;
            }
            dummy.func_70107_b(dummy.field_70165_t + dx, dummy.field_70163_u, dummy.field_70161_v);
            dummy.field_70169_q += dx;
            dummy.field_70142_S += dx;
        } else if (dummyStep == 0.0f) {
            dummyStartX = Double.NaN;
        }
        if (moveSpeed != 0.0f) {
            double yaw = Math.toRadians(p.field_70177_z);
            double dx = -Math.sin(yaw) * (double)moveSpeed * (double)dt;
            double dz = Math.cos(yaw) * (double)moveSpeed * (double)dt;
            p.func_70107_b(p.field_70165_t + dx, p.field_70163_u, p.field_70161_v + dz);
            p.field_70169_q += dx;
            p.field_70142_S += dx;
            p.field_70166_s += dz;
            p.field_70136_U += dz;
        }
    }

    private static String fmt(float v) {
        return String.format(Locale.ROOT, "%.4f", Float.valueOf(v));
    }

    private static String frames(float[] values) {
        float sum = 0.0f;
        float min = Float.MAX_VALUE;
        float max = -3.4028235E38f;
        for (float v : values) {
            sum += v;
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        return String.format(Locale.ROOT, "%.2f (%d frames: %.2f-%.2f)", Float.valueOf(sum / (float)values.length), values.length, Float.valueOf(min), Float.valueOf(max));
    }

    static int step(Minecraft mc) {
        MotionBlurModule m = MotionBlurSelfTest.blur();
        if (waiting) {
            if (!(MotionBlurSelfTest.AFTER.done && MotionBlurSelfTest.BEFORE.frame == MotionBlurSelfTest.AFTER.frame || waitedTicks++ >= 60)) {
                return 1;
            }
            waiting = false;
        }
        int s = step++;
        switch (s) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/gamerule doDaylightCycle false");
                SelfTest.command(mc, "/time set 6000");
                SelfTest.command(mc, "/weather clear");
                limitBefore = mc.field_71474_y.field_74350_i;
                vsyncBefore = mc.field_71474_y.field_74352_v;
                cloudsBeforeLevel = mc.field_71474_y.field_74345_l;
                mc.field_71474_y.field_74345_l = 0;
                mc.field_71474_y.field_74352_v = false;
                mc.field_71474_y.field_74350_i = 260;
                mc.field_71474_y.field_74320_O = 0;
                SelfTest.aim(mc, 30.0f, 60.0f);
                m.resetToDefaults();
                m.setEnabled(false);
                PostChain.placeForTest(BEFORE, 0);
                PostChain.placeForTest(AFTER, 99);
                SelfTest.report("motionblur: hook points: " + PostChain.hooksSummary() + " (expected hand hook, HUD hook, after-HUD hook without OptiFine)");
                return 30;
            }
            case 1: {
                m.setEnabled(true);
                SelfTest.report("motionblur: on, Classic " + m.classicStrength.getInt() + "%: " + m.stateForTest());
                return 40;
            }
            case 2: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 3: {
                SelfTest.report("motionblur: standing still for 2 s: changed " + MotionBlurSelfTest.result() + " (expected max 0: sharp); " + m.stateForTest() + "; FPS " + Minecraft.func_175610_ah());
                SelfTest.screenshot(mc, "motionblur_01_still");
                turnPerTick = 9.0f;
                return 12;
            }
            case 4: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 5: {
                SelfTest.report("motionblur: turning 180\u00b0/s: changed " + MotionBlurSelfTest.result() + " (expected trails: mean above 1)");
                SelfTest.screenshot(mc, "motionblur_02_turning");
                turnPerTick = 0.0f;
                return 40;
            }
            case 6: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 7: {
                SelfTest.report("motionblur: 2 s after turning stopped: changed " + MotionBlurSelfTest.result() + " (expected max 0: no trail left)");
                m.classicStrength.set(65.0);
                m.precision.set(MotionBlurModule.Precision.STANDARD);
                turnPerTick = 30.0f;
                return 12;
            }
            case 8: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 9: {
                SelfTest.report("motionblur: Intense, Standard precision, a fast turn: changed " + MotionBlurSelfTest.result() + "; " + m.stateForTest());
                SelfTest.screenshot(mc, "motionblur_03_intense_standard");
                turnPerTick = 0.0f;
                return 40;
            }
            case 10: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 11: {
                SelfTest.report("motionblur: Intense, Standard, 2 s after: changed " + MotionBlurSelfTest.result() + " (expected max 0) at FPS " + Minecraft.func_175610_ah());
                m.precision.set(MotionBlurModule.Precision.HIGH);
                m.trailLook.set(MotionBlurModule.TrailLook.PHOSPHOR);
                turnPerTick = 30.0f;
                return 12;
            }
            case 12: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 13: {
                SelfTest.report("motionblur: Intense, High, Phosphor, a fast turn: changed " + MotionBlurSelfTest.result() + "; " + m.stateForTest());
                SelfTest.screenshot(mc, "motionblur_04_phosphor");
                turnPerTick = 0.0f;
                return 40;
            }
            case 14: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 15: {
                SelfTest.report("motionblur: Intense, High, Phosphor, 2 s after: changed " + MotionBlurSelfTest.result() + " (expected max 0)");
                m.trailLook.set(MotionBlurModule.TrailLook.SMOOTH);
                m.classicStrength.set(40.0);
                mc.field_71474_y.field_74350_i = 60;
                turnPerTick = 9.0f;
                return 25;
            }
            case 16: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 17: {
                measuredAt60 = MotionBlurSelfTest.mean();
                mc.field_71474_y.field_74350_i = 260;
                return 25;
            }
            case 18: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 19: {
                measuredUnlimited = MotionBlurSelfTest.mean();
                SelfTest.report(String.format(Locale.ROOT, "motionblur: FPS-Independent on, turning 180\u00b0/s: mean change %.2f at 60 FPS, %.2f at %d FPS (expected about the same)", Float.valueOf(measuredAt60), Float.valueOf(measuredUnlimited), Minecraft.func_175610_ah()));
                m.fpsIndependent.set(false);
                mc.field_71474_y.field_74350_i = 60;
                return 25;
            }
            case 20: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 21: {
                measuredOff60 = MotionBlurSelfTest.mean();
                mc.field_71474_y.field_74350_i = 260;
                return 25;
            }
            case 22: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 23: {
                measuredOffUnlimited = MotionBlurSelfTest.mean();
                SelfTest.report(String.format(Locale.ROOT, "motionblur: FPS-Independent off: mean change %.2f at 60 FPS, %.2f at %d FPS (expected less at high FPS)", Float.valueOf(measuredOff60), Float.valueOf(measuredOffUnlimited), Minecraft.func_175610_ah()));
                m.fpsIndependent.set(true);
                m.blurHand.set(true);
                return 12;
            }
            case 24: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HUD);
                return 2;
            }
            case 25: {
                SelfTest.report("motionblur: Blur Hand on: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected before the HUD, trails)");
                SelfTest.screenshot(mc, "motionblur_05_blur_hand");
                m.blurHand.set(false);
                Probe.timing = true;
                return 40;
            }
            case 26: {
                Probe.timing = false;
                SelfTest.report(String.format(Locale.ROOT, "motionblur: GPU time of Classic at %dx%d: %.3f ms (0 = timer queries unavailable)", mc.field_71443_c, mc.field_71440_d, Float.valueOf(TIMER.millis())));
                turnPerTick = 0.0f;
                m.onlyTurning.set(true);
                return 20;
            }
            case 27: {
                SelfTest.report("motionblur: Only While Turning, still: " + m.stateForTest() + " (expected off)");
                turnPerTick = 12.0f;
                return 12;
            }
            case 28: {
                SelfTest.report("motionblur: Only While Turning, turning 240\u00b0/s: " + m.stateForTest() + " (expected runs, turn near 1)");
                turnPerTick = 0.0f;
                m.onlyTurning.set(false);
                m.classicStrength.set(0.0);
                return 80;
            }
            case 29: {
                SelfTest.report("motionblur: Strength 0%: " + m.stateForTest() + ", buffers " + m.allocatedForTest() + " (expected off, false)");
                m.classicStrength.set(40.0);
                m.thirdPerson.set(false);
                mc.field_71474_y.field_74320_O = 1;
                return 10;
            }
            case 30: {
                SelfTest.report("motionblur: Third Person off, in F5: " + m.stateForTest() + " (expected off)");
                m.thirdPerson.set(true);
                return 10;
            }
            case 31: {
                SelfTest.report("motionblur: Third Person on, in F5: " + m.stateForTest() + " (expected runs)");
                SelfTest.screenshot(mc, "motionblur_06_third_person");
                mc.field_71474_y.field_74320_O = 0;
                m.inMenus.set(false);
                mc.func_147108_a((GuiScreen)new GuiChat());
                return 10;
            }
            case 32: {
                SelfTest.report("motionblur: chat open, While a Menu Is Open off: " + m.stateForTest() + " (expected off)");
                m.inMenus.set(true);
                return 6;
            }
            case 33: {
                SelfTest.report("motionblur: chat open, While a Menu Is Open on: " + m.stateForTest() + " (expected runs)");
                m.inMenus.set(false);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 34: {
                SelfTest.report("motionblur: this mod's menu open (While a Menu Is Open off): " + m.stateForTest() + " (expected runs)");
                viewBefore = MenuPrefs.VIEW_THEME.get();
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("motion_blur");
                m.inMenus.set(true);
                return 25;
            }
            case 35: {
                SelfTest.screenshot(mc, "motionblur_07_page");
                SelfTest.report("motionblur: starting look: " + SelfTest.screen(mc).lookForTest(-1));
                SelfTest.report("motionblur: Subtle: " + SelfTest.screen(mc).lookForTest(0) + " (expected classic.strength=25%)");
                SelfTest.report("motionblur: Intense: " + SelfTest.screen(mc).lookForTest(2) + " (expected 65%)");
                SelfTest.report("motionblur: Balanced: " + SelfTest.screen(mc).lookForTest(1) + " (expected 40%)");
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                return 20;
            }
            case 36: {
                SelfTest.screenshot(mc, "motionblur_08_page_compact");
                SelfTest.screen(mc).densityForTest(Density.Mode.DENSE);
                return 20;
            }
            case 37: {
                SelfTest.screenshot(mc, "motionblur_09_page_dense");
                SelfTest.screen(mc).densityForTest(viewBefore);
                SelfTest.screen(mc).searchForTest("phosphor");
                return 6;
            }
            case 38: {
                SelfTest.report("motionblur: search 'phosphor': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("lunar");
                return 6;
            }
            case 39: {
                SelfTest.report("motionblur: search 'lunar': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("");
                mc.func_147108_a(null);
                return 20;
            }
            case 40: {
                SelfTest.report("motionblur: before a teleport: " + m.resetsForTest());
                SelfTest.command(mc, "/tp ~ ~ ~40");
                return 10;
            }
            case 41: {
                SelfTest.report("motionblur: after a teleport of 40 blocks: " + m.resetsForTest() + " (expected one more: the camera jumped)");
                m.style.set(BlurStyle.REALISTIC);
                return 20;
            }
            case 42: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 43: {
                SelfTest.report("motionblur: Realistic, standing still: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected off: nothing drawn, max 0)");
                turnPerTick = 9.0f;
                return 10;
            }
            case 44: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 45: {
                SelfTest.report("motionblur: Realistic, turning 180\u00b0/s: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + "; a far point moved " + MotionBlurSelfTest.fmt(m.farMotionForTest()) + " screen heights over the span (expected camera, a change)");
                SelfTest.screenshot(mc, "motionblur_10_realistic_turning");
                turnPerTick = 0.0f;
                return 3;
            }
            case 46: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 47: {
                SelfTest.report("motionblur: Realistic, right after turning stopped: changed " + MotionBlurSelfTest.result() + " (expected max 0: no ghosting)");
                SelfTest.aim(mc, 30.0f, -35.0f);
                turnPerTick = 9.0f;
                return 10;
            }
            case 48: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 49: {
                SelfTest.report("motionblur: Realistic, the sky while turning: a far point moved " + MotionBlurSelfTest.fmt(m.farMotionForTest()) + " screen heights (expected above 0); changed " + MotionBlurSelfTest.result());
                SelfTest.screenshot(mc, "motionblur_11_realistic_sky");
                turnPerTick = 0.0f;
                SelfTest.aim(mc, 30.0f, 60.0f);
                return 10;
            }
            case 50: {
                fovBefore = mc.field_71474_y.field_74334_X;
                fovSpeed = 40.0f;
                return 6;
            }
            case 51: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 52: {
                SelfTest.report("motionblur: Realistic, the field of view widening (40\u00b0/s): " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected camera, a change)");
                fovSpeed = 0.0f;
                mc.field_71474_y.field_74334_X = fovBefore;
                moveSpeed = 4.3f;
                return 20;
            }
            case 53: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 54: {
                SelfTest.report("motionblur: Realistic, walking 4.3 blocks/s, Movement Blur 50%: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected camera, a change)");
                SelfTest.screenshot(mc, "motionblur_12_realistic_walking");
                m.realisticMovement.set(0.0);
                return 4;
            }
            case 55: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 56: {
                SelfTest.report("motionblur: Realistic, walking, Movement Blur 0%: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected off: only turning blurs)");
                moveSpeed = 0.0f;
                m.realisticMovement.set(50.0);
                m.realisticMaxLength.set(1.0);
                turnPerTick = 36.0f;
                return 8;
            }
            case 57: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 58: {
                measuredAt60 = MotionBlurSelfTest.mean();
                m.realisticMaxLength.set(15.0);
                return 4;
            }
            case 59: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 60: {
                measuredUnlimited = MotionBlurSelfTest.mean();
                SelfTest.report(String.format(Locale.ROOT, "motionblur: Realistic, turning 720\u00b0/s: mean change %.2f capped at 1%% of the screen's height, %.2f at 15%% (expected less at 1%%)", Float.valueOf(measuredAt60), Float.valueOf(measuredUnlimited)));
                SelfTest.screenshot(mc, "motionblur_13_realistic_fast_turn");
                m.realisticMaxLength.set(5.0);
                turnPerTick = 9.0f;
                mc.field_71474_y.field_74350_i = 60;
                frames60 = 0;
                framesUnlimited = 0;
                return 20;
            }
            case 61: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 62: {
                MotionBlurSelfTest.FRAMES_60[MotionBlurSelfTest.frames60++] = MotionBlurSelfTest.mean();
                if (frames60 < FRAMES_60.length) {
                    MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                    --step;
                    return 2;
                }
                mc.field_71474_y.field_74350_i = 260;
                return 20;
            }
            case 63: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 64: {
                MotionBlurSelfTest.FRAMES_UNLIMITED[MotionBlurSelfTest.framesUnlimited++] = MotionBlurSelfTest.mean();
                if (framesUnlimited < FRAMES_UNLIMITED.length) {
                    MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                    --step;
                    return 2;
                }
                SelfTest.report(String.format(Locale.ROOT, "motionblur: Realistic, turning 180\u00b0/s: mean change %s at 60 FPS, %s at %d FPS (expected about the same, each frame close to the others); %s", MotionBlurSelfTest.frames(FRAMES_60), MotionBlurSelfTest.frames(FRAMES_UNLIMITED), Minecraft.func_175610_ah(), m.stateForTest()));
                m.realisticQuality.set(MotionBlurModule.Quality.MEDIUM);
                Probe.timing = true;
                return 40;
            }
            case 65: {
                SelfTest.report(String.format(Locale.ROOT, "motionblur: GPU time of Realistic Medium at %dx%d, turning: %.3f ms", mc.field_71443_c, mc.field_71440_d, Float.valueOf(TIMER.millis())));
                TIMER.reset();
                m.realisticQuality.set(MotionBlurModule.Quality.ULTRA);
                return 40;
            }
            case 66: {
                SelfTest.report(String.format(Locale.ROOT, "motionblur: GPU time of Realistic Ultra, turning: %.3f ms", Float.valueOf(TIMER.millis())));
                TIMER.reset();
                m.realisticQuality.set(MotionBlurModule.Quality.LOW);
                return 40;
            }
            case 67: {
                SelfTest.report(String.format(Locale.ROOT, "motionblur: GPU time of Realistic Low, turning: %.3f ms", Float.valueOf(TIMER.millis())));
                Probe.timing = false;
                turnPerTick = 0.0f;
                m.realisticQuality.set(MotionBlurModule.Quality.MEDIUM);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 68: {
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("motion_blur");
                return 25;
            }
            case 69: {
                SelfTest.screenshot(mc, "motionblur_14_page_realistic");
                SelfTest.report("motionblur: Realistic's starting looks: Subtle " + SelfTest.screen(mc).lookForTest(0));
                SelfTest.report("motionblur: Intense " + SelfTest.screen(mc).lookForTest(2));
                SelfTest.report("motionblur: Balanced " + SelfTest.screen(mc).lookForTest(1) + " (expected 30/3/25, 80/8/75, 50/5/50: strength/max length/movement)");
                SelfTest.screen(mc).densityForTest(viewBefore);
                mc.func_147108_a(null);
                return 10;
            }
            case 70: {
                m.style.set(BlurStyle.HYBRID);
                m.debug.set(true);
                return 20;
            }
            case 71: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 72: {
                SelfTest.report("motionblur: Hybrid, standing still: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected trails only, max 0)");
                turnPerTick = 9.0f;
                return 12;
            }
            case 73: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 74: {
                SelfTest.report("motionblur: Hybrid, turning 180\u00b0/s: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected camera + trails, a change)");
                SelfTest.report("motionblur: the debug overlay: " + m.debugLineForTest());
                SelfTest.screenshot(mc, "motionblur_15_hybrid_turning");
                turnPerTick = 0.0f;
                return 40;
            }
            case 75: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 76: {
                SelfTest.report("motionblur: Hybrid, 2 s after turning stopped: changed " + MotionBlurSelfTest.result() + " (expected max 0)");
                SelfTest.aim(mc, 0.0f, 15.0f);
                TestDummy.spawn(mc);
                dummyStep = 3.0f;
                return 20;
            }
            case 77: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 78: {
                SelfTest.report("motionblur: Hybrid, the test dummy moving 3 blocks/s, the camera still: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected trails, a change)");
                SelfTest.screenshot(mc, "motionblur_16_hybrid_moving_player");
                m.style.set(BlurStyle.REALISTIC);
                return 20;
            }
            case 79: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HAND);
                return 2;
            }
            case 80: {
                SelfTest.report("motionblur: Realistic, the dummy moving, the camera still: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected off, max 0: camera motion only)");
                m.style.set(BlurStyle.HYBRID);
                m.blurHand.set(true);
                return 20;
            }
            case 81: {
                MotionBlurSelfTest.measure(PostChain.Point.BEFORE_HUD);
                return 2;
            }
            case 82: {
                SelfTest.report("motionblur: Hybrid with Blur Hand: " + m.stateForTest() + "; changed " + MotionBlurSelfTest.result() + " (expected trails before the HUD, a change)");
                SelfTest.report("motionblur: the debug overlay: " + m.debugLineForTest());
                SelfTest.screenshot(mc, "motionblur_17_debug_overlay");
                dummyStep = 0.0f;
                TestDummy.remove(mc, false);
                m.blurHand.set(false);
                m.debug.set(false);
                SelfTest.aim(mc, 30.0f, 60.0f);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 83: {
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("motion_blur");
                return 25;
            }
            case 84: {
                SelfTest.screenshot(mc, "motionblur_18_page_hybrid");
                SelfTest.report("motionblur: Hybrid's starting looks: Subtle " + SelfTest.screen(mc).lookForTest(0));
                SelfTest.report("motionblur: Intense " + SelfTest.screen(mc).lookForTest(2));
                SelfTest.report("motionblur: Balanced " + SelfTest.screen(mc).lookForTest(1) + " (expected 30/15/3/25, 70/40/8/75, 45/25/5/50: strength/trails/max length/movement)");
                SelfTest.screen(mc).densityForTest(viewBefore);
                mc.func_147108_a(null);
                return 10;
            }
            case 85: {
                m.resetToDefaults();
                m.setEnabled(false);
                PostChain.placeForTest(BEFORE, -1);
                PostChain.placeForTest(AFTER, -1);
                mc.field_71474_y.field_74350_i = limitBefore;
                mc.field_71474_y.field_74352_v = vsyncBefore;
                mc.field_71474_y.field_74345_l = cloudsBeforeLevel;
                SelfTest.command(mc, "/tp ~ ~ ~-40");
                SelfTest.command(mc, "/gamerule doDaylightCycle true");
                return 40;
            }
            case 86: {
                SelfTest.report("motionblur: off again: " + m.stateForTest() + ", buffers " + m.allocatedForTest() + " (expected off, false)");
                return 1;
            }
        }
        return -1;
    }

    static {
        BEFORE = new Probe(true);
        AFTER = new Probe(false);
        TIMER = new GpuTimer();
        FRAMES_60 = new float[5];
        FRAMES_UNLIMITED = new float[5];
        dummyStartX = Double.NaN;
        dummyDir = 1;
    }

    private static final class Probe
    implements PostChain.Pass {
        static final int W = 640;
        static final int H = 360;
        static boolean timing;
        private final boolean first;
        final ByteBuffer pixels = BufferUtils.createByteBuffer((int)921600);
        private PostChain.Point point;
        private boolean armed;
        boolean done;
        long frame = -1L;

        Probe(boolean first) {
            this.first = first;
        }

        void arm(PostChain.Point at) {
            this.point = at;
            this.armed = true;
            this.done = false;
        }

        @Override
        public String name() {
            return this.first ? "selftest_before" : "selftest_after";
        }

        @Override
        public boolean wants(PostChain.Point at) {
            return this.armed && at == this.point || timing && at == PostChain.Point.BEFORE_HAND;
        }

        @Override
        public void run(PostChain.Point at, PostFrame frame) {
            if (timing && !this.armed) {
                if (this.first) {
                    TIMER.begin();
                } else {
                    TIMER.end();
                }
                return;
            }
            if (!this.first && BEFORE.frame != GameClock.frame()) {
                return;
            }
            int w = frame.width();
            int h = frame.height();
            int x0 = Math.max(0, (w - 640) / 2);
            int y0 = Math.max(0, (h - 360) / 2);
            frame.bindTarget();
            int pack = GL11.glGetInteger((int)35053);
            if (pack != 0) {
                GL15.glBindBuffer((int)35051, (int)0);
            }
            this.pixels.clear();
            GL11.glReadPixels((int)x0, (int)y0, (int)Math.min(640, w), (int)Math.min(360, h), (int)6408, (int)5121, (ByteBuffer)this.pixels);
            if (pack != 0) {
                GL15.glBindBuffer((int)35051, (int)pack);
            }
            this.frame = GameClock.frame();
            this.armed = false;
            this.done = true;
        }

        @Override
        public void failed(String why) {
            FuriahsVisuals.LOG.warn("[SelfTest] motionblur probe failed: {}", new Object[]{why});
        }

        @Override
        public void release() {
        }
    }
}

