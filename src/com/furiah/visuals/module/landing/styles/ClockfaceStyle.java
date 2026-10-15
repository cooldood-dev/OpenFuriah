/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Clockwork;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class ClockfaceStyle
extends LandingStyleBase {
    private static final float SLAM = 0.12f;
    private static final float SWEPT = 0.72f;
    private static final float FOLDED = 1.12f;
    private static final float END = 1.42f;
    private static final float JUMP_SLAM = 0.08f;
    private static final float JUMP_TICK = 0.22f;
    private static final float JUMP_FOLDED = 0.5f;
    private static final int MAX_GEARS = 8;
    private static final double RADIUS = 0.95;
    private static final double MODULE = 0.034;
    private static final int[] TEETH = new int[]{12, 8, 14, 9, 16, 10, 12, 8};
    private static final float RIM = 0.16f;
    private static final int ENGRAVING = -15068148;
    private static final float DUST_WIND = 0.3f;
    public final ModeSetting<Material> material;
    public final ModeSetting<Finish> finish;
    public final ColorSetting tint;
    public final SliderSetting gears;
    public final ModeSetting<Numerals> numerals;
    public final BooleanSetting handSweep;
    public final SliderSetting size;
    public final ModeSetting<Motion> motion;
    private static final double[] E = new double[6];

    public ClockfaceStyle(LandingImpactModule module) {
        super(module, LandingStyle.CLOCKFACE, 1.42f, 1.8f, new ColorSetting("clockface.color", "Glow", "The numerals' light and the slam's flash.", ColorSetting.Mode.STATIC, -6237, -15782, 1.0));
        this.signature(this.color, -6237);
        this.material = this.materialSetting("clockface", Material.BRASS, "What the dial and the gears are made of. Custom takes the Tint, with a finish.");
        this.finish = this.finishSetting("clockface", Finish.METALLIC, this.material);
        this.tint = this.setting(new ColorSetting("clockface.tint", "Tint", "The metal's color with the Custom material.", ColorSetting.Mode.STATIC, -3562674, -1521798, 1.0).secondary());
        this.tint.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ClockfaceStyle.this.material.get() == Material.CUSTOM;
            }
        });
        this.signature(this.tint, -3562674);
        this.gears = this.look(this.setting(new SliderSetting("clockface.gears", "Gears", "How many gears turn round the rim.", 3.0, 8.0, 5.0, 1.0)));
        this.numerals = this.setting(new ModeSetting<Numerals>("clockface.numerals", "Numerals", "What is engraved round the dial.", Numerals.class, Numerals.ROMAN).style(ModeSetting.Style.CHIPS));
        this.handSweep = this.setting(new BooleanSetting("clockface.handSweep", "Hand Sweep", "A hand sweeps once round the dial.", true));
        this.size = this.look(this.setting(new SliderSetting("clockface.size", "Size", "How big the dial is.", 50.0, 150.0, 100.0, 5.0).unit("%")));
        this.motion = this.setting(new ModeSetting<Motion>("clockface.motion", "Motion", "Ratchet ticks, or gliding round.", Motion.class, Motion.CLOCKWORK).style(ModeSetting.Style.CHIPS));
    }

    @Override
    public int passes(LandingFx fx) {
        int solid = this.material.get().translucent(this.finish.get()) ? FxPass.TRANSLUCENT.bit() : FxPass.SOLID.bit();
        return solid | FxPass.GLOW.bit();
    }

    @Override
    public void start(LandingFx fx) {
        State s = new State();
        s.jump = fx.land.jump;
        s.radius = 0.95 * (double)this.size.getFloat() / 100.0 * (double)fx.size * (s.jump ? 0.45 : 1.0);
        s.module = s.radius * 0.034;
        s.y = fx.y() + 0.02;
        s.turn = (double)fx.rand(1) * (Math.PI * 2);
        int n = s.jump ? 0 : this.gears.getInt() + Math.round(Math.max(0.0f, fx.land.fallScale - 1.0f) * 3.0f);
        s.gears = Math.max(0, Math.min(8, n));
        s.sweep = 0.6f / Math.max(1.0f, 0.85f + 0.5f * (fx.land.fallScale - 0.85f));
        double angle = s.turn;
        double prevR = 0.0;
        double prevX = 0.0;
        double prevZ = 0.0;
        for (int k = 0; k < s.gears; ++k) {
            s.teeth[k] = TEETH[k % TEETH.length];
            s.tip[k] = Clockwork.tipRadius(s.module, s.teeth[k]);
            double r = s.radius + s.tip[k] * 0.55;
            if (k > 0) {
                double d = Clockwork.meshDistance(s.module, s.teeth[k - 1], s.teeth[k]);
                double c = (prevR * prevR + r * r - d * d) / (2.0 * prevR * r);
                angle += Math.acos(Math.max(-1.0, Math.min(1.0, c)));
            }
            s.gx[k] = Math.cos(angle) * r;
            s.gz[k] = Math.sin(angle) * r;
            if (k > 0) {
                s.towards[k] = Clockwork.angleOf(0.0, 1.0, 0.0, prevX - s.gx[k], 0.0, prevZ - s.gz[k]);
            }
            prevR = r;
            prevX = s.gx[k];
            prevZ = s.gz[k];
        }
        fx.data = s;
    }

    private static float slam(LandingFx fx, State s) {
        return Easing.clamp01(fx.styleTime() / (s.jump ? 0.08f : 0.12f));
    }

    private double hand(LandingFx fx, State s) {
        boolean smooth;
        float t = fx.styleTime();
        boolean bl = smooth = this.motion.get() == Motion.SMOOTH;
        if (s.jump) {
            double k = Easing.clamp01((t - 0.08f) / 0.14f);
            return Clockwork.ratchet(k, 1.0, 0.5235987755982988, smooth);
        }
        double k = Easing.clamp01((t - 0.12f) / s.sweep);
        return Math.min(Math.PI * 2, Clockwork.ratchet(k * 12.0, 1.0, 0.5235987755982988, smooth));
    }

    private double driver(LandingFx fx, State s) {
        float t = Math.max(0.0f, fx.styleTime() - 0.06f);
        if (this.motion.get() == Motion.SMOOTH) {
            return 5.0 * (double)t - 1.2 * (double)t * (double)t;
        }
        return Clockwork.ratchet(t, 0.1, Math.PI * 2 / (double)s.teeth[0] * 1.5, false);
    }

    private static float folded(LandingFx fx, State s, int k) {
        float from = (s.jump ? 0.22f : 0.72f) + (float)k * 0.1f;
        float len = s.jump ? 0.15f : 0.22f;
        return Easing.inCubic(Easing.clamp01((fx.styleTime() - from) / len));
    }

    private static float rolled(LandingFx fx) {
        return Easing.clamp01((fx.styleTime() - 1.12f) / 0.29999995f);
    }

    @Override
    public void renderPass(LandingFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        Camera cam = Vfx.camera();
        double cx = f.rx(fx.x());
        double cy = f.ry(s.y);
        double cz = f.rz(fx.z());
        float alpha = fx.alpha() * NearCamera.fade(cam, cx, cy + 0.3, cz);
        if (pass == FxPass.GLOW) {
            this.glow(fx, f, s, cx, cy, cz, alpha);
            return;
        }
        boolean custom = this.material.get() == Material.CUSTOM;
        int col = custom ? this.tint.getColor(0.5f) : -1;
        int metal = ColorUtil.withAlpha(col, alpha * (custom ? (float)(col >>> 24) / 255.0f : 1.0f));
        float sl = ClockfaceStyle.slam(fx, s);
        double grow = 1.0 + 0.3 * (1.0 - (double)Easing.outCubic(sl));
        double drop = (1.0 - (double)Easing.outCubic(sl)) * 0.5;
        double r = s.radius * grow;
        MeshBatch.begin(this.material.get(), this.finish.get(), fx.light, 0.16f, -1, true, pass == FxPass.SOLID);
        this.dial(fx, s, cx, cy + drop, cz, r, metal);
        this.gearsMesh(fx, f, s, cx, cy + drop, cz, metal, grow);
        MeshBatch.end();
        this.engraving(fx, s, cx, cy + drop, cz, r, alpha);
        this.dust(fx, s);
    }

    private void dial(LandingFx fx, State s, double cx, double cy, double cz, double r, int metal) {
        Clockwork.across(0.0, 1.0, 0.0, E);
        double ex = E[0];
        double ey = E[1];
        double ez = E[2];
        double fx2 = E[3];
        double fy2 = E[4];
        double fz2 = E[5];
        double t = r * 0.07;
        float f0 = ClockfaceStyle.folded(fx, s, 0);
        float f1 = ClockfaceStyle.folded(fx, s, 1);
        float f2 = ClockfaceStyle.folded(fx, s, 2);
        if (f0 < 1.0f) {
            ClockfaceStyle.ringPart(cx, cy + t * 0.5, cz, r * 0.86, r, t, f0, s.turn, metal, 0.1f, ex, ey, ez, fx2, fy2, fz2);
        }
        if (f1 < 1.0f) {
            ClockfaceStyle.ringPart(cx, cy + t * 0.2, cz, r * 0.05, r * 0.88, t * 0.4, f1, s.turn + 2.1, metal, 0.05f, ex, ey, ez, fx2, fy2, fz2);
        }
        if (f2 < 1.0f) {
            ClockfaceStyle.ringPart(cx, cy + t * 0.55, cz, r * 0.38, r * 0.46, t * 0.6, f2, s.turn + 4.2, metal, 0.12f, ex, ey, ez, fx2, fy2, fz2);
        }
        if (this.handSweep.get() && f1 < 0.5f) {
            double a = s.turn + this.hand(fx, s);
            double hx = Math.cos(a);
            double hz = Math.sin(a);
            double sink = (double)f1 * t * 4.0;
            Clockwork.hand(cx, cy + t * 0.6 - sink, cz, 0.0, 1.0, 0.0, hx, 0.0, hz, r * 0.72, r * 0.12, r * 0.03, metal, 0.3f);
        }
    }

    private static void ringPart(double cx, double cy, double cz, double inner, double outer, double t, float fold, double axis, int col, float glint, double ex, double ey, double ez, double fx, double fy, double fz) {
        if (fold <= 0.0f) {
            Clockwork.ring(cx, cy, cz, 0.0, 1.0, 0.0, ex, ey, ez, fx, fy, fz, inner, outer, t, 48, col, glint);
            return;
        }
        double tip = (double)fold * 0.5;
        double kx = Math.cos(axis);
        double kz = Math.sin(axis);
        double c = Math.cos(tip);
        double sn = Math.sin(tip);
        double ax = -kz * sn;
        double ay = c;
        double az = kx * sn;
        Clockwork.across(ax, ay, az, E);
        double sink = (double)fold * (outer * 0.6 + t);
        Clockwork.ring(cx, cy - sink, cz, ax, ay, az, E[0], E[1], E[2], E[3], E[4], E[5], inner, outer, t, 48, col, glint);
    }

    private void gearsMesh(LandingFx fx, FxFrame f, State s, double cx, double cy, double cz, int metal, double grow) {
        double turn;
        if (s.gears == 0) {
            return;
        }
        float roll = ClockfaceStyle.rolled(fx);
        int col = ColorUtil.mulAlpha(metal, 1.0f - Easing.smoothstep(0.35f, 1.0f, roll));
        if (col >>> 24 == 0) {
            return;
        }
        double prev = turn = this.driver(fx, s);
        for (int k = 0; k < s.gears; ++k) {
            double gt;
            prev = gt = k == 0 ? turn : Clockwork.meshed(prev, s.teeth[k - 1], s.teeth[k], s.towards[k]);
            double out = (double)Easing.inCubic(roll) * 1.2 * s.radius;
            double ox = s.gx[k];
            double oz = s.gz[k];
            double ol = Math.sqrt(ox * ox + oz * oz) + 1.0E-9;
            double x = cx + ox * grow + ox / ol * out;
            double z = cz + oz * grow + oz / ol * out;
            double thick = s.tip[k] * 0.22;
            Clockwork.gear(x, cy + thick * 0.5 + 0.004, z, 0.0, 1.0, 0.0, s.tip[k] * grow, thick, gt - out / s.tip[k], s.teeth[k], s.teeth[k] >= 12 ? 4 : 0, col, 0.2f);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void engraving(LandingFx fx, State s, double cx, double cy, double cz, double r, float alpha) {
        float f1 = ClockfaceStyle.folded(fx, s, 1);
        if (f1 > 0.02f || this.numerals.get() == Numerals.NONE) {
            return;
        }
        float a = 0.8f * alpha * Easing.clamp01(ClockfaceStyle.slam(fx, s) * 2.0f);
        if (a <= 0.003f) {
            return;
        }
        int dark = ColorUtil.withAlpha(-15068148, a);
        double lift = r * 0.07 * 0.4 + 0.003;
        RenderState.decal(true);
        RenderState.translucent(false);
        try {
            Clockwork.ticks(cx, cy, cz, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, lift, 0.0, r * 0.72, r * 0.18, s.turn, dark, null);
            if (this.numerals.get() == Numerals.ROMAN) {
                Clockwork.glyphs(cx, cy, cz, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, lift, 0.0, r * 0.56, r * 0.2, s.turn, 0.5235987755982988, 1, true, dark, null);
            }
        }
        finally {
            RenderState.decal(false);
            RenderState.translucent(true);
        }
    }

    private void dust(LandingFx fx, State s) {
        if (s.dusted || fx.lod || ClockfaceStyle.slam(fx, s) < 1.0f) {
            return;
        }
        s.dusted = true;
        int n = fx.count(s.jump ? 5.0f : 12.0f);
        for (int i = 0; i < n; ++i) {
            double ang = Math.PI * 2 * (double)i / (double)n + (double)fx.rand(70 + i) * 0.5;
            double r = s.radius * 1.02;
            float v = 0.6f + fx.rand(90 + i) * 0.6f;
            fx.particles.spawn(8, fx.x() + Math.cos(ang) * r, fx.y() + 0.05, fx.z() + Math.sin(ang) * r, (float)Math.cos(ang) * v, 0.2f + fx.rand(110 + i) * 0.25f, (float)Math.sin(ang) * v, fx.seconds(0.7f), 0.28f * fx.size).end(0.6f).drag(2.4f).color(ColorUtil.lerp(fx.land.blockColor, -4675448, 0.5f)).alpha(0.5f * fx.alpha()).wind(0.3f);
        }
    }

    private void glow(LandingFx fx, FxFrame f, State s, double cx, double cy, double cz, float alpha) {
        int warm = this.color.getColor(0.5f);
        float t = fx.styleTime();
        float flash = (float)Math.exp((double)(-Math.abs(t - (s.jump ? 0.08f : 0.12f))) * 16.0) * Easing.clamp01(ClockfaceStyle.slam(fx, s) * 3.0f);
        if (flash > 0.01f) {
            Vfx.sprite(Textures.GLOW, cx, cy + 0.1, cz, s.radius * 3.0, 0.0f, ClockfaceStyle.alpha(warm, 0.35f * flash * alpha));
        }
        if (ClockfaceStyle.folded(fx, s, 1) > 0.02f) {
            return;
        }
        double r = s.radius;
        double a = s.turn + this.hand(fx, s);
        if (this.numerals.get() != Numerals.NONE) {
            float done = (float)(this.hand(fx, s) / (Math.PI * 2));
            for (int h = 0; h < 12; ++h) {
                float k;
                double ha = s.turn + Math.PI * 2 * (double)h / 12.0;
                float passed = done * 12.0f - (float)h;
                float f2 = k = passed < 0.0f ? 0.0f : (float)Math.exp((double)(-passed) * 0.5);
                if (k <= 0.02f) continue;
                double x = cx + Math.cos(ha) * r * 0.56;
                double z = cz + Math.sin(ha) * r * 0.56;
                Vfx.sprite(Textures.GLOW, x, cy + 0.03, z, r * 0.3, 0.0f, ClockfaceStyle.alpha(warm, 0.45f * k * alpha));
            }
        }
        if (this.handSweep.get()) {
            double x = cx + Math.cos(a) * r * 0.7;
            double z = cz + Math.sin(a) * r * 0.7;
            Vfx.sprite(Textures.GLOW, x, cy + 0.05, z, r * 0.22, 0.0f, ClockfaceStyle.alpha(warm, 0.5f * alpha));
        }
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.styleTime();
        String phase = s.jump ? (t < 0.08f ? "slamming down" : (t < 0.22f ? "one tick" : (t < 0.5f ? "folding away" : "gone"))) : (t < 0.12f ? "slamming down" : (t < 0.12f + s.sweep ? "the hand sweeping" : (t < 0.72f ? "ticking" : (t < 1.12f ? "the rings folding away" : (t < 1.42f ? "the gears rolling away" : "gone")))));
        return String.format(Locale.ROOT, "%s; dial %.2f, %d gears, hand at %.0f deg (%s, a turn in %.2f s), %s, %s; fall %.1f (x%.2f)%s; %s, light %.2f", phase, s.radius * 2.0, s.gears, Math.toDegrees(this.hand(fx, s)), this.motion.get().displayName(), Float.valueOf(s.sweep), this.numerals.get().displayName(), this.material.get().displayName(), Float.valueOf(fx.land.fallHeight), Float.valueOf(fx.land.fallScale), s.jump ? ", a jump" : "", fx.lod ? "far" : "near", Float.valueOf(fx.light));
    }

    private static final class State {
        boolean jump;
        boolean dusted;
        double radius;
        double module;
        double y;
        double turn;
        int gears;
        final double[] gx = new double[8];
        final double[] gz = new double[8];
        final double[] tip = new double[8];
        final double[] towards = new double[8];
        final int[] teeth = new int[8];
        float sweep;

        private State() {
        }
    }

    public static enum Motion implements Displayable
    {
        CLOCKWORK("Clockwork", "In ratchet ticks"),
        SMOOTH("Smooth", "Gliding round");

        private final String displayName;
        private final String description;

        private Motion(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }

    public static enum Numerals implements Displayable
    {
        ROMAN("Roman", "I to XII round the dial"),
        TICKS("Ticks", "Tick marks only"),
        NONE("None", "A plain dial");

        private final String displayName;
        private final String description;

        private Numerals(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return this.description;
        }
    }
}

