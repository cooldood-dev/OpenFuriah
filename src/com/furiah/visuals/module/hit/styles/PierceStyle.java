/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.DepthPull;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class PierceStyle
extends HitStyleBase {
    private static final int POINTS = 16;
    private static final float STAB = 0.2f;
    public final SliderSetting reach;
    public final SliderSetting width;
    private final Rng rng = new Rng();

    public PierceStyle(HitEffectModule module) {
        super(module, HitStyle.PIERCE, 0.3f, new ColorSetting("pierce.color", "Color", "Lance glow (gradient: tip to tail).", -8090));
        this.reach = this.setting(new SliderSetting("pierce.reach", "Reach", "How far past the target the lance goes.", 0.5, 3.0, 1.5, 0.1).unit(" blocks"));
        this.width = this.setting(new SliderSetting("pierce.width", "Width", "How thick the lance is.", 0.5, 2.0, 1.0, 0.05).unit("x"));
    }

    private static double exitDistance(HitFx fx) {
        Basis b = fx.basis;
        double half = (double)fx.hit.width * 0.5 + 0.1;
        double minX = fx.anchor.feetX() - half;
        double maxX = fx.anchor.feetX() + half;
        double minY = fx.anchor.feetY() - 0.1;
        double maxY = fx.anchor.feetY() + (double)fx.hit.height + 0.1;
        double minZ = fx.anchor.feetZ() - half;
        double maxZ = fx.anchor.feetZ() + half;
        double far = 4.0;
        far = Math.min(far, PierceStyle.slab(fx.ix(), b.fx, minX, maxX));
        far = Math.min(far, PierceStyle.slab(fx.iy(), b.fy, minY, maxY));
        far = Math.min(far, PierceStyle.slab(fx.iz(), b.fz, minZ, maxZ));
        return Math.max(0.15, far);
    }

    private static double slab(double o, double d, double min, double max) {
        if (Math.abs(d) < 1.0E-9) {
            return Double.MAX_VALUE;
        }
        return Math.max((min - o) / d, (max - o) / d);
    }

    @Override
    public void start(HitFx fx) {
        if (fx.lod) {
            return;
        }
        Basis b = fx.basis;
        double exit = PierceStyle.exitDistance(fx);
        double total = exit + this.reach.get() * (double)fx.size;
        double ratio = Math.min(0.99, exit / total);
        float q = (float)(1.0 - Math.cbrt(1.0 - ratio));
        float delay = fx.life * 0.2f * q;
        this.rng.seed(fx.seed);
        double ex = fx.ix() + b.fx * exit;
        double ey = fx.iy() + b.fy * exit;
        double ez = fx.iz() + b.fz * exit;
        int n = fx.count(9.0f, true);
        for (int i = 0; i < n; ++i) {
            float speed = this.rng.range(0.8f, 2.2f);
            fx.particles.spawn(3, ex, ey, ez, (float)(b.fx * (double)speed + (double)this.rng.signed() * 0.9), (float)(b.fy * (double)speed + (double)this.rng.signed() * 0.9) + 0.3f, (float)(b.fz * (double)speed + (double)this.rng.signed() * 0.9), fx.seconds(this.rng.range(0.25f, 0.4f)), this.rng.range(0.04f, 0.07f) * fx.size).end(0.01f).drag(3.5f).color(this.color, this.rng.next()).alpha(fx.opacity).delay(delay).follow(fx.anchor, 0.5f);
        }
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        float entry;
        float p = fx.progress();
        float a = fx.alpha() * (1.0f - Easing.smoothstep(0.4f, 1.0f, p));
        if (a <= 0.003f) {
            return;
        }
        Basis b = fx.basis;
        double exit = PierceStyle.exitDistance(fx);
        double total = exit + this.reach.get() * (double)fx.size;
        float stab = Easing.outCubic(Easing.clamp01(p / 0.2f));
        double tipD = total * (double)stab;
        double tailD = -0.3 * (double)fx.size + tipD * 0.25 * (double)Easing.smoothstep(0.3f, 1.0f, p);
        float thin = 1.0f - 0.8f * Easing.smoothstep(0.25f, 1.0f, p);
        double w = 0.075 * (double)fx.size * (double)this.width.getFloat() * (fx.crit ? 1.4 : 1.0) * (double)thin;
        double ix = fx.ix();
        double iy = fx.iy();
        double iz = fx.iz();
        double limit = DepthPull.distance(f, ix, iy, iz) - 0.12;
        if (tipD > tailD + 0.02) {
            for (int i = 0; i < 16; ++i) {
                float s = (float)i / 15.0f;
                double d = tailD + (tipD - tailD) * (double)s;
                Vfx.X[i] = f.rx(ix + b.fx * d);
                Vfx.Y[i] = f.ry(iy + b.fy * d);
                Vfx.Z[i] = f.rz(iz + b.fz * d);
                float profile = (float)(Math.pow(s, 0.45) * Math.pow(1.0f - s, 0.35) * 1.9);
                Vfx.W[i] = (float)(w * 1.6 * (double)profile);
                Vfx.C[i] = PierceStyle.alpha(this.color.getColor(1.0f - s), a);
            }
            DepthPull.apply(0, 16, limit);
            Neon.add(0, 16, false);
            Neon.flush();
        }
        if ((entry = 1.0f - Easing.smoothstep(0.0f, 0.3f, p)) > 0.003f) {
            double x = f.rx(ix - b.fx * 0.1);
            double y = f.ry(iy - b.fy * 0.1);
            double z = f.rz(iz - b.fz * 0.1);
            int c = this.color.getColor(1.0f);
            RenderState.translucent(false);
            Vfx.sprite(Textures.FLARE, x, y, z, 0.7 * (double)fx.size, 0.8f, PierceStyle.alpha(c, 0.75f * entry * a));
            RenderState.additive();
            Vfx.sprite(Textures.GLOW, x, y, z, 0.7 * (double)fx.size, 0.0f, PierceStyle.alpha(c, 0.45f * entry * a));
            Vfx.sprite(Textures.FLARE, x, y, z, 0.45 * (double)fx.size, 0.8f, PierceStyle.alpha(Neon.tint(c), entry * a));
        }
        if (tipD >= exit) {
            float since = Easing.clamp01((float)((tipD - exit) / Math.max(0.01, total - exit)));
            float flare = (1.0f - Easing.smoothstep(0.2f, 1.0f, p)) * Easing.smoothstep(0.0f, 0.15f, since + 0.1f);
            double ex = f.rx(ix + b.fx * exit);
            double ey = f.ry(iy + b.fy * exit);
            double ez = f.rz(iz + b.fz * exit);
            double k = DepthPull.factor(ex, ey, ez, limit);
            Camera cam = Vfx.camera();
            ex = cam.posX + (ex - cam.posX) * k;
            ey = cam.posY + (ey - cam.posY) * k;
            ez = cam.posZ + (ez - cam.posZ) * k;
            int c = this.color.getColor(0.4f);
            Vfx.sprite(Textures.GLOW, ex, ey, ez, 0.9 * (double)fx.size * k, 0.0f, PierceStyle.alpha(c, 0.5f * flare * a));
            Vfx.sprite(Textures.FLARE, ex, ey, ez, 0.8 * (double)fx.size * k, 0.3f, PierceStyle.alpha(Neon.tint(c), flare * a));
        }
    }
}

