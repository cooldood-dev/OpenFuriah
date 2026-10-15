/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.WarpShell;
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

public final class WarpDomeStyle
extends LandingStyleBase {
    private static final float POP = 0.78f;
    public final SliderSetting wobble;
    public final SliderSetting refraction;
    private final Rng rng = new Rng();

    public WarpDomeStyle(LandingImpactModule module) {
        super(module, LandingStyle.WARP_DOME, 0.7f, 1.6f, new ColorSetting("warpdome.color", "Color", "Tint and rim of the dome.", -10690049));
        this.wobble = this.setting(new SliderSetting("warpdome.wobble", "Wobble", "How much it squashes and stretches.", 0.0, 2.0, 1.0, 0.05).unit("x"));
        this.refraction = this.setting(new SliderSetting("warpdome.refraction", "Refraction", "How strongly it bends what is behind it.", 0.0, 2.0, 1.0, 0.05).unit("x"));
    }

    private static double radius(LandingFx fx) {
        return 1.05 * (double)fx.size;
    }

    @Override
    public void start(LandingFx fx) {
        if (fx.lod) {
            return;
        }
        this.rng.seed(fx.seed);
        double r = WarpDomeStyle.radius(fx);
        int n = fx.count(18.0f);
        float delay = fx.life * 0.78f;
        for (int i = 0; i < n; ++i) {
            double ang = Math.PI * 2 * ((double)i + (double)this.rng.next() * 0.7) / (double)n;
            double cx = Math.cos(ang);
            double cz = Math.sin(ang);
            float out = this.rng.range(1.6f, 3.2f);
            double y0 = fx.y() + 0.1 + (double)this.rng.next() * r * 0.5;
            fx.particles.spawn(6, fx.x() + cx * r * 0.95, y0, fx.z() + cz * r * 0.95, (float)cx * out, this.rng.range(0.6f, 2.0f), (float)cz * out, fx.seconds(this.rng.range(0.4f, 0.6f)), this.rng.range(0.07f, 0.11f) * (float)Math.sqrt(fx.size)).end(0.03f).gravity(8.0f).drag(1.2f).color(this.color, this.rng.next()).alpha(fx.opacity).fade(0.01f, 0.55f).delay(delay).ground(fx.y() + 0.03, 0, 0.3f);
        }
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        float flash;
        float p = fx.progress();
        float a = fx.alpha();
        double r = WarpDomeStyle.radius(fx);
        double t = fx.styleTime();
        if (p < 0.84f) {
            float inflate = Math.max(0.0f, Easing.outBack(Easing.clamp01(p / 0.3f), 2.4f));
            double jelly = 0.2 * this.wobble.get() * Math.sin(t * 30.0) * Math.exp(-t * 5.0) * (double)Easing.smoothstep(0.12f, 0.32f, p);
            float popT = Easing.clamp01((p - 0.78f) / 0.06f);
            double swell = 1.0 + 0.1 * (double)popT;
            float shellA = a * (1.0f - popT);
            WarpShell.draw(f, fx.x(), fx.y() + 0.01, fx.z(), r * (double)inflate * swell, 0.0, 1.0, 0.0, 1.0 + jelly, 1.0 - jelly * 0.5, 0.0, 1.0, 0.0, 0.0, 1.0, true, this.refraction.getFloat(), this.color.getColor(0.5f), 1.1f, shellA, !fx.lod);
            RenderState.decal(true);
            Neon.ring(f, fx.ground, fx.x(), fx.z(), r * (double)inflate * swell, 0.06 * Math.sqrt(fx.size), 64, this.color, 0, 0.7f * shellA, 0.0f);
            RenderState.decal(false);
        }
        if ((flash = Easing.smoothstep(0.76f, 0.79999995f, p) * (1.0f - Easing.smoothstep(0.79999995f, 1.0f, p))) > 0.003f) {
            double y = fx.y() + r * 0.45;
            Vfx.sprite(Textures.GLOW, f.rx(fx.x()), f.ry(y), f.rz(fx.z()), r * 3.0, 0.0f, WarpDomeStyle.alpha(this.color.getColor(0.5f), 0.4f * flash * a));
            Vfx.sprite(Textures.FLARE, f.rx(fx.x()), f.ry(y), f.rz(fx.z()), r * 1.6, 0.4f, WarpDomeStyle.alpha(Neon.tint(this.color.getColor(0.5f)), 0.55f * flash * a));
        }
    }
}

