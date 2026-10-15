/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.targetaura.effects;

import com.furiah.visuals.module.targetaura.AuraEffect;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class SoulOrbsEffect
extends AuraEffect {
    private static final int SAMPLES = 24;
    public final SliderSetting orbs = this.setting(new SliderSetting("orbs.count", "Orbs", "Number of orbs.", 3.0, 6.0, 4.0, 1.0));
    public final SliderSetting trailLength = this.setting(new SliderSetting("orbs.trail", "Trail Length", "Length of the trails, in seconds of travel.", 0.0, 0.8, 0.35, 0.05).unit("s"));

    public SoulOrbsEffect(TargetAuraModule module) {
        super(module, EffectType.SOUL_ORBS, "orbs", new ColorSetting("orbs.color", "Color", "Orb color (gradient: spread across the orbs).", -6005505));
    }

    private static void orb(EffectContext c, int i, int n, double tau, double radiusScale, float spd, float sz, int idx) {
        double phase = (double)i * (Math.PI * 2) / (double)n;
        double angle = tau * (Math.PI * 2) * 0.42 * (double)spd + phase;
        double r = (0.72 + 0.05 * Math.sin(1.7 * tau + (double)i * 1.3)) * radiusScale;
        Vfx.X[idx] = c.x + Math.cos(angle) * r;
        Vfx.Y[idx] = c.y + (double)c.height * 0.6 + 0.14 * (double)sz * Math.sin(tau * (Math.PI * 2) * 0.5 * (double)spd + phase * 1.5);
        Vfx.Z[idx] = c.z + Math.sin(angle) * r;
    }

    @Override
    public void render(EffectContext c) {
        int i;
        float sz = this.size(c);
        float inten = this.intensity(c);
        float spd = this.speed();
        int n = this.orbs.getInt();
        double radiusScale = sz * Math.max(0.0f, Easing.outBack(Easing.clamp01(c.intro / 0.8f), 1.2f));
        double tail = Math.min(this.trailLength.get(), c.time);
        int samples = tail > 0.01 ? 24 : 1;
        for (i = 0; i < n; ++i) {
            for (int k = 0; k < samples; ++k) {
                SoulOrbsEffect.orb(c, i, n, c.time - tail * (double)k / (double)Math.max(1, samples - 1), radiusScale, spd, sz, i * 24 + k);
            }
        }
        if (samples > 1) {
            for (i = 0; i < n; ++i) {
                int col = this.color(c, n > 1 ? (float)i / (float)(n - 1) : 0.0f);
                for (int k = 0; k < samples; ++k) {
                    float remain = 1.0f - (float)k / (float)(samples - 1);
                    Vfx.W[i * 24 + k] = 0.15f * sz * (float)Math.pow(remain, 0.8);
                    Vfx.C[i * 24 + k] = SoulOrbsEffect.alpha(col, 0.5f * inten * (float)Math.pow(remain, 1.6));
                }
                Vfx.ribbon(Textures.LINE_GLOW, i * 24, samples, false);
            }
        }
        for (int pass = 0; pass < 3; ++pass) {
            for (int i2 = 0; i2 < n; ++i2) {
                int idx = i2 * 24;
                int col = this.color(c, n > 1 ? (float)i2 / (float)(n - 1) : 0.0f);
                float pulse = 0.85f + 0.15f * (float)Math.sin(c.time * 4.0 + (double)i2 * 1.7);
                if (pass == 0) {
                    Vfx.sprite(Textures.GLOW, Vfx.X[idx], Vfx.Y[idx], Vfx.Z[idx], 0.95f * sz * pulse, 0.0f, SoulOrbsEffect.alpha(col, 0.5f * inten));
                    continue;
                }
                if (pass == 1) {
                    Vfx.sprite(Textures.GLOW, Vfx.X[idx], Vfx.Y[idx], Vfx.Z[idx], 0.38f * sz, 0.0f, SoulOrbsEffect.core(col, 0.55f * inten));
                    continue;
                }
                Vfx.sprite(Textures.SPARK, Vfx.X[idx], Vfx.Y[idx], Vfx.Z[idx], 0.26f * sz, 0.0f, SoulOrbsEffect.core(col, inten));
            }
        }
    }
}

