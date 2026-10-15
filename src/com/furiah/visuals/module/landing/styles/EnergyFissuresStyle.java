/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Procedural;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class EnergyFissuresStyle
extends LandingStyleBase {
    private static final int MAX_POINTS = 17;
    private static final int BRANCH_POINTS = 9;
    public final SliderSetting cracks;
    public final SliderSetting length;
    private final Rng rng = new Rng();
    private final double[] cx = new double[3];
    private final double[] cy = new double[3];
    private final double[] cz = new double[3];

    public EnergyFissuresStyle(LandingImpactModule module) {
        super(module, LandingStyle.ENERGY_FISSURES, 1.4f, 2.6f, new ColorSetting("fissures.color", "Color", "Crack glow (gradient: centre to tip).", -38357));
        this.cracks = this.setting(new SliderSetting("fissures.cracks", "Cracks", "How many cracks split out.", 3.0, 10.0, 6.0, 1.0));
        this.length = this.setting(new SliderSetting("fissures.length", "Length", "How long the cracks are.", 0.8, 3.0, 1.6, 0.05).unit(" blocks"));
    }

    @Override
    public void start(LandingFx fx) {
        this.rng.seed(fx.seed);
        float k = fx.land.fallScale;
        int main = Math.max(2, Math.round(this.cracks.getFloat() * (0.8f + 0.35f * k)));
        Web web = new Web();
        web.x = new float[main * 3][];
        web.z = new float[main * 3][];
        web.n = new int[main * 3];
        web.branch = new boolean[main * 3];
        for (int i = 0; i < main; ++i) {
            double ang = Math.PI * 2 * ((double)i + (double)this.rng.signed() * 0.35) / (double)main;
            double len = this.length.get() * (double)fx.size * (double)this.rng.range(0.7f, 1.15f);
            this.cx[0] = fx.x() + Math.cos(ang) * 0.12;
            this.cz[0] = fx.z() + Math.sin(ang) * 0.12;
            this.cx[1] = fx.x() + Math.cos(ang + (double)this.rng.signed() * 0.25) * len * 0.55;
            this.cz[1] = fx.z() + Math.sin(ang + (double)this.rng.signed() * 0.25) * len * 0.55;
            this.cx[2] = fx.x() + Math.cos(ang + (double)this.rng.signed() * 0.3) * len;
            this.cz[2] = fx.z() + Math.sin(ang + (double)this.rng.signed() * 0.3) * len;
            int n = Procedural.jagged(this.rng, 0, this.cx, this.cy, this.cz, 3, 3, 0.2, true);
            EnergyFissuresStyle.store(web, n, false);
            int branches = this.rng.nextInt(3);
            for (int b = 0; b < branches && web.count < web.n.length; ++b) {
                int from = 4 + this.rng.nextInt(Math.max(1, n - 8));
                float[] px = web.x[web.count - 1 - b];
                float[] pz = web.z[web.count - 1 - b];
                double bx = px[Math.min(from, px.length - 1)];
                double bz = pz[Math.min(from, pz.length - 1)];
                double bang = ang + (double)((float)(this.rng.next() < 0.5f ? -1 : 1) * this.rng.range(0.5f, 1.0f));
                double blen = len * (double)this.rng.range(0.25f, 0.45f);
                int bn = Procedural.bolt(this.rng, 0, bx, 0.0, bz, bx + Math.cos(bang) * blen, 0.0, bz + Math.sin(bang) * blen, 3, 0.25);
                EnergyFissuresStyle.store(web, bn, true);
            }
        }
        fx.data = web;
        if (!fx.lod) {
            int embers = fx.count(10.0f * (0.8f + 0.4f * k));
            for (int i = 0; i < embers; ++i) {
                int c = this.rng.nextInt(web.count);
                int idx = this.rng.nextInt(web.n[c]);
                double ex = web.x[c][idx];
                double ez = web.z[c][idx];
                fx.particles.spawn(7, ex, fx.ground.at(ex, ez) + 0.05, ez, this.rng.signed() * 0.6f, this.rng.range(1.6f, 3.2f), this.rng.signed() * 0.6f, fx.seconds(this.rng.range(0.4f, 0.65f)), this.rng.range(0.04f, 0.065f)).gravity(8.0f).drag(0.8f).color(this.color, (float)idx / (float)web.n[c]).alpha(fx.opacity).delay(fx.life * this.rng.range(0.14f, 0.65f)).ground(fx.y() + 0.03, 1, 0.3f);
            }
        }
    }

    private static void store(Web web, int n, boolean branch) {
        int n2 = Math.min(n, 17);
        float[] x = new float[n2];
        float[] z = new float[n2];
        for (int i = 0; i < n2; ++i) {
            x[i] = (float)Vfx.X[i];
            z[i] = (float)Vfx.Z[i];
        }
        web.x[web.count] = x;
        web.z[web.count] = z;
        web.n[web.count] = n2;
        web.branch[web.count] = branch;
        ++web.count;
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        if (!(fx.data instanceof Web)) {
            return;
        }
        Web web = (Web)fx.data;
        float p = fx.progress();
        float spread = Easing.outQuad(Easing.clamp01(p / 0.11f));
        float pulse = (float)Math.exp(-Math.pow((p - 0.16f) / 0.06f, 2.0));
        float cool = Easing.smoothstep(0.22f, 0.9f, p);
        float a = fx.alpha() * (1.0f - Easing.smoothstep(0.62f, 1.0f, p));
        if (a <= 0.003f || spread <= 0.0f) {
            return;
        }
        RenderState.decal(true);
        int crater = this.color.getColor(0.0f);
        RenderState.translucent(false);
        Ground.disc(f, fx.ground, Textures.GLOW, fx.x(), fx.z(), 0.8 * (double)fx.size, 0.0, EnergyFissuresStyle.alpha(ColorUtil.lerp(crater, ColorUtil.shade(crater, 0.3f), cool), 0.35f * a), 3, 20);
        RenderState.additive();
        Ground.disc(f, fx.ground, Textures.GLOW, fx.x(), fx.z(), 0.85 * (double)fx.size, 0.0, EnergyFissuresStyle.alpha(crater, (0.25f + 0.4f * pulse) * a * (1.0f - cool)), 3, 20);
        int offset = 0;
        for (int c = 0; c < web.count; ++c) {
            int n = web.n[c];
            int shown = Math.max(2, Math.round((float)n * spread));
            float taperBase = web.branch[c] ? 0.6f : 1.0f;
            for (int i = 0; i < shown; ++i) {
                Vfx.X[offset + i] = web.x[c][i];
                Vfx.Z[offset + i] = web.z[c][i];
                float s = (float)i / (float)(n - 1);
                int col = this.color.getColor(s);
                col = ColorUtil.lerp(ColorUtil.lerp(col, Neon.tint(col), pulse * 0.6f), ColorUtil.shade(col, 0.3f), cool);
                Vfx.W[offset + i] = (float)(0.1 * Math.sqrt(fx.size) * (double)taperBase * (double)(1.0f - 0.7f * s) * (double)(1.0f + 0.3f * pulse));
                Vfx.C[offset + i] = EnergyFissuresStyle.alpha(col, a);
            }
            Ground.toRender(f, fx.ground, offset, shown);
            Neon.addFlat(offset, shown);
            offset += shown;
        }
        Neon.flush(1.0f + pulse, 1.0f, 1.0f - 0.6f * cool);
        RenderState.decal(false);
    }

    private static final class Web {
        int count;
        float[][] x;
        float[][] z;
        int[] n;
        boolean[] branch;

        private Web() {
        }
    }
}

