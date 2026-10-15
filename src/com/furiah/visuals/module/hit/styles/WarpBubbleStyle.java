/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.WarpShell;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class WarpBubbleStyle
extends HitStyleBase {
    private static final float POP = 0.8f;
    public final SliderSetting wobble;
    public final SliderSetting refraction;
    private final Rng rng = new Rng();

    public WarpBubbleStyle(HitEffectModule module) {
        super(module, HitStyle.WARP_BUBBLE, 0.6f, new ColorSetting("warpbubble.color", "Color", "Tint and rim of the bubble.", -10690049));
        this.wobble = this.setting(new SliderSetting("warpbubble.wobble", "Wobble", "How much it squashes and stretches.", 0.0, 2.0, 1.0, 0.05).unit("x"));
        this.refraction = this.setting(new SliderSetting("warpbubble.refraction", "Refraction", "How strongly it bends what is behind it.", 0.0, 2.0, 1.0, 0.05).unit("x"));
    }

    private static double radius(HitFx fx) {
        return 0.62 * (double)fx.size * (fx.crit ? 1.2 : 1.0);
    }

    @Override
    public void start(HitFx fx) {
        double phi;
        int i;
        if (fx.lod) {
            return;
        }
        Basis b = fx.basis;
        this.rng.seed(fx.seed);
        double r = WarpBubbleStyle.radius(fx);
        float delay = fx.life * 0.8f;
        int n = fx.count(14.0f, true);
        for (i = 0; i < n; ++i) {
            phi = Math.PI * 2 * ((double)i + (double)this.rng.next() * 0.6) / (double)n;
            double ox = b.rx * Math.cos(phi) + b.ux * Math.sin(phi);
            double oy = b.ry * Math.cos(phi) + b.uy * Math.sin(phi);
            double oz = b.rz * Math.cos(phi) + b.uz * Math.sin(phi);
            double x = WarpBubbleStyle.centerX(fx) + ox * r;
            double y = WarpBubbleStyle.centerY(fx) + oy * r;
            double z = WarpBubbleStyle.centerZ(fx) + oz * r;
            float out = this.rng.range(1.2f, 2.4f);
            float away = this.rng.range(1.2f, 2.6f);
            fx.particles.spawn(6, x, y, z, (float)(ox * (double)out + b.fx * (double)away), (float)(oy * (double)out + b.fy * (double)away) + 0.8f, (float)(oz * (double)out + b.fz * (double)away), fx.seconds(this.rng.range(0.35f, 0.55f)), this.rng.range(0.07f, 0.11f) * fx.size).end(0.03f * fx.size).gravity(7.0f).drag(1.5f).color(this.color, this.rng.next()).alpha(fx.opacity).fade(0.01f, 0.5f).delay(delay).follow(fx.anchor, 0.5f).ground(fx.hit.groundY, 0, 0.3f);
        }
        for (i = 0; i < n / 2; ++i) {
            phi = (double)this.rng.next() * Math.PI * 2.0;
            double lift = (double)this.rng.signed() * 0.5;
            double ox = b.rx * Math.cos(phi) + b.ux * Math.sin(phi);
            double oy = b.ry * Math.cos(phi) + b.uy * Math.sin(phi) + lift;
            double oz = b.rz * Math.cos(phi) + b.uz * Math.sin(phi);
            fx.particles.spawn(5, WarpBubbleStyle.centerX(fx) + ox * r * 0.8, WarpBubbleStyle.centerY(fx) + oy * r * 0.8, WarpBubbleStyle.centerZ(fx) + oz * r * 0.8, (float)ox * 1.2f + (float)b.fx, (float)oy * 1.2f + 0.3f, (float)oz * 1.2f + (float)b.fz, fx.seconds(this.rng.range(0.25f, 0.4f)), this.rng.range(0.12f, 0.2f) * fx.size).end(0.02f).drag(3.0f).spin(this.rng.next() * 3.0f, this.rng.signed() * 4.0f).color(this.color, this.rng.next()).alpha(fx.opacity).delay(delay).follow(fx.anchor, 0.5f);
        }
    }

    private static double centerX(HitFx fx) {
        return fx.cx() + (fx.ix() - fx.cx()) * 0.25;
    }

    private static double centerY(HitFx fx) {
        double torso = fx.anchor.feetY() + (double)fx.hit.height * 0.6;
        return torso + (fx.iy() - torso) * 0.25;
    }

    private static double centerZ(HitFx fx) {
        return fx.cz() + (fx.iz() - fx.cz()) * 0.25;
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        float flash;
        float p = fx.progress();
        float a = fx.alpha();
        Basis b = fx.basis;
        double cx = WarpBubbleStyle.centerX(fx);
        double cy = WarpBubbleStyle.centerY(fx);
        double cz = WarpBubbleStyle.centerZ(fx);
        double r = WarpBubbleStyle.radius(fx);
        double t = fx.styleTime();
        if (p < 0.86f) {
            float inflate = Math.max(0.0f, Easing.outBack(Easing.clamp01(p / 0.28f), 2.6f));
            float w = this.wobble.getFloat();
            double jelly = 0.2 * (double)w * Math.sin(t * 34.0) * Math.exp(-t * 5.5) * (double)Easing.smoothstep(0.1f, 0.3f, p);
            double along = 1.0 + jelly;
            double across = 1.0 - jelly * 0.5;
            float popT = Easing.clamp01((p - 0.8f) / 0.06f);
            double swell = 1.0 + 0.12 * (double)popT;
            float shellA = a * (1.0f - popT);
            double dx = -b.fx;
            double dy = -b.fy;
            double dz = -b.fz;
            double dent = 0.32 * Math.exp(-t * 16.0) * (double)Easing.smoothstep(0.0f, 0.05f, p);
            WarpShell.draw(f, cx, cy, cz, r * (double)inflate * swell, b.fx, b.fy, b.fz, along, across, dx, dy, dz, dent, 7.0, false, this.refraction.getFloat(), this.color.getColor(0.5f), 1.1f, shellA, !fx.lod);
            if (inflate > 0.2f && shellA > 0.01f) {
                double vz;
                double vy;
                Camera cam = Vfx.camera();
                double vx = cam.posX - f.rx(cx);
                double vl = Math.sqrt(vx * vx + (vy = cam.posY - f.ry(cy)) * vy + (vz = cam.posZ - f.rz(cz)) * vz);
                if (vl > 1.0E-6) {
                    double k = r * (double)inflate * 0.62 / vl;
                    double hx = f.rx(cx) + vx * k - cam.rightX * r * 0.3 + cam.upX * r * 0.35;
                    double hy = f.ry(cy) + vy * k - cam.rightY * r * 0.3 + cam.upY * r * 0.35;
                    double hz = f.rz(cz) + vz * k - cam.rightZ * r * 0.3 + cam.upZ * r * 0.35;
                    Vfx.sprite(Textures.GLOW, hx, hy, hz, r * 0.35, 0.0f, WarpBubbleStyle.alpha(-1, 0.35f * shellA));
                    Vfx.sprite(Textures.SPARK, hx, hy, hz, r * 0.12, 0.0f, WarpBubbleStyle.alpha(-1, 0.6f * shellA));
                }
            }
        }
        if ((flash = Easing.smoothstep(0.78000003f, 0.82f, p) * (1.0f - Easing.smoothstep(0.82f, 1.0f, p))) > 0.003f) {
            Vfx.sprite(Textures.GLOW, f.rx(cx), f.ry(cy), f.rz(cz), r * 3.2, 0.0f, WarpBubbleStyle.alpha(this.color.getColor(0.5f), 0.45f * flash * a));
            Vfx.sprite(Textures.FLARE, f.rx(cx), f.ry(cy), f.rz(cz), r * 1.6, 0.4f, WarpBubbleStyle.core(this.color.getColor(0.5f), 0.6f * flash * a));
        }
    }
}

