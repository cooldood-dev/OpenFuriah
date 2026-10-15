/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.settings.KeyBinding
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GL15
 */
package com.furiah.visuals.core;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.core.GameClock;
import com.furiah.visuals.core.Keybinds;
import com.furiah.visuals.core.SelfTest;
import com.furiah.visuals.gui.Density;
import com.furiah.visuals.gui.FuriahScreen;
import com.furiah.visuals.gui.MenuNav;
import com.furiah.visuals.gui.MenuPrefs;
import com.furiah.visuals.module.misc.MiscModule;
import com.furiah.visuals.module.motionblur.BlurStyle;
import com.furiah.visuals.module.motionblur.MotionBlurModule;
import com.furiah.visuals.module.watermark.WaterMarkModule;
import com.furiah.visuals.render.GpuTimer;
import com.furiah.visuals.render.OptiFineCompat;
import com.furiah.visuals.render.post.PostChain;
import com.furiah.visuals.render.post.PostFrame;
import java.nio.ByteBuffer;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

final class SaturationSelfTest {
    private static int step;
    private static final Probe BEFORE;
    private static final Probe AFTER;
    private static final GpuTimer TIMER;
    private static boolean waiting;
    private static int waitedTicks;
    private static int cloudsBefore;
    private static Density.Mode viewBefore;
    private static float turnPerTick;
    private static long lastSpinNanos;
    private static float timeOff;
    private static int limitBefore;
    private static boolean vsyncBefore;
    private static int perfStep;
    private static int fpsOff;
    private static final Probe HOTBAR_OFF;

    private SaturationSelfTest() {
    }

    private static MiscModule misc() {
        return (MiscModule)FuriahsVisuals.instance.getModules().get("misc");
    }

    private static void measure(PostChain.Point point, boolean hotbar) {
        BEFORE.arm(point, hotbar);
        AFTER.arm(point, hotbar);
        waiting = true;
        waitedTicks = 0;
    }

    private static boolean measured() {
        return SaturationSelfTest.AFTER.done && SaturationSelfTest.BEFORE.frame == SaturationSelfTest.AFTER.frame;
    }

    private static String result() {
        if (!SaturationSelfTest.measured()) {
            return "no frame measured";
        }
        long sum = 0L;
        int max = 0;
        int n = BEFORE.count();
        int maxSpread = 0;
        double spreadB = 0.0;
        double spreadA = 0.0;
        double conB = 0.0;
        double conA = 0.0;
        for (int i = 0; i < n; ++i) {
            int[] b = BEFORE.rgb(i);
            int[] a = AFTER.rgb(i);
            for (int c = 0; c < 3; ++c) {
                int d = Math.abs(a[c] - b[c]);
                sum += (long)d;
                max = Math.max(max, d);
            }
            int sb = Math.max(b[0], Math.max(b[1], b[2])) - Math.min(b[0], Math.min(b[1], b[2]));
            int sa = Math.max(a[0], Math.max(a[1], a[2])) - Math.min(a[0], Math.min(a[1], a[2]));
            spreadB += (double)sb;
            spreadA += (double)sa;
            maxSpread = Math.max(maxSpread, sa);
            conB += Math.abs(SaturationSelfTest.luma(b) - 127.5);
            conA += Math.abs(SaturationSelfTest.luma(a) - 127.5);
        }
        return String.format(Locale.ROOT, "changed mean %.2f max %d, colorfulness %.1f -> %.1f (most %d), contrast %.1f -> %.1f", (double)sum / (double)(n * 3), max, spreadB / (double)n, spreadA / (double)n, maxSpread, conB / (double)n, conA / (double)n);
    }

    private static String vibranceResult() {
        if (!SaturationSelfTest.measured()) {
            return "no frame measured";
        }
        double mutedB = 0.0;
        double mutedA = 0.0;
        double strongB = 0.0;
        double strongA = 0.0;
        int muted = 0;
        int strong = 0;
        for (int i = 0; i < BEFORE.count(); ++i) {
            int[] b = BEFORE.rgb(i);
            int[] a = AFTER.rgb(i);
            int sb = Math.max(b[0], Math.max(b[1], b[2])) - Math.min(b[0], Math.min(b[1], b[2]));
            int sa = Math.max(a[0], Math.max(a[1], a[2])) - Math.min(a[0], Math.min(a[1], a[2]));
            if (sb < 40) {
                mutedB += (double)sb;
                mutedA += (double)sa;
                ++muted;
                continue;
            }
            if (sb <= 120) continue;
            strongB += (double)sb;
            strongA += (double)sa;
            ++strong;
        }
        return String.format(Locale.ROOT, "muted pixels (%d) x%.2f, strong pixels (%d) x%.2f", muted, muted == 0 || mutedB == 0.0 ? 0.0 : mutedA / mutedB, strong, strong == 0 || strongB == 0.0 ? 0.0 : strongA / strongB);
    }

    private static double luma(int[] c) {
        return 0.2126 * (double)c[0] + 0.7152 * (double)c[1] + 0.0722 * (double)c[2];
    }

    private static String fmt(float[] v) {
        return String.format(Locale.ROOT, "saturation %.2f contrast %.2f vibrance %.2f amount %.2f", Float.valueOf(v[0]), Float.valueOf(v[1]), Float.valueOf(v[2]), Float.valueOf(v[3]));
    }

    private static void spin() {
        long now = System.nanoTime();
        float dt = lastSpinNanos == 0L ? 0.0f : Math.min(0.1f, (float)(now - lastSpinNanos) / 1.0E9f);
        lastSpinNanos = now;
        EntityPlayerSP p = Minecraft.func_71410_x().field_71439_g;
        if (turnPerTick != 0.0f && p != null) {
            float d = turnPerTick * 20.0f * dt;
            p.field_70177_z += d;
            p.field_70126_B += d;
        }
    }

    static int step(Minecraft mc) {
        MiscModule m = SaturationSelfTest.misc();
        if (waiting) {
            if (!SaturationSelfTest.measured() && waitedTicks++ < 60) {
                return 1;
            }
            waiting = false;
        }
        switch (step++) {
            case 0: {
                SelfTest.calm(mc);
                SelfTest.stopFlying(mc);
                SelfTest.command(mc, "/gamerule doDaylightCycle false");
                SelfTest.command(mc, "/time set 6000");
                SelfTest.command(mc, "/weather clear");
                cloudsBefore = mc.field_71474_y.field_74345_l;
                mc.field_71474_y.field_74345_l = 0;
                mc.field_71474_y.field_74320_O = 0;
                limitBefore = mc.field_71474_y.field_74350_i;
                vsyncBefore = mc.field_71474_y.field_74352_v;
                mc.field_71474_y.field_74350_i = 260;
                mc.field_71474_y.field_74352_v = false;
                SelfTest.command(mc, "/setblock ~-1 ~ ~3 minecraft:wool 14");
                SelfTest.command(mc, "/setblock ~ ~ ~3 minecraft:wool 4");
                SelfTest.command(mc, "/setblock ~1 ~ ~3 minecraft:wool 11");
                SelfTest.command(mc, "/setblock ~ ~1 ~3 minecraft:wool 0");
                SelfTest.command(mc, "/setblock ~1 ~1 ~3 minecraft:lapis_block");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.3 minecraft:wool 1 14");
                mc.field_71439_g.field_71071_by.field_70461_c = 0;
                SelfTest.aim(mc, 0.0f, 10.0f);
                m.setEnabled(true);
                m.resetSaturationForTest();
                PostChain.placeForTest(BEFORE, 0);
                PostChain.placeForTest(AFTER, 99);
                return 30;
            }
            case 1: {
                m.satOn.set(true);
                return 20;
            }
            case 2: {
                SaturationSelfTest.measure(PostChain.Point.BEFORE_HUD, false);
                return 2;
            }
            case 3: {
                SelfTest.report("saturation: on at 100/100/0: " + m.saturationStateForTest() + "; " + SaturationSelfTest.result() + " (expected off, max 0)");
                m.saturationForTest(0, 100, 0);
                return 20;
            }
            case 4: {
                SaturationSelfTest.measure(PostChain.Point.BEFORE_HUD, false);
                return 2;
            }
            case 5: {
                SelfTest.report("saturation: 0%: " + m.saturationStateForTest() + "; " + SaturationSelfTest.result() + " (expected colorfulness near 0: grey)");
                SelfTest.screenshot(mc, "saturation_01_grey");
                m.saturationForTest(200, 100, 0);
                return 20;
            }
            case 6: {
                SaturationSelfTest.measure(PostChain.Point.BEFORE_HUD, false);
                return 2;
            }
            case 7: {
                SelfTest.report("saturation: 200%: " + SaturationSelfTest.result() + " (expected colorfulness up)");
                SelfTest.screenshot(mc, "saturation_02_vivid");
                m.saturationForTest(100, 200, 0);
                return 20;
            }
            case 8: {
                SaturationSelfTest.measure(PostChain.Point.BEFORE_HUD, false);
                return 2;
            }
            case 9: {
                SelfTest.report("saturation: Contrast 200%: " + SaturationSelfTest.result() + " (expected contrast up)");
                SelfTest.screenshot(mc, "saturation_03_contrast_200");
                m.saturationForTest(100, 100, 100);
                return 20;
            }
            case 10: {
                SaturationSelfTest.measure(PostChain.Point.BEFORE_HUD, false);
                return 2;
            }
            case 11: {
                SelfTest.report("saturation: Vibrance 100%: " + SaturationSelfTest.vibranceResult() + " (expected muted pixels up more than strong ones)");
                m.satOn.set(false);
                StringBuilder looks = new StringBuilder();
                for (int i = 5; i >= 0; --i) {
                    int lit = m.lookForTest(i);
                    looks.append(i).append("->").append(lit).append(m.satOn.get() ? " on" : " off").append("; ");
                }
                SelfTest.report("saturation: looks (look -> the one lit): " + looks + "(expected each its own, on)");
                m.lookForTest(5);
                return 20;
            }
            case 12: {
                m.satOn.set(false);
                return 2;
            }
            case 13: {
                SelfTest.report("saturation: 0.1 s after switching off: " + SaturationSelfTest.fmt(m.saturationBlendedForTest()) + " (expected amount between 0 and 1)");
                return 20;
            }
            case 14: {
                SelfTest.report("saturation: 1 s after: " + m.saturationStateForTest() + " (expected off, amount 0)");
                m.satOn.set(true);
                m.saturationForTest(0, 100, 0);
                return 20;
            }
            case 15: {
                m.satOn.set(false);
                return 20;
            }
            case 16: {
                SaturationSelfTest.measure(PostChain.Point.AFTER_HUD, true);
                return 2;
            }
            case 17: {
                HOTBAR_OFF.copy(AFTER);
                m.satOn.set(true);
                return 20;
            }
            case 18: {
                SaturationSelfTest.measure(PostChain.Point.AFTER_HUD, true);
                return 2;
            }
            case 19: {
                SelfTest.report("saturation: World only, 0%: the red wool's icon in the hotbar differs from Saturation off by " + HOTBAR_OFF.iconDiff(AFTER) + " (expected 0: the HUD keeps its colors; its see-through slots show the graded world); " + m.saturationStateForTest());
                m.satApplyTo.set(MiscModule.ApplyTo.WORLD_AND_HUD);
                return 20;
            }
            case 20: {
                SaturationSelfTest.measure(PostChain.Point.AFTER_HUD, true);
                return 2;
            }
            case 21: {
                SelfTest.report("saturation: World and HUD, 0%: " + m.saturationStateForTest() + "; the hotbar: " + SaturationSelfTest.result() + " (expected grades after the HUD, the hotbar grey)");
                SelfTest.screenshot(mc, "saturation_04_world_and_hud");
                mc.field_71474_y.field_74319_N = true;
                return 10;
            }
            case 22: {
                SelfTest.report("saturation: World and HUD with F1: " + m.saturationStateForTest() + " (expected grades before the HUD)");
                mc.field_71474_y.field_74319_N = false;
                m.satApplyTo.set(MiscModule.ApplyTo.WORLD);
                m.satPerDimension.set(MiscModule.PerDimension.PER_DIMENSION);
                m.saturationSetForTest(1, 0, 100, 0);
                m.saturationSetForTest(2, 200, 100, 0);
                return 20;
            }
            case 23: {
                SelfTest.report("saturation: Per dimension, in the Overworld: " + SaturationSelfTest.fmt(m.saturationBlendedForTest()) + " (expected saturation 0)");
                m.dimensionForTest(1);
                return 8;
            }
            case 24: {
                SelfTest.report("saturation: 0.4 s after going to the Nether: " + SaturationSelfTest.fmt(m.saturationBlendedForTest()) + " (expected between 0 and 2)");
                return 30;
            }
            case 25: {
                SelfTest.report("saturation: 1.9 s after: " + SaturationSelfTest.fmt(m.saturationBlendedForTest()) + " (expected saturation 2)");
                m.dimensionForTest(-1);
                m.satPerDimension.set(MiscModule.PerDimension.SAME);
                WaterMarkModule island = FuriahsVisuals.instance.getWaterMark();
                if (island != null) {
                    island.setEnabled(true);
                    island.clearNoticesForTest();
                }
                Keybinds.toggleSaturation.func_151462_b(67);
                KeyBinding.func_74508_b();
                KeyBinding.func_74507_a((int)67);
                return 3;
            }
            case 26: {
                WaterMarkModule wm = FuriahsVisuals.instance.getWaterMark();
                SelfTest.report("saturation: toggle key pressed: on " + m.satOn.get() + " (expected false); the island: " + (wm == null ? "-" : wm.currentNoticeForTest()));
                KeyBinding.func_74507_a((int)67);
                return 3;
            }
            case 27: {
                SelfTest.report("saturation: toggle key again: on " + m.satOn.get() + " (expected true)");
                Keybinds.toggleSaturation.func_151462_b(0);
                KeyBinding.func_74508_b();
                m.saturationForTest(135, 105, 20);
                perfStep = 0;
                return 1;
            }
            case 28: {
                int w = SaturationSelfTest.perf(mc, m);
                if (w >= 0) {
                    --step;
                    return w;
                }
                return 1;
            }
            case 29: {
                MotionBlurModule mb = (MotionBlurModule)FuriahsVisuals.instance.getModules().get("motion_blur");
                mb.resetToDefaults();
                mb.setEnabled(true);
                turnPerTick = 9.0f;
                return 20;
            }
            case 30: {
                turnPerTick = 0.0f;
                return 40;
            }
            case 31: {
                SaturationSelfTest.measure(PostChain.Point.BEFORE_HAND, false);
                return 2;
            }
            case 32: {
                if (OptiFineCompat.shadersActive()) {
                    SelfTest.report("saturation: with Motion Blur: skipped (Motion Blur pauses while a shader pack is active)");
                } else {
                    SelfTest.report("saturation: with Motion Blur, 2 s after a turn, Motion Blur changed: " + SaturationSelfTest.result() + " (expected max 0)");
                }
                FuriahsVisuals.instance.getModules().get("motion_blur").setEnabled(false);
                mc.func_147108_a((GuiScreen)new FuriahScreen(null));
                return 20;
            }
            case 33: {
                viewBefore = MenuPrefs.VIEW_THEME.get();
                SelfTest.screen(mc).densityForTest(Density.Mode.COMFORTABLE);
                SelfTest.screen(mc).selectModuleForTest("misc");
                MenuNav.openPage(m, "saturation");
                return 30;
            }
            case 34: {
                SelfTest.report("saturation: the tab: " + SelfTest.screen(mc).subPageForTest() + ", " + m.saturationStateForTest() + " (expected saturation, pictures taken)");
                SelfTest.screenshot(mc, "saturation_05_tab");
                SelfTest.screen(mc).densityForTest(Density.Mode.COMPACT);
                return 20;
            }
            case 35: {
                SelfTest.screenshot(mc, "saturation_06_tab_compact");
                SelfTest.screen(mc).densityForTest(Density.Mode.DENSE);
                return 20;
            }
            case 36: {
                SelfTest.screenshot(mc, "saturation_07_tab_dense");
                SelfTest.screen(mc).densityForTest(viewBefore);
                FuriahScreen.peek(true);
                return 20;
            }
            case 37: {
                SelfTest.report(String.format(Locale.ROOT, "saturation: Peek held: the menu faded %.2f (expected 1)", Float.valueOf(SelfTest.screen(mc).peekFadeForTest())));
                SelfTest.screenshot(mc, "saturation_08_peek");
                FuriahScreen.peek(false);
                return 20;
            }
            case 38: {
                SelfTest.report(String.format(Locale.ROOT, "saturation: Peek let go: %.2f (expected 0)", Float.valueOf(SelfTest.screen(mc).peekFadeForTest())));
                SelfTest.screen(mc).searchForTest("vibrance");
                return 6;
            }
            case 39: {
                SelfTest.report("saturation: search 'vibrance': " + SelfTest.screen(mc).searchRowsForTest());
                SelfTest.screen(mc).searchForTest("");
                mc.func_147108_a(null);
                return 10;
            }
            case 40: {
                m.resetSaturationForTest();
                PostChain.placeForTest(BEFORE, -1);
                PostChain.placeForTest(AFTER, -1);
                mc.field_71474_y.field_74345_l = cloudsBefore;
                mc.field_71474_y.field_74350_i = limitBefore;
                mc.field_71474_y.field_74352_v = vsyncBefore;
                SelfTest.command(mc, "/setblock ~-1 ~ ~3 minecraft:air");
                SelfTest.command(mc, "/setblock ~ ~ ~3 minecraft:air");
                SelfTest.command(mc, "/setblock ~1 ~ ~3 minecraft:air");
                SelfTest.command(mc, "/setblock ~ ~1 ~3 minecraft:air");
                SelfTest.command(mc, "/setblock ~1 ~1 ~3 minecraft:air");
                SelfTest.command(mc, "/replaceitem entity @p slot.hotbar.3 minecraft:air");
                SelfTest.command(mc, "/gamerule doDaylightCycle true");
                return 20;
            }
            case 41: {
                SelfTest.report("saturation: put back: " + m.saturationStateForTest() + " (expected off)");
                return 1;
            }
        }
        return -1;
    }

    private static int perf(Minecraft mc, MiscModule m) {
        MotionBlurModule mb = (MotionBlurModule)FuriahsVisuals.instance.getModules().get("motion_blur");
        switch (perfStep++) {
            case 0: {
                m.satOn.set(false);
                return 60;
            }
            case 1: {
                fpsOff = Minecraft.func_175610_ah();
                m.satOn.set(true);
                return 60;
            }
            case 2: {
                int fpsOn = Minecraft.func_175610_ah();
                SelfTest.report(String.format(Locale.ROOT, "saturation: frame rate %d FPS off, %d FPS on: %.3f ms more a frame", fpsOff, fpsOn, Float.valueOf(1000.0f / (float)Math.max(1, fpsOn) - 1000.0f / (float)Math.max(1, fpsOff))));
                m.satOn.set(false);
                Probe.timingPoint = PostChain.Point.BEFORE_HUD;
                Probe.timing = true;
                TIMER.reset();
                return 40;
            }
            case 3: {
                timeOff = TIMER.millis();
                TIMER.reset();
                m.satOn.set(true);
                return 40;
            }
            case 4: {
                SelfTest.report(String.format(Locale.ROOT, "saturation: GPU time at %dx%d between the test passes: %.3f ms on, %.3f ms off; its share %.3f ms", mc.field_71443_c, mc.field_71440_d, Float.valueOf(TIMER.millis()), Float.valueOf(timeOff), Float.valueOf(TIMER.millis() - timeOff)));
                Probe.timing = false;
                m.saturationTimesForTest(true);
                return 40;
            }
            case 5: {
                SelfTest.report("saturation: its parts before the HUD: " + m.saturationTimesForTest(true));
                m.saturationPointForTest(PostChain.Point.BEFORE_HAND);
                return 40;
            }
            case 6: {
                SelfTest.report("saturation: its parts before the hand: " + m.saturationTimesForTest(false));
                m.saturationPointForTest(null);
                m.satOn.set(false);
                mb.resetToDefaults();
                mb.style.set(BlurStyle.REALISTIC);
                mb.setEnabled(true);
                turnPerTick = 9.0f;
                Probe.timingPoint = PostChain.Point.BEFORE_HAND;
                Probe.timing = true;
                TIMER.reset();
                return 40;
            }
            case 7: {
                SelfTest.report(String.format(Locale.ROOT, "saturation: for comparison, Realistic Medium turning, between the test passes: %.3f ms", Float.valueOf(TIMER.millis())));
                Probe.timing = false;
                Probe.timingPoint = PostChain.Point.BEFORE_HUD;
                turnPerTick = 0.0f;
                mb.resetToDefaults();
                mb.setEnabled(false);
                m.satOn.set(true);
                return 20;
            }
        }
        return -1;
    }

    static {
        BEFORE = new Probe(true);
        AFTER = new Probe(false);
        TIMER = new GpuTimer();
        HOTBAR_OFF = new Probe(false);
    }

    private static final class Probe
    implements PostChain.Pass {
        static final int W = 640;
        static final int H = 360;
        static boolean timing;
        static PostChain.Point timingPoint;
        private final boolean first;
        final ByteBuffer pixels = BufferUtils.createByteBuffer((int)921600);
        private PostChain.Point point;
        private boolean armed;
        private boolean hotbar;
        private int rw;
        private int rh;
        boolean done;
        long frame = -1L;

        Probe(boolean first) {
            this.first = first;
        }

        void arm(PostChain.Point at, boolean hotbar) {
            this.point = at;
            this.hotbar = hotbar;
            this.armed = true;
            this.done = false;
        }

        int count() {
            return this.rw * this.rh;
        }

        int[] rgb(int i) {
            return new int[]{this.pixels.get(i * 4) & 0xFF, this.pixels.get(i * 4 + 1) & 0xFF, this.pixels.get(i * 4 + 2) & 0xFF};
        }

        void copy(Probe from) {
            from.pixels.position(0);
            this.pixels.clear();
            this.pixels.put(from.pixels);
            from.pixels.position(0);
            this.pixels.position(0);
            this.rw = from.rw;
            this.rh = from.rh;
        }

        String iconDiff(Probe other) {
            int max = 0;
            int n = 0;
            for (int p = 0; p < Math.min(this.count(), other.count()); ++p) {
                int[] a = this.rgb(p);
                if (a[0] <= 140 || a[1] >= 90 || a[2] >= 90) continue;
                ++n;
                int[] b = other.rgb(p);
                for (int c = 0; c < 3; ++c) {
                    max = Math.max(max, Math.abs(a[c] - b[c]));
                }
            }
            return max + " over " + n + " icon pixels";
        }

        @Override
        public String name() {
            return this.first ? "selftest_before" : "selftest_after";
        }

        @Override
        public boolean wants(PostChain.Point at) {
            if (this.first && at == PostChain.Point.BEFORE_HAND) {
                SaturationSelfTest.spin();
            }
            return this.armed && at == this.point || timing && at == timingPoint;
        }

        @Override
        public void run(PostChain.Point at, PostFrame frame) {
            int y0;
            int x0;
            if (timing && !this.armed) {
                if (this.first) {
                    GL11.glFinish();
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
            if (this.hotbar) {
                this.rw = Math.min(640, w);
                this.rh = Math.min(360, Math.max(1, h / 12));
                x0 = Math.max(0, (w - this.rw) / 2);
                y0 = 0;
            } else {
                this.rw = Math.min(640, w);
                this.rh = Math.min(360, h);
                x0 = Math.max(0, (w - this.rw) / 2);
                y0 = Math.max(0, (h - this.rh) / 2);
            }
            frame.bindTarget();
            int pack = GL11.glGetInteger((int)35053);
            if (pack != 0) {
                GL15.glBindBuffer((int)35051, (int)0);
            }
            this.pixels.clear();
            GL11.glReadPixels((int)x0, (int)y0, (int)this.rw, (int)this.rh, (int)6408, (int)5121, (ByteBuffer)this.pixels);
            if (pack != 0) {
                GL15.glBindBuffer((int)35051, (int)pack);
            }
            this.frame = GameClock.frame();
            this.armed = false;
            this.done = true;
        }

        @Override
        public void failed(String why) {
            FuriahsVisuals.LOG.warn("[SelfTest] saturation probe failed: {}", new Object[]{why});
        }

        @Override
        public void release() {
        }

        static {
            timingPoint = PostChain.Point.BEFORE_HUD;
        }
    }
}

