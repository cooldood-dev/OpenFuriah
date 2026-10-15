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

public final class SparkleBurstStyle
extends LandingStyleBase {
    public final SliderSetting sparkles = this.setting(new SliderSetting("sparkle.count", "Sparkles", "How many sparkles shoot out.", 4.0, 16.0, 8.0, 1.0));

    public SparkleBurstStyle(LandingImpactModule module) {
        super(module, LandingStyle.SPARKLE_BURST, 0.9f, 2.2f, new ColorSetting("sparkle.color", "Color", "Sparkles and flash (gradient: a mix per sparkle).", -7558));
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        float p = fx.progress();
        float a = fx.alpha();
        double cy = fx.y() + 0.2;
        float flash = 1.0f - Easing.smoothstep(0.0f, 0.35f, p);
        if (flash > 0.003f) {
            int c = this.color.getColor(0.5f);
            double x = f.rx(fx.x());
            double y = f.ry(cy);
            double z = f.rz(fx.z());
            RenderState.translucent(false);
            Vfx.sprite(Textures.SPARKLE, x, y, z, 0.9 * (double)fx.size * (double)(1.1f - 0.3f * flash), 0.0f, SparkleBurstStyle.alpha(c, 0.8f * flash * a));
            RenderState.additive();
            Vfx.sprite(Textures.GLOW, x, y, z, 1.4 * (double)fx.size, 0.0f, SparkleBurstStyle.alpha(c, 0.5f * flash * a));
            Vfx.sprite(Textures.STREAK, x, y, z, 1.6 * (double)fx.size * (double)(1.3f - 0.3f * flash), 0.09 * (double)fx.size, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, SparkleBurstStyle.alpha(Neon.tint(c), flash * a));
            Vfx.sprite(Textures.SPARKLE, x, y, z, 0.55 * (double)fx.size * (double)(1.1f - 0.3f * flash), 0.0f, SparkleBurstStyle.alpha(-1, flash * a));
        }
        int n = Math.max(1, Math.round(this.sparkles.getFloat() * fx.density));
        float travel = Easing.outCubic(Easing.clamp01(p / 0.75f));
        float fade = a * Easing.smoothstep(0.0f, 0.04f, p) * (1.0f - Easing.smoothstep(0.55f, 1.0f, p));
        if (fade <= 0.003f) {
            return;
        }
        double reach = 1.9 * Math.sqrt(fx.size);
        RenderState.decal(true);
        int offset = 0;
        for (int i = 0; i < n; ++i) {
            double ang = Math.PI * 2 * ((double)i + 0.4 * (double)fx.srand(i)) / (double)n;
            double d = reach * (0.75 + 0.35 * (double)fx.rand(i + 30)) * (double)travel;
            int c = this.color.getColor(fx.rand(i + 60));
            int count = Ground.linePoints(f, fx.ground, offset, fx.x() + Math.cos(ang) * d * 0.3, fx.z() + Math.sin(ang) * d * 0.3, fx.x() + Math.cos(ang) * d, fx.z() + Math.sin(ang) * d, 0.06 * Math.sqrt(fx.size), c & 0xFFFFFF, SparkleBurstStyle.alpha(c, 0.55f * fade), 4);
            Neon.addFlat(offset, count);
            offset += count;
        }
        Neon.flush();
        RenderState.decal(false);
        for (int pass = 0; pass < 3; ++pass) {
            if (pass == 0) {
                RenderState.translucent(false);
            } else if (pass == 1) {
                RenderState.additive();
            }
            for (int i = 0; i < n; ++i) {
                double ang = Math.PI * 2 * ((double)i + 0.4 * (double)fx.srand(i)) / (double)n;
                double d = reach * (0.75 + 0.35 * (double)fx.rand(i + 30)) * (double)travel;
                double x = fx.x() + Math.cos(ang) * d;
                double z = fx.z() + Math.sin(ang) * d;
                double y = Ground.y(fx.ground, x, z) + 0.2 + 0.14 * Math.sin(Math.PI * (double)travel);
                float twinkle = 0.65f + 0.35f * (float)Math.sin(fx.age * 26.0f + (float)i * 2.1f);
                int c = this.color.getColor(fx.rand(i + 60));
                float s = (float)(0.55 * Math.sqrt(fx.size) * (double)twinkle);
                float spin = (float)((double)fx.age * 1.5 + (double)i);
                if (pass == 0) {
                    Vfx.sprite(Textures.SPARKLE, f.rx(x), f.ry(y), f.rz(z), s, spin, SparkleBurstStyle.alpha(c, 0.9f * fade));
                    continue;
                }
                if (pass == 1) {
                    Vfx.sprite(Textures.GLOW, f.rx(x), f.ry(y), f.rz(z), s * 2.0f, 0.0f, SparkleBurstStyle.alpha(c, 0.35f * fade));
                    continue;
                }
                Vfx.sprite(Textures.SPARKLE, f.rx(x), f.ry(y), f.rz(z), s * 0.55f, spin, SparkleBurstStyle.alpha(Neon.tint(c), fade * twinkle));
            }
        }
    }
}

