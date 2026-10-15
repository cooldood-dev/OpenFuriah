/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.fx.Neon;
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

final class CometSparksStyle
extends AmbientStyleBase {
    private static final int TAIL = 16;
    final SliderSetting tailLength;
    final SliderSetting curve;
    final SliderSetting dots;
    private final float[] flow = new float[3];

    CometSparksStyle(AmbienceModule module) {
        super(module, AmbientStyle.COMET_SPARKS, CometSparksStyle.spec());
        this.tailLength = this.setting(new SliderSetting("comets.tail", "Tail Length", "How long the comet tails are.", 0.3, 4.0, 2.2, 0.05).unit(" blocks"));
        this.curve = this.setting(new SliderSetting("comets.curve", "Curve Amount", "How much the sparks curve.", 0.0, 100.0, 50.0, 5.0).unit("%"));
        this.dots = this.setting(new SliderSetting("comets.dots", "Drifting Dots", "How many of them are slow, soft drifting dots.", 0.0, 100.0, 40.0, 5.0).unit("%"));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.baseDensity = 0.008f;
        s.nearBias = 1.4f;
        s.opacity = 95.0f;
        s.followWind = 90.0f;
        s.heightMin = 0.5f;
        s.heightMax = 10.0f;
        s.heightLimit = 40.0f;
        s.cap = 800;
        s.tail = 16;
        s.light = true;
        s.color = new ColorSetting("comets.color", "Color", "The sparks' color (head to tail with a gradient).", -1);
        s.densityHelp = "How many sparks and dots there are.";
        return s;
    }

    @Override
    protected boolean spawn(AmbientEnv env, int i, float r, boolean fresh) {
        if (!this.randomPlace(env, i, r, 0.0f)) {
            return false;
        }
        AmbientPool p = this.pool;
        boolean dot = (double)(this.rng.next() * 100.0f) < this.dots.get();
        p.d[i] = dot ? 1.0f : 0.0f;
        p.a[i] = this.rng.signed() * 0.8f;
        p.b[i] = this.rng.signed() * 1.6f;
        p.c[i] = this.rng.next() * 6.283f;
        p.e[i] = this.rng.next() * 6.283f;
        p.size[i] = dot ? this.rng.range(0.7f, 1.6f) : this.rng.range(0.6f, 1.2f);
        p.life[i] = dot ? this.rng.range(6.0f, 14.0f) : this.rng.range(1.6f, 4.0f);
        p.age[i] = fresh ? this.rng.next() * p.life[i] * 0.7f : 0.0f;
        p.vx[i] = this.rng.range(0.7f, 1.5f);
        return true;
    }

    @Override
    protected boolean step(AmbientEnv env, int i, float r, float dt) {
        double nz;
        double ny;
        double nx;
        AmbientPool p = this.pool;
        if (p.age[i] >= p.life[i]) {
            return false;
        }
        float sp = this.speed.getFloat();
        this.windAt(env, i, this.followWind.getFloat() / 100.0f, this.flow);
        if (p.d[i] > 0.5f) {
            float wx = 0.25f * (float)Math.sin(p.age[i] * 0.7f + p.c[i]);
            float wz = 0.25f * (float)Math.cos(p.age[i] * 0.6f + p.e[i]);
            nx = p.x[i] + (double)((this.flow[0] * 0.45f + wx) * sp * dt);
            ny = p.y[i] + (double)((this.flow[1] * 0.4f + 0.12f * (float)Math.sin(p.age[i] * 0.9f + p.c[i])) * sp * dt);
            nz = p.z[i] + (double)((this.flow[2] * 0.45f + wz) * sp * dt);
        } else {
            float hs = Math.max(2.5f, (float)Math.sqrt(this.flow[0] * this.flow[0] + this.flow[2] * this.flow[2]));
            float spd = hs * p.vx[i] * 1.35f;
            float bend = this.curve.getFloat() / 100.0f;
            int n = i;
            p.a[n] = p.a[n] + p.b[i] * bend * dt * 1.4f;
            float base = (float)Math.atan2(this.flow[2], this.flow[0]);
            if (this.flow[0] == 0.0f && this.flow[2] == 0.0f) {
                base = (float)Math.atan2(env.wind.dirZ, env.wind.dirX);
            }
            float head = base + p.a[i];
            nx = p.x[i] + Math.cos(head) * (double)spd * (double)sp * (double)dt;
            nz = p.z[i] + Math.sin(head) * (double)spd * (double)sp * (double)dt;
            ny = p.y[i] + (double)((0.9f * bend * (float)Math.sin(p.age[i] * 2.2f + p.c[i]) + this.flow[1] * 0.5f) * sp * dt);
        }
        if (env.solidAt(nx, ny, nz)) {
            return p.d[i] > 0.5f;
        }
        p.x[i] = nx;
        p.y[i] = ny;
        p.z[i] = nz;
        return true;
    }

    @Override
    void draw(AmbientEnv env) {
        float s;
        int c;
        int i;
        float r = this.radius(env);
        float glowK = this.glowK();
        float s0 = 0.075f * this.size.getFloat();
        RenderState.additive();
        float len = this.tailLength.getFloat() * this.size.getFloat();
        for (i = 0; i < this.pool.count; ++i) {
            float t;
            int k;
            int n;
            float a;
            if (this.pool.d[i] > 0.5f || (a = this.spark(env, i, r, len)) <= 0.0f || (n = this.tail(env, i, len)) < 2) continue;
            for (k = 0; k < n; ++k) {
                t = (float)k / (float)(n - 1);
                Vfx.W[k] = s0 * this.pool.size[i] * 1.1f * (1.0f - t * 0.8f);
                Vfx.C[k] = ColorUtil.mulAlpha(this.color.getColor(t), a * 0.8f * (float)Math.pow(1.0f - t, 1.3));
            }
            Vfx.ribbon(Textures.LINE_GLOW, 0, n, false);
            for (k = 2; k < n; k += 2) {
                t = (float)k / (float)(n - 1);
                Vfx.sprite(Textures.SPARK, Vfx.X[k], Vfx.Y[k], Vfx.Z[k], s0 * this.pool.size[i] * 1.1f * (1.0f - t * 0.6f), 0.0f, ColorUtil.mulAlpha(this.color.getColor(t), a * 0.8f * (1.0f - t)));
            }
        }
        Vfx.flush();
        for (i = 0; i < this.pool.count; ++i) {
            float a;
            boolean dot = this.pool.d[i] > 0.5f;
            float f = a = dot ? this.dot(env, i, r) : this.spark(env, i, r, len);
            if (a <= 0.0f) continue;
            c = this.color.getColor(0.0f);
            s = s0 * this.pool.size[i] * (dot ? 1.6f : 1.0f);
            if (!(glowK > 0.0f)) continue;
            Vfx.sprite(Textures.GLOW, this.rx, this.ry, this.rz, s * (dot ? 4.5f : 6.5f), 0.0f, ColorUtil.mulAlpha(c, a * (dot ? 0.32f : 0.5f) * glowK));
        }
        Vfx.flush();
        for (i = 0; i < this.pool.count; ++i) {
            float a;
            boolean dot = this.pool.d[i] > 0.5f;
            float f = a = dot ? this.dot(env, i, r) : this.spark(env, i, r, len);
            if (a <= 0.0f) continue;
            c = this.color.getColor(0.0f);
            s = s0 * this.pool.size[i] * (dot ? 1.6f : 1.0f);
            Vfx.sprite(Textures.SPARK, this.rx, this.ry, this.rz, s * (dot ? 1.8f : 1.5f), 0.0f, ColorUtil.mulAlpha(dot ? c : Neon.tint(c), a));
        }
        Vfx.flush();
    }

    private float spark(AmbientEnv env, int i, float r, float len) {
        if (!this.place(env, i, len)) {
            return 0.0f;
        }
        AmbientPool p = this.pool;
        float life = Easing.smoothstep(0.0f, 0.25f, p.age[i]) * (1.0f - Easing.smoothstep(p.life[i] - 0.5f, p.life[i], p.age[i]));
        float a = this.fogged(this.fade(env, i, r)) * life;
        return a > 0.004f ? a : 0.0f;
    }

    private float dot(AmbientEnv env, int i, float r) {
        if (!this.place(env, i, 0.3f)) {
            return 0.0f;
        }
        AmbientPool p = this.pool;
        float life = Easing.smoothstep(0.0f, 1.5f, p.age[i]) * (1.0f - Easing.smoothstep(p.life[i] - 2.0f, p.life[i], p.age[i]));
        float tw = 0.65f + 0.35f * (float)Math.sin(env.time * 2.3 + (double)p.e[i]);
        float a = this.fogged(this.fade(env, i, r)) * life * tw * 0.7f;
        return a > 0.004f ? a : 0.0f;
    }

    private int tail(AmbientEnv env, int i, float maxLen) {
        AmbientPool p = this.pool;
        int n = 0;
        Vfx.X[n] = this.rx;
        Vfx.Y[n] = this.ry;
        Vfx.Z[n] = this.rz;
        ++n;
        double used = 0.0;
        double lx = this.rx;
        double ly = this.ry;
        double lz = this.rz;
        for (int k = 1; k < p.filled[i] && n < 17; ++n, ++k) {
            double z;
            double dz;
            double y;
            double dy;
            int h = p.historyIndex(i, k);
            double x = p.hx[h] - env.viewX;
            double dx = x - lx;
            double seg = Math.sqrt(dx * dx + (dy = (y = p.hy[h] - env.viewY) - ly) * dy + (dz = (z = p.hz[h] - env.viewZ) - lz) * dz);
            if (used + seg >= (double)maxLen) {
                double kk = seg < 1.0E-9 ? 0.0 : ((double)maxLen - used) / seg;
                Vfx.X[n] = lx + dx * kk;
                Vfx.Y[n] = ly + dy * kk;
                Vfx.Z[n] = lz + dz * kk;
                return n + 1;
            }
            used += seg;
            Vfx.X[n] = x;
            Vfx.Y[n] = y;
            Vfx.Z[n] = z;
            lx = x;
            ly = y;
            lz = z;
        }
        return n;
    }
}

