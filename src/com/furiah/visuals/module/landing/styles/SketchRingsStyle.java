/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.kit.Sketch;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.stroke.Strokes;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;

public final class SketchRingsStyle
extends LandingStyleBase {
    private static final float DRAW = 0.15f;
    private static final float NEXT = 0.06f;
    private static final float ERASE_FROM = 0.7f;
    private static final float END = 1.0f;
    private static final int RING_POINTS = 80;
    private static final int ARC_POINTS = 14;
    private static final int MAX_DOODLES = 6;
    private static final int CRACKS = 4;
    private static final int CRACK_POINTS = 6;
    private static final int NIGHT = -3549953;
    private static final double RING = 0.6;
    private static final double GAP = 0.32;
    private static final double GROUND_WEIGHT = 1.8;
    public final ColorSetting highlights;
    public final ModeSetting<Sketch.Tool> tool;
    public final SliderSetting rings;
    public final ModeSetting<Doodles> doodles;
    public final BooleanSetting crack;
    public final SliderSetting boil;
    public final SliderSetting lineWidth;
    private final Strokes.Style style = new Strokes.Style();
    private final Sketch.Plane plane = new Sketch.Plane();
    private Sketch.Tool lastTool;
    private double ex;
    private double ez;
    private double ax;
    private double az;

    public SketchRingsStyle(LandingImpactModule module) {
        super(module, LandingStyle.SKETCH_RINGS, 1.0f, 1.9f, new ColorSetting("sketchrings.color", "Lines", "The rings' lines.", ColorSetting.Mode.STATIC, -12961222, -13668371, 1.0));
        this.signature(this.color, -12961222);
        this.highlights = this.setting(new ColorSetting("sketchrings.highlights", "Highlights", "The doodles that hop out.", ColorSetting.Mode.STATIC, -14020, -37986, 1.0).secondary());
        this.signature(this.highlights, -14020);
        this.tool = this.setting(new ModeSetting<Sketch.Tool>("sketchrings.tool", "Tool", "Pencil, marker or chalk. With Lines Static and still the tool's color, switching the tool switches the color too.", Sketch.Tool.class, Sketch.Tool.PENCIL).style(ModeSetting.Style.CHIPS));
        this.rings = this.look(this.setting(new SliderSetting("sketchrings.rings", "Rings", "How many rings are drawn.", 1.0, 3.0, 2.0, 1.0)));
        this.doodles = this.setting(new ModeSetting<Doodles>("sketchrings.doodles", "Doodles", "What hops out of the rings.", Doodles.class, Doodles.STARS).style(ModeSetting.Style.CHIPS));
        this.crack = this.setting(new BooleanSetting("sketchrings.crack", "Crack On Big Drops", "From 4 blocks of fall a scribbled crack under the feet.", true));
        this.boil = this.setting(new SliderSetting("sketchrings.boil", "Boil", "How many times a second the lines are redrawn with a new wobble.", 0.0, 12.0, 10.0, 1.0).unit("/s"));
        this.lineWidth = this.look(this.setting(new SliderSetting("sketchrings.lineWidth", "Line Width", "How thick the lines are.", 50.0, 200.0, 100.0, 5.0).unit("%")));
        this.lastTool = this.tool.get();
        this.tool.addListener(new Runnable(){

            @Override
            public void run() {
                Sketch.Tool now = SketchRingsStyle.this.tool.get();
                Sketch.Tool before = SketchRingsStyle.this.lastTool;
                SketchRingsStyle.this.lastTool = now;
                Sketch.followTool(SketchRingsStyle.this.color, before, now);
            }
        });
    }

    @Override
    public int passes(LandingFx fx) {
        boolean night = fx.night > 0.01f && this.tool.get() == Sketch.Tool.PENCIL;
        return night ? FxPass.TRANSLUCENT.bit() | FxPass.GLOW.bit() : FxPass.TRANSLUCENT.bit();
    }

    @Override
    public void start(LandingFx fx) {
        int i;
        State s = new State();
        s.jump = fx.land.jump;
        s.scale = fx.size;
        s.rings = s.jump ? 1 : this.rings.getInt();
        for (int k = 0; k < 3; ++k) {
            s.start[k] = (double)fx.rand(10 + k) * (Math.PI * 2);
            s.ph1[k] = (double)fx.rand(20 + k) * (Math.PI * 2);
            s.ph2[k] = (double)fx.rand(30 + k) * (Math.PI * 2);
        }
        float k = fx.land.fallScale;
        s.doodles = s.jump || this.doodles.get() == Doodles.NONE ? 0 : Math.min(6, 3 + (k > 1.2f ? 1 : 0) + (k > 1.45f ? 2 : 0));
        for (i = 0; i < s.doodles; ++i) {
            s.dAngle[i] = Math.PI * 2 * ((double)i + 0.3 + 0.4 * (double)fx.rand(40 + i)) / (double)s.doodles;
            s.dHop[i] = 0.28 + 0.18 * (double)fx.rand(50 + i);
            s.dSpin[i] = ((double)fx.rand(60 + i) - 0.5) * 2.0;
            s.dAt[i] = 0.05f + 0.1f * fx.rand(70 + i);
        }
        s.cracked = !s.jump && this.crack.get() && fx.land.fallHeight >= 4.0f;
        for (i = 0; i < 4; ++i) {
            s.cAngle[i] = Math.PI * 2 * ((double)i + 0.5 * (double)fx.rand(80 + i)) / 4.0;
            s.cLen[i] = (0.35 + 0.3 * (double)fx.rand(90 + i)) * Math.sqrt(s.scale);
        }
        fx.data = s;
    }

    private static double radius(State s, int k) {
        return (s.jump ? 0.42 : 0.6 + 0.32 * (double)k) * s.scale;
    }

    private static float erased(LandingFx fx) {
        return Easing.clamp01((fx.styleTime() - 0.7f) / 0.3f);
    }

    @Override
    public void renderPass(LandingFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        float t = fx.styleTime();
        float alpha = fx.alpha();
        float erase = SketchRingsStyle.erased(fx);
        if (alpha <= 0.003f || erase >= 1.0f) {
            return;
        }
        Camera cam = Vfx.camera();
        double rl = Math.sqrt(cam.rightX * cam.rightX + cam.rightZ * cam.rightZ);
        this.ex = rl < 1.0E-4 ? 1.0 : cam.rightX / rl;
        this.ez = rl < 1.0E-4 ? 0.0 : cam.rightZ / rl;
        this.ax = -this.ez;
        this.az = this.ex;
        if (this.ax * cam.forwardX + this.az * cam.forwardZ < 0.0) {
            this.ax = -this.ax;
            this.az = -this.az;
        }
        if (pass == FxPass.GLOW) {
            this.nightLight(fx, f, s, t, alpha, erase);
            return;
        }
        Sketch.Tool tl = this.tool.get();
        int lines = this.color.getColor(0.5f);
        int high = this.highlights.getColor(0.5f);
        double width = tl.width() * 1.8 * (double)this.lineWidth.getFloat() / 100.0 * Math.sqrt(s.scale);
        int seed = this.boil.getInt() <= 0 ? 0 : (int)Math.floor(fx.age * this.boil.getFloat());
        double amount = 0.035 * Math.sqrt(s.scale);
        boolean mine = fx.land.self && f.firstPerson && tl == Sketch.Tool.PENCIL;
        for (int k = 0; k < s.rings; ++k) {
            float drawn = Easing.outCubic(Easing.clamp01((t - 0.06f * (float)k) / 0.15f));
            int n = this.ring(fx, f, s, k);
            this.line(fx, cam, n, tl, lines, width, alpha, drawn, erase, seed * 31 + k * 7 + 1, amount, mine);
        }
        if (s.cracked) {
            for (int c = 0; c < 4; ++c) {
                int n = this.crack(fx, f, s, c, seed);
                this.line(fx, cam, n, tl, lines, width * 0.8, alpha, Easing.outCubic(Easing.clamp01(t / 0.12f)), erase, seed * 17 + c, amount * 0.4, mine);
            }
        }
        if (!s.jump && !fx.lod) {
            for (int d = -1; d <= 1; d += 2) {
                this.whoosh(fx, f, cam, s, d, t, tl, lines, width, alpha, erase, seed, amount, mine);
            }
            for (int i = 0; i < s.doodles; ++i) {
                this.doodle(fx, f, cam, s, i, t, tl, high, width, alpha, erase, seed);
            }
        }
        this.smear(fx, f, s, lines, width, alpha, erase);
    }

    private int ring(LandingFx fx, FxFrame f, State s, int k) {
        double r = SketchRingsStyle.radius(s, k);
        for (int i = 0; i < 80; ++i) {
            double u = (double)i / 79.0;
            double a = s.start[k] + 6.785840131753954 * u;
            double rr = r * (1.0 + 0.05 * Math.sin(2.0 * a + s.ph1[k]) + 0.03 * Math.sin(5.0 * a + s.ph2[k])) * (1.0 + 0.05 * u);
            SketchRingsStyle.point(fx, f, i, fx.x() + Math.cos(a) * rr, fx.z() + Math.sin(a) * rr);
        }
        return 80;
    }

    private static void point(LandingFx fx, FxFrame f, int i, double x, double z) {
        double y = Ground.y(fx.ground, x, z);
        boolean on = Ground.lastValid();
        Strokes.X[i] = f.rx(x);
        Strokes.Y[i] = f.ry((on ? y : fx.y()) + 0.006);
        Strokes.Z[i] = f.rz(z);
        Strokes.A[i] = on ? 1.0f : 0.0f;
    }

    private int crack(LandingFx fx, FxFrame f, State s, int c, int seed) {
        double a = s.cAngle[c];
        double ca = Math.cos(a);
        double sa = Math.sin(a);
        for (int i = 0; i < 6; ++i) {
            double u = (double)i / 5.0;
            double along = s.cLen[c] * u;
            double side = (i == 0 ? 0.0 : (double)((i & 1) == 0 ? 1 : -1) * (0.05 + 0.04 * SketchRingsStyle.hash(c * 11 + i, seed & 3))) * Math.sqrt(s.scale);
            SketchRingsStyle.point(fx, f, i, fx.x() + ca * along - sa * side, fx.z() + sa * along + ca * side);
        }
        return 6;
    }

    private void whoosh(LandingFx fx, FxFrame f, Camera cam, State s, int d, float t, Sketch.Tool tl, int lines, double width, float alpha, float erase, int seed, double amount, boolean mine) {
        float drawn = Easing.outCubic(Easing.clamp01((t - 0.06f) / 0.12f));
        if (drawn <= 0.0f) {
            return;
        }
        double side = Math.atan2(this.ez * (double)d, this.ex * (double)d);
        double out = SketchRingsStyle.radius(s, s.rings - 1) + (0.2 + 0.3 * (double)Easing.outCubic(Easing.clamp01((t - 0.06f) / 0.3f))) * Math.sqrt(s.scale);
        for (int arc = 0; arc < 2; ++arc) {
            double r = out + (double)arc * 0.13 * Math.sqrt(s.scale);
            double span = 0.32 - 0.08 * (double)arc;
            for (int i = 0; i < 14; ++i) {
                double a = side - span + 2.0 * span * (double)i / 13.0;
                SketchRingsStyle.point(fx, f, i, fx.x() + Math.cos(a) * r, fx.z() + Math.sin(a) * r);
            }
            this.line(fx, cam, 14, tl, lines, width * 0.85, alpha, drawn, erase, seed * 13 + d * 3 + arc, amount * 0.5, mine);
        }
    }

    private void doodle(LandingFx fx, FxFrame f, Camera cam, State s, int i, float t, Sketch.Tool tl, int high, double width, float alpha, float erase, int seed) {
        int n;
        float since = t - s.dAt[i];
        if (since <= 0.0f) {
            return;
        }
        double hop = Easing.clamp01(since / 0.45f);
        double r0 = SketchRingsStyle.radius(s, s.rings - 1);
        double out = r0 + 0.45 * Math.sqrt(s.scale) * (double)Easing.outCubic((float)hop);
        double x = fx.x() + Math.cos(s.dAngle[i]) * out;
        double z = fx.z() + Math.sin(s.dAngle[i]) * out;
        double gy = Ground.y(fx.ground, x, z);
        if (!Ground.lastValid()) {
            return;
        }
        double size = 0.08 * Math.sqrt(s.scale);
        double y = gy + size * 1.1 + 4.0 * s.dHop[i] * Math.sqrt(s.scale) * hop * (1.0 - hop);
        double spin = s.dSpin[i] * hop;
        double cs = Math.cos(spin);
        double sn = Math.sin(spin);
        this.plane.ox = f.rx(x);
        this.plane.oy = f.ry(y);
        this.plane.oz = f.rz(z);
        this.plane.rx = cam.rightX * cs + cam.upX * sn;
        this.plane.ry = cam.rightY * cs + cam.upY * sn;
        this.plane.rz = cam.rightZ * cs + cam.upZ * sn;
        this.plane.ux = cam.upX * cs - cam.rightX * sn;
        this.plane.uy = cam.upY * cs - cam.rightY * sn;
        this.plane.uz = cam.upZ * cs - cam.rightZ * sn;
        switch (this.doodles.get()) {
            case SPIRALS: {
                n = Sketch.swirl(this.plane, 0.0, 0.0, size, 1.6, (i & 1) == 0 ? 1 : -1, s.dSpin[i] * 3.0);
                break;
            }
            case HEARTS: {
                n = Sketch.heart(this.plane, 0.0, 0.0, size);
                break;
            }
            default: {
                n = Sketch.star(this.plane, 0.0, 0.0, size);
            }
        }
        for (int k = 0; k < n; ++k) {
            Strokes.A[k] = NearCamera.fade(cam, Strokes.X[k], Strokes.Y[k], Strokes.Z[k]);
        }
        Strokes.wobble(n, 0.01 * Math.sqrt(s.scale), seed * 7 + i, -cam.forwardX, -cam.forwardY, -cam.forwardZ);
        this.style.reset();
        this.style.tool = tl.stroke();
        this.style.color = high;
        this.style.width = width / 1.8 * 0.9;
        this.style.alpha = alpha * (1.0f - Easing.smoothstep(0.0f, 0.6f, erase));
        this.style.progress = Easing.outCubic(Easing.clamp01(since / 0.12f));
        this.style.tile = 0.5;
        this.style.light = fx.light;
        this.style.pointAlpha = true;
        Strokes.draw(n, this.style);
    }

    private void line(LandingFx fx, Camera cam, int n, Sketch.Tool tl, int color, double width, float alpha, float progress, float erase, int seed, double amount, boolean mine) {
        if (progress <= 0.0f || alpha <= 0.003f) {
            return;
        }
        Strokes.wobble(n, amount, seed, 0.0, 1.0, 0.0);
        if (mine) {
            for (int i = 0; i < n; ++i) {
                int n2 = i;
                Strokes.A[n2] = Strokes.A[n2] * NearCamera.dark(cam, Strokes.X[i], Strokes.Y[i], Strokes.Z[i], 1.0f);
            }
        }
        this.style.reset();
        this.style.tool = tl.stroke();
        this.style.color = color;
        this.style.width = width;
        this.style.alpha = alpha;
        this.style.progress = progress;
        this.style.erase = erase;
        this.style.eraseX = this.ex;
        this.style.eraseY = 0.0;
        this.style.eraseZ = this.ez;
        this.style.flat = true;
        this.style.normalX = 0.0;
        this.style.normalY = 1.0;
        this.style.normalZ = 0.0;
        this.style.tile = 0.5;
        this.style.light = fx.light;
        this.style.pointAlpha = true;
        Strokes.draw(n, this.style);
    }

    private void smear(LandingFx fx, FxFrame f, State s, int lines, double width, float alpha, float erase) {
        if (erase <= 0.0f || erase >= 1.0f) {
            return;
        }
        double reach = SketchRingsStyle.radius(s, s.rings - 1) + 0.3 * Math.sqrt(s.scale);
        double gy = Ground.y(fx.ground, fx.x(), fx.z());
        this.plane.ox = f.rx(fx.x());
        this.plane.oy = f.ry(gy + 0.01);
        this.plane.oz = f.rz(fx.z());
        this.plane.rx = this.ex;
        this.plane.ry = 0.0;
        this.plane.rz = this.ez;
        this.plane.ux = this.ax;
        this.plane.uy = 0.0;
        this.plane.uz = this.az;
        int m = Sketch.smear(this.plane, (-1.2 + 2.4 * (double)erase) * reach, reach * 0.9, 0.12 * Math.sqrt(s.scale));
        this.style.reset();
        this.style.tool = Strokes.Tool.CHALK;
        this.style.color = Sketch.smearColor(lines);
        this.style.width = width * 3.4;
        this.style.alpha = alpha * 0.3f * (1.0f - erase);
        this.style.flat = true;
        this.style.normalX = 0.0;
        this.style.normalY = 1.0;
        this.style.normalZ = 0.0;
        this.style.light = fx.light;
        Strokes.draw(m, this.style);
    }

    private void nightLight(LandingFx fx, FxFrame f, State s, float t, float alpha, float erase) {
        float a = alpha * fx.night * 0.14f * (1.0f - erase) * Easing.clamp01(t / 0.15f);
        if (a <= 0.003f) {
            return;
        }
        RenderState.additive();
        for (int k = 0; k < s.rings; ++k) {
            double r = SketchRingsStyle.radius(s, k);
            for (int i = 0; i < 12; ++i) {
                double ang = Math.PI * 2 * (double)i / 12.0;
                double x = fx.x() + Math.cos(ang) * r;
                double z = fx.z() + Math.sin(ang) * r;
                double gy = Ground.y(fx.ground, x, z);
                if (!Ground.lastValid()) continue;
                Vfx.sprite(Textures.GLOW, f.rx(x), f.ry(gy + 0.05), f.rz(z), 0.32 * Math.sqrt(s.scale), 0.0f, SketchRingsStyle.alpha(-3549953, a));
            }
        }
    }

    private static double hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (double)(h >>> 8) / 1.6777216E7;
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.styleTime();
        float erase = SketchRingsStyle.erased(fx);
        String phase = t < 0.15f + 0.06f * (float)(s.rings - 1) ? "drawing the rings" : (erase <= 0.0f ? "boiling" : (erase < 1.0f ? "erasing" : "gone"));
        return String.format(Locale.ROOT, "%s; %s, %d ring(s) (outer %.2f), %d %s, crack %s, boil %d/s, lines #%06X, erased %.2f; fall %.1f (x%.2f)%s; %s, light %.2f, night %.2f", phase, this.tool.get().displayName(), s.rings, SketchRingsStyle.radius(s, s.rings - 1), s.doodles, this.doodles.get().displayName(), s.cracked ? "on" : "off", this.boil.getInt(), this.color.getColorA() & 0xFFFFFF, Float.valueOf(erase), Float.valueOf(fx.land.fallHeight), Float.valueOf(fx.land.fallScale), s.jump ? ", a jump" : "", fx.lod ? "far" : "near", Float.valueOf(fx.light), Float.valueOf(fx.night));
    }

    private static final class State {
        boolean jump;
        boolean cracked;
        int rings;
        int doodles;
        double scale;
        final double[] start = new double[3];
        final double[] ph1 = new double[3];
        final double[] ph2 = new double[3];
        final double[] dAngle = new double[6];
        final double[] dHop = new double[6];
        final double[] dSpin = new double[6];
        final float[] dAt = new float[6];
        final double[] cAngle = new double[4];
        final double[] cLen = new double[4];

        private State() {
        }
    }

    public static enum Doodles implements Displayable
    {
        STARS("Stars", "Doodled stars"),
        SPIRALS("Spirals", "Little swirls"),
        HEARTS("Hearts", "Little hearts"),
        NONE("None", "Just the rings");

        private final String displayName;
        private final String description;

        private Doodles(String displayName, String description) {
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

