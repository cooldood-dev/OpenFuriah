/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.kit.Ink;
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
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.stroke.Strokes;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class InkBlotStyle
extends LandingStyleBase {
    private static final float BLOT = 0.12f;
    private static final float DROPS = 0.32f;
    private static final float SEAL_FROM = 0.32f;
    private static final float SEAL = 0.47f;
    private static final float SOAK = 0.5f;
    private static final float SOAK_TIME = 0.9f;
    private static final int MAX_DROPS = 40;
    private static final int MAX_FLUNG = 8;
    private static final int RING_POINTS = 64;
    private static final double BLOT_HALF = 0.74;
    private static final int NIGHT_RIM = -2563329;
    public final ColorSetting seal;
    public final SliderSetting blotSize;
    public final SliderSetting splatter;
    public final BooleanSetting sealOn;
    public final ModeSetting<Ink.SealDesign> sealDesign;
    public final BooleanSetting enso;
    public final SliderSetting soakSpeed;
    private final Strokes.Style brush = new Strokes.Style();

    public InkBlotStyle(LandingImpactModule module) {
        super(module, LandingStyle.INK_BLOT, 1.4f, 2.6f, new ColorSetting("inkblot.color", "Ink", "The ink.", ColorSetting.Mode.STATIC, -15461356, -13948102, 1.0));
        this.signature(this.color, -15461356);
        this.seal = this.setting(new ColorSetting("inkblot.seal", "Seal", "The seal stamped beside the blot.", ColorSetting.Mode.STATIC, -3660241, -2078145, 1.0).secondary());
        this.signature(this.seal, -3660241);
        this.blotSize = this.look(this.setting(new SliderSetting("inkblot.blotSize", "Blot Size", "How big the blot is.", 50.0, 150.0, 100.0, 5.0).unit("%")));
        this.splatter = this.look(this.setting(new SliderSetting("inkblot.splatter", "Splatter", "How far the rays reach and how many droplets fly.", 0.0, 100.0, 60.0, 5.0).unit("%")));
        this.sealOn = this.setting(new BooleanSetting("inkblot.sealOn", "Seal", "A red seal stamps beside the blot.", true));
        this.sealDesign = (ModeSetting)this.setting(new ModeSetting<Ink.SealDesign>("inkblot.sealDesign", "Seal Design", "The crest cut into the seal.", Ink.SealDesign.class, Ink.SealDesign.SUN).style(ModeSetting.Style.CHIPS).visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return InkBlotStyle.this.sealOn.get();
            }
        }));
        this.enso = (BooleanSetting)this.setting(new BooleanSetting("inkblot.enso", "Enso Ring", "A brush circle painted round the blot.", false).keywords("enso", "ens\u014d", "circle", "brush ring"));
        this.soakSpeed = this.setting(new SliderSetting("inkblot.soakSpeed", "Soak Speed", "How fast the ink soaks into the ground.", 50.0, 200.0, 100.0, 5.0).unit("%"));
    }

    @Override
    public float baseSeconds() {
        return 0.5f + 0.9f / Math.max(0.5f, this.soakSpeed.getFloat() / 100.0f);
    }

    @Override
    public int passes(LandingFx fx) {
        return FxPass.TRANSLUCENT.bit() | (fx.night > 0.01f ? FxPass.GLOW.bit() : 0);
    }

    @Override
    public void start(LandingFx fx) {
        int n;
        State s = new State();
        s.jump = fx.land.jump;
        float k = this.splatter.getFloat() / 100.0f;
        s.half = 0.74 * (double)this.blotSize.getFloat() / 100.0 * (double)fx.size * (s.jump ? 0.55 : 1.0);
        s.rot = (double)fx.rand(1) * (Math.PI * 2);
        s.blotCell = 0 + (fx.rand(2) < 0.5f ? 0 : 1);
        s.rayCell = 2 + (fx.rand(3) < 0.5f ? 0 : 1);
        s.soak = Math.max(0.5f, this.soakSpeed.getFloat() / 100.0f);
        double yaw = Math.toRadians(fx.land.yaw);
        double fwdX = -Math.sin(yaw);
        double fwdZ = Math.cos(yaw);
        if (s.jump) {
            n = Math.min(40, 3 + Math.round(4.0f * k * fx.density));
            for (int i = 0; i < n; ++i) {
                double back = s.half * (1.3 + 0.9 * (double)i / (double)Math.max(1, n - 1)) + 0.1 * (double)fx.rand(40 + i);
                double side = (double)fx.srand(60 + i) * s.half * 0.35;
                s.dx[i] = -fwdX * back - fwdZ * side;
                s.dz[i] = -fwdZ * back + fwdX * side;
                s.dsize[i] = s.half * (0.32 - 0.16 * (double)i / (double)Math.max(1, n - 1)) * (0.8 + 0.4 * (double)fx.rand(80 + i));
                s.dturn[i] = Math.atan2(-fwdZ, -fwdX);
                s.tail[i] = true;
                s.dat[i] = 0.12f + 0.12f * (float)i / (float)Math.max(1, n - 1);
            }
            s.drops = n;
        } else {
            n = Math.min(40, Math.round((6.0f + 14.0f * k) * fx.density * (fx.lod ? 0.5f : 1.0f)));
            for (int i = 0; i < n; ++i) {
                double ang = Math.PI * 2 * ((double)i + 0.6 * (double)fx.rand(100 + i)) / (double)Math.max(1, n);
                double r = s.half * (1.05 + (0.5 + 0.8 * (double)k) * (double)fx.rand(140 + i));
                s.dx[i] = Math.cos(ang) * r;
                s.dz[i] = Math.sin(ang) * r;
                s.dsize[i] = s.half * (0.07 + 0.11 * (double)fx.rand(180 + i)) * (1.25 - 0.4 * (r / s.half - 1.0));
                s.dturn[i] = ang;
                s.tail[i] = fx.rand(220 + i) < 0.55f;
                s.dat[i] = 0.12f + 0.19999999f * (float)((r / s.half - 1.0) / (0.5 + 0.8 * (double)k + 0.001)) * 0.9f;
            }
            s.drops = n;
            if (fx.land.fallHeight >= 4.0f && !fx.lod) {
                int m = Math.min(8, 3 + Math.round(fx.land.fallScale * 3.0f));
                for (int i = 0; i < m && s.drops < 40; ++i) {
                    double ang = (double)fx.rand(300 + i) * (Math.PI * 2);
                    double reach = s.half * (1.8 + 1.4 * (double)fx.rand(320 + i));
                    float up = 2.4f + fx.rand(340 + i) * 1.4f;
                    float flight = up * 2.0f / 14.0f;
                    s.fvx[i] = Math.cos(ang) * reach / (double)flight;
                    s.fvz[i] = Math.sin(ang) * reach / (double)flight;
                    s.fvy[i] = up;
                    s.fland[i] = 0.04f + flight;
                    ++s.drops;
                    s.dx[d] = Math.cos(ang) * reach;
                    s.dz[d] = Math.sin(ang) * reach;
                    s.dsize[d] = s.half * (0.1 + 0.06 * (double)fx.rand(360 + i));
                    s.dturn[d] = ang;
                    s.tail[d] = true;
                    s.dat[d] = s.fland[i];
                }
                s.flung = m;
            }
        }
        double rightX = -fwdZ;
        double rightZ = fwdX;
        double out = s.half * 1.15;
        s.sx = rightX * out + fwdX * s.half * 0.25;
        s.sz = rightZ * out + fwdZ * s.half * 0.25;
        s.shalf = 0.21 * Math.sqrt(fx.size);
        s.sturn = yaw + 0.25 * (double)fx.srand(5);
        fx.data = s;
    }

    private static float soaked(LandingFx fx, State s) {
        return Easing.clamp01((fx.styleTime() - 0.5f) / (0.9f / s.soak));
    }

    private static float left(float soak, float from, float to) {
        return 1.0f - Easing.smoothstep(from, to, soak);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void renderPass(LandingFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        if (pass == FxPass.GLOW) {
            this.night(fx, f, s);
            return;
        }
        Camera cam = Vfx.camera();
        float t = fx.styleTime();
        float soak = InkBlotStyle.soaked(fx, s);
        int ink = ColorUtil.shade(this.color.getColor(0.5f), Math.max(0.4f, fx.light)) | 0xFF000000;
        double cx = f.rx(fx.x());
        double cy = f.ry(fx.y());
        double cz = f.rz(fx.z());
        float alpha = NearCamera.dark(cam, cx, cy, cz, fx.alpha());
        RenderState.decal(true);
        RenderState.translucent(false);
        try {
            double spread = 1.0 + 0.08 * (double)soak;
            float grow = Easing.outCubic(Easing.clamp01(t / 0.12f));
            if (grow > 0.0f) {
                double half = s.half * (0.35 + 0.65 * (double)grow) * spread;
                if (!s.jump) {
                    InkBlotStyle.decal(fx, f, Ink.shapes(), s.rayCell, 6, 0.0, 0.0, half * (1.15 + 0.45 * (double)this.splatter.getFloat() / 100.0), s.rot + 1.3, InkBlotStyle.alpha(ink, alpha * InkBlotStyle.left(soak, 0.1f, 0.65f)));
                }
                InkBlotStyle.decal(fx, f, Ink.shapes(), s.blotCell, 6, 0.0, 0.0, half, s.rot, InkBlotStyle.alpha(ink, alpha * InkBlotStyle.left(soak, 0.25f, 0.85f)));
                InkBlotStyle.decal(fx, f, Ink.shapes(), s.blotCell, 6, 0.0, 0.0, half * 0.62, s.rot, InkBlotStyle.alpha(ink, alpha * 0.85f * InkBlotStyle.left(soak, 0.45f, 1.0f) * (1.0f - InkBlotStyle.left(soak, 0.25f, 0.85f))));
            }
            this.drops(fx, f, s, t, soak, ink, alpha);
            if (this.sealOn.get() && !s.jump) {
                this.sealDecal(fx, f, s, t, soak, alpha);
            }
        }
        finally {
            RenderState.decal(false);
            RenderState.translucent(true);
        }
        if (this.enso.get() && !s.jump) {
            this.ring(fx, f, s, t, soak, ink, alpha);
        }
        this.flung(fx, f, s, t, ink, alpha, cam);
    }

    private static void decal(LandingFx fx, FxFrame f, int tex, int cell, int cells, double ox, double oz, double half, double turn, int col) {
        if (col >>> 24 == 0 || half <= 1.0E-4) {
            return;
        }
        float u0 = (float)cell / (float)cells;
        float u1 = (float)(cell + 1) / (float)cells;
        Ground.decal(f, fx.ground, tex, u0, 0.0f, u1, 1.0f, fx.x() + ox, fx.z() + oz, half, turn, col, half > 0.4 ? 6 : 2);
    }

    private void drops(LandingFx fx, FxFrame f, State s, float t, float soak, int ink, float alpha) {
        float a = alpha * InkBlotStyle.left(soak, 0.0f, 0.55f);
        if (a <= 0.003f) {
            return;
        }
        int tex = Ink.drops();
        for (int i = 0; i < s.drops; ++i) {
            float land = (t - s.dat[i]) / 0.05f;
            if (land <= 0.0f) continue;
            double pop = 1.0 + 0.35 * (1.0 - (double)Easing.clamp01(land));
            double half = s.dsize[i] * pop * (1.0 + 0.06 * (double)soak);
            InkBlotStyle.decal(fx, f, tex, s.tail[i] ? 1 : 0, 2, s.dx[i], s.dz[i], half, s.dturn[i], InkBlotStyle.alpha(ink, a * Easing.clamp01(land)));
        }
    }

    private void sealDecal(LandingFx fx, FxFrame f, State s, float t, float soak, float alpha) {
        float in = Easing.clamp01((t - 0.32f) / 0.15f);
        if (in <= 0.0f) {
            return;
        }
        double press = 1.0 + 0.4 * (1.0 - (double)Easing.outCubic(in));
        int red = ColorUtil.shade(this.seal.getColor(0.5f), Math.max(0.45f, fx.light)) | 0xFF000000;
        InkBlotStyle.decal(fx, f, Ink.seals(), this.sealDesign.get().ordinal(), 4, s.sx, s.sz, s.shalf * press, s.sturn, InkBlotStyle.alpha(red, alpha * Easing.clamp01(in * 2.5f) * InkBlotStyle.left(soak, 0.3f, 0.9f)));
    }

    private void ring(LandingFx fx, FxFrame f, State s, float t, float soak, int ink, float alpha) {
        float drawn = Easing.inOutCubic(Easing.clamp01((t - 0.12f) / 0.3f));
        if (drawn <= 0.0f) {
            return;
        }
        double r = s.half * 1.45 + 0.1 * (double)fx.size;
        double start = s.rot + 2.1;
        int n = 64;
        for (int i = 0; i < n; ++i) {
            double a = start + 5.843362335677016 * (double)i / (double)(n - 1);
            double wobble = 1.0 + 0.04 * Math.sin(a * 3.0 + s.rot) + 0.02 * Math.sin(a * 7.0);
            double x = fx.x() + Math.cos(a) * r * wobble;
            double z = fx.z() + Math.sin(a) * r * wobble;
            Strokes.X[i] = f.rx(x);
            Strokes.Y[i] = f.ry(Ground.y(fx.ground, x, z) + 0.004);
            Strokes.Z[i] = f.rz(z);
        }
        Strokes.Style b = this.brush.reset();
        b.tool = Strokes.Tool.BRUSH;
        b.color = ink;
        b.width = 0.16 * Math.sqrt(fx.size);
        b.alpha = alpha * 0.92f;
        b.progress = drawn;
        b.flat = true;
        b.normalX = 0.0;
        b.normalY = 1.0;
        b.normalZ = 0.0;
        b.heavyStart = 1.0f;
        b.thinEnd = 0.75f;
        b.dryness = 0.6f;
        b.diffuse = Easing.smoothstep(0.35f, 1.0f, soak);
        b.light = Math.max(0.4f, fx.light);
        Strokes.draw(n, b);
    }

    private void flung(LandingFx fx, FxFrame f, State s, float t, int ink, float alpha, Camera cam) {
        if (s.flung == 0) {
            return;
        }
        int tex = Ink.drops();
        RenderState.translucent(false);
        for (int i = 0; i < s.flung; ++i) {
            float age = t - 0.04f;
            if (age <= 0.0f || t >= s.fland[i]) continue;
            double x = fx.x() + s.fvx[i] * (double)age;
            double y = fx.y() + 0.15 + s.fvy[i] * (double)age - 7.0 * (double)age * (double)age;
            double z = fx.z() + s.fvz[i] * (double)age;
            double vx = s.fvx[i];
            double vy = s.fvy[i] - 14.0 * (double)age;
            double vz = s.fvz[i];
            double rx = f.rx(x);
            double ry = f.ry(y);
            double rz = f.rz(z);
            double sxv = vx * cam.rightX + vy * cam.rightY + vz * cam.rightZ;
            double syv = vx * cam.upX + vy * cam.upY + vz * cam.upZ;
            float turn = (float)Math.atan2(syv, sxv);
            double size = s.half * 0.16;
            Vfx.sprite(tex, rx, ry, rz, size * 1.2, size * 0.6, turn, 0.5f, 0.0f, 1.0f, 1.0f, InkBlotStyle.alpha(ink, NearCamera.dark(cam, rx, ry, rz, alpha)));
        }
        RenderState.translucent(true);
    }

    private void night(LandingFx fx, FxFrame f, State s) {
        float k = fx.night * fx.alpha() * InkBlotStyle.left(InkBlotStyle.soaked(fx, s), 0.2f, 0.85f) * Easing.clamp01(fx.styleTime() / 0.12f);
        if (k <= 0.01f) {
            return;
        }
        RenderState.decal(true);
        InkBlotStyle.decal(fx, f, Ink.shapes(), s.blotCell, 6, 0.0, 0.0, s.half * 1.08, s.rot, InkBlotStyle.alpha(-2563329, 0.16f * k));
        RenderState.decal(false);
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.styleTime();
        float soak = InkBlotStyle.soaked(fx, s);
        String phase = t < 0.12f ? "splashing" : (t < 0.32f ? "droplets landing" : (t < 0.47f ? "stamping the seal" : (soak < 1.0f ? "soaking in" : "gone")));
        int landed = 0;
        for (int i = 0; i < s.drops; ++i) {
            landed += t >= s.dat[i] ? 1 : 0;
        }
        return String.format(Locale.ROOT, "%s; blot %.2f, %d of %d droplets down (%d flung first)%s; seal %s; enso %s; soak %.2f (x%.2f); fall %.1f (x%.2f); %s, light %.2f, night %.2f", phase, s.half * 2.0, landed, s.drops, s.flung, s.jump ? ", a jump's trail" : "", this.sealOn.get() && !s.jump ? this.sealDesign.get().displayName() : "off", this.enso.get() ? "on" : "off", Float.valueOf(soak), Float.valueOf(s.soak), Float.valueOf(fx.land.fallHeight), Float.valueOf(fx.land.fallScale), fx.lod ? "far" : "near", Float.valueOf(fx.light), Float.valueOf(fx.night));
    }

    private static final class State {
        double half;
        double rot;
        int blotCell;
        int rayCell;
        int drops;
        final double[] dx = new double[40];
        final double[] dz = new double[40];
        final double[] dsize = new double[40];
        final double[] dturn = new double[40];
        final boolean[] tail = new boolean[40];
        final float[] dat = new float[40];
        int flung;
        final double[] fvx = new double[8];
        final double[] fvy = new double[8];
        final double[] fvz = new double[8];
        final float[] fland = new float[8];
        double sx;
        double sz;
        double shalf;
        double sturn;
        float soak;
        boolean jump;

        private State() {
        }
    }
}

