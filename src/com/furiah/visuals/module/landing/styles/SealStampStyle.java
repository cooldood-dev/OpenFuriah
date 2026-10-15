/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class SealStampStyle
extends LandingStyleBase {
    private static final int SEGMENTS = 96;
    private static final int TICKS = 36;
    public final SliderSetting spin = this.setting(new SliderSetting("seal.spin", "Spin", "How fast the seal turns.", 0.0, 2.0, 1.0, 0.05).unit("x"));

    public SealStampStyle(LandingImpactModule module) {
        super(module, LandingStyle.SEAL_STAMP, 1.2f, 2.6f, new ColorSetting("seal.color", "Color", "Seal glow (gradient: around the rings).", -14249));
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        float inner;
        float p = fx.progress();
        float a = fx.alpha();
        float slam = Easing.outCubic(Easing.clamp01(p / 0.1f));
        double scale = (1.4 - 0.4 * (double)slam) * (double)fx.size;
        float appear = Easing.smoothstep(0.0f, 0.05f, p);
        double rot = (double)fx.styleTime() * 0.9 * this.spin.get() + Math.toRadians(fx.land.yaw);
        double r = 1.15 * scale;
        double w = 0.075 * Math.sqrt(fx.size);
        RenderState.decal(true);
        float flash = Easing.smoothstep(0.06f, 0.1f, p) * (1.0f - Easing.smoothstep(0.1f, 0.35f, p));
        if (flash > 0.003f) {
            RenderState.translucent(false);
            Ground.disc(f, fx.ground, Textures.GLOW, fx.x(), fx.z(), r * 1.4, 0.0, SealStampStyle.alpha(this.color.getColor(0.5f), 0.35f * flash * a), 3, 24);
            RenderState.additive();
            Ground.disc(f, fx.ground, Textures.GLOW, fx.x(), fx.z(), r * 1.7, 0.0, SealStampStyle.alpha(this.color.getColor(0.5f), 0.45f * flash * a), 3, 24);
            double shock = r * (1.0 + 0.8 * (double)Easing.outCubic(Easing.clamp01((p - 0.1f) / 0.25f)));
            Ground.ring(f, fx.ground, Textures.WAVE, fx.x(), fx.z(), shock, 0.35 * (double)fx.size, 96, this.color, 0, 0.6f * flash * a, 0.0f);
        }
        if ((inner = a * appear * (1.0f - Easing.smoothstep(0.62f, 0.95f, p))) > 0.003f) {
            RenderState.translucent(false);
            Ground.disc(f, fx.ground, Textures.RADIAL_FILL, fx.x(), fx.z(), r * 0.84, rot, SealStampStyle.alpha(this.color.getColor(0.5f), 0.22f * inner), 3, 32);
            RenderState.additive();
        }
        int offset = 0;
        double[] radii = new double[]{r, r * 0.8, r * 0.52};
        float[] detachAt = new float[]{0.46f, 0.56f, 0.66f};
        for (int k = 0; k < 3; ++k) {
            float d = Easing.clamp01((p - detachAt[k]) / 0.3f);
            double rr = radii[k] * (1.0 + 0.9 * (double)Easing.outCubic(d));
            float ra = a * appear * (1.0f - d);
            if (ra <= 0.003f) continue;
            float tShift = (float)(rot / (Math.PI * 2)) * (float)(k % 2 == 0 ? 1 : -1);
            int count = Ground.ringPoints(f, fx.ground, offset, fx.x(), fx.z(), rr, w * (k == 0 ? 1.0 : 0.8), 96, this.color, 0, ra, tShift);
            Neon.addFlat(offset, count);
            offset += count;
        }
        if (inner > 0.003f) {
            int count;
            for (int i = 0; i < 36; ++i) {
                double ang = rot + Math.PI * 2 * (double)i / 36.0;
                double len = (i % 3 == 0 ? 0.15 : 0.08) * scale;
                double r0 = r * 0.84;
                double r1 = r0 + len;
                int c = SealStampStyle.alpha(this.color.getColor(SealStampStyle.loop((float)i / 36.0f)), inner);
                count = Ground.linePoints(f, fx.ground, offset, fx.x() + Math.cos(ang) * r0, fx.z() + Math.sin(ang) * r0, fx.x() + Math.cos(ang) * r1, fx.z() + Math.sin(ang) * r1, w * 0.6, c, c, 1);
                Neon.addFlat(offset, count);
                offset += count;
            }
            double sr = r * 0.52;
            for (int tri = 0; tri < 2; ++tri) {
                for (int k = 0; k < 3; ++k) {
                    double a0 = -rot * 0.6 + (double)tri * Math.PI / 3.0 + (double)k * (Math.PI * 2) / 3.0;
                    double a1 = a0 + 2.0943951023931953;
                    int c0 = SealStampStyle.alpha(this.color.getColor(SealStampStyle.loop((float)k / 3.0f + (float)tri * 0.5f)), inner);
                    int c1 = SealStampStyle.alpha(this.color.getColor(SealStampStyle.loop((float)(k + 1) / 3.0f + (float)tri * 0.5f)), inner);
                    count = Ground.linePoints(f, fx.ground, offset, fx.x() + Math.cos(a0) * sr, fx.z() + Math.sin(a0) * sr, fx.x() + Math.cos(a1) * sr, fx.z() + Math.sin(a1) * sr, w * 0.7, c0, c1, 6);
                    Neon.addFlat(offset, count);
                    offset += count;
                }
            }
            int count2 = Ground.ringPoints(f, fx.ground, offset, fx.x(), fx.z(), r * 0.2, w * 0.6, 40, this.color, 0, inner, 0.0f);
            Neon.addFlat(offset, count2);
        }
        Neon.flush();
        RenderState.decal(false);
        if (flash > 0.003f) {
            Vfx.sprite(Textures.FLARE, f.rx(fx.x()), f.ry(fx.y() + 0.25), f.rz(fx.z()), 1.4 * (double)fx.size, 0.2f, SealStampStyle.alpha(Neon.tint(this.color.getColor(0.5f)), flash * a));
        }
    }
}

