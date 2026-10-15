/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.targetaura.effects;

import com.furiah.visuals.module.targetaura.AuraEffect;
import com.furiah.visuals.module.targetaura.AuraState;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Random;

public final class AscensionEffect
extends AuraEffect {
    private static final int SEGMENTS = 48;
    private static final int LEVELS = 6;
    public final SliderSetting height = this.setting(new SliderSetting("ascension.height", "Height", "Height of the light column.", 0.5, 2.0, 1.0, 0.05).unit("x"));
    public final SliderSetting embers = this.setting(new SliderSetting("ascension.embers", "Embers", "Embers per second.", 0.0, 60.0, 24.0, 1.0).unit("/s"));

    public AscensionEffect(TargetAuraModule module) {
        super(module, EffectType.ASCENSION, "ascension", new ColorSetting("ascension.color", "Color", "Light color (gradient: bottom to top).", -11413));
    }

    @Override
    public void render(EffectContext c) {
        float a;
        float sz = this.size(c);
        float inten = this.intensity(c);
        float spd = this.speed();
        float grow = Easing.outCubic(Easing.clamp01(c.intro / 0.8f));
        double radius = ((double)c.width * 0.5 + 0.28) * (double)sz;
        double columnHeight = (double)c.height * 1.35 * this.height.get() * (double)sz * (double)grow;
        double base = c.groundY + 0.01;
        float ga = c.groundAlpha;
        if (columnHeight > 0.01) {
            this.shell(c, radius, columnHeight * 0.999, base, inten * ga, c.time * 0.45 * (double)spd, 0.0f, 1.0f);
            this.shell(c, radius * 0.72, columnHeight * 0.8, base, inten * ga * 0.5f, c.time * 0.65 * (double)spd, 0.37f, 0.8f);
        }
        if ((a = inten * ga) > 0.003f) {
            RenderState.decal(true);
            Vfx.flatSprite(Textures.GROUND_GLOW, c.x, base + 0.005, c.z, radius * 1.6 * (0.5 + 0.5 * (double)grow), 0.0, AscensionEffect.alpha(this.color(c, 0.0f), 0.5f * a));
            Vfx.flatRing(Textures.LINE_GLOW, c.x, base + 0.005, c.z, radius, 0.3 * (double)sz, 96, AscensionEffect.alpha(this.color(c, 0.0f), 0.55f * a));
            Vfx.flatRing(Textures.LINE_CORE, c.x, base + 0.005, c.z, radius, 0.03 * (double)sz, 96, AscensionEffect.core(this.color(c, 0.0f), 0.9f * a));
            RenderState.decal(false);
        }
        this.emitEmbers(c, sz, radius, spd);
    }

    private void shell(EffectContext c, double radius, double h, double base, float alpha, double scroll, float uOffset, float streakScale) {
        if (alpha <= 0.003f) {
            return;
        }
        Camera cam = c.cam;
        for (int s = 0; s < 48; ++s) {
            double a0 = Math.PI * 2 * (double)s / 48.0;
            double a1 = Math.PI * 2 * (double)(s + 1) / 48.0;
            double c0 = Math.cos(a0);
            double s0 = Math.sin(a0);
            double c1 = Math.cos(a1);
            double s1 = Math.sin(a1);
            double x0 = c.x + c0 * radius;
            double z0 = c.z + s0 * radius;
            double x1 = c.x + c1 * radius;
            double z1 = c.z + s1 * radius;
            float edge0 = AscensionEffect.edge(cam, x0, z0, c0, s0);
            float edge1 = AscensionEffect.edge(cam, x1, z1, c1, s1);
            float u0 = (float)s / 48.0f * 3.0f + uOffset;
            float u1 = (float)(s + 1) / 48.0f * 3.0f + uOffset;
            for (int l = 0; l < 6; ++l) {
                float f0 = (float)l / 6.0f;
                float f1 = (float)(l + 1) / 6.0f;
                double y0 = base + h * (double)f0;
                double y1 = base + h * (double)f1;
                float fade0 = (float)Math.pow(1.0f - f0, 1.7);
                float fade1 = (float)Math.pow(1.0f - f1, 1.7);
                int col0 = this.color(c, f0);
                int col1 = this.color(c, f1);
                float v0 = (float)((double)f0 * 1.2 * (double)streakScale - scroll);
                float v1 = (float)((double)f1 * 1.2 * (double)streakScale - scroll);
                Vfx.quadUV(Textures.STREAKS, x0, y0, z0, u0, v0, AscensionEffect.alpha(col0, alpha * fade0 * edge0), x1, y0, z1, u1, v0, AscensionEffect.alpha(col0, alpha * fade0 * edge1), x1, y1, z1, u1, v1, AscensionEffect.alpha(col1, alpha * fade1 * edge1), x0, y1, z0, u0, v1, AscensionEffect.alpha(col1, alpha * fade1 * edge0));
            }
        }
    }

    private static float edge(Camera cam, double x, double z, double nx, double nz) {
        double vx = cam.posX - x;
        double vz = cam.posZ - z;
        double len = Math.sqrt(vx * vx + vz * vz);
        if (len < 1.0E-9) {
            return 1.0f;
        }
        float facing = (float)Math.abs((nx * vx + nz * vz) / len);
        return 0.3f + 0.7f * (float)Math.pow(1.0f - facing, 1.2);
    }

    private void emitEmbers(EffectContext c, float sz, double radius, float spd) {
        float rate = this.embers.getFloat();
        if (rate <= 0.0f || !c.spawnParticles) {
            return;
        }
        AuraState s = c.state;
        s.emitAccumulator += c.dt * rate;
        Random r = s.random;
        while (s.emitAccumulator >= 1.0f) {
            s.emitAccumulator -= 1.0f;
            double angle = r.nextDouble() * (Math.PI * 2);
            double dist = Math.sqrt(r.nextDouble()) * radius * 0.9;
            float size = (0.045f + 0.03f * r.nextFloat()) * sz;
            float tangential = (r.nextFloat() - 0.5f) * 0.3f;
            c.particles.spawn(1, c.worldX + Math.cos(angle) * dist, c.worldGroundY + 0.05 + r.nextDouble() * 0.3, c.worldZ + Math.sin(angle) * dist, (float)(-Math.sin(angle)) * tangential, (0.7f + 0.6f * r.nextFloat()) * spd, (float)Math.cos(angle) * tangential, 1.1f + 0.7f * r.nextFloat(), size, size * 0.3f, this.color(c, r.nextFloat() * 0.6f), -0.1f, 0.25f, 0.05f, r.nextFloat());
        }
    }
}

