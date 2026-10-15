/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.MathHelper
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbientEnv;
import com.furiah.visuals.module.ambience.AmbientPool;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.ambience.AmbientStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import net.minecraft.util.MathHelper;

final class EmbersStyle
extends AmbientStyleBase {
    final SliderSetting rise;
    final SliderSetting flicker;
    final SliderSetting lifetime;
    private final float[] flow = new float[3];

    EmbersStyle(AmbienceModule module) {
        super(module, AmbientStyle.EMBERS, EmbersStyle.spec());
        this.rise = this.setting(new SliderSetting("embers.rise", "Rise Speed", "How fast they rise.", 0.1, 3.0, 1.0, 0.05).unit("\u00d7"));
        this.flicker = this.setting(new SliderSetting("embers.flicker", "Flicker", "How much they flicker.", 0.0, 100.0, 60.0, 5.0).unit("%"));
        this.lifetime = this.setting(new SliderSetting("embers.lifetime", "Lifetime", "How long an ember glows.", 1.0, 12.0, 4.5, 0.5).unit(" s"));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.baseDensity = 0.009f;
        s.nearBias = 1.6f;
        s.opacity = 100.0f;
        s.followWind = 50.0f;
        s.heightMin = 0.0f;
        s.heightMax = 9.0f;
        s.heightLimit = 40.0f;
        s.cap = 800;
        s.color = new ColorSetting("embers.color", "Color", "The embers' color; a gradient runs from hot (new) to cool (old).", -34253);
        s.densityHelp = "How many embers there are.";
        return s;
    }

    @Override
    protected boolean spawn(AmbientEnv env, int i, float r, boolean fresh) {
        double y;
        if (!this.randomPlace(env, i, r, 0.0f)) {
            return false;
        }
        AmbientPool p = this.pool;
        p.a[i] = this.rng.next() * 6.283f;
        p.b[i] = this.rng.next() * 6.283f;
        p.vx[i] = MathHelper.func_76134_b((float)p.b[i]);
        p.vz[i] = MathHelper.func_76126_a((float)p.b[i]);
        p.c[i] = this.rng.next() * 50.0f;
        p.size[i] = this.rng.range(0.6f, 1.4f);
        p.life[i] = this.lifetime.getFloat() * this.rng.range(0.7f, 1.3f);
        p.d[i] = this.rng.range(0.7f, 1.3f);
        float f = p.age[i] = fresh ? this.rng.next() * p.life[i] : 0.0f;
        if (!(fresh || Double.isNaN(p.ground[i]) || env.solidAt(p.x[i], y = p.ground[i] + (double)this.lowest() + (double)(this.rng.next() * Math.max(0.5f, (this.highest() - this.lowest()) * 0.3f)), p.z[i]))) {
            p.teleport(i, p.x[i], y, p.z[i]);
        }
        return true;
    }

    @Override
    protected boolean step(AmbientEnv env, int i, float r, float dt) {
        AmbientPool p = this.pool;
        if (p.age[i] >= p.life[i]) {
            return false;
        }
        float sp = this.speed.getFloat();
        this.windAt(env, i, this.followWind.getFloat() / 100.0f, this.flow);
        float zig = 0.6f * MathHelper.func_76126_a((float)(p.age[i] * 3.1f * sp + p.a[i]));
        double nx = p.x[i] + (double)((this.flow[0] + p.vx[i] * zig) * sp * dt);
        double nz = p.z[i] + (double)((this.flow[2] + p.vz[i] * zig) * sp * dt);
        double ny = p.y[i] + (double)((0.75f * this.rise.getFloat() * p.d[i] + this.flow[1] * 0.3f) * sp * dt);
        if (env.solidAt(nx, ny, nz)) {
            return false;
        }
        p.x[i] = nx;
        p.y[i] = ny;
        p.z[i] = nz;
        return true;
    }

    private int emberColor(int i) {
        float t = Easing.clamp01(this.pool.age[i] / this.pool.life[i]);
        int c = this.color.getColor(t);
        if (t < 0.12f) {
            return ColorUtil.lerp(ColorUtil.core(c), c, t / 0.12f);
        }
        return ColorUtil.shade(c, 1.0f - 0.45f * Easing.smoothstep(0.5f, 1.0f, t));
    }

    private float alpha(AmbientEnv env, int i, float r) {
        AmbientPool p = this.pool;
        float t = Easing.clamp01(p.age[i] / p.life[i]);
        float life = Easing.smoothstep(0.0f, 0.08f, t) * (1.0f - Easing.smoothstep(0.7f, 1.0f, t));
        float fl = this.flicker.getFloat() / 100.0f;
        double ph = env.time * 11.0 + (double)p.c[i];
        float f = 1.0f - fl * 0.55f * (float)(0.5 + 0.5 * Math.sin(ph) * Math.sin(ph * 1.73 + 1.1));
        return this.fogged(this.fade(env, i, r)) * life * f;
    }

    @Override
    void draw(AmbientEnv env) {
        float a;
        int i;
        float r = this.radius(env);
        float s0 = 0.05f * this.size.getFloat();
        float glowK = this.glowK();
        RenderState.additive();
        if (glowK > 0.0f) {
            for (i = 0; i < this.pool.count; ++i) {
                if (!this.place(env, i, s0 * 6.0f) || !((a = this.alpha(env, i, r)) > 0.004f)) continue;
                Vfx.sprite(Textures.GLOW, this.rx, this.ry, this.rz, s0 * this.pool.size[i] * 8.0f, 0.0f, ColorUtil.mulAlpha(this.emberColor(i), a * 0.55f * glowK));
            }
            Vfx.flush();
        }
        for (i = 0; i < this.pool.count; ++i) {
            if (!this.place(env, i, s0 * 2.0f) || !((a = this.alpha(env, i, r)) > 0.004f)) continue;
            Vfx.sprite(Textures.SPARK, this.rx, this.ry, this.rz, s0 * this.pool.size[i] * 2.0f, 0.0f, ColorUtil.mulAlpha(this.emberColor(i), a));
        }
        Vfx.flush();
    }
}

