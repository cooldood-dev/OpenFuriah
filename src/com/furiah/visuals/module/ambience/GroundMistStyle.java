/*
 * Decompiled with CFR 0.152.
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
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

final class GroundMistStyle
extends AmbientStyleBase {
    final SliderSetting softness;
    final BooleanSetting skipWater;
    private final float[] flow = new float[3];

    GroundMistStyle(AmbienceModule module) {
        super(module, AmbientStyle.GROUND_MIST, GroundMistStyle.spec());
        this.softness = this.setting(new SliderSetting("mist.softness", "Softness", "Softer mist is bigger and fainter.", 0.0, 100.0, 55.0, 5.0).unit("%"));
        this.skipWater = this.setting(new BooleanSetting("mist.skipWater", "Skip Water", "No mist over water.", true));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.baseDensity = 0.02f;
        s.opacity = 30.0f;
        s.glow = false;
        s.followWind = 60.0f;
        s.heightMin = 0.5f;
        s.heightMax = 3.0f;
        s.heightLimit = 10.0f;
        s.cap = 300;
        s.light = true;
        s.color = new ColorSetting("mist.color", "Color", "The mist's color; a gradient runs from the ground up.", -2299660);
        s.densityHelp = "How thick the mist is.";
        return s;
    }

    @Override
    protected boolean spawn(AmbientEnv env, int i, float r, boolean fresh) {
        if (!this.randomPlace(env, i, r, 0.0f)) {
            return false;
        }
        AmbientPool p = this.pool;
        double g = p.ground[i];
        if (Double.isNaN(g) || g < 2.0) {
            return false;
        }
        if (this.skipWater.get() && env.liquidAt(p.x[i], g - 0.5, p.z[i])) {
            return false;
        }
        p.d[i] = this.rng.nextInt(4);
        p.a[i] = this.rng.next() * 6.283f;
        p.b[i] = this.rng.signed() * 0.08f;
        p.c[i] = this.rng.next() * 6.283f;
        p.e[i] = (float)(p.y[i] - g);
        p.size[i] = this.rng.range(0.75f, 1.3f);
        return true;
    }

    @Override
    protected boolean step(AmbientEnv env, int i, float r, float dt) {
        double g;
        AmbientPool p = this.pool;
        float sp = this.speed.getFloat();
        this.windAt(env, i, this.followWind.getFloat() / 100.0f, this.flow);
        double nx = p.x[i] + (double)(this.flow[0] * 0.55f * sp * dt);
        double nz = p.z[i] + (double)(this.flow[2] * 0.55f * sp * dt);
        double ny = p.y[i];
        double d = g = env.outdoorsOnly ? env.groundAt(nx, nz) : p.ground[i];
        if (Double.isNaN(g) || g < 2.0 || this.skipWater.get() && env.outdoorsOnly && (env.tickCount + (long)i) % 10L == 0L && env.liquidAt(nx, g - 0.5, nz)) {
            return false;
        }
        ny += (g + (double)p.e[i] - ny) * Math.min(1.0, (double)dt * 1.5);
        p.ground[i] = g;
        p.x[i] = nx;
        p.y[i] = ny;
        p.z[i] = nz;
        int n = i;
        p.a[n] = p.a[n] + p.b[i] * sp * dt;
        return true;
    }

    @Override
    void draw(AmbientEnv env) {
        float r = this.radius(env);
        float soft = this.softness.getFloat() / 100.0f;
        float s0 = (3.2f + 2.6f * soft) * this.size.getFloat();
        float cell = 0.25f;
        int[] order = this.backToFront(env);
        RenderState.translucent(false);
        for (int k = 0; k < this.pool.count; ++k) {
            int i = order[k];
            float s = s0 * this.pool.size[i];
            if (!this.place(env, i, s * 0.6f)) continue;
            float near = Easing.smoothstep(1.2f, 4.8f, this.dist);
            float breathe = 0.85f + 0.15f * (float)Math.sin(env.time * 0.35 + (double)this.pool.c[i]);
            float a = this.fade(env, i, r) * near * breathe * (1.0f - 0.35f * soft);
            if (a <= 0.003f || this.fogK >= 1.0f) continue;
            float t = Easing.clamp01((this.pool.e[i] - this.lowest()) / Math.max(0.5f, this.highest() - this.lowest()));
            int c = this.fogColor(env, this.lit(env, this.color.getColor(t)));
            float u0 = (float)((int)this.pool.d[i]) * cell;
            float angle = this.pool.a[i] + this.pool.b[i] * this.speed.getFloat() * 0.05f * (env.partialTicks - 1.0f);
            float scale = s * (0.95f + 0.05f * breathe);
            Vfx.sprite(Textures.MIST_ATLAS, this.rx, this.ry, this.rz, (double)scale * 0.5, (double)scale * 0.38, angle, u0, 0.0f, u0 + cell, 1.0f, ColorUtil.mulAlpha(c, a));
        }
        Vfx.flush();
    }
}

