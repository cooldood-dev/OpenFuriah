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
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.SliderSetting;

final class WindStyle
extends AmbientStyleBase {
    private static final int TAIL = 34;
    final SliderSetting length;
    final SliderSetting thickness;
    final SliderSetting curlChance;
    final SliderSetting loopSize;
    final BooleanSetting hugTerrain;
    private final float[] flow = new float[3];
    private int blocked;
    private static final int MAX_POINTS = 72;
    private float[] cacheX = new float[0];
    private float[] cacheY = new float[0];
    private float[] cacheZ = new float[0];
    private int[] cacheN = new int[0];
    private float[] cacheA = new float[0];
    private float[] cacheFog = new float[0];
    private static final double[] SX = new double[36];
    private static final double[] SY = new double[36];
    private static final double[] SZ = new double[36];

    WindStyle(AmbienceModule module) {
        super(module, AmbientStyle.WIND, WindStyle.spec());
        this.length = this.setting(new SliderSetting("wind.length", "Length", "How long each streak's tail is.", 2.0, 6.0, 4.0, 0.25).unit(" blocks"));
        this.thickness = this.setting(new SliderSetting("wind.thickness", "Thickness", "How thick the streaks are.", 0.3, 3.0, 1.0, 0.05).unit("\u00d7"));
        this.curlChance = this.setting(new SliderSetting("wind.curl", "Curl Chance", "How many streaks curl into a loop on their way.", 0.0, 100.0, 30.0, 5.0).unit("%"));
        this.loopSize = this.setting(new SliderSetting("wind.loop", "Loop Size", "How big the loops are.", 0.3, 2.5, 0.9, 0.05).unit(" blocks"));
        this.hugTerrain = this.setting(new BooleanSetting("wind.hug", "Hug Terrain", "Streaks follow the ground's height as they travel (off: they keep their height and rise over what is in the way).", true));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.baseDensity = 0.005f;
        s.nearBias = 1.3f;
        s.opacity = 75.0f;
        s.followWind = 100.0f;
        s.heightMin = 0.5f;
        s.heightMax = 6.0f;
        s.heightLimit = 30.0f;
        s.cap = 400;
        s.tail = 34;
        s.onByDefault = true;
        s.collides = null;
        s.densityHelp = "How many streaks there are.";
        return s;
    }

    @Override
    protected boolean spawn(AmbientEnv env, int i, float r, boolean fresh) {
        if (!this.randomPlace(env, i, r, 0.0f)) {
            return false;
        }
        this.setUp(env, i);
        return true;
    }

    private void setUp(AmbientEnv env, int i) {
        AmbientPool p = this.pool;
        p.a[i] = this.rng.next() * 6.283f;
        p.size[i] = this.rng.range(5.0f, 15.0f);
        p.b[i] = (double)(this.rng.next() * 100.0f) < this.curlChance.get() ? this.rng.range(0.25f, 0.7f) : -1.0f;
        p.c[i] = -1.0f;
        p.d[i] = Double.isNaN(p.ground[i]) ? 2.0f : (float)(p.y[i] - p.ground[i]);
        p.e[i] = 0.0f;
        p.life[i] = this.rng.range(0.8f, 1.25f);
        p.age[i] = 0.0f;
        int n = i;
        p.flags[n] = p.flags[n] & 1;
        p.vz[i] = 0.0f;
        p.vy[i] = 0.0f;
        p.vx[i] = 0.0f;
    }

    @Override
    protected void beforeUpdate(AmbientEnv env, float r) {
        double g0;
        if (!env.wind.gustStarted || this.pool.count < 6 || this.presence < 0.5f) {
            return;
        }
        int n = Math.min(this.pool.count / 3, 4 + this.rng.nextInt(4));
        double ang = (double)this.rng.signed() * 0.9;
        double along = -r * this.rng.range(0.15f, 0.45f);
        double cx = env.camX + (double)env.wind.dirX * along + (double)(-env.wind.dirZ * r) * 0.35 * Math.sin(ang);
        double cz = env.camZ + (double)env.wind.dirZ * along + (double)(env.wind.dirX * r) * 0.35 * Math.sin(ang);
        float spacing = this.rng.range(0.6f, 1.1f);
        double d = g0 = env.outdoorsOnly ? env.groundAt(cx, cz) : env.floorBelow(cx, env.camY + 2.0, cz, 16);
        if (Double.isNaN(g0)) {
            return;
        }
        float h0 = this.lowest() + (this.highest() - this.lowest()) * this.rng.range(0.2f, 0.7f);
        for (int k = 0; k < n; ++k) {
            double y;
            double g;
            int oldest = -1;
            float best = -1.0f;
            for (int j = 0; j < this.pool.count; ++j) {
                if ((this.pool.flags[j] & 1) != 0 || (this.pool.flags[j] & 2) != 0 || !(this.pool.age[j] > best)) continue;
                best = this.pool.age[j];
                oldest = j;
            }
            if (oldest < 0) break;
            double side = ((double)k - (double)(n - 1) / 2.0) * (double)spacing;
            double x = cx - (double)env.wind.dirZ * side - (double)(env.wind.dirX * (float)k) * 0.4;
            double z = cz + (double)env.wind.dirX * side - (double)(env.wind.dirZ * (float)k) * 0.4;
            double d2 = g = env.outdoorsOnly ? env.groundAt(x, z) : g0;
            if (Double.isNaN(g) || env.solidAt(x, y = g + (double)h0 + (double)k * 0.12, z)) continue;
            this.pool.teleport(oldest, x, y, z);
            this.pool.ground[oldest] = g;
            this.pool.fadeIn[oldest] = 0.0f;
            this.setUp(env, oldest);
            this.pool.b[oldest] = -1.0f;
            this.pool.size[oldest] = this.rng.range(10.0f, 16.0f);
            int n2 = oldest;
            this.pool.flags[n2] = this.pool.flags[n2] | 2;
        }
        int j = 0;
        while (j < this.pool.count) {
            int n3 = j++;
            this.pool.flags[n3] = this.pool.flags[n3] & 0xFFFFFFFD;
        }
    }

    @Override
    protected boolean step(AmbientEnv env, int i, float r, float dt) {
        AmbientPool p = this.pool;
        float sp = this.speed.getFloat();
        if (p.e[i] > 0.0f) {
            int n = i;
            p.e[n] = p.e[n] + dt / 0.45f;
            double ex = p.x[i] + (double)(p.vx[i] * dt * 0.4f);
            double ey = p.y[i] + (double)(p.vy[i] * dt * 0.4f);
            double ez = p.z[i] + (double)(p.vz[i] * dt * 0.4f);
            if (!env.solidAt(ex, ey, ez)) {
                p.x[i] = ex;
                p.y[i] = ey;
                p.z[i] = ez;
            }
            return p.e[i] < 1.0f;
        }
        this.windAt(env, i, this.followWind.getFloat() / 100.0f, this.flow);
        float vx = this.flow[0];
        float vy = this.flow[1] * 0.5f;
        float vz = this.flow[2];
        float hs = (float)Math.sqrt(vx * vx + vz * vz);
        float min = 2.2f;
        if (hs < min) {
            vx += env.wind.dirX * (min - hs);
            vz += env.wind.dirZ * (min - hs);
            hs = min;
        }
        float mul = p.life[i] * sp * (0.85f + 0.3f * env.wind.gustAmount());
        vx *= mul;
        vy *= mul;
        hs *= mul;
        float sway = 0.28f * (float)Math.sin(p.age[i] * 0.9f * sp + p.a[i]);
        float cos = (float)Math.cos(sway);
        float sin = (float)Math.sin(sway);
        float nvx = vx * cos - (vz *= mul) * sin;
        float nvz = vx * sin + vz * cos;
        vx = nvx;
        vz = nvz;
        vy += 0.35f * (float)Math.sin(p.age[i] * 1.3f * sp + p.a[i] * 2.1f);
        float traveled = p.age[i] * hs;
        if (p.b[i] >= 0.0f && p.c[i] < 0.0f && traveled >= p.b[i] * p.size[i]) {
            p.c[i] = 0.0f;
        }
        if (p.c[i] >= 0.0f) {
            float radius = this.loopSize.getFloat() * this.size.getFloat();
            float loopTime = (float)(Math.PI * 2 * (double)radius / (double)Math.max(0.5f, hs));
            int n = i;
            p.c[n] = p.c[n] + dt / Math.max(0.25f, loopTime);
            if (p.c[i] >= 1.0f) {
                p.c[i] = -2.0f;
            } else {
                float t = p.c[i];
                float turn = (float)(Math.PI * 2 * (double)(t * t * (3.0f - 2.0f * t)));
                float dirX = vx / hs;
                float dirZ = vz / hs;
                float c = (float)Math.cos(turn);
                float s = (float)Math.sin(turn);
                vx = dirX * hs * c;
                vz = dirZ * hs * c;
                vy = vy * 0.3f + hs * s;
            }
        }
        double nx = p.x[i] + (double)(vx * dt);
        double nz = p.z[i] + (double)(vz * dt);
        double ny = p.y[i] + (double)(vy * dt);
        if (this.hugTerrain.get() && p.c[i] < 0.0f) {
            double g;
            double d = g = env.outdoorsOnly ? env.groundAt(nx, nz) : p.ground[i];
            if (!Double.isNaN(g)) {
                double ahead = g;
                if (env.outdoorsOnly && hs > 0.01f) {
                    double ux = vx / hs;
                    double uz = vz / hs;
                    for (int k = 1; k <= 5; ++k) {
                        double ga = env.groundAt(nx + ux * (double)k, nz + uz * (double)k);
                        if (Double.isNaN(ga) || !(ga > ahead) || !(ga - g <= 4.0)) continue;
                        ahead = ga;
                    }
                }
                double want = ahead + (double)p.d[i];
                double dy = (want - ny) * Math.min(1.0, (double)dt * (want > ny ? 5.0 : 2.5));
                ny += Math.max((double)(-hs * dt) * 0.5, Math.min((double)(hs * dt) * 0.85, dy));
                p.ground[i] = g;
            }
        }
        if (env.solidAt(nx, ny, nz)) {
            if (!env.solidAt(nx, ny + 1.0, nz)) {
                ny = Math.floor(ny) + 1.05;
                int n = i;
                p.d[n] = p.d[n] + 0.5f;
            } else {
                p.e[i] = 0.001f;
                ++this.blocked;
                return true;
            }
        }
        p.vx[i] = vx;
        p.vy[i] = (float)((ny - p.y[i]) / (double)dt);
        p.vz[i] = vz;
        p.x[i] = nx;
        p.y[i] = ny;
        p.z[i] = nz;
        if (traveled >= p.size[i]) {
            p.e[i] = 0.001f;
        }
        return true;
    }

    @Override
    void draw(AmbientEnv env) {
        int i;
        float glowK = this.glowK();
        float r = this.radius(env);
        int n = this.pool.count;
        if (this.cacheN.length < this.pool.capacity) {
            int cap = this.pool.capacity;
            this.cacheX = new float[cap * 72];
            this.cacheY = new float[cap * 72];
            this.cacheZ = new float[cap * 72];
            this.cacheN = new int[cap];
            this.cacheA = new float[cap];
            this.cacheFog = new float[cap];
        }
        float len = this.length.getFloat() * this.size.getFloat();
        for (i = 0; i < n; ++i) {
            int pts;
            float a;
            this.cacheN[i] = 0;
            if (!this.place(env, i, len) || (a = this.fade(env, i, r) * (1.0f - Easing.smoothstep(0.0f, 1.0f, this.pool.e[i]))) <= 0.003f || this.fogK >= 1.0f || (pts = this.points(env, i, len, this.dist < 12.0f ? 0 : (this.dist < 22.0f ? 1 : 2))) < 2) continue;
            int o = i * 72;
            for (int k = 0; k < pts; ++k) {
                this.cacheX[o + k] = (float)Vfx.X[k];
                this.cacheY[o + k] = (float)Vfx.Y[k];
                this.cacheZ[o + k] = (float)Vfx.Z[k];
            }
            this.cacheN[i] = pts;
            this.cacheA[i] = a;
            this.cacheFog[i] = this.fogK;
        }
        if (glowK > 0.0f) {
            RenderState.additive();
            for (i = 0; i < n; ++i) {
                this.streak(env, i, 0, glowK);
            }
            Vfx.flush();
        }
        RenderState.translucent(false);
        for (i = 0; i < n; ++i) {
            this.streak(env, i, 1, glowK);
        }
        Vfx.flush();
        RenderState.additive();
        for (i = 0; i < n; ++i) {
            this.streak(env, i, 2, glowK);
        }
        Vfx.flush();
    }

    private void streak(AmbientEnv env, int i, int layer, float glowK) {
        int tex;
        float alphaK;
        float widthK;
        int n = this.cacheN[i];
        if (n < 2) {
            return;
        }
        float a = this.cacheA[i];
        this.fogK = this.cacheFog[i];
        int o = i * 72;
        for (int k = 0; k < n; ++k) {
            Vfx.X[k] = this.cacheX[o + k];
            Vfx.Y[k] = this.cacheY[o + k];
            Vfx.Z[k] = this.cacheZ[o + k];
        }
        float w0 = 0.1f * this.thickness.getFloat() * this.size.getFloat();
        switch (layer) {
            case 0: {
                widthK = 4.0f;
                alphaK = 0.3f * glowK;
                tex = Textures.LINE_GLOW;
                break;
            }
            case 1: {
                widthK = 1.0f;
                alphaK = 0.75f;
                tex = Textures.LINE_GLOW;
                break;
            }
            default: {
                widthK = 0.34f;
                alphaK = 1.0f;
                tex = Textures.LINE_CORE;
            }
        }
        for (int k = 0; k < n; ++k) {
            float t = (float)k / (float)(n - 1);
            float taper = (float)Math.pow(1.0f - t, 0.75) * Easing.smoothstep(0.0f, 0.06f, t + 0.02f);
            Vfx.W[k] = w0 * widthK * Math.max(0.05f, taper);
            int c = this.color.getColor(t);
            if (layer == 2) {
                c = Neon.tint(c);
            }
            float fa = a * alphaK * (float)Math.pow(1.0f - t, 1.4);
            if (layer == 1) {
                c = this.fogColor(env, this.lit(env, c));
            } else {
                fa = this.fogged(fa);
            }
            Vfx.C[k] = ColorUtil.mulAlpha(c, Math.min(1.0f, fa));
        }
        Vfx.ribbon(tex, 0, n, false);
    }

    private int points(AmbientEnv env, int i, float maxLen, int detail) {
        AmbientPool p = this.pool;
        int filled = p.filled[i];
        if (filled < 1) {
            return 0;
        }
        int samples = 0;
        WindStyle.SX[samples] = this.rx;
        WindStyle.SY[samples] = this.ry;
        WindStyle.SZ[samples] = this.rz;
        ++samples;
        int stride = detail >= 2 ? 2 : 1;
        for (int k = 1; k < filled && samples < SX.length; ++samples, k += stride) {
            int h = p.historyIndex(i, k);
            WindStyle.SX[samples] = p.hx[h] - env.viewX;
            WindStyle.SY[samples] = p.hy[h] - env.viewY;
            WindStyle.SZ[samples] = p.hz[h] - env.viewZ;
        }
        int n = 0;
        double used = 0.0;
        double lx = SX[0];
        double ly = SY[0];
        double lz = SZ[0];
        Vfx.X[n] = lx;
        Vfx.Y[n] = ly;
        Vfx.Z[n] = lz;
        ++n;
        int s = 0;
        while (s + 1 < samples && n < 69) {
            int s0 = Math.max(0, s - 1);
            int s2 = s + 1;
            int s3 = Math.min(samples - 1, s + 2);
            double gx = SX[s2] - SX[s];
            double gy = SY[s2] - SY[s];
            double gz = SZ[s2] - SZ[s];
            double gap = gx * gx + gy * gy + gz * gz;
            int subs = detail > 0 ? 1 : (gap > 0.12249999999999998 ? 3 : (gap > 0.0225 ? 2 : 1));
            for (int sub = 1; sub <= subs; ++sub) {
                double z;
                double dz;
                double y;
                double dy;
                float t = (float)sub / (float)subs;
                double x = WindStyle.cr(SX[s0], SX[s], SX[s2], SX[s3], t);
                double dx = x - lx;
                double seg = Math.sqrt(dx * dx + (dy = (y = WindStyle.cr(SY[s0], SY[s], SY[s2], SY[s3], t)) - ly) * dy + (dz = (z = WindStyle.cr(SZ[s0], SZ[s], SZ[s2], SZ[s3], t)) - lz) * dz);
                if (used + seg >= (double)maxLen) {
                    double k = seg < 1.0E-9 ? 0.0 : ((double)maxLen - used) / seg;
                    Vfx.X[n] = lx + dx * k;
                    Vfx.Y[n] = ly + dy * k;
                    Vfx.Z[n] = lz + dz * k;
                    return n + 1;
                }
                used += seg;
                Vfx.X[n] = x;
                Vfx.Y[n] = y;
                Vfx.Z[n] = z;
                ++n;
                lx = x;
                ly = y;
                lz = z;
            }
            ++s;
        }
        return n;
    }

    private static double cr(double p0, double p1, double p2, double p3, float t) {
        float t2 = t * t;
        float t3 = t2 * t;
        return 0.5 * (2.0 * p1 + (-p0 + p2) * (double)t + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * (double)t2 + (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * (double)t3);
    }

    int blockedForTest() {
        return this.blocked;
    }
}

