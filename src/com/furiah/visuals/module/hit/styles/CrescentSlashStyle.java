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
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class CrescentSlashStyle
extends HitStyleBase {
    private static final int POINTS = 40;
    private static final double SPAN = Math.toRadians(118.0);
    private static final float DRAW = 0.2f;
    public final SliderSetting width;
    public final BooleanSetting sparks;
    private final Rng rng = new Rng();
    private final Basis plane = new Basis();
    private final double[] point = new double[3];
    private int slashOffset;

    public CrescentSlashStyle(HitEffectModule module) {
        super(module, HitStyle.CRESCENT_SLASH, 0.35f, new ColorSetting("slash.color", "Color", "Blade glow (gradient: leading edge to tail).", -45715));
        this.width = this.setting(new SliderSetting("slash.width", "Blade Width", "How thick the crescent is.", 0.5, 2.0, 1.0, 0.05).unit("x"));
        this.sparks = this.setting(new BooleanSetting("slash.sparks", "Sparks", "Sparks flying off the arc.", true));
    }

    private void frame(HitFx fx, int k) {
        Basis b = fx.basis;
        double ux = fx.hit.swipeX;
        double uy = fx.hit.swipeY;
        double uz = fx.hit.swipeZ;
        if (k == 1) {
            double c = Math.cos(1.22);
            double s = Math.sin(1.22);
            double vx = b.fy * uz - b.fz * uy;
            double vy = b.fz * ux - b.fx * uz;
            double vz = b.fx * uy - b.fy * ux;
            ux = ux * c + vx * s;
            uy = uy * c + vy * s;
            uz = uz * c + vz * s;
        }
        this.plane.rx = ux;
        this.plane.ry = uy;
        this.plane.rz = uz;
        this.plane.ux = uy * b.fz - uz * b.fy;
        this.plane.uy = uz * b.fx - ux * b.fz;
        this.plane.uz = ux * b.fy - uy * b.fx;
        double vl = Math.sqrt(this.plane.ux * this.plane.ux + this.plane.uy * this.plane.uy + this.plane.uz * this.plane.uz);
        if (vl > 1.0E-9) {
            this.plane.ux /= vl;
            this.plane.uy /= vl;
            this.plane.uz /= vl;
        }
    }

    private double radius(HitFx fx) {
        return 0.95 * (double)fx.size * (fx.crit ? 1.15 : 1.0);
    }

    @Override
    public void start(HitFx fx) {
        if (!this.sparks.get() || fx.lod) {
            return;
        }
        this.rng.seed(fx.seed);
        int slashes = fx.crit ? 2 : 1;
        for (int k = 0; k < slashes; ++k) {
            this.frame(fx, k);
            double r = this.radius(fx);
            int n = fx.count(6.0f, false);
            for (int i = 0; i < n; ++i) {
                float s = this.rng.range(0.15f, 0.9f);
                double theta = -SPAN / 2.0 + SPAN * (double)s;
                double[] pt = this.arcPoint(fx, r, theta);
                double tx = -this.plane.ux * Math.sin(theta) + this.plane.rx * Math.cos(theta);
                double ty = -this.plane.uy * Math.sin(theta) + this.plane.ry * Math.cos(theta);
                double tz = -this.plane.uz * Math.sin(theta) + this.plane.rz * Math.cos(theta);
                float speed = this.rng.range(2.5f, 5.0f);
                Basis b = fx.basis;
                fx.particles.spawn(2, pt[0], pt[1], pt[2], (float)(tx * (double)speed + b.fx * 1.5), (float)(ty * (double)speed + b.fy * 1.5) + 0.5f, (float)(tz * (double)speed + b.fz * 1.5), fx.seconds(this.rng.range(0.22f, 0.35f)), 0.018f * fx.size).gravity(7.0f).drag(2.0f).color(this.color, 1.0f - s).hot(0.6f).alpha(fx.opacity).delay(fx.life * 0.2f * s + (float)k * fx.life * 0.12f).follow(fx.anchor, 0.5f);
            }
        }
    }

    private double[] arcPoint(HitFx fx, double r, double theta) {
        Basis b = fx.basis;
        double cx = fx.ix() - b.fx * 0.14 - this.plane.ux * r * 0.82;
        double cy = fx.iy() - b.fy * 0.14 - this.plane.uy * r * 0.82;
        double cz = fx.iz() - b.fz * 0.14 - this.plane.uz * r * 0.82;
        double c = Math.cos(theta);
        double s = Math.sin(theta);
        this.point[0] = cx + (this.plane.ux * c + this.plane.rx * s) * r;
        this.point[1] = cy + (this.plane.uy * c + this.plane.ry * s) * r;
        this.point[2] = cz + (this.plane.uz * c + this.plane.rz * s) * r;
        return this.point;
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        int slashes = fx.crit ? 2 : 1;
        this.slashOffset = 0;
        for (int k = 0; k < slashes; ++k) {
            float p = Easing.clamp01((fx.progress() - (float)k * 0.12f) / (1.0f - (float)k * 0.12f));
            if (p <= 0.0f) continue;
            this.frame(fx, k);
            this.drawSlash(fx, f, p, this.radius(fx) * (k == 1 ? 0.85 : 1.0));
        }
        Neon.flush();
    }

    private void drawSlash(HitFx fx, FxFrame f, float p, double r) {
        float head = Easing.outCubic(Easing.clamp01(p / 0.2f));
        float thin = 1.0f - 0.85f * Easing.smoothstep(0.25f, 1.0f, p);
        float a = fx.alpha() * (1.0f - Easing.smoothstep(0.45f, 1.0f, p));
        if (a <= 0.003f || head <= 0.01f) {
            return;
        }
        double w = 0.2 * (double)fx.size * (double)this.width.getFloat() * (fx.crit ? 1.2 : 1.0) * (double)thin;
        int n = Math.max(2, Math.round(40.0f * head));
        int o = this.slashOffset;
        for (int i = 0; i < n; ++i) {
            float s = head * (float)i / (float)(n - 1);
            double[] pt = this.arcPoint(fx, r, -SPAN / 2.0 + SPAN * (double)s);
            Vfx.X[o + i] = f.rx(pt[0]);
            Vfx.Y[o + i] = f.ry(pt[1]);
            Vfx.Z[o + i] = f.rz(pt[2]);
            float taper = (float)Math.pow(Math.sin(Math.PI * (double)s), 0.9);
            float hot = 1.0f + 0.6f * (float)Math.exp((double)(-(head - s) * (head - s)) / 0.012) * (1.0f - Easing.smoothstep(0.0f, 0.35f, p));
            Vfx.W[o + i] = (float)(w * (double)taper);
            Vfx.C[o + i] = CrescentSlashStyle.alpha(this.color.getColor(1.0f - s), Math.min(1.0f, a * hot) * (0.3f + 0.7f * taper));
        }
        Neon.add(o, n, false);
        this.slashOffset += n;
    }
}

