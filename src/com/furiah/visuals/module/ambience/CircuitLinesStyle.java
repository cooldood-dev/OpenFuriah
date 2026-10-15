/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.ambience;

import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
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

final class CircuitLinesStyle
extends AmbientStyleBase {
    private static final int MAX_POINTS = 6;
    final SliderSetting traceLength;
    final SliderSetting rise;
    final SliderSetting pulseSpeed;
    final SliderSetting thickness;
    final BooleanSetting nodes;
    private final Rng shape = new Rng();
    private final float[] pu = new float[6];
    private final float[] pv = new float[6];
    private final float[] along = new float[6];
    private int points;
    private final double[] px = new double[6];
    private final double[] py = new double[6];
    private final double[] pz = new double[6];
    private double dirX;
    private double dirZ;
    private final float[] flow = new float[3];
    private double qx;
    private double qy;
    private double qz;

    CircuitLinesStyle(AmbienceModule module) {
        super(module, AmbientStyle.CIRCUIT_LINES, CircuitLinesStyle.spec());
        this.traceLength = this.setting(new SliderSetting("circuits.length", "Length", "How long each trace is.", 1.0, 6.0, 3.0, 0.25).unit(" blocks"));
        this.rise = this.setting(new SliderSetting("circuits.rise", "Rise Speed", "How fast the traces rise.", 0.0, 3.0, 1.0, 0.05).unit("\u00d7"));
        this.pulseSpeed = this.setting(new SliderSetting("circuits.pulse", "Pulse Speed", "How fast the data pulses run.", 0.2, 3.0, 1.0, 0.05).unit("\u00d7"));
        this.thickness = this.setting(new SliderSetting("circuits.thickness", "Thickness", "How thick the traces are.", 0.3, 3.0, 1.0, 0.05).unit("\u00d7"));
        this.nodes = this.setting(new BooleanSetting("circuits.nodes", "Nodes", "Dots at the ends of every trace and at its bends.", true));
    }

    private static AmbientStyleBase.Spec spec() {
        AmbientStyleBase.Spec s = new AmbientStyleBase.Spec();
        s.baseDensity = 0.0016f;
        s.nearBias = 1.25f;
        s.opacity = 90.0f;
        s.followWind = 10.0f;
        s.heightMin = 1.0f;
        s.heightMax = 10.0f;
        s.heightLimit = 40.0f;
        s.cap = 300;
        s.densityHelp = "How many traces there are.";
        return s;
    }

    @Override
    protected boolean spawn(AmbientEnv env, int i, float r, boolean fresh) {
        if (!this.randomPlace(env, i, r, 0.0f)) {
            return false;
        }
        AmbientPool p = this.pool;
        p.a[i] = this.rng.next() * 6.283f;
        p.b[i] = this.rng.next();
        float lanes = this.rng.next();
        p.d[i] = lanes < 0.4f ? 1.0f : (lanes < 0.75f ? 2.0f : 3.0f);
        p.size[i] = this.rng.range(0.7f, 1.3f);
        p.life[i] = this.rng.range(6.0f, 12.0f);
        p.age[i] = fresh ? this.rng.next() * p.life[i] * 0.6f : 0.0f;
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
        int n = i;
        p.x[n] = p.x[n] + (double)(this.flow[0] * 0.25f * sp * dt);
        int n2 = i;
        p.z[n2] = p.z[n2] + (double)(this.flow[2] * 0.25f * sp * dt);
        int n3 = i;
        p.y[n3] = p.y[n3] + (double)(0.28f * this.rise.getFloat() * sp * dt);
        return true;
    }

    private void build(int i) {
        this.shape.seed(this.pool.seed[i], 91);
        float len = this.traceLength.getFloat() * this.pool.size[i] * this.size.getFloat();
        this.dirX = Math.cos(this.pool.a[i]);
        this.dirZ = Math.sin(this.pool.a[i]);
        int bends = this.shape.next() < 0.55f ? 1 : 2;
        float bendLen = len * this.shape.range(0.12f, 0.2f);
        float runs = len - (float)bends * bendLen;
        float u = 0.0f;
        float v = 0.0f;
        float used = 0.0f;
        this.points = 0;
        this.pu[this.points] = u;
        this.pv[this.points] = v;
        this.along[this.points++] = 0.0f;
        for (int k = 0; k <= bends; ++k) {
            float run = runs * (bends == 1 ? (k == 0 ? this.shape.range(0.35f, 0.6f) : 1.0f) : (k == 0 ? this.shape.range(0.25f, 0.4f) : (k == 1 ? this.shape.range(0.2f, 0.35f) : 1.0f)));
            run = Math.min(run, len - used - (float)(bends - k) * bendLen);
            if (k == bends) {
                run = len - used;
            }
            this.pu[this.points] = u;
            this.pv[this.points] = v += run;
            this.along[this.points++] = used += run;
            if (k >= bends) continue;
            float side = this.shape.next() < 0.5f ? -1.0f : 1.0f;
            this.pu[this.points] = u += side * bendLen;
            this.pv[this.points] = v;
            this.along[this.points++] = used += bendLen;
        }
    }

    private void lane(double bx, double by, double bz, int lane, int lanes, float gap) {
        float off = ((float)lane - (float)(lanes - 1) / 2.0f) * gap;
        for (int k = 0; k < this.points; ++k) {
            float dv;
            float du;
            float l;
            float nu = 0.0f;
            float nv = 0.0f;
            float n1u = 0.0f;
            float n1v = 0.0f;
            if (k > 0 && (l = (float)Math.sqrt((du = this.pu[k] - this.pu[k - 1]) * du + (dv = this.pv[k] - this.pv[k - 1]) * dv)) > 1.0E-5f) {
                n1u = -dv / l;
                n1v = du / l;
                nu += n1u;
                nv += n1v;
            }
            if (k + 1 < this.points && (l = (float)Math.sqrt((du = this.pu[k + 1] - this.pu[k]) * du + (dv = this.pv[k + 1] - this.pv[k]) * dv)) > 1.0E-5f) {
                if (n1u == 0.0f && n1v == 0.0f) {
                    n1u = -dv / l;
                    n1v = du / l;
                }
                nu += -dv / l;
                nv += du / l;
            }
            float nl = (float)Math.sqrt(nu * nu + nv * nv);
            float ou = 0.0f;
            float ov = 0.0f;
            if (nl > 1.0E-5f) {
                float k2 = Math.max(0.5f, (nu /= nl) * n1u + (nv /= nl) * n1v);
                ou = nu * off / k2;
                ov = nv * off / k2;
            }
            double u = this.pu[k] + ou;
            double v = this.pv[k] + ov;
            this.px[k] = bx + this.dirX * u;
            this.py[k] = by + v;
            this.pz[k] = bz + this.dirZ * u;
        }
    }

    private void at(float d) {
        for (int k = 1; k < this.points; ++k) {
            if (!(d <= this.along[k]) && k != this.points - 1) continue;
            float seg = this.along[k] - this.along[k - 1];
            float t = seg <= 1.0E-5f ? 0.0f : Easing.clamp01((d - this.along[k - 1]) / seg);
            this.qx = this.px[k - 1] + (this.px[k] - this.px[k - 1]) * (double)t;
            this.qy = this.py[k - 1] + (this.py[k] - this.py[k - 1]) * (double)t;
            this.qz = this.pz[k - 1] + (this.pz[k] - this.pz[k - 1]) * (double)t;
            return;
        }
        this.qx = this.px[0];
        this.qy = this.py[0];
        this.qz = this.pz[0];
    }

    private float alpha(AmbientEnv env, int i, float r) {
        AmbientPool p = this.pool;
        float life = Easing.smoothstep(0.0f, 1.2f, p.age[i]) * (1.0f - Easing.smoothstep(p.life[i] - 1.6f, p.life[i], p.age[i]));
        return this.fogged(this.fade(env, i, r)) * life;
    }

    @Override
    void draw(AmbientEnv env) {
        int layer;
        float r = this.radius(env);
        float w = 0.026f * this.thickness.getFloat() * this.size.getFloat();
        float gap = w * 5.5f;
        float glowK = this.glowK();
        RenderState.additive();
        int n = layer = glowK > 0.0f ? 0 : 1;
        while (layer < 3) {
            for (int i = 0; i < this.pool.count; ++i) {
                float a;
                float len = this.traceLength.getFloat() * this.pool.size[i] * this.size.getFloat();
                if (!this.place(env, i, len) || (a = this.alpha(env, i, r)) <= 0.004f) continue;
                double bx = this.rx;
                double by = this.ry;
                double bz = this.rz;
                this.build(i);
                int lanes = (int)this.pool.d[i];
                for (int ln = 0; ln < lanes; ++ln) {
                    this.lane(bx, by, bz, ln, lanes, gap);
                    if (layer < 2) {
                        this.traces(layer, a, w, glowK);
                        continue;
                    }
                    this.pulses(env, i, ln, a, w);
                    if (!this.nodes.get()) continue;
                    this.dots(a, w, glowK, ln == lanes / 2);
                }
            }
            Vfx.flush();
            ++layer;
        }
    }

    private void traces(int layer, float a, float w, float glowK) {
        int tex = layer == 0 ? Textures.LINE_GLOW : Textures.LINE_CORE;
        float width = layer == 0 ? w * 5.0f : w;
        float la = layer == 0 ? a * 0.3f * glowK : a * 0.95f;
        float total = Math.max(0.01f, this.along[this.points - 1]);
        for (int k = 1; k < this.points; ++k) {
            int c0 = this.color.getColor(this.along[k - 1] / total);
            int c1 = this.color.getColor(this.along[k] / total);
            if (layer == 1) {
                c0 = Neon.tint(c0);
                c1 = Neon.tint(c1);
            }
            Vfx.line(tex, this.px[k - 1], this.py[k - 1], this.pz[k - 1], this.px[k], this.py[k], this.pz[k], width, ColorUtil.mulAlpha(c0, la), ColorUtil.mulAlpha(c1, la));
        }
    }

    private void pulses(AmbientEnv env, int i, int lane, float a, float w) {
        float dd;
        float total = this.along[this.points - 1];
        if (total <= 0.05f) {
            return;
        }
        double t = env.time * (double)this.pulseSpeed.getFloat() * 1.6 / Math.max(0.5, (double)total) + (double)this.pool.b[i] + (double)lane * 0.37;
        double ph = t % 1.0;
        float d = (float)(ph * (double)total);
        for (int s = 0; s < 4 && !((dd = d - (float)s * 0.08f) < 0.0f); ++s) {
            this.at(dd);
            int c = Neon.tint(this.color.getColor(dd / total));
            Vfx.sprite(Textures.SPARK, this.qx, this.qy, this.qz, w * (7.0f - (float)s * 1.3f), 0.0f, ColorUtil.mulAlpha(c, a * (1.0f - (float)s * 0.22f)));
        }
    }

    private void dots(float a, float w, float glowK, boolean vias) {
        for (int k = 0; k < this.points; ++k) {
            boolean end;
            boolean bl = end = k == 0 || k == this.points - 1;
            if (!end && !vias) continue;
            int c = this.color.getColor((float)k / (float)(this.points - 1));
            float s = end ? 5.5f : 3.8f;
            Vfx.sprite(Textures.SPARK, this.px[k], this.py[k], this.pz[k], w * s, 0.0f, ColorUtil.mulAlpha(Neon.tint(c), a * 0.9f));
            if (!end || !(glowK > 0.0f)) continue;
            Vfx.sprite(Textures.GLOW, this.px[k], this.py[k], this.pz[k], w * 13.0f, 0.0f, ColorUtil.mulAlpha(c, a * 0.22f * glowK));
        }
    }
}

