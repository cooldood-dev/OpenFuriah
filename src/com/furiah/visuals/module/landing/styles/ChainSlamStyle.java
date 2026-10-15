/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Terrain;
import com.furiah.visuals.fx.kit.Chains;
import com.furiah.visuals.fx.kit.Clockwork;
import com.furiah.visuals.fx.kit.Surface;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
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

public final class ChainSlamStyle
extends LandingStyleBase {
    private static final float WHIP = 0.25f;
    private static final float TAUT = 0.6f;
    private static final float PULLED = 1.0f;
    private static final float END = 1.2f;
    private static final float JUMP_WHIP = 0.18f;
    private static final float JUMP_PULLED = 0.5f;
    private static final int MAX_CHAINS = 8;
    private static final int MAX_POINTS = 40;
    private static final double LINK = 0.21;
    private static final double LINK_WIDTH = 0.54;
    private static final double RING_IN = 0.72;
    private static final double RING_OUT = 0.92;
    private static final double RING_T = 0.09;
    private static final float RING_FALL = 4.0f;
    private static final float RIM = 0.16f;
    private static final float DUST_WIND = 0.3f;
    public final ModeSetting<Material> material;
    public final ModeSetting<Finish> finish;
    public final SliderSetting chains;
    public final SliderSetting length;
    public final ModeSetting<Ring> ring;
    public final SliderSetting linkSize;
    public final BooleanSetting pullBack;
    private final double[] a = new double[3];
    private final double[] b = new double[3];

    public ChainSlamStyle(LandingImpactModule module) {
        super(module, LandingStyle.CHAIN_SLAM, 1.2f, 4.3f, new ColorSetting("chainslam.color", "Tint", "The metal's color with the Custom material.", ColorSetting.Mode.STATIC, -1525686, -6237, 1.0));
        this.material = this.materialSetting("chainslam", Material.GOLD, "What the chains are made of. Custom takes the Tint, with a finish.");
        this.finish = this.finishSetting("chainslam", Finish.METALLIC, this.material);
        this.color.visibleWhen(new BooleanSupplier(){

            @Override
            public boolean getAsBoolean() {
                return ChainSlamStyle.this.material.get() == Material.CUSTOM;
            }
        });
        this.signature(this.color, -1525686);
        this.chains = this.look(this.setting(new SliderSetting("chainslam.chains", "Chains", "How many chains whip out.", 2.0, 8.0, 5.0, 1.0)));
        this.length = this.look(this.setting(new SliderSetting("chainslam.length", "Length", "How far the chains reach.", 1.0, 4.0, 2.5, 0.25).unit(" blocks")));
        this.ring = this.setting(new ModeSetting<Ring>("chainslam.ring", "Ring", "A heavy gilded ring slams down round the feet: on drops of 4 blocks or more, always, or never.", Ring.class, Ring.BIG_DROPS).style(ModeSetting.Style.CHIPS));
        this.linkSize = this.look(this.setting(new SliderSetting("chainslam.linkSize", "Link Size", "How big the links are.", 50.0, 150.0, 100.0, 5.0).unit("%")));
        this.pullBack = this.setting(new BooleanSetting("chainslam.pullBack", "Pull Back", "The chains pull back into the middle and vanish. Off: they lie where they fell and fade.", true));
    }

    @Override
    public int passes(LandingFx fx) {
        int solid = this.material.get().translucent(this.finish.get()) ? FxPass.TRANSLUCENT.bit() : FxPass.SOLID.bit();
        return solid | (fx.lod ? 0 : FxPass.GLOW.bit());
    }

    @Override
    public void start(LandingFx fx) {
        State s = new State();
        s.jump = fx.land.jump;
        float fallScale = fx.land.fallScale;
        int n = this.chains.getInt() + (s.jump ? 0 : Math.round(Math.max(0.0f, fallScale - 1.0f) * 4.0f));
        s.n = Math.max(2, Math.min(8, n));
        s.link = 0.21 * (double)this.linkSize.getFloat() / 100.0 * Math.sqrt(fx.size);
        double turn = (double)fx.rand(1) * (Math.PI * 2);
        for (int k = 0; k < s.n; ++k) {
            double ang = turn + Math.PI * 2 * ((double)k + 0.3 * (double)fx.srand(10 + k)) / (double)s.n;
            s.dx[k] = Math.cos(ang);
            s.dz[k] = Math.sin(ang);
            s.len[k] = (double)(this.length.getFloat() * fx.size) * (s.jump ? 0.45 : 1.0) * (0.85 + 0.3 * (double)fx.rand(20 + k));
            double spacing = s.link * 0.72;
            s.points[k] = Math.max(3, Math.min(40, (int)Math.ceil(s.len[k] / spacing) + 1));
            s.len[k] = (double)(s.points[k] - 1) * spacing;
        }
        Ring r = this.ring.get();
        s.ring = !s.jump && (r == Ring.ALWAYS || r == Ring.BIG_DROPS && fx.land.fallHeight >= 4.0f);
        s.floor.hf = fx.ground;
        s.floor.lift = s.link * 0.54 * 0.5;
        fx.data = s;
    }

    private static float whipEnd(State s) {
        return s.jump ? 0.18f : 0.25f;
    }

    private static float whip(LandingFx fx, State s) {
        return Easing.clamp01(fx.styleTime() / ChainSlamStyle.whipEnd(s));
    }

    private static float pulled(LandingFx fx, State s) {
        float from = s.jump ? 0.18f : 0.6f;
        float to = s.jump ? 0.5f : 1.0f;
        return Easing.inOutCubic(Easing.clamp01((fx.styleTime() - from) / (to - from)));
    }

    private float faded(LandingFx fx, State s) {
        if (this.pullBack.get()) {
            return 0.0f;
        }
        return Easing.smoothstep(s.jump ? 0.18f : 0.6f, 1.2f, fx.styleTime());
    }

    private static float ringIn(LandingFx fx, State s) {
        if (!s.ring) {
            return 0.0f;
        }
        return Easing.clamp01((fx.styleTime() - 0.04f) / 0.14f);
    }

    private void whipPoint(LandingFx fx, State s, int k, double u, float w, double[] out) {
        double reach = s.len[k] * (double)Easing.outCubic(w);
        double t = u * reach;
        double gx = fx.x() + s.dx[k] * t;
        double gz = fx.z() + s.dz[k] * t;
        double ground = this.groundAt(fx, s, gx, gz);
        double lift = 0.45 * (double)fx.size * Math.sin(Math.PI * (double)w) * u * u;
        double wave = 0.12 * (double)fx.size * Math.sin(u * Math.PI * 3.0 - (double)w * 12.0) * Math.sin(Math.PI * u) * (1.0 - (double)w);
        out[0] = gx - s.dz[k] * wave;
        out[1] = ground + lift;
        out[2] = gz + s.dx[k] * wave;
    }

    private double groundAt(LandingFx fx, State s, double x, double z) {
        double h = fx.ground.at(x, z);
        return (Double.isNaN(h) ? fx.y() : h) + s.floor.lift;
    }

    private void toPhysics(LandingFx fx, State s) {
        s.physics = true;
        for (int k = 0; k < s.n; ++k) {
            int pts = s.points[k];
            Chains.Rope r = s.rope[k];
            double spacing = s.link * 0.72;
            r.reset(pts, spacing, fx.x(), fx.y(), fx.z(), s.dx[k], 0.0, s.dz[k]);
            for (int i = 0; i < pts; ++i) {
                this.whipPoint(fx, s, k, (double)i / ((double)pts - 1.0), 1.0f, this.a);
                r.place(i, this.a[0], this.a[1], this.a[2]);
                double u = (double)i / ((double)pts - 1.0);
                double kick = (s.jump ? 0.8 : 2.2) * Math.sqrt(fx.size) * Math.sin(Math.PI * Math.min(1.0, u * 1.3)) * (0.8 + 0.4 * (double)fx.rand(40 + k * 41 + i));
                r.push(i, 0.0, kick, 0.0);
            }
            r.pin(0, true, fx.x(), this.groundAt(fx, s, fx.x(), fx.z()), fx.z());
        }
    }

    private void step(LandingFx fx, State s, FxFrame f) {
        if (s.frame == f.frameId) {
            return;
        }
        s.frame = f.frameId;
        float now = fx.styleTime();
        float dt = s.lastTime < 0.0f ? 0.0f : Math.max(0.0f, Math.min(0.1f, now - s.lastTime));
        s.lastTime = now;
        if (!s.physics && now >= ChainSlamStyle.whipEnd(s)) {
            this.toPhysics(fx, s);
        }
        if (s.physics && dt > 0.0f) {
            for (int k = 0; k < s.n; ++k) {
                s.rope[k].step(dt, s.floor);
            }
        }
    }

    @Override
    public void renderPass(LandingFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        this.step(fx, s, f);
        if (pass == FxPass.GLOW) {
            this.glow(fx, f, s);
            return;
        }
        Camera cam = Vfx.camera();
        boolean custom = this.material.get() == Material.CUSTOM;
        int col = custom ? this.color.getColor(0.5f) : -1;
        float alpha = fx.alpha() * (1.0f - this.faded(fx, s)) * (custom ? (float)(col >>> 24) / 255.0f : 1.0f);
        float t = fx.styleTime();
        float glint = 0.06f + 0.5f * (float)Math.exp((double)(-Math.abs(t - ChainSlamStyle.whipEnd(s))) * 22.0) + 0.35f * (float)Math.exp((double)(-Math.abs(t - 1.0f)) * 18.0);
        MeshBatch.begin(this.material.get(), this.finish.get(), fx.light, 0.16f, -1, true, pass == FxPass.SOLID);
        if (alpha > 0.003f) {
            for (int k = 0; k < s.n; ++k) {
                this.chain(fx, f, s, k, col, alpha, glint, cam);
            }
        }
        this.ringMesh(fx, f, s, col, cam);
        MeshBatch.end();
        this.dust(fx, s);
    }

    private void chain(LandingFx fx, FxFrame f, State s, int k, int col, float alpha, float glint, Camera cam) {
        double at;
        int pts = s.points[k];
        if (!s.physics) {
            float w = ChainSlamStyle.whip(fx, s);
            if (w <= 0.0f) {
                return;
            }
            this.whipPoint(fx, s, k, 0.0, w, this.a);
            for (int i = 1; i < pts; ++i) {
                this.whipPoint(fx, s, k, (double)i / ((double)pts - 1.0), w, this.b);
                this.link(f, s, this.a, this.b, i, col, alpha, glint, cam);
                this.a[0] = this.b[0];
                this.a[1] = this.b[1];
                this.a[2] = this.b[2];
            }
            return;
        }
        Chains.Rope r = s.rope[k];
        float pull = this.pullBack.get() ? ChainSlamStyle.pulled(fx, s) : 0.0f;
        double shift = pull * (float)(pts - 1);
        if (shift >= (double)pts - 1.001) {
            return;
        }
        ChainSlamStyle.along(r, pts, shift, this.a);
        for (int i = 1; i < pts && !((at = (double)i + shift) > (double)(pts - 1)); ++i) {
            ChainSlamStyle.along(r, pts, at, this.b);
            this.link(f, s, this.a, this.b, i, col, alpha, glint, cam);
            this.a[0] = this.b[0];
            this.a[1] = this.b[1];
            this.a[2] = this.b[2];
        }
    }

    private static void along(Chains.Rope r, int pts, double at, double[] out) {
        int i = Math.max(0, Math.min(pts - 2, (int)Math.floor(at)));
        double t = Math.max(0.0, Math.min(1.0, at - (double)i));
        out[0] = r.x(i) + (r.x(i + 1) - r.x(i)) * t;
        out[1] = r.y(i) + (r.y(i + 1) - r.y(i)) * t;
        out[2] = r.z(i) + (r.z(i + 1) - r.z(i)) * t;
    }

    private void link(FxFrame f, State s, double[] p, double[] q, int i, int col, float alpha, float glint, Camera cam) {
        double z1;
        double y1;
        double x0 = f.rx(p[0]);
        double y0 = f.ry(p[1]);
        double z0 = f.rz(p[2]);
        double x1 = f.rx(q[0]);
        float a = alpha * NearCamera.fade(cam, (x0 + x1) * 0.5, (y0 + (y1 = f.ry(q[1]))) * 0.5, (z0 + (z1 = f.rz(q[2]))) * 0.5);
        if (a <= 0.003f) {
            return;
        }
        Chains.linkBetween(x0, y0, z0, x1, y1, z1, 0.0, 1.0, 0.0, (i & 1) == 1, s.link, ColorUtil.withAlpha(col, a), glint, true);
    }

    private void ringMesh(LandingFx fx, FxFrame f, State s, int col, Camera cam) {
        float in = ChainSlamStyle.ringIn(fx, s);
        if (in <= 0.0f) {
            return;
        }
        float t = fx.styleTime();
        float out = Easing.smoothstep(0.85f, 1.2f, t);
        double drop = (1.0 - (double)Easing.outBack(in, 1.6f)) * 1.1 * (double)fx.size;
        double sink = (double)out * 0.09 * 1.2 * (double)fx.size;
        double cx = f.rx(fx.x());
        double cy = f.ry(fx.y() + 0.045 * (double)fx.size + drop - sink);
        double cz = f.rz(fx.z());
        float a = fx.alpha() * Easing.clamp01(in * 4.0f) * (1.0f - out) * NearCamera.fade(cam, cx, cy, cz);
        if (a <= 0.003f) {
            return;
        }
        double grow = 1.0 + 0.3 * (1.0 - (double)in);
        Clockwork.ring(cx, cy, cz, 0.0, 1.0, 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.72 * (double)fx.size * grow, 0.92 * (double)fx.size * grow, 0.09 * (double)fx.size, 48, ColorUtil.withAlpha(col, a), 0.06f + 0.4f * (float)Math.exp((double)(-Math.abs(t - 0.18f)) * 20.0));
    }

    private void dust(LandingFx fx, State s) {
        if (fx.lod) {
            return;
        }
        if (s.ring && !s.dusted && fx.styleTime() >= 0.17f) {
            s.dusted = true;
            int n = fx.count(14.0f);
            for (int i = 0; i < n; ++i) {
                double ang = Math.PI * 2 * (double)i / (double)n + (double)fx.rand(70 + i) * 0.4;
                double r = 0.92 * (double)fx.size;
                float v = 0.7f + fx.rand(90 + i) * 0.6f;
                fx.particles.spawn(8, fx.x() + Math.cos(ang) * r, fx.y() + 0.05, fx.z() + Math.sin(ang) * r, (float)Math.cos(ang) * v, 0.25f + fx.rand(110 + i) * 0.3f, (float)Math.sin(ang) * v, fx.seconds(0.8f), 0.3f * fx.size).end(0.7f).drag(2.2f).color(ColorUtil.lerp(fx.land.blockColor, -4675448, 0.5f)).alpha(0.55f * fx.alpha()).wind(0.3f);
            }
        }
    }

    private void glow(LandingFx fx, FxFrame f, State s) {
        float end;
        float last;
        float flash;
        float run;
        Camera cam = Vfx.camera();
        float t = fx.styleTime();
        float alpha = fx.alpha();
        int warm = -6237;
        if (s.physics && (run = Easing.clamp01((t - ChainSlamStyle.whipEnd(s)) / 0.22f)) > 0.0f && run < 1.0f) {
            for (int k = 0; k < s.n; ++k) {
                int pts = s.points[k];
                ChainSlamStyle.along(s.rope[k], pts, run * (float)(pts - 1), this.a);
                double x = f.rx(this.a[0]);
                double y = f.ry(this.a[1] + 0.05);
                double z = f.rz(this.a[2]);
                float k2 = (float)Math.sin(Math.PI * (double)run) * alpha * NearCamera.fade(cam, x, y, z);
                Vfx.sprite(Textures.SPARKLE, x, y, z, 0.35 * Math.sqrt(fx.size), run * 3.0f, ChainSlamStyle.core(warm, 0.8f * k2));
            }
        }
        if (s.ring && (flash = (float)Math.exp((double)(-Math.abs(t - 0.18f)) * 16.0) * Easing.clamp01((t - 0.12f) * 30.0f)) > 0.01f) {
            double x = f.rx(fx.x());
            double y = f.ry(fx.y() + 0.1);
            double z = f.rz(fx.z());
            Vfx.sprite(Textures.GLOW, x, y, z, 2.6 * (double)fx.size, 0.0f, ChainSlamStyle.alpha(warm, 0.35f * flash * alpha * NearCamera.fade(cam, x, y, z)));
        }
        if (this.pullBack.get() && (last = (float)Math.exp((double)(-Math.abs(t - (end = s.jump ? 0.5f : 1.0f))) * 14.0) * Easing.clamp01((t - end + 0.15f) * 8.0f)) > 0.01f) {
            double x = f.rx(fx.x());
            double y = f.ry(fx.y() + 0.12);
            double z = f.rz(fx.z());
            float k = last * alpha * NearCamera.fade(cam, x, y, z);
            Vfx.sprite(Textures.GLOW, x, y, z, 1.2 * Math.sqrt(fx.size), 0.0f, ChainSlamStyle.alpha(warm, 0.4f * k));
            Vfx.sprite(Textures.SPARKLE, x, y, z, 0.7 * Math.sqrt(fx.size), t * 2.0f, ChainSlamStyle.core(warm, 0.9f * k));
        }
    }

    @Override
    public String stateForTest(LandingFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.styleTime();
        String phase = t < ChainSlamStyle.whipEnd(s) ? "whipping out" : (s.jump ? (t < 0.5f ? "pulling back" : "gone") : (t < 0.6f ? "taut, bouncing" : (t < 1.0f ? (this.pullBack.get() ? "pulling back" : "lying, fading") : "the last glint")));
        double stretch = 0.0;
        for (int k = 0; k < s.n && s.physics; ++k) {
            stretch = Math.max(stretch, s.rope[k].stretchForTest());
        }
        return String.format(Locale.ROOT, "%s; %d chains of %.2f-%.2f blocks, links %.3f, %s; ring %s; fall %.1f (x%.2f)%s; stretch %.4f; %s, light %.2f", phase, s.n, ChainSlamStyle.min(s.len, s.n), ChainSlamStyle.max(s.len, s.n), s.link, this.material.get().displayName(), s.ring ? String.format(Locale.ROOT, "%.2f", Float.valueOf(ChainSlamStyle.ringIn(fx, s))) : "no", Float.valueOf(fx.land.fallHeight), Float.valueOf(fx.land.fallScale), s.jump ? ", a jump" : "", stretch, fx.lod ? "far" : "near", Float.valueOf(fx.light));
    }

    private static double min(double[] v, int n) {
        double m = Double.MAX_VALUE;
        for (int i = 0; i < n; ++i) {
            m = Math.min(m, v[i]);
        }
        return m;
    }

    private static double max(double[] v, int n) {
        double m = 0.0;
        for (int i = 0; i < n; ++i) {
            m = Math.max(m, v[i]);
        }
        return m;
    }

    private static final class State {
        int n;
        final double[] dx = new double[8];
        final double[] dz = new double[8];
        final double[] len = new double[8];
        final int[] points = new int[8];
        final Chains.Rope[] rope = new Chains.Rope[8];
        final Floor floor = new Floor();
        double link;
        boolean physics;
        boolean ring;
        boolean jump;
        float lastTime = -1.0f;
        long frame = -1L;
        boolean dusted;
        boolean flashed;

        State() {
            for (int i = 0; i < 8; ++i) {
                this.rope[i] = new Chains.Rope();
            }
        }
    }

    private static final class Floor
    implements Surface {
        Terrain.HeightField hf;
        double lift;

        private Floor() {
        }

        @Override
        public double at(double x, double y, double z) {
            double h = this.hf.at(x, z);
            return Double.isNaN(h) ? h : h + this.lift;
        }
    }

    public static enum Ring implements Displayable
    {
        BIG_DROPS("On big drops", "From 4 blocks of fall"),
        ALWAYS("Always", "On every landing"),
        NEVER("Never", "No ring");

        private final String displayName;
        private final String description;

        private Ring(String displayName, String description) {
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

