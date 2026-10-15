/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class ShockwaveConeStyle
extends HitStyleBase {
    private static final int SEGMENTS = 56;
    private static final int MAX_RINGS = 3;
    public final SliderSetting rings;
    public final SliderSetting thickness;
    private final double[] ringX = new double[3];
    private final double[] ringY = new double[3];
    private final double[] ringZ = new double[3];
    private final double[] ringR = new double[3];
    private final float[] ringA = new float[3];

    public ShockwaveConeStyle(HitEffectModule module) {
        super(module, HitStyle.SHOCKWAVE_CONE, 0.35f, new ColorSetting("shockwave.color", "Color", "Ring color (gradient: around each ring).", -10307329));
        this.rings = this.setting(new SliderSetting("shockwave.rings", "Rings", "How many rings burst out.", 2.0, 3.0, 3.0, 1.0));
        this.thickness = this.setting(new SliderSetting("shockwave.thickness", "Thickness", "Width of the rings.", 0.5, 2.0, 1.0, 0.05).unit("x"));
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        int k;
        float p = fx.progress();
        float a = fx.alpha();
        Basis b = fx.basis;
        double ix = fx.ix();
        double iy = fx.iy();
        double iz = fx.iz();
        float size = fx.size;
        float flash = 1.0f - Easing.smoothstep(0.0f, 0.3f, p);
        if (flash > 0.003f) {
            int c = this.color.getColor(0.0f);
            double x = f.rx(ix - b.fx * 0.08);
            double y = f.ry(iy - b.fy * 0.08);
            double z = f.rz(iz - b.fz * 0.08);
            RenderState.translucent(false);
            Vfx.sprite(Textures.FLARE, x, y, z, 0.9 * (double)size * (double)(0.7f + 0.3f * flash), 0.2f, ShockwaveConeStyle.alpha(c, 0.75f * flash * a));
            RenderState.additive();
            Vfx.sprite(Textures.GLOW, x, y, z, 1.0 * (double)size, 0.0f, ShockwaveConeStyle.alpha(c, 0.5f * flash * a));
            Vfx.sprite(Textures.FLARE, x, y, z, 0.6 * (double)size * (double)(0.7f + 0.3f * flash), 0.2f, ShockwaveConeStyle.alpha(Neon.tint(c), flash * a));
        }
        int n = this.rings.getInt();
        float width = this.thickness.getFloat() * (fx.crit ? 1.7f : 1.0f);
        for (k = 0; k < n; ++k) {
            float q = (p - (float)k * 0.13f) / 0.62f;
            if (q <= 0.0f || q >= 1.0f) {
                this.ringA[k] = 0.0f;
                continue;
            }
            double d = 1.75 * (double)size * (double)Easing.outCubic(q) - 0.15 * (double)size;
            this.ringX[k] = ix + b.fx * d;
            this.ringY[k] = iy + b.fy * d;
            this.ringZ[k] = iz + b.fz * d;
            this.ringR[k] = (0.16 + 0.78 * (double)Easing.outQuad(q)) * (double)size * (fx.crit ? 1.15 : 1.0);
            this.ringA[k] = (float)Math.pow(1.0f - q, 1.3) * Easing.smoothstep(0.0f, 0.08f, q) * a;
            int o = k * 56;
            for (int i = 0; i < 56; ++i) {
                double phi = Math.PI * 2 * (double)i / 56.0;
                double cos = Math.cos(phi) * this.ringR[k];
                double sin = Math.sin(phi) * this.ringR[k];
                Vfx.X[o + i] = f.rx(this.ringX[k] + b.rx * cos + b.ux * sin);
                Vfx.Y[o + i] = f.ry(this.ringY[k] + b.ry * cos + b.uy * sin);
                Vfx.Z[o + i] = f.rz(this.ringZ[k] + b.rz * cos + b.uz * sin);
                Vfx.W[o + i] = (float)(0.07 * (double)size * (double)width * (double)(1.0f - 0.3f * q));
                Vfx.C[o + i] = ShockwaveConeStyle.alpha(this.color.getColor(ShockwaveConeStyle.loop((float)i / 56.0f + (float)k * 0.17f)), this.ringA[k]);
            }
            Neon.add(o, 56, true);
        }
        Neon.flush();
        if (fx.crit) {
            RenderState.translucent(false);
            k = 0;
            while (k + 1 < n) {
                if (!(this.ringA[k] <= 0.0f) && !(this.ringA[k + 1] <= 0.0f)) {
                    for (int i = 0; i < 56; ++i) {
                        double p0 = Math.PI * 2 * (double)i / 56.0;
                        double p1 = Math.PI * 2 * (double)(i + 1) / 56.0;
                        int c0 = ShockwaveConeStyle.alpha(this.color.getColor(ShockwaveConeStyle.loop((float)i / 56.0f)), 0.12f * this.ringA[k]);
                        int c1 = ShockwaveConeStyle.alpha(this.color.getColor(ShockwaveConeStyle.loop((float)i / 56.0f)), 0.12f * this.ringA[k + 1]);
                        Vfx.quad(f.rx(this.ringX[k] + (b.rx * Math.cos(p0) + b.ux * Math.sin(p0)) * this.ringR[k]), f.ry(this.ringY[k] + (b.ry * Math.cos(p0) + b.uy * Math.sin(p0)) * this.ringR[k]), f.rz(this.ringZ[k] + (b.rz * Math.cos(p0) + b.uz * Math.sin(p0)) * this.ringR[k]), f.rx(this.ringX[k] + (b.rx * Math.cos(p1) + b.ux * Math.sin(p1)) * this.ringR[k]), f.ry(this.ringY[k] + (b.ry * Math.cos(p1) + b.uy * Math.sin(p1)) * this.ringR[k]), f.rz(this.ringZ[k] + (b.rz * Math.cos(p1) + b.uz * Math.sin(p1)) * this.ringR[k]), f.rx(this.ringX[k + 1] + (b.rx * Math.cos(p1) + b.ux * Math.sin(p1)) * this.ringR[k + 1]), f.ry(this.ringY[k + 1] + (b.ry * Math.cos(p1) + b.uy * Math.sin(p1)) * this.ringR[k + 1]), f.rz(this.ringZ[k + 1] + (b.rz * Math.cos(p1) + b.uz * Math.sin(p1)) * this.ringR[k + 1]), f.rx(this.ringX[k + 1] + (b.rx * Math.cos(p0) + b.ux * Math.sin(p0)) * this.ringR[k + 1]), f.ry(this.ringY[k + 1] + (b.ry * Math.cos(p0) + b.uy * Math.sin(p0)) * this.ringR[k + 1]), f.rz(this.ringZ[k + 1] + (b.rz * Math.cos(p0) + b.uz * Math.sin(p0)) * this.ringR[k + 1]), c0, c0, c1, c1);
                    }
                }
                ++k;
            }
        }
    }
}

