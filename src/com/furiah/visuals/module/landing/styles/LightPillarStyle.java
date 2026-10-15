/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class LightPillarStyle
extends LandingStyleBase {
    private static final int POINTS = 14;
    public final SliderSetting height;
    public final SliderSetting width;
    public final BooleanSetting sparks;
    private final Rng rng = new Rng();

    public LightPillarStyle(LandingImpactModule module) {
        super(module, LandingStyle.LIGHT_PILLAR, 0.8f, 1.2f, new ColorSetting("pillar.color", "Color", "Beam glow (gradient: bottom to top).", -8399617));
        this.height = this.setting(new SliderSetting("pillar.height", "Height", "How tall the beam is.", 3.0, 6.0, 4.5, 0.1).unit(" blocks"));
        this.width = this.setting(new SliderSetting("pillar.width", "Width", "How wide the beam is.", 0.5, 2.0, 1.0, 0.05).unit("x"));
        this.sparks = this.setting(new BooleanSetting("pillar.sparks", "Sparks", "Sparks rising along the beam.", true));
    }

    @Override
    public void start(LandingFx fx) {
        if (!this.sparks.get() || fx.lod) {
            return;
        }
        this.rng.seed(fx.seed);
        int n = fx.count(12.0f);
        for (int i = 0; i < n; ++i) {
            double ang = (double)this.rng.next() * (Math.PI * 2);
            double rad = this.rng.range(0.05f, 0.3f) * fx.size;
            fx.particles.spawn(1, fx.x() + Math.cos(ang) * rad, fx.y() + (double)this.rng.range(0.1f, 1.2f), fx.z() + Math.sin(ang) * rad, 0.0f, this.rng.range(2.2f, 5.0f), 0.0f, fx.seconds(this.rng.range(0.3f, 0.5f)), this.rng.range(0.04f, 0.07f)).drag(1.2f).color(this.color, this.rng.next()).alpha(fx.opacity).hot(0.5f).delay(fx.life * this.rng.range(0.02f, 0.5f));
        }
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        float p = fx.progress();
        float a = fx.alpha() * (1.0f - Easing.smoothstep(0.8f, 1.0f, p));
        if (a <= 0.003f) {
            return;
        }
        double h = this.height.get() * Math.sqrt(fx.size) * (double)Easing.outCubic(Easing.clamp01(p / 0.14f));
        float thin = 1.0f - 0.92f * Easing.smoothstep(0.5f, 0.95f, p);
        double w = 0.55 * this.width.get() * Math.sqrt(fx.size) * (double)thin * (double)Easing.smoothstep(0.0f, 0.06f, p);
        double x = fx.x();
        double y = fx.y();
        double z = fx.z();
        RenderState.decal(true);
        float base = a * (1.0f - Easing.smoothstep(0.35f, 0.9f, p));
        RenderState.translucent(false);
        Ground.disc(f, fx.ground, Textures.GLOW, x, z, 0.9 * (double)fx.size, 0.0, LightPillarStyle.alpha(this.color.getColor(0.0f), 0.35f * base), 3, 20);
        RenderState.additive();
        Ground.disc(f, fx.ground, Textures.GLOW, x, z, 1.1 * (double)fx.size, 0.0, LightPillarStyle.alpha(this.color.getColor(0.0f), 0.4f * base), 3, 20);
        double ringR = (0.35 + 0.5 * (double)Easing.outCubic(Easing.clamp01(p / 0.4f))) * (double)fx.size;
        Neon.ring(f, fx.ground, x, z, ringR, 0.07 * (double)fx.size, 64, this.color, 0, base, 0.0f);
        RenderState.decal(false);
        if (h <= 0.02 || w <= 0.002) {
            return;
        }
        for (int i = 0; i < 14; ++i) {
            float s = (float)i / 13.0f;
            double py = y + h * (double)s;
            Vfx.X[i] = f.rx(x);
            Vfx.Y[i] = f.ry(py);
            Vfx.Z[i] = f.rz(z);
            float taper = 1.0f - 0.75f * (float)Math.pow(s, 1.4);
            float near = f.nearCameraFade(x, py, z, 0.45f, 1.3f);
            float top = 1.0f - Easing.smoothstep(0.75f, 1.0f, s);
            Vfx.W[i] = (float)(w * 1.1 * (double)taper);
            Vfx.C[i] = LightPillarStyle.alpha(this.color.getColor(s), a * top * near);
        }
        Neon.add(0, 14, false);
        Neon.flush(1.2f, 0.8f, 1.0f);
    }
}

