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
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class GroundSigilEffect
extends AuraEffect {
    private static final int RUNES = 12;
    private static final int TICKS = 48;
    public final BooleanSetting runes = this.setting(new BooleanSetting("sigil.runes", "Runes", "Band of runes around the outer ring.", true));
    public final SliderSetting pulse = this.setting(new SliderSetting("sigil.pulse", "Pulse", "How much the brightness breathes.", 0.0, 1.0, 0.5, 0.05));

    public GroundSigilEffect(TargetAuraModule module) {
        super(module, EffectType.GROUND_SIGIL, "sigil", new ColorSetting("sigil.color", "Color", "Sigil color (gradient: center to edge).", ColorSetting.Mode.GRADIENT, -6591489, -12201729, 1.0));
    }

    @Override
    public void render(EffectContext c) {
        float sz = this.size(c);
        float a = this.intensity(c) * c.groundAlpha;
        if (a <= 0.003f) {
            return;
        }
        float spd = this.speed();
        float grow = Easing.outBack(Easing.clamp01(c.intro / 0.9f), 1.1f);
        double R = 1.05 * (double)sz * (double)grow;
        if (R <= 0.001) {
            return;
        }
        double x = c.x;
        double y = c.groundY + 0.015;
        double z = c.z;
        float breathe = 1.0f - this.pulse.getFloat() * 0.35f * (0.5f + 0.5f * (float)Math.sin(c.time * (Math.PI * 2) * 0.5));
        float b = a * breathe;
        double spinUp = (double)(1.0f - Easing.outCubic(c.intro)) * 2.5;
        double outer = c.time * 0.35 * (double)spd + spinUp;
        double inner = -c.time * 0.5 * (double)spd - spinUp;
        RenderState.decal(true);
        Vfx.flatSprite(Textures.GROUND_GLOW, x, y, z, R * 1.12, outer, GroundSigilEffect.alpha(this.color(c, 0.6f), 0.28f * b));
        Vfx.flatSprite(Textures.GLOW, x, y, z, R * 0.45, 0.0, GroundSigilEffect.alpha(this.color(c, 0.0f), 0.45f * b));
        this.ring(c, Textures.LINE_GLOW, x, y, z, R * 0.985, 0.12 * (double)sz, 0.35f * b, 1.0f, false);
        this.ring(c, Textures.LINE_GLOW, x, y, z, R * 0.72, 0.1 * (double)sz, 0.3f * b, 0.7f, false);
        this.ring(c, Textures.LINE_CORE, x, y, z, R, 0.022 * (double)sz, 0.9f * b, 1.0f, true);
        this.ring(c, Textures.LINE_CORE, x, y, z, R * 0.9, 0.013 * (double)sz, 0.7f * b, 0.95f, true);
        this.ring(c, Textures.LINE_CORE, x, y, z, R * 0.72, 0.016 * (double)sz, 0.85f * b, 0.7f, true);
        this.ring(c, Textures.LINE_CORE, x, y, z, R * 0.34, 0.013 * (double)sz, 0.8f * b, 0.35f, true);
        this.ring(c, Textures.LINE_CORE, x, y, z, R * 0.12, 0.01 * (double)sz, 0.7f * b, 0.1f, true);
        if (this.runes.get()) {
            double rr = R * 0.945;
            double half = R * 0.035;
            for (int k = 0; k < 12; ++k) {
                double ang = outer + (double)k * (Math.PI * 2) / 12.0;
                double cos = Math.cos(ang);
                double sin = Math.sin(ang);
                float u0 = (float)(k % 8) / 8.0f;
                float u1 = u0 + 0.125f;
                Vfx.flatQuad(Textures.RUNES, x + cos * rr, y, z + sin * rr, -sin * half, cos * half, -cos * half, -sin * half, u0, 0.0f, u1, 1.0f, GroundSigilEffect.alpha(this.color(c, 0.95f), 0.9f * b));
            }
        } else {
            for (int k = 0; k < 24; ++k) {
                double ang = outer + (double)k * (Math.PI * 2) / 24.0;
                double cos = Math.cos(ang);
                double sin = Math.sin(ang);
                Vfx.flatSprite(Textures.SPARK, x + cos * R * 0.945, y, z + sin * R * 0.945, R * 0.03, 0.0, GroundSigilEffect.core(this.color(c, 0.95f), 0.8f * b));
            }
        }
        int tickColor = GroundSigilEffect.core(this.color(c, 0.78f), 0.75f * b);
        for (int k = 0; k < 48; ++k) {
            double ang = inner + (double)k * (Math.PI * 2) / 48.0;
            double cos = Math.cos(ang);
            double sin = Math.sin(ang);
            double r1 = R * (k % 4 == 0 ? 0.74 : 0.77);
            double r2 = R * 0.85;
            Vfx.flatLine(Textures.LINE_CORE, x + cos * r1, z + sin * r1, x + cos * r2, z + sin * r2, y, 0.011 * (double)sz, tickColor, tickColor);
        }
        double sr = R * 0.72;
        float draw = Easing.clamp01((c.intro - 0.2f) / 0.7f);
        for (int pass = 0; pass < 2; ++pass) {
            int tex = pass == 0 ? Textures.LINE_GLOW : Textures.LINE_CORE;
            double width = pass == 0 ? 0.07 * (double)sz : 0.015 * (double)sz;
            for (int k = 0; k < 8; ++k) {
                float line = Easing.outCubic(Easing.clamp01(draw * 1.8f - (float)k * 0.1f));
                if (line <= 0.0f) continue;
                double a1 = inner + (double)k * (Math.PI * 2) / 8.0;
                double a2 = inner + (double)(k + 3) * (Math.PI * 2) / 8.0;
                double x1 = x + Math.cos(a1) * sr;
                double z1 = z + Math.sin(a1) * sr;
                double x2 = x + Math.cos(a2) * sr;
                double z2 = z + Math.sin(a2) * sr;
                x2 = x1 + (x2 - x1) * (double)line;
                z2 = z1 + (z2 - z1) * (double)line;
                int col = this.color(c, 0.5f);
                int lc = pass == 0 ? GroundSigilEffect.alpha(col, 0.3f * b) : GroundSigilEffect.core(col, 0.85f * b);
                Vfx.flatLine(tex, x1, z1, x2, z2, y, width, lc, lc);
            }
        }
        int hex = GroundSigilEffect.core(this.color(c, 0.3f), 0.75f * b);
        for (int k = 0; k < 6; ++k) {
            double a1 = outer * 1.5 + (double)k * (Math.PI * 2) / 6.0;
            double a2 = outer * 1.5 + (double)(k + 1) * (Math.PI * 2) / 6.0;
            double r = R * 0.34;
            Vfx.flatLine(Textures.LINE_CORE, x + Math.cos(a1) * r, z + Math.sin(a1) * r, x + Math.cos(a2) * r, z + Math.sin(a2) * r, y, 0.012 * (double)sz, hex, hex);
        }
        RenderState.decal(false);
    }

    private void ring(EffectContext c, int tex, double x, double y, double z, double radius, double width, float a, float radial, boolean crisp) {
        int col = this.color(c, radial);
        Vfx.flatRing(tex, x, y, z, radius, width, 128, crisp ? GroundSigilEffect.core(col, a) : GroundSigilEffect.alpha(col, a));
    }
}

