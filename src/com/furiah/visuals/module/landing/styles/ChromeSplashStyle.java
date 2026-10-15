/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.kit.Liquid;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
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

public final class ChromeSplashStyle
extends LandingStyleBase {
    private static final float RISE = 0.2f;
    private static final float BREAK = 0.4f;
    private static final float MERGED = 0.8f;
    private static final float END = 1.3f;
    private static final float JUMP_END = 0.8f;
    private static final int MAX_DROPLETS = 16;
    private static final int MAX_BALLS = 36;
    private static final int ROWS = 6;
    private static final int MAX_SEGS = 128;
    private static final double CROWN_R = 0.4;
    private static final double CROWN_H = 0.5;
    private static final double FLARE = 0.35;
    private static final double WALL = 0.03;
    private static final double DROP = 0.065;
    private static final double PUDDLE = 0.13;
    private static final double POOL = 0.5;
    private static final double POOL_CELL = 0.17;
    private static final double GRAVITY = 12.0;
    private static final float RIM = 0.22f;
    public final ModeSetting<Material> material;
    public final ModeSetting<Finish> finish;
    public final SliderSetting crownHeight;
    public final SliderSetting droplets;
    public final BooleanSetting puddles;
    public final SliderSetting merge;
    public final ModeSetting<Quality> quality;
    private final double[] ringX = new double[128];
    private final double[] ringZ = new double[128];
    private final double[] ringBase = new double[128];

    public ChromeSplashStyle(LandingImpactModule module) {
        super(module, LandingStyle.CHROME_SPLASH, 1.3f, 2.0f, new ColorSetting("chromesplash.color", "Tint", "The metal's color with the Custom material.", ColorSetting.Mode.STATIC, -2300950, -6310712, 1.0));
        this.material = this.materialSetting("chromesplash", Material.CHROME, "What the liquid is made of. Custom takes the Tint, with a finish.");
        this.finish = this.finishSetting("chromesplash", Finish.METALLIC, this.material);
        this.color.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ChromeSplashStyle.this.material.get() == Material.CUSTOM;
            }
        });
        this.signature(this.color, -2300950);
        this.crownHeight = this.look(this.setting(new SliderSetting("chromesplash.crownHeight", "Crown Height", "How tall the crown rises.", 50.0, 150.0, 100.0, 5.0).unit("%")));
        this.droplets = this.look(this.setting(new SliderSetting("chromesplash.droplets", "Droplets", "How many droplet-tipped spikes the rim breaks into.", 4.0, 16.0, 10.0, 1.0)));
        this.puddles = this.setting(new BooleanSetting("chromesplash.puddles", "Puddles", "The droplets fall back into mirror puddles that ripple and shrink away.", true));
        this.merge = this.setting(new SliderSetting("chromesplash.merge", "Merge Strength", "How far apart two drops start to flow into one.", 0.0, 100.0, 60.0, 5.0).unit("%"));
        this.quality = this.setting(new ModeSetting<Quality>("chromesplash.quality", "Quality", "How fine the liquid's surface is: Low, Medium or High (a little more work each frame).", Quality.class, Quality.MEDIUM));
    }

    @Override
    public int passes(LandingFx fx) {
        int body = this.material.get().translucent(this.finish.get()) ? FxPass.TRANSLUCENT.bit() : FxPass.SOLID.bit();
        return fx.lod ? body : body | FxPass.GLOW.bit();
    }

    @Override
    public void start(LandingFx fx) {
        State s = new State();
        s.jump = fx.land.jump;
        s.scale = fx.size;
        s.crown = 0.5 * (double)this.crownHeight.getFloat() / 100.0 * Math.sqrt(fx.size) * (double)Math.min(1.25f, 0.8f + 0.25f * fx.land.fallScale);
        int n = s.jump ? 3 : Math.round((float)this.droplets.getInt() * Math.min(1.3f, 0.85f + 0.2f * fx.land.fallScale));
        s.n = Math.max(3, Math.min(16, n));
        s.turn = (double)fx.rand(1) * (Math.PI * 2);
        double r = 0.4 * s.scale * (s.jump ? 0.6 : 1.0);
        for (int i = 0; i < s.n; ++i) {
            s.angle[i] = s.turn + Math.PI * 2 * (double)i / (double)s.n;
            s.breakAt[i] = s.jump ? 0.05f + 0.05f * fx.rand(10 + i) : 0.2f + 0.2f * (0.15f + 0.85f * fx.rand(10 + i));
            s.vOut[i] = (s.jump ? 0.6 : 0.9 + 0.6 * (double)fx.rand(30 + i)) * Math.sqrt(s.scale);
            s.vUp[i] = (s.jump ? 1.3 : 1.1 + 0.6 * (double)fx.rand(50 + i)) * Math.sqrt(s.scale);
            s.size[i] = 0.065 * Math.sqrt(s.scale) * (0.8 + 0.4 * (double)fx.rand(70 + i));
            s.phase[i] = (double)fx.rand(90 + i) * (Math.PI * 2);
            double tipR = r + 0.35 * s.crown;
            double tipH = s.jump ? 0.05 : s.crown * 1.1;
            double ca = Math.cos(s.angle[i]);
            double sa = Math.sin(s.angle[i]);
            s.tipX[i] = fx.x() + ca * tipR;
            s.tipZ[i] = fx.z() + sa * tipR;
            s.tipY[i] = fx.y() + tipH;
            double tFall = ChromeSplashStyle.flightTime(s.vUp[i], tipH);
            double lx = s.tipX[i] + ca * s.vOut[i] * tFall;
            double lz = s.tipZ[i] + sa * s.vOut[i] * tFall;
            double gy = Ground.y(fx.ground, lx, lz);
            s.landX[i] = lx;
            s.landZ[i] = lz;
            s.landY[i] = Ground.lastValid() ? gy : Double.NaN;
            s.landAt[i] = s.breakAt[i] + (float)tFall;
        }
        fx.data = s;
    }

    private static double flightTime(double vUp, double h) {
        return (vUp + Math.sqrt(vUp * vUp + 24.0 * Math.max(0.0, h))) / 12.0;
    }

    private static double crownUp(float t) {
        if (t < 0.2f) {
            return Easing.outBack(Easing.clamp01(t / 0.2f), 1.4f);
        }
        return 1.0 - (double)Easing.inOutCubic(Easing.clamp01((t - 0.2f - 0.05f) / 0.55f));
    }

    private static double shrink(float t) {
        return 1.0 - (double)Easing.inCubic(Easing.clamp01((t - 0.8f) / 0.49999994f));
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
        float t = fx.styleTime();
        float alpha = fx.alpha();
        if (alpha <= 0.003f || s.jump && t >= 0.8f) {
            return;
        }
        if (pass == FxPass.GLOW) {
            this.glints(fx, f, s, t, alpha);
            return;
        }
        boolean custom = this.material.get() == Material.CUSTOM;
        int tint = custom ? this.color.getColor(0.5f) | 0xFF000000 : -1;
        MeshBatch.begin(this.material.get(), this.finish.get(), fx.light, 0.22f, -1, false, pass == FxPass.SOLID);
        try {
            if (!s.jump) {
                this.crown(fx, f, s, t, tint, alpha);
            }
            this.liquid(fx, f, s, t, tint, alpha);
        }
        finally {
            MeshBatch.end();
        }
    }

    private void crown(LandingFx fx, FxFrame f, State s, float t, int tint, float alpha) {
        int k;
        double up = ChromeSplashStyle.crownUp(t);
        if (up <= 0.01) {
            return;
        }
        int per = fx.lod ? 3 : this.quality.get().perSpike;
        int segs = Math.min(128, s.n * per);
        double r = 0.4 * s.scale * (1.0 + 0.25 * (double)Easing.clamp01((t - 0.2f) / 0.6f));
        double h = s.crown * up;
        for (int k2 = 0; k2 < segs; ++k2) {
            double th = s.turn + Math.PI * 2 * (double)k2 / (double)segs;
            this.ringX[k2] = Math.cos(th);
            this.ringZ[k2] = Math.sin(th);
            double gy = Ground.y(fx.ground, fx.x() + this.ringX[k2] * r, fx.z() + this.ringZ[k2] * r);
            this.ringBase[k2] = Ground.lastValid() ? gy : fx.y();
        }
        int vc = Math.round(255.0f * Easing.clamp01(alpha * ((float)(tint >>> 24) / 255.0f))) << 24 | tint & 0xFFFFFF;
        int base = MeshBatch.stage(segs * 6 * 2);
        for (k = 0; k < segs; ++k) {
            double th = Math.PI * 2 * (double)k / (double)segs;
            double c = 0.5 + 0.5 * Math.cos((double)s.n * th);
            double spike = c * c * c * c * c * c * c * c;
            double top = h * (0.6 + 0.55 * spike);
            for (int j = 0; j < 6; ++j) {
                double v = (double)j / 5.0;
                double y = top * v;
                double rr = r + 0.35 * s.crown * up * v * v;
                double slope = 0.7 * s.crown * up * v / Math.max(0.001, top);
                double nl = Math.sqrt(1.0 + slope * slope);
                double nx = this.ringX[k] / nl;
                double ny = -slope / nl;
                double nz = this.ringZ[k] / nl;
                double wall = 0.03 * Math.sqrt(s.scale) * (1.0 - 0.6 * v);
                double wx = fx.x() + this.ringX[k] * rr;
                double wz = fx.z() + this.ringZ[k] * rr;
                double wy = this.ringBase[k] + y;
                int o = base + (k * 6 + j) * 2;
                MeshBatch.vertex(o, f.rx(wx), f.ry(wy), f.rz(wz), nx, ny, nz, vc, 0.0f);
                MeshBatch.vertex(o + 1, f.rx(wx - this.ringX[k] * wall), f.ry(wy), f.rz(wz - this.ringZ[k] * wall), -nx, -ny, -nz, vc, 0.0f);
            }
        }
        for (k = 0; k < segs; ++k) {
            int k2 = (k + 1) % segs;
            for (int j = 0; j < 5; ++j) {
                int a = base + (k * 6 + j) * 2;
                int b = base + (k2 * 6 + j) * 2;
                int a2 = a + 2;
                int b2 = b + 2;
                MeshBatch.quad(a, b, b2, a2);
                MeshBatch.quad(a + 1, a2 + 1, b2 + 1, b + 1);
            }
            int a = base + (k * 6 + 6 - 1) * 2;
            int b = base + (k2 * 6 + 6 - 1) * 2;
            MeshBatch.quad(a, a + 1, b + 1, b);
        }
    }

    private void liquid(LandingFx fx, FxFrame f, State s, float t, int tint, float alpha) {
        double ringK;
        double gy;
        Liquid.Field fl = s.drops;
        Liquid.Field pl = s.pool;
        fl.plain = fx.lod;
        pl.plain = fx.lod;
        double reach = 1.5 + 0.9 * (double)this.merge.getFloat() / 100.0;
        fl.begin(reach);
        pl.begin(reach);
        double up = ChromeSplashStyle.crownUp(t);
        double shrink = ChromeSplashStyle.shrink(t);
        boolean pud = this.puddles.get();
        double r = 0.4 * s.scale;
        for (int i = 0; i < s.n; ++i) {
            double ca = Math.cos(s.angle[i]);
            double sa = Math.sin(s.angle[i]);
            if (t < s.breakAt[i]) {
                if (s.jump || up <= 0.05) continue;
                double tipR = r + 0.35 * s.crown * up;
                double tipH = s.crown * up * 1.15;
                double x = fx.x() + ca * tipR;
                double z = fx.z() + sa * tipR;
                double gy2 = Ground.y(fx.ground, x, z);
                double grow = Easing.clamp01((t - 0.120000005f) / 0.120000005f);
                fl.ball(f.rx(x), f.ry(gy2 + tipH + s.size[i] * 0.6), f.rz(z), s.size[i] * grow, 1.0, 0.0, 1.0, 0.0, 0.8);
                continue;
            }
            if (t < s.landAt[i]) {
                double dt = t - s.breakAt[i];
                double x = s.tipX[i] + ca * s.vOut[i] * dt;
                double z = s.tipZ[i] + sa * s.vOut[i] * dt;
                double y = s.tipY[i] + s.vUp[i] * dt - 6.0 * dt * dt;
                double vy = s.vUp[i] - 12.0 * dt;
                fl.ball(f.rx(x), f.ry(y), f.rz(z), s.size[i], 1.0, ca * s.vOut[i], vy, sa * s.vOut[i], 0.8);
                continue;
            }
            if (!pud || Double.isNaN(s.landY[i])) continue;
            double since = t - s.landAt[i];
            double spread = Easing.outCubic(Easing.clamp01((float)(since / 0.12)));
            double ripple = 1.0 + 0.08 * Math.sin(since * 22.0 + s.phase[i]) * Math.exp(-since * 3.0);
            double pr = 0.13 * Math.sqrt(s.scale) * (s.jump ? 0.6 : 1.0) * (0.5 + 0.5 * spread) * ripple * shrink;
            if (!(pr > 0.01)) continue;
            pl.ball(f.rx(s.landX[i]), f.ry(s.landY[i] + pr * 0.08), f.rz(s.landZ[i]), pr, 1.0, 0.0, 1.0, 0.0, 4.0);
        }
        if (pud || !s.jump) {
            double pool;
            double d = pool = s.jump ? 0.0 : (double)Easing.smoothstep(0.2f, 0.8f, t) * shrink;
            if (pool > 0.02) {
                double pr = 0.5 * s.scale * (0.6 + 0.4 * pool) * pool;
                gy = Ground.y(fx.ground, fx.x(), fx.z());
                if (Ground.lastValid()) {
                    pl.ball(f.rx(fx.x()), f.ry(gy + pr * 0.06), f.rz(fx.z()), pr, 1.0, 0.0, 1.0, 0.0, 5.0);
                }
            }
        }
        double d = ringK = s.jump ? 1.0 - (double)Easing.smoothstep(0.3f, 0.8f, t) : (double)Easing.smoothstep(0.7f, 0.90000004f, t) * shrink;
        if (ringK > 0.02) {
            double rr = s.jump ? (0.15 + 0.5 * (double)Easing.outCubic(Easing.clamp01(t / 0.5f))) * s.scale : 0.5 * s.scale * (0.9 + 0.5 * (double)Easing.clamp01((t - 0.8f) / 0.49999994f));
            gy = Ground.y(fx.ground, fx.x(), fx.z());
            pl.ring(f.rx(fx.x()), f.ry(gy + 0.01), f.rz(fx.z()), rr, 0.035 * Math.sqrt(s.scale), ringK, 0.012, Math.cos((double)t * 9.0), Math.sin((double)t * 9.0));
        }
        double q = this.quality.get().cell;
        double root = Math.sqrt(s.scale);
        double distSq = f.distanceSqToEye(fx.x(), fx.y(), fx.z());
        if (fl.balls() > 0) {
            fl.mesh(0.065 * root * q, f.rx(fx.x()), f.ry(fx.y()), f.rz(fx.z()), distSq, alpha, tint, null);
        }
        if (pl.balls() > 0 || ringK > 0.02) {
            pl.mesh(0.17 * root * q, f.rx(fx.x()), f.ry(fx.y()), f.rz(fx.z()), distSq, alpha, tint, null);
        }
    }

    private void glints(LandingFx fx, FxFrame f, State s, float t, float alpha) {
        if (s.jump) {
            return;
        }
        float peak = Easing.smoothstep(0.14f, 0.2f, t) * (1.0f - Easing.smoothstep(0.4f, 0.5f, t));
        if (peak <= 0.01f) {
            return;
        }
        RenderState.additive();
        double up = ChromeSplashStyle.crownUp(t);
        double r = 0.4 * s.scale + 0.35 * s.crown * up;
        for (int i = 0; i < s.n; ++i) {
            if (t >= s.breakAt[i] + 0.06f) continue;
            double x = fx.x() + Math.cos(s.angle[i]) * r;
            double z = fx.z() + Math.sin(s.angle[i]) * r;
            double y = Ground.y(fx.ground, x, z) + s.crown * up * 1.15 + s.size[i];
            float tw = 0.6f + 0.4f * (float)Math.sin((double)t * 40.0 + s.phase[i]);
            Vfx.sprite(Textures.SPARKLE, f.rx(x), f.ry(y), f.rz(z), 0.22 * Math.sqrt(s.scale), (float)s.phase[i], ColorUtil.mulAlpha(-1, alpha * peak * tw * 0.8f));
        }
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.styleTime();
        int flying = 0;
        int landed = 0;
        int lost = 0;
        for (int i = 0; i < s.n; ++i) {
            if (t >= s.breakAt[i] && t < s.landAt[i]) {
                ++flying;
                continue;
            }
            if (!(t >= s.landAt[i])) continue;
            if (Double.isNaN(s.landY[i])) {
                ++lost;
                continue;
            }
            ++landed;
        }
        String phase = s.jump ? (t < 0.8f ? "a ripple ring and a few droplets" : "gone") : (t < 0.2f ? "the crown rising" : (t < 0.4f ? "the droplets breaking off" : (t < 0.8f ? "falling, merging" : (t < 1.3f ? "the puddles shrinking" : "gone"))));
        return String.format(Locale.ROOT, "%s; crown %.2f of %.2f, %d droplets (%d flying, %d puddles, %d over no ground), drops %s (%d triangles), pool %s (%d triangles), %s, %s, quality %s; fall %.1f (x%.2f)%s; %s, light %.2f", phase, s.crown * ChromeSplashStyle.crownUp(t), s.crown, s.n, flying, landed, lost, ChromeSplashStyle.mode(s.drops), s.drops.lastTriangles, ChromeSplashStyle.mode(s.pool), s.pool.lastTriangles, this.material.get().displayName(), this.finish.get().displayName(), this.quality.get().displayName(), Float.valueOf(fx.land.fallHeight), Float.valueOf(fx.land.fallScale), s.jump ? ", a jump" : "", fx.lod ? "far" : "near", Float.valueOf(fx.light));
    }

    private static String mode(Liquid.Field fl) {
        return fl.lastMode == 0 ? "meshed" : (fl.lastMode == 1 ? "reused" : (fl.lastMode == 2 ? "spheres" : "none"));
    }

    private static final class State {
        final Liquid.Field drops = new Liquid.Field(18);
        final Liquid.Field pool = new Liquid.Field(36);
        boolean jump;
        int n;
        double scale;
        double crown;
        double turn;
        final double[] angle = new double[16];
        final double[] vOut = new double[16];
        final double[] vUp = new double[16];
        final float[] breakAt = new float[16];
        final float[] landAt = new float[16];
        final double[] landX = new double[16];
        final double[] landY = new double[16];
        final double[] landZ = new double[16];
        final double[] tipX = new double[16];
        final double[] tipY = new double[16];
        final double[] tipZ = new double[16];
        final double[] phase = new double[16];
        final double[] size = new double[16];

        private State() {
        }
    }

    public static enum Quality implements Displayable
    {
        LOW("Low", "Coarse drops, the least work", 0.9, 4),
        MEDIUM("Medium", "Round drops", 0.65, 6),
        HIGH("High", "The smoothest surface", 0.5, 8);

        private final String displayName;
        private final String description;
        final double cell;
        final int perSpike;

        private Quality(String displayName, String description, double cell, int perSpike) {
            this.displayName = displayName;
            this.description = description;
            this.cell = cell;
            this.perSpike = perSpike;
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

