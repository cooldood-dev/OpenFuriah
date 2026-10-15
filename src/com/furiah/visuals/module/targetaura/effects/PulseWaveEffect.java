/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.targetaura.effects;

import com.furiah.visuals.module.targetaura.AuraEffect;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class PulseWaveEffect
extends AuraEffect {
    public final SliderSetting interval = this.setting(new SliderSetting("pulse.interval", "Interval", "Time between waves.", 0.3, 3.0, 1.0, 0.05).unit("s"));
    public final SliderSetting thickness = this.setting(new SliderSetting("pulse.thickness", "Thickness", "Width of each wave.", 0.5, 2.0, 1.0, 0.05).unit("x"));

    public PulseWaveEffect(TargetAuraModule module) {
        super(module, EffectType.PULSE_WAVE, "pulse", new ColorSetting("pulse.color", "Color", "Wave color (gradient: young to old wave).", -13176371));
    }

    @Override
    public void render(EffectContext c) {
        double radius;
        float p;
        int newest;
        double age;
        int k;
        float sz = this.size(c);
        float a = this.intensity(c) * c.groundAlpha;
        if (a <= 0.003f) {
            return;
        }
        float spd = this.speed();
        float thick = this.thickness.getFloat();
        double every = this.interval.get();
        double duration = 1.35 / (double)spd;
        double maxRadius = 2.3 * (double)sz;
        double x = c.x;
        double y = c.groundY + 0.015;
        double z = c.z;
        RenderState.decal(true);
        for (k = newest = (int)Math.floor(c.time / every); k >= 0 && !((age = c.time - (double)k * every) >= duration); --k) {
            p = (float)(age / duration);
            radius = Math.max(0.05, maxRadius * (double)Easing.outCubic(p));
            double width = (0.14 + 0.45 * (double)p) * (double)thick * (double)sz;
            float fade = (float)Math.pow(1.0f - p, 1.3);
            int col = this.color(c, p);
            Vfx.flatBand(Textures.WAVE, x, y, z, Math.max(0.0, radius - width), radius, 0.0, Math.PI * 2, 128, PulseWaveEffect.alpha(col, 0.85f * fade * a));
        }
        for (k = newest; k >= 0 && !((age = c.time - (double)k * every) >= duration); --k) {
            p = (float)(age / duration);
            radius = Math.max(0.05, maxRadius * (double)Easing.outCubic(p));
            float fade = (float)Math.pow(1.0f - p, 1.3);
            Vfx.flatRing(Textures.LINE_CORE, x, y, z, radius, 0.032 * (double)sz * (double)thick, 128, PulseWaveEffect.core(this.color(c, p), 0.85f * fade * a));
        }
        float flash = (float)Math.exp(-(c.time - (double)newest * every) * 5.0);
        Vfx.flatSprite(Textures.GLOW, x, y, z, 0.6 * (double)sz * (1.0 + 0.35 * (double)flash), 0.0, PulseWaveEffect.alpha(this.color(c, 0.0f), (0.25f + 0.5f * flash) * a));
        Vfx.flatRing(Textures.LINE_GLOW, x, y, z, 0.42 * (double)sz, 0.16 * (double)sz, 96, PulseWaveEffect.alpha(this.color(c, 0.0f), (0.2f + 0.3f * flash) * a));
        Vfx.flatRing(Textures.LINE_CORE, x, y, z, 0.42 * (double)sz, 0.025 * (double)sz, 96, PulseWaveEffect.core(this.color(c, 0.0f), (0.35f + 0.45f * flash) * a));
        RenderState.decal(false);
    }
}

