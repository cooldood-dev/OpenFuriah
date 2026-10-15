/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Noise3;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.ambience.AmbientEnv;
import com.furiah.visuals.module.ambience.AmbientPool;
import com.furiah.visuals.module.ambience.AmbientStyle;
import com.furiah.visuals.module.ambience.AmbientStyleBase;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

final class FirefliesStyle
extends AmbientStyleBase {
    final SliderSetting blinkRate;
    final SliderSetting wander;
    private final float[] curl = new float[3];
    private final float[] flow = new float[3];

    FirefliesStyle(AmbienceModule module) {
        super(module, AmbientStyle.FIREFLIES, FirefliesStyle.spec());
        this.blinkRate = this.setting(new SliderSetting("fireflies.blink", "Blink Rate", "How often they light up.", 0.2, 3.0, 1.0, 0.05).unit("\u00d7"));
        this.wander = this.setting(new SliderSetting("fireflies.wander", "Wander Speed", "How fast they wander about.", 0.1, 3.0, 1.0, 0.05).unit("\u00d7"));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.baseDensity = 0.014f;
        s.nearBias = 1.5f;
        s.opacity = 100.0f;
        s.followWind = 15.0f;
        s.heightMin = 0.3f;
        s.heightMax = 3.0f;
        s.heightLimit = 20.0f;
        s.time = AmbientStyleBase.TimeRule.NIGHT;
        s.cap = 600;
        s.light = true;
        s.color = new ColorSetting("fireflies.color", "Color", "The fireflies' light; with a gradient each one takes its own shade of it.", -2556054);
        s.densityHelp = "How many fireflies there are.";
        return s;
    }

    @Override
    protected boolean spawn(AmbientEnv env, int i, float r, boolean fresh) {
        if (!this.randomPlace(env, i, r, 0.0f)) {
            return false;
        }
        AmbientPool p = this.pool;
        p.a[i] = this.rng.next() * 10.0f;
        p.b[i] = this.rng.range(2.2f, 5.5f);
        p.c[i] = this.rng.range(0.35f, 0.6f);
        p.d[i] = this.rng.next() * 500.0f;
        p.size[i] = this.rng.range(0.7f, 1.3f);
        p.e[i] = Double.isNaN(p.ground[i]) ? 1.5f : (float)(p.y[i] - p.ground[i]);
        p.life[i] = 1.0E9f;
        return true;
    }

    @Override
    protected boolean step(AmbientEnv env, int i, float r, float dt) {
        double g;
        AmbientPool p = this.pool;
        float sp = this.speed.getFloat() * this.wander.getFloat();
        Noise3.curl((float)(p.x[i] * 0.22), (float)(p.y[i] * 0.3), (float)(p.z[i] * 0.22 + env.time * 0.08 + (double)p.d[i]), 777, this.curl);
        this.windAt(env, i, this.followWind.getFloat() / 100.0f, this.flow);
        double nx = p.x[i] + (double)((this.curl[0] * 0.9f * sp + this.flow[0] * 0.5f) * dt);
        double nz = p.z[i] + (double)((this.curl[2] * 0.9f * sp + this.flow[2] * 0.5f) * dt);
        double ny = p.y[i] + (double)(this.curl[1] * 0.35f * sp * dt);
        double d = g = env.outdoorsOnly ? env.groundAt(nx, nz) : p.ground[i];
        if (!Double.isNaN(g)) {
            double want = g + (double)p.e[i];
            ny += (want - ny) * Math.min(1.0, (double)dt * 1.2);
            p.ground[i] = g;
        }
        if (env.solidAt(nx, ny, nz)) {
            return true;
        }
        p.x[i] = nx;
        p.y[i] = ny;
        p.z[i] = nz;
        return true;
    }

    private float blink(AmbientEnv env, int i) {
        float k;
        float on;
        double period;
        AmbientPool p = this.pool;
        double t = env.time * (double)this.blinkRate.getFloat() + (double)p.a[i];
        double ph = t % (period = (double)p.b[i]) / period;
        if (ph < (double)(on = p.c[i])) {
            float x = (float)(ph / (double)on);
            k = (float)Math.sin((double)x * Math.PI);
            k *= k;
        } else {
            k = 0.0f;
        }
        return 0.22f + 0.78f * k;
    }

    @Override
    void draw(AmbientEnv env) {
        int i;
        float r = this.radius(env);
        float s0 = 0.075f * this.size.getFloat();
        float glowK = this.glowK();
        RenderState.additive();
        if (glowK > 0.0f) {
            for (i = 0; i < this.pool.count; ++i) {
                if (!this.place(env, i, s0 * 8.0f)) continue;
                float b = this.blink(env, i);
                float a = this.fogged(this.fade(env, i, r)) * b;
                if (!(a > 0.004f)) continue;
                int c = this.color.getColor(this.hash(i, 5));
                Vfx.sprite(Textures.GLOW, this.rx, this.ry, this.rz, s0 * this.pool.size[i] * (9.0f + 5.0f * b), 0.0f, ColorUtil.mulAlpha(c, a * 0.5f * glowK));
            }
            Vfx.flush();
        }
        for (i = 0; i < this.pool.count; ++i) {
            float a;
            if (!this.place(env, i, s0 * 2.0f) || !((a = this.fogged(this.fade(env, i, r)) * this.blink(env, i)) > 0.004f)) continue;
            int c = this.color.getColor(this.hash(i, 5));
            Vfx.sprite(Textures.SPARK, this.rx, this.ry, this.rz, s0 * this.pool.size[i] * 2.0f, 0.0f, ColorUtil.mulAlpha(Neon.tint(c), Math.min(1.0f, a * 1.2f)));
        }
        Vfx.flush();
    }
}

