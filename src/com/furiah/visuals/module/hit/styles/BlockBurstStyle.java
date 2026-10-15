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

public final class BlockBurstStyle
extends HitStyleBase {
    public final SliderSetting count;
    public final SliderSetting cubeSize;
    public final BooleanSetting bounce;
    private final Rng rng = new Rng();

    public BlockBurstStyle(HitEffectModule module) {
        super(module, HitStyle.BLOCK_BURST, 0.7f, new ColorSetting("blockburst.color", "Color", "Cube color (gradient: a random mix per cube).", -11337862));
        this.count = this.setting(new SliderSetting("blockburst.count", "Cubes", "How many cubes burst out.", 8.0, 32.0, 16.0, 1.0));
        this.cubeSize = this.setting(new SliderSetting("blockburst.cubeSize", "Cube Size", "Size of the cubes.", 0.5, 2.0, 1.0, 0.05).unit("x"));
        this.bounce = this.setting(new BooleanSetting("blockburst.bounce", "Bounce", "Cubes bounce once on the ground.", true));
    }

    @Override
    public void start(HitFx fx) {
        int i;
        Basis b = fx.basis;
        this.rng.seed(fx.seed);
        int n = fx.count(this.count.getFloat() * (fx.lod ? 0.5f : 1.0f), true);
        float big = fx.crit ? 1.35f : 1.0f;
        for (i = 0; i < n; ++i) {
            double theta = Math.toRadians(this.rng.range(18.0f, 70.0f));
            double cosT = Math.cos(theta);
            double sinT = Math.sin(theta);
            double phi = (double)this.rng.next() * Math.PI * 2.0;
            double dx = b.fx * cosT + (b.rx * Math.cos(phi) + b.ux * Math.sin(phi)) * sinT;
            double dy = b.fy * cosT + (b.ry * Math.cos(phi) + b.uy * Math.sin(phi)) * sinT;
            double dz = b.fz * cosT + (b.rz * Math.cos(phi) + b.uz * Math.sin(phi)) * sinT;
            float speed = this.rng.range(3.0f, 6.0f) * (float)Math.sqrt(fx.size) * (fx.crit ? 1.2f : 1.0f);
            float s = this.rng.range(0.11f, 0.17f) * fx.size * this.cubeSize.getFloat() * big;
            double ox = fx.ix() - b.fx * 0.12;
            double oy = fx.iy() - b.fy * 0.12;
            double oz = fx.iz() - b.fz * 0.12;
            fx.particles.spawn(10, ox, oy, oz, (float)dx * speed, (float)dy * speed + 1.2f, (float)dz * speed, fx.seconds(this.rng.range(0.55f, 0.75f)), s).end(s * 0.25f).gravity(8.5f).drag(2.3f).axis(this.rng.signed(), this.rng.signed(), this.rng.signed()).spin(this.rng.next() * 6.0f, this.rng.range(5.0f, 11.0f) * (float)(this.rng.next() < 0.5f ? -1 : 1)).color(this.color, this.rng.next()).alpha(fx.opacity).fade(0.02f, 0.55f).follow(fx.anchor, 0.5f).ground(fx.hit.groundY, this.bounce.get() ? 1 : 0, 0.45f);
        }
        if (!fx.lod) {
            for (i = 0; i < n / 2; ++i) {
                double phi = (double)this.rng.next() * Math.PI * 2.0;
                double spread = (double)this.rng.next() * 0.9;
                double dx = b.fx + (b.rx * Math.cos(phi) + b.ux * Math.sin(phi)) * spread;
                double dy = b.fy + (b.ry * Math.cos(phi) + b.uy * Math.sin(phi)) * spread;
                double dz = b.fz + (b.rz * Math.cos(phi) + b.uz * Math.sin(phi)) * spread;
                float speed = this.rng.range(2.0f, 5.0f);
                fx.particles.spawn(1, fx.ix(), fx.iy(), fx.iz(), (float)dx * speed, (float)dy * speed, (float)dz * speed, fx.seconds(this.rng.range(0.25f, 0.45f)), this.rng.range(0.03f, 0.05f) * fx.size).gravity(4.0f).drag(3.0f).color(this.color, this.rng.next()).alpha(fx.opacity).follow(fx.anchor, 0.5f);
            }
        }
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        float p = fx.progress();
        float flash = 1.0f - Easing.smoothstep(0.0f, 0.22f, p);
        if (flash <= 0.003f) {
            return;
        }
        float a = fx.alpha() * flash;
        double x = f.rx(fx.ix() - fx.basis.fx * 0.1);
        double y = f.ry(fx.iy() - fx.basis.fy * 0.1);
        double z = f.rz(fx.iz() - fx.basis.fz * 0.1);
        int c = this.color.getColor(0.5f);
        RenderState.translucent(false);
        Vfx.sprite(Textures.SPARK, x, y, z, 0.5 * (double)fx.size * (double)(1.0f + 0.5f * (1.0f - flash)), 0.0f, BlockBurstStyle.alpha(c, 0.8f * a));
        RenderState.additive();
        Vfx.sprite(Textures.GLOW, x, y, z, 1.1 * (double)fx.size * (double)(fx.crit ? 1.4f : 1.0f), 0.0f, BlockBurstStyle.alpha(c, 0.45f * a));
        Vfx.sprite(Textures.SPARK, x, y, z, 0.3 * (double)fx.size * (double)(1.0f + 0.5f * (1.0f - flash)), 0.0f, BlockBurstStyle.alpha(Neon.tint(c), a));
    }
}

