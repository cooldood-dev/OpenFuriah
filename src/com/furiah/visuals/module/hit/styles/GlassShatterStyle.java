/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class GlassShatterStyle
extends HitStyleBase {
    private static final int RADIALS = 8;
    private static final int RINGS = 3;
    private static final float BREAK = 0.17f;
    public final SliderSetting shards;
    private final Rng rng = new Rng();
    private final double[] angle = new double[8];
    private final double[] reach = new double[8];
    private final double[][] ringR = new double[3][8];

    public GlassShatterStyle(HitEffectModule module) {
        super(module, HitStyle.GLASS_SHATTER, 0.7f, new ColorSetting("glass.color", "Color", "Cracks and shards (gradient: centre to edge).", -4721409));
        this.shards = this.setting(new SliderSetting("glass.shards", "Shards", "How many pieces the pane breaks into.", 8.0, 24.0, 13.0, 1.0));
    }

    private double paneSize(HitFx fx) {
        return 0.62 * (double)fx.size * (fx.crit ? 1.35 : 1.0);
    }

    private void web(HitFx fx) {
        this.rng.seed(fx.seed, 11);
        double size = this.paneSize(fx);
        for (int k = 0; k < 8; ++k) {
            this.angle[k] = Math.PI * 2 * ((double)k + (double)this.rng.signed() * 0.3) / 8.0;
            this.reach[k] = size * (double)this.rng.range(0.85f, 1.1f);
            for (int j = 0; j < 3; ++j) {
                this.ringR[j][k] = size * (0.26 + 0.3 * (double)j) * (double)this.rng.range(0.85f, 1.12f);
            }
        }
    }

    private double px(HitFx fx, double lx, double ly) {
        Basis b = fx.basis;
        return fx.ix() - b.fx * 0.08 + b.rx * lx + b.ux * ly;
    }

    private double py(HitFx fx, double lx, double ly) {
        Basis b = fx.basis;
        return fx.iy() - b.fy * 0.08 + b.ry * lx + b.uy * ly;
    }

    private double pz(HitFx fx, double lx, double ly) {
        Basis b = fx.basis;
        return fx.iz() - b.fz * 0.08 + b.rz * lx + b.uz * ly;
    }

    @Override
    public void start(HitFx fx) {
        this.web(fx);
        Basis b = fx.basis;
        int want = fx.count(this.shards.getFloat() * (fx.lod ? 0.5f : 1.0f), true);
        int cells = 24;
        this.rng.seed(fx.seed, 29);
        float delay = fx.life * 0.17f;
        for (int i = 0; i < Math.min(want, cells + 8); ++i) {
            int cell = (i * 7 + (int)(this.rng.next() * 3.0f)) % cells;
            int k = cell % 8;
            int j = cell / 8;
            int k2 = (k + 1) % 8;
            double r0 = j == 0 ? 0.02 : this.ringR[j - 1][k];
            double r1 = this.ringR[j][k];
            double r0b = j == 0 ? 0.02 : this.ringR[j - 1][k2];
            double r1b = this.ringR[j][k2];
            double a0 = this.angle[k];
            double a1 = this.angle[k2] + (k2 == 0 ? Math.PI * 2 : 0.0);
            double[] cx = new double[]{Math.cos(a0) * r0, Math.cos(a0) * r1, Math.cos(a1) * (i % 2 == 0 ? r1b : r0b)};
            double[] cy = new double[]{Math.sin(a0) * r0, Math.sin(a0) * r1, Math.sin(a1) * (i % 2 == 0 ? r1b : r0b)};
            if (i % 2 == 1) {
                cx[0] = Math.cos(a1) * r1b;
                cy[0] = Math.sin(a1) * r1b;
            }
            double mx = (cx[0] + cx[1] + cx[2]) / 3.0;
            double my = (cy[0] + cy[1] + cy[2]) / 3.0;
            double ml = Math.max(1.0E-4, Math.sqrt(mx * mx + my * my));
            float spread = this.rng.range(0.8f, 2.0f);
            float away = this.rng.range(1.8f, 3.6f);
            double vx = b.fx * (double)away + (b.rx * mx + b.ux * my) / ml * (double)spread;
            double vy = b.fy * (double)away + (b.ry * mx + b.uy * my) / ml * (double)spread + 0.6;
            double vz = b.fz * (double)away + (b.rz * mx + b.uz * my) / ml * (double)spread;
            fx.particles.spawn(11, this.px(fx, mx, my), this.py(fx, mx, my), this.pz(fx, mx, my), (float)vx, (float)vy, (float)vz, fx.life * 0.83f * this.rng.range(0.85f, 1.0f), 1.0f).end(0.75f).gravity(6.0f).drag(1.2f).axis(this.rng.signed(), this.rng.signed(), this.rng.signed()).spin(0.0f, this.rng.range(7.0f, 15.0f) * (float)(this.rng.next() < 0.5f ? -1 : 1)).shard((float)(cx[0] - mx), (float)(cy[0] - my), (float)(cx[1] - mx), (float)(cy[1] - my), (float)(cx[2] - mx), (float)(cy[2] - my), b.rx, b.ry, b.rz, b.ux, b.uy, b.uz).color(this.color, (float)(ml / this.paneSize(fx))).alpha(fx.opacity).fade(0.01f, 0.55f).delay(delay).follow(fx.anchor, 0.5f);
        }
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        float flash;
        float p = fx.progress();
        float a = fx.alpha();
        float snap = Easing.outQuint(Easing.clamp01(p / 0.06f));
        float crackA = a * (1.0f - Easing.smoothstep(0.16f, 0.2f, p));
        if (crackA > 0.003f) {
            this.web(fx);
            double cx = this.px(fx, 0.0, 0.0);
            double cy = this.py(fx, 0.0, 0.0);
            double cz = this.pz(fx, 0.0, 0.0);
            Vfx.sprite(Textures.GLOW, f.rx(cx), f.ry(cy), f.rz(cz), this.paneSize(fx) * 2.2 * (double)snap, 0.0f, GlassShatterStyle.alpha(this.color.getColor(0.3f), 0.14f * crackA));
            double w = 0.024 * (double)fx.size;
            int o = 0;
            for (int k = 0; k < 8; ++k) {
                double len = this.reach[k] * (double)snap;
                for (int s = 0; s <= 4; ++s) {
                    double r = len * (double)s / 4.0;
                    double jitter = s == 0 ? 0.0 : ((double)Rng.hash(fx.seed + k * 13, s) - 0.5) * 0.18;
                    this.point(fx, f, o + s, Math.cos(this.angle[k] + jitter) * r, Math.sin(this.angle[k] + jitter) * r, w * (1.0 - 0.5 * (double)s / 4.0), GlassShatterStyle.alpha(this.color.getColor((float)s / 4.0f), crackA));
                }
                Neon.add(o, 5, false);
                o += 5;
            }
            float ringSnap = Easing.smoothstep(0.02f, 0.07f, p);
            for (int j = 0; j < 3 && ringSnap > 0.0f; ++j) {
                for (int k = 0; k < 8; ++k) {
                    if (Rng.hash(fx.seed + j * 31, k) < 0.18f) continue;
                    int k2 = (k + 1) % 8;
                    double a0 = this.angle[k];
                    double a1 = this.angle[k2] + (k2 == 0 ? Math.PI * 2 : 0.0);
                    double r0 = this.ringR[j][k] * (double)snap;
                    double r1 = this.ringR[j][k2] * (double)snap;
                    double mid = (a0 + a1) / 2.0;
                    double rm = (r0 + r1) / 2.0 * 0.86;
                    int c = GlassShatterStyle.alpha(this.color.getColor((float)(j + 1) / 4.0f), crackA * ringSnap * 0.9f);
                    this.point(fx, f, o, Math.cos(a0) * r0, Math.sin(a0) * r0, w * 0.7, c);
                    this.point(fx, f, o + 1, Math.cos(mid) * rm, Math.sin(mid) * rm, w * 0.7, c);
                    this.point(fx, f, o + 2, Math.cos(a1) * r1, Math.sin(a1) * r1, w * 0.7, c);
                    Neon.add(o, 3, false);
                    o += 3;
                }
            }
            Neon.flush();
        }
        if ((flash = Easing.smoothstep(0.14f, 0.17f, p) * (1.0f - Easing.smoothstep(0.17f, 0.37f, p))) > 0.003f) {
            double cx = this.px(fx, 0.0, 0.0);
            double cy = this.py(fx, 0.0, 0.0);
            double cz = this.pz(fx, 0.0, 0.0);
            Vfx.sprite(Textures.GLOW, f.rx(cx), f.ry(cy), f.rz(cz), this.paneSize(fx) * 2.8, 0.0f, GlassShatterStyle.alpha(this.color.getColor(0.5f), 0.5f * flash * a));
            Vfx.sprite(Textures.FLARE, f.rx(cx), f.ry(cy), f.rz(cz), this.paneSize(fx) * 2.0, 0.3f, GlassShatterStyle.alpha(Neon.tint(this.color.getColor(0.5f)), flash * a));
        }
    }

    private void point(HitFx fx, FxFrame f, int i, double lx, double ly, double w, int c) {
        Vfx.X[i] = f.rx(this.px(fx, lx, ly));
        Vfx.Y[i] = f.ry(this.py(fx, lx, ly));
        Vfx.Z[i] = f.rz(this.pz(fx, lx, ly));
        Vfx.W[i] = (float)w;
        Vfx.C[i] = c;
    }
}

