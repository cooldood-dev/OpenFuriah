/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class SparkSprayStyle
extends HitStyleBase {
    public final SliderSetting count;
    public final BooleanSetting bounce;
    private final Rng rng = new Rng();

    public SparkSprayStyle(HitEffectModule module) {
        super(module, HitStyle.SPARK_SPRAY, 0.5f, new ColorSetting("sparks.color", "Color", "Spark color (gradient: a random mix per spark).", -20165));
        this.count = this.setting(new SliderSetting("sparks.count", "Sparks", "How many sparks fly.", 10.0, 60.0, 30.0, 1.0));
        this.bounce = this.setting(new BooleanSetting("sparks.bounce", "Bounce", "Sparks bounce once off the ground.", true));
    }

    @Override
    public void start(HitFx fx) {
        Basis b = fx.basis;
        this.rng.seed(fx.seed);
        int n = fx.count(this.count.getFloat() * (fx.lod ? 0.4f : 1.0f), true);
        float hot = fx.crit ? 1.0f : 0.3f;
        for (int i = 0; i < n; ++i) {
            double theta = Math.toRadians(50.0) * Math.sqrt(0.15 + 0.85 * (double)this.rng.next());
            double cosT = Math.cos(theta);
            double sinT = Math.sin(theta);
            double phi = (double)this.rng.next() * Math.PI * 2.0;
            double dx = b.fx * cosT + (b.rx * Math.cos(phi) + b.ux * Math.sin(phi)) * sinT;
            double dy = b.fy * cosT + (b.ry * Math.cos(phi) + b.uy * Math.sin(phi)) * sinT;
            double dz = b.fz * cosT + (b.rz * Math.cos(phi) + b.uz * Math.sin(phi)) * sinT;
            float speed = this.rng.range(4.5f, 10.5f) * (float)Math.sqrt(fx.size);
            fx.particles.spawn(2, fx.ix(), fx.iy(), fx.iz(), (float)dx * speed, (float)dy * speed + 1.0f, (float)dz * speed, fx.seconds(this.rng.range(0.3f, 0.5f)), this.rng.range(0.016f, 0.028f) * fx.size).gravity(15.0f).drag(1.4f).color(this.color, this.rng.next()).hot(hot).alpha(fx.opacity).fade(0.0f, 0.6f).follow(fx.anchor, 0.5f).ground(fx.hit.groundY, this.bounce.get() ? 1 : 0, 0.35f);
        }
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        float p = fx.progress();
        float flash = (float)Math.pow(1.0f - Easing.smoothstep(0.0f, 0.4f, p), 2.0);
        if (flash <= 0.003f) {
            return;
        }
        float a = fx.alpha() * flash;
        double x = f.rx(fx.ix() - fx.basis.fx * 0.1);
        double y = f.ry(fx.iy() - fx.basis.fy * 0.1);
        double z = f.rz(fx.iz() - fx.basis.fz * 0.1);
        int c = this.color.getColor(0.5f);
        float s = fx.size * (fx.crit ? 1.45f : 1.0f);
        RenderState.translucent(false);
        Vfx.sprite(Textures.FLARE, x, y, z, 0.8 * (double)s, 0.15f + p * 0.8f, SparkSprayStyle.alpha(c, 0.8f * a));
        RenderState.additive();
        Vfx.sprite(Textures.GLOW, x, y, z, 0.9 * (double)s, 0.0f, SparkSprayStyle.alpha(c, 0.45f * a));
        Vfx.sprite(Textures.FLARE, x, y, z, 0.55 * (double)s, 0.15f + p * 0.8f, SparkSprayStyle.alpha(Neon.tint(c), a));
        if (fx.crit) {
            Vfx.sprite(Textures.SPARK, x, y, z, 0.3 * (double)s, 0.0f, SparkSprayStyle.alpha(-1, a));
        }
    }
}

