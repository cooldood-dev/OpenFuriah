/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.targetaura.effects;

import com.furiah.visuals.module.targetaura.AuraEffect;
import com.furiah.visuals.module.targetaura.AuraState;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.Displayable;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Random;

public final class SpiritSpiralEffect
extends AuraEffect {
    private static final int SAMPLES = 56;
    public final SliderSetting trails = this.setting(new SliderSetting("spiral.trails", "Trails", "Number of comet trails.", 1.0, 3.0, 2.0, 1.0));
    public final SliderSetting trailLength = this.setting(new SliderSetting("spiral.length", "Trail Length", "Length of each tail, in seconds of travel.", 0.2, 1.5, 0.8, 0.05).unit("s"));
    public final BooleanSetting groundCircle = this.setting(new BooleanSetting("spiral.ground", "Ground Circle", "Soft glowing circle under the target.", true));
    public final ModeSetting<Particles> particles = this.setting(new ModeSetting<Particles>("spiral.particles", "Particles", "Icons that float upward and fade.", Particles.class, Particles.HEARTS));
    public final SliderSetting particleRate = this.setting(new SliderSetting("spiral.particleRate", "Particle Rate", "Icons per second.", 1.0, 20.0, 5.0, 1.0).unit("/s"));

    public SpiritSpiralEffect(TargetAuraModule module) {
        super(module, EffectType.SPIRIT_SPIRAL, "spiral", new ColorSetting("spiral.color", "Color", "Trail color (gradient: head to tail).", ColorSetting.Mode.GRADIENT, -41781, -6591489, 1.0));
    }

    private static void path(EffectContext c, int j, int n, double tau, double radiusScale, float spd, int idx) {
        double phase = (double)j * (Math.PI * 2) / (double)n;
        double angle = tau * (Math.PI * 2) * 0.85 * (double)spd + phase;
        double vertical = 0.5 - 0.5 * Math.cos(tau * (Math.PI * 2) * 0.22 * (double)spd + phase);
        double r = (0.55 + 0.05 * Math.sin(tau * 3.1 + (double)j * 1.7)) * radiusScale;
        Vfx.X[idx] = c.x + Math.cos(angle) * r;
        Vfx.Y[idx] = c.y + 0.1 + vertical * ((double)c.height - 0.05);
        Vfx.Z[idx] = c.z + Math.sin(angle) * r;
    }

    @Override
    public void render(EffectContext c) {
        int i;
        float remain;
        float f;
        int k;
        int j;
        float sz = this.size(c);
        float inten = this.intensity(c);
        float spd = this.speed();
        int n = this.trails.getInt();
        float grow = Easing.outCubic(c.intro);
        double tail = Math.min(this.trailLength.get(), c.time * 1.4 + 0.02);
        double radiusScale = (double)sz * (0.35 + 0.65 * (double)grow);
        for (j = 0; j < n; ++j) {
            for (k = 0; k < 56; ++k) {
                SpiritSpiralEffect.path(c, j, n, c.time - tail * (double)k / 55.0, radiusScale, spd, j * 56 + k);
            }
        }
        if (this.groundCircle.get()) {
            this.drawGround(c, sz, inten, grow);
        }
        for (j = 0; j < n; ++j) {
            for (k = 0; k < 56; ++k) {
                f = (float)k / 55.0f;
                remain = 1.0f - f;
                Vfx.W[j * 56 + k] = 0.18f * sz * (float)Math.pow(remain, 0.7);
                Vfx.C[j * 56 + k] = SpiritSpiralEffect.alpha(this.color(c, f), inten * 0.55f * (float)Math.pow(remain, 1.5));
            }
            Vfx.ribbon(Textures.LINE_GLOW, j * 56, 56, false);
        }
        for (j = 0; j < n; ++j) {
            for (k = 0; k < 56; ++k) {
                f = (float)k / 55.0f;
                remain = 1.0f - f;
                Vfx.W[j * 56 + k] = 0.05f * sz * (float)Math.pow(remain, 0.9);
                Vfx.C[j * 56 + k] = SpiritSpiralEffect.core(this.color(c, f), inten * remain * remain);
            }
            Vfx.ribbon(Textures.LINE_CORE, j * 56, 56, false);
        }
        for (j = 0; j < n; ++j) {
            i = j * 56;
            Vfx.sprite(Textures.GLOW, Vfx.X[i], Vfx.Y[i], Vfx.Z[i], 0.6f * sz, 0.0f, SpiritSpiralEffect.alpha(this.color(c, 0.0f), 0.65f * inten));
        }
        for (j = 0; j < n; ++j) {
            i = j * 56;
            Vfx.sprite(Textures.SPARK, Vfx.X[i], Vfx.Y[i], Vfx.Z[i], 0.22f * sz, 0.0f, SpiritSpiralEffect.core(this.color(c, 0.0f), inten));
        }
        this.emitParticles(c, sz);
    }

    private void drawGround(EffectContext c, float sz, float inten, float grow) {
        float a = inten * c.groundAlpha;
        if (a <= 0.003f) {
            return;
        }
        float pulse = 0.85f + 0.15f * (float)Math.sin(c.time * 2.2);
        double y = c.groundY + 0.02;
        RenderState.decal(true);
        Vfx.flatSprite(Textures.GROUND_GLOW, c.x, y, c.z, 0.85 * (double)sz * (double)grow, c.time * 0.4, SpiritSpiralEffect.alpha(this.color(c, 0.5f), 0.55f * a * pulse));
        Vfx.flatRing(Textures.LINE_GLOW, c.x, y, c.z, 0.7 * (double)sz * (double)grow, 0.16 * (double)sz, 96, SpiritSpiralEffect.alpha(this.color(c, 0.3f), 0.35f * a));
        Vfx.flatRing(Textures.LINE_CORE, c.x, y, c.z, 0.7 * (double)sz * (double)grow, 0.03 * (double)sz, 96, SpiritSpiralEffect.core(this.color(c, 0.3f), 0.8f * a * pulse));
        RenderState.decal(false);
    }

    private void emitParticles(EffectContext c, float sz) {
        Particles kind = this.particles.get();
        if (kind == Particles.NONE || !c.spawnParticles) {
            return;
        }
        AuraState s = c.state;
        s.emitAccumulator += c.dt * this.particleRate.getFloat();
        Random r = s.random;
        while (s.emitAccumulator >= 1.0f) {
            s.emitAccumulator -= 1.0f;
            double angle = r.nextDouble() * (Math.PI * 2);
            double radius = (0.3 + 0.35 * r.nextDouble()) * (double)sz;
            float size = (0.14f + 0.07f * r.nextFloat()) * sz;
            c.particles.spawn(kind == Particles.HEARTS ? 2 : 3, c.worldX + Math.cos(angle) * radius, c.worldY + 0.3 + r.nextDouble() * 1.4, c.worldZ + Math.sin(angle) * radius, (float)Math.cos(angle) * 0.06f, 0.32f + 0.25f * r.nextFloat(), (float)Math.sin(angle) * 0.06f, 1.4f + 0.7f * r.nextFloat(), size, size * 0.75f, this.color(c, r.nextFloat()), 0.0f, 0.35f, 0.07f, r.nextFloat());
        }
    }

    public static enum Particles implements Displayable
    {
        NONE("None"),
        HEARTS("Hearts"),
        STARS("Stars");

        private final String displayName;

        private Particles(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String displayName() {
            return this.displayName;
        }

        @Override
        public String description() {
            return "";
        }
    }
}

