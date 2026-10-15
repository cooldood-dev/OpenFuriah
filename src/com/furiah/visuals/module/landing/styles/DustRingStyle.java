/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.landing.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Ground;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.landing.LandingFx;
import com.furiah.visuals.module.landing.LandingImpactModule;
import com.furiah.visuals.module.landing.LandingStyle;
import com.furiah.visuals.module.landing.LandingStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class DustRingStyle
extends LandingStyleBase {
    public final BooleanSetting blockColor;
    public final SliderSetting puffs;
    private final Rng rng = new Rng();

    public DustRingStyle(LandingImpactModule module) {
        super(module, LandingStyle.DUST_RING, 1.0f, 2.2f, new ColorSetting("dust.color", "Color", "Dust color (gradient: a random mix per puff).", -2504792));
        this.blockColor = this.setting(new BooleanSetting("dust.blockColor", "Use Block Color", "Tints the dust with the color of the block you landed on.", false));
        this.puffs = this.setting(new SliderSetting("dust.puffs", "Puffs", "How many puffs roll out.", 8.0, 28.0, 16.0, 1.0));
    }

    private int puffColor(LandingFx fx, float t) {
        if (this.blockColor.get()) {
            return ColorUtil.lerp(fx.land.blockColor, -1, 0.28f);
        }
        return this.color.getColor(t);
    }

    @Override
    public void start(LandingFx fx) {
        this.rng.seed(fx.seed);
        int n = fx.count(this.puffs.getFloat() * (fx.lod ? 0.5f : 1.0f));
        float spread = (float)Math.sqrt(fx.size);
        for (int i = 0; i < n; ++i) {
            double ang = Math.PI * 2 * ((double)i + (double)this.rng.next() * 0.8) / (double)n;
            double cx = Math.cos(ang);
            double cz = Math.sin(ang);
            float out = this.rng.range(1.7f, 2.8f) * spread;
            float s = this.rng.range(0.4f, 0.55f) * spread;
            double x = fx.x() + cx * 0.3;
            double z = fx.z() + cz * 0.3;
            fx.particles.spawn(8, x, fx.y() + 0.14 + (double)this.rng.next() * 0.12, z, (float)cx * out, this.rng.range(0.15f, 0.45f), (float)cz * out, fx.seconds(this.rng.range(0.75f, 1.0f)), s).end(s * 2.5f).drag(2.8f).gravity(-0.25f).spin(this.rng.next() * 6.0f, this.rng.signed() * 0.8f).alpha(0.68f * fx.opacity).fade(0.05f, 0.35f);
            if (this.blockColor.get()) {
                fx.particles.color(this.puffColor(fx, 0.0f));
                continue;
            }
            fx.particles.color(this.color, this.rng.next());
        }
    }

    @Override
    public void render(LandingFx fx, FxFrame f) {
        float p = fx.progress();
        float a = fx.alpha() * 0.22f * (1.0f - Easing.smoothstep(0.3f, 0.9f, p));
        if (a <= 0.003f) {
            return;
        }
        double r = 0.4 + 1.5 * Math.sqrt(fx.size) * (double)Easing.outCubic(Easing.clamp01(p / 0.7f));
        RenderState.translucent(false);
        RenderState.decal(true);
        Ground.band(f, fx.ground, Textures.WAVE, fx.x(), fx.z(), Math.max(0.0, r - 0.5), r, 0.0, Math.PI * 2, 64, null, this.puffColor(fx, 0.5f), a, 0.0f);
        RenderState.decal(false);
        RenderState.additive();
    }
}

