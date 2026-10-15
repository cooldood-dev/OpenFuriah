/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.fx.physics.BlockCollider;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.module.kill.SkinDust;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class ShatterStyle
extends KillStyleBase {
    private static final int MAX_SHARDS = 160;
    private static final int CRACKS = 9;
    private static final int CRACK_POINTS = 7;
    private final SliderSetting shards;
    private final SliderSetting freeze;
    private final SliderSetting spread;
    private final double[] m = new double[9];

    public ShatterStyle(KillEffectsModule module) {
        super(module, KillStyle.SHATTER, new ColorSetting("shatter.color", "Ice", "Color of the ice, its shine and the cracks.", -5708545));
        this.shards = this.setting(new SliderSetting("shatter.shards", "Shard Count", "How many shards the body breaks into.", 0.5, 2.0, 1.0, 0.05).unit("x"));
        this.freeze = this.setting(new SliderSetting("shatter.freeze", "Freeze Time", "How long the body stands frozen before it bursts.", 0.2, 1.5, 0.6, 0.05).unit(" s"));
        this.spread = this.setting(new SliderSetting("shatter.spread", "Spread", "How far the shards fly.", 0.5, 2.0, 1.0, 0.05).unit("x"));
    }

    private float freezeTime(KillFx fx) {
        return this.freeze.getFloat() * (fx.crit ? 0.8f : 1.0f);
    }

    @Override
    public float seconds(KillFx fx) {
        return this.freezeTime(fx) + 1.9f;
    }

    @Override
    public void start(KillFx fx) {
        State s = new State();
        fx.data = s;
        Rng rng = fx.rng;
        double dx = fx.ctx.dirX;
        double dz = fx.ctx.dirZ;
        double hl = Math.sqrt(dx * dx + dz * dz);
        if (hl < 1.0E-4) {
            dx = 0.0;
            dz = 1.0;
            hl = 1.0;
        }
        double sx = -(dz /= hl);
        double sz = dx /= hl;
        double frontX = fx.ctx.feetX - dx * 0.17;
        double frontZ = fx.ctx.feetZ - dz * 0.17;
        double startY = Math.max(fx.ctx.feetY + 0.4, Math.min(fx.ctx.feetY + 1.7, fx.ctx.impactY));
        double startS = (fx.ctx.impactX - fx.ctx.feetX) * sx + (fx.ctx.impactZ - fx.ctx.feetZ) * sz;
        startS = Math.max(-0.3, Math.min(0.3, startS));
        for (int k = 0; k < 9; ++k) {
            double ang = (double)k * 0.6981317007977318 + (double)rng.signed() * 0.3;
            double u = startS;
            double v = startY;
            for (int i = 0; i < 7; ++i) {
                int o = k * 7 + i;
                s.cx[o] = frontX + sx * u;
                s.cy[o] = v;
                s.cz[o] = frontZ + sz * u;
                double step = 0.12 + (double)rng.next() * 0.1;
                u = Math.max(-0.42, Math.min(0.42, u + Math.cos(ang += (double)rng.signed() * 0.6) * step * 0.6));
                v = Math.max(fx.ctx.feetY + 0.05, Math.min(fx.ctx.feetY + 1.95, v + Math.sin(ang) * step));
            }
            s.crackDelay[k] = rng.next() * 0.25f;
        }
        s.dust.sample(fx, fx.count(70.0f * this.shards.getFloat(), true), null);
        s.count = s.dust.count;
        for (int i = 0; i < s.count; ++i) {
            float axl;
            s.size[i] = (0.07f + rng.next() * 0.1f) * fx.size * (float)Math.sqrt(1.0 / Math.max(0.5, (double)this.shards.getFloat()));
            for (int c = 0; c < 3; ++c) {
                double a = (double)c * 2.1 + (double)rng.signed() * 0.6;
                double r = 0.6 + (double)rng.next() * 0.6;
                s.shape[i * 6 + c * 2] = (float)(Math.cos(a) * r);
                s.shape[i * 6 + c * 2 + 1] = (float)(Math.sin(a) * r);
            }
            do {
                s.ax[i] = rng.signed();
                s.ay[i] = rng.signed();
                s.az[i] = rng.signed();
            } while ((axl = (float)Math.sqrt(s.ax[i] * s.ax[i] + s.ay[i] * s.ay[i] + s.az[i] * s.az[i])) < 0.1f);
            int n = i;
            s.ax[n] = s.ax[n] / axl;
            int n2 = i;
            s.ay[n2] = s.ay[n2] / axl;
            int n3 = i;
            s.az[n3] = s.az[n3] / axl;
            s.angle[i] = rng.next() * 6.28f;
            s.landed[i] = -1.0f;
        }
    }

    private void burst(KillFx fx, State s) {
        int i;
        s.burst = true;
        Rng rng = fx.rng;
        double k = (double)this.spread.getFloat() * (fx.crit ? 1.35 : 1.0) * (fx.preview ? 0.45 : 1.0);
        for (i = 0; i < s.count; ++i) {
            s.x[i] = fx.ctx.feetX + (double)s.dust.x[i];
            s.y[i] = fx.ctx.feetY + (double)s.dust.y[i];
            s.z[i] = fx.ctx.feetZ + (double)s.dust.z[i];
            double ox = s.x[i] - fx.ctx.impactX;
            double oy = s.y[i] - fx.ctx.impactY;
            double oz = s.z[i] - fx.ctx.impactZ;
            double ol = Math.max(0.1, Math.sqrt(ox * ox + oy * oy + oz * oz));
            double speed = (2.5 + (double)rng.next() * 3.5) * k;
            s.vx[i] = (float)((fx.ctx.dirX * 0.75 + ox / ol * 0.5 + (double)rng.signed() * 0.3) * speed);
            s.vy[i] = (float)((Math.max(-0.2, fx.ctx.dirY) * 0.5 + oy / ol * 0.4 + 0.35 + (double)rng.next() * 0.3) * speed);
            s.vz[i] = (float)((fx.ctx.dirZ * 0.75 + oz / ol * 0.5 + (double)rng.signed() * 0.3) * speed);
            s.spin[i] = rng.signed() * 14.0f;
        }
        if (!fx.lod) {
            for (i = 0; i < fx.count(30.0f, true); ++i) {
                fx.particles.spawn(5, fx.ctx.midX() + (double)rng.signed() * 0.3, fx.ctx.midY() + (double)rng.signed() * 0.8, fx.ctx.midZ() + (double)rng.signed() * 0.3, (float)(fx.ctx.dirX * 2.0 + (double)(rng.signed() * 2.0f)), rng.next() * 2.0f, (float)(fx.ctx.dirZ * 2.0 + (double)(rng.signed() * 2.0f)), 0.5f + rng.next() * 0.4f, (0.07f + rng.next() * 0.06f) * fx.size).drag(2.0f).color(this.color, rng.next()).alpha(fx.opacity).flags(2);
            }
            for (i = 0; i < 8; ++i) {
                fx.particles.spawn(8, fx.ctx.midX() + (double)rng.signed() * 0.3, fx.ctx.midY() + (double)rng.signed() * 0.7, fx.ctx.midZ() + (double)rng.signed() * 0.3, (float)(fx.ctx.dirX * 1.2 + (double)rng.signed() * 0.5), 0.3f + rng.next() * 0.4f, (float)(fx.ctx.dirZ * 1.2 + (double)rng.signed() * 0.5), 0.9f, (0.3f + rng.next() * 0.3f) * fx.size).end(0.8f * fx.size).drag(1.5f).color(ColorUtil.lerp(-1, this.color.getColor(0.5f), 0.4f)).alpha(0.45f * fx.opacity);
            }
        }
    }

    @Override
    public void update(KillFx fx, float dt) {
        State s = (State)fx.data;
        if (!s.burst && fx.t >= this.freezeTime(fx)) {
            this.burst(fx, s);
        }
        if (!s.burst) {
            return;
        }
        BlockCollider world = fx.collider();
        for (int i = 0; i < s.count; ++i) {
            if (s.landed[i] >= 0.0f) continue;
            int n = i;
            s.vy[n] = s.vy[n] - 18.0f * dt;
            float drag = 1.0f - 0.4f * dt;
            int n2 = i;
            s.vx[n2] = s.vx[n2] * drag;
            int n3 = i;
            s.vz[n3] = s.vz[n3] * drag;
            double nx = s.x[i] + (double)(s.vx[i] * dt);
            double ny = s.y[i] + (double)(s.vy[i] * dt);
            double nz = s.z[i] + (double)(s.vz[i] * dt);
            if (world.solid(nx, ny, nz)) {
                if (!world.solid(nx, s.y[i], nz)) {
                    ny = s.y[i];
                    if (s.vy[i] < -1.8f) {
                        int n4 = i;
                        s.vy[n4] = s.vy[n4] * -0.28f;
                        int n5 = i;
                        s.vx[n5] = s.vx[n5] * 0.6f;
                        int n6 = i;
                        s.vz[n6] = s.vz[n6] * 0.6f;
                        int n7 = i;
                        s.spin[n7] = s.spin[n7] * 0.5f;
                    } else {
                        s.landed[i] = fx.t;
                        s.vz[i] = 0.0f;
                        s.vy[i] = 0.0f;
                        s.vx[i] = 0.0f;
                    }
                } else {
                    nx = s.x[i];
                    nz = s.z[i];
                    int n8 = i;
                    s.vx[n8] = s.vx[n8] * -0.3f;
                    int n9 = i;
                    s.vz[n9] = s.vz[n9] * -0.3f;
                }
            }
            s.x[i] = nx;
            s.y[i] = ny;
            s.z[i] = nz;
            int n10 = i;
            s.angle[n10] = s.angle[n10] + s.spin[i] * dt;
        }
    }

    @Override
    public void render(KillFx fx, FxFrame f) {
        State s = (State)fx.data;
        float t = fx.t;
        float a = fx.alpha();
        float fz = this.freezeTime(fx);
        if (!s.burst) {
            int iceColor;
            float ice = Easing.smoothstep(0.0f, Math.min(0.25f, fz * 0.5f), t);
            fx.look.tint = iceColor = ColorUtil.lerp(-8402689, this.color.getColor(0.5f) | 0xFF000000, 0.25f);
            fx.look.tintAmount = 0.9f * ice;
            float shine = Easing.clamp01((t - fz * 0.15f) / (fz * 0.55f));
            float band = (float)Math.exp(-Math.pow((shine - 0.5f) * 5.0f, 2.0));
            fx.look.glow = ColorUtil.lerp(-2559233, iceColor, 0.4f);
            fx.look.glowAmount = 0.42f * ice + 0.4f * band * (shine > 0.0f && shine < 1.0f ? 1.0f : 0.0f);
            fx.drawBody(f);
            fx.look.glowAmount = 0.0f;
            RenderState.additive();
            if (shine > 0.0f && shine < 1.0f) {
                double gx = fx.ctx.midX() + Vfx.camera().rightX * ((double)shine - 0.5) * 0.9;
                double gy = fx.ctx.feetY + 0.2 + (double)shine * 1.7;
                double gz = fx.ctx.midZ() + Vfx.camera().rightZ * ((double)shine - 0.5) * 0.9;
                Vfx.sprite(Textures.FLARE, f.rx(gx), f.ry(gy), f.rz(gz), 0.9 * (double)fx.size, t * 3.0f, ShatterStyle.alpha(-1, 0.8f * a * band));
            }
            this.drawCracks(fx, f, s, Easing.clamp01((t - fz * 0.3f) / (fz * 0.65f)), a);
            return;
        }
        this.drawShards(fx, f, s, a);
    }

    private void drawCracks(KillFx fx, FxFrame f, State s, float grow, float a) {
        if (grow <= 0.0f) {
            return;
        }
        int offset = 0;
        for (int k = 0; k < 9; ++k) {
            int i;
            float g = Easing.clamp01((grow - s.crackDelay[k]) / (1.0f - s.crackDelay[k]));
            if (g <= 0.0f) continue;
            float reach = g * 6.0f;
            int full = (int)reach;
            int n = 0;
            for (i = 0; i <= full && i < 7; ++i) {
                int o = k * 7 + i;
                Vfx.X[offset + n] = f.rx(s.cx[o]);
                Vfx.Y[offset + n] = f.ry(s.cy[o]);
                Vfx.Z[offset + n] = f.rz(s.cz[o]);
                ++n;
            }
            if (full + 1 < 7 && reach > (float)full) {
                int o = k * 7 + full;
                float u = reach - (float)full;
                Vfx.X[offset + n] = f.rx(s.cx[o] + (s.cx[o + 1] - s.cx[o]) * (double)u);
                Vfx.Y[offset + n] = f.ry(s.cy[o] + (s.cy[o + 1] - s.cy[o]) * (double)u);
                Vfx.Z[offset + n] = f.rz(s.cz[o] + (s.cz[o + 1] - s.cz[o]) * (double)u);
                ++n;
            }
            if (n < 2) continue;
            for (i = 0; i < n; ++i) {
                Vfx.W[offset + i] = (float)(0.035 * (double)fx.size * (double)(1.0f - 0.6f * (float)i / (float)n));
                Vfx.C[offset + i] = ShatterStyle.alpha(ColorUtil.lerp(-1, this.color.getColor(0.5f), 0.35f), a);
            }
            Neon.add(offset, n, false);
            offset += n;
        }
        Neon.flush(0.6f, 1.0f, 1.0f);
    }

    private void drawShards(KillFx fx, FxFrame f, State s, float a) {
        double z0;
        double y0;
        double x0;
        double sz;
        float alpha;
        float fade;
        int i;
        RenderState.translucent(true);
        float end = 1.0f - Easing.smoothstep(fx.styleSeconds - 0.5f, fx.styleSeconds, fx.t);
        for (i = 0; i < s.count; ++i) {
            fade = s.landed[i] < 0.0f ? 1.0f : 1.0f - Easing.smoothstep(0.4f, 1.2f, fx.t - s.landed[i]);
            alpha = a * fade * end;
            if (alpha <= 0.01f) continue;
            ShatterStyle.axisAngle(s.ax[i], s.ay[i], s.az[i], s.angle[i], this.m);
            sz = s.size[i];
            x0 = s.x[i];
            y0 = s.y[i];
            z0 = s.z[i];
            double px0 = x0 + (this.m[0] * (double)s.shape[i * 6] + this.m[1] * (double)s.shape[i * 6 + 1]) * sz;
            double py0 = y0 + (this.m[3] * (double)s.shape[i * 6] + this.m[4] * (double)s.shape[i * 6 + 1]) * sz;
            double pz0 = z0 + (this.m[6] * (double)s.shape[i * 6] + this.m[7] * (double)s.shape[i * 6 + 1]) * sz;
            double px1 = x0 + (this.m[0] * (double)s.shape[i * 6 + 2] + this.m[1] * (double)s.shape[i * 6 + 3]) * sz;
            double py1 = y0 + (this.m[3] * (double)s.shape[i * 6 + 2] + this.m[4] * (double)s.shape[i * 6 + 3]) * sz;
            double pz1 = z0 + (this.m[6] * (double)s.shape[i * 6 + 2] + this.m[7] * (double)s.shape[i * 6 + 3]) * sz;
            double px2 = x0 + (this.m[0] * (double)s.shape[i * 6 + 4] + this.m[1] * (double)s.shape[i * 6 + 5]) * sz;
            double py2 = y0 + (this.m[3] * (double)s.shape[i * 6 + 4] + this.m[4] * (double)s.shape[i * 6 + 5]) * sz;
            double pz2 = z0 + (this.m[6] * (double)s.shape[i * 6 + 4] + this.m[7] * (double)s.shape[i * 6 + 5]) * sz;
            int skin = s.dust.color[i] | 0xFF000000;
            int c0 = ShatterStyle.alpha(ColorUtil.lerp(skin, -1, 0.45f), alpha * 0.95f);
            int c1 = ShatterStyle.alpha(ColorUtil.lerp(skin, this.color.getColor(0.5f), 0.15f), alpha * 0.9f);
            int c2 = ShatterStyle.alpha(ColorUtil.lerp(skin, -16777216, 0.2f), alpha * 0.9f);
            Vfx.triangle(f.rx(px0), f.ry(py0), f.rz(pz0), f.rx(px1), f.ry(py1), f.rz(pz1), f.rx(px2), f.ry(py2), f.rz(pz2), c0, c1, c2);
        }
        Vfx.flush();
        RenderState.additive();
        for (i = 0; i < s.count; ++i) {
            fade = s.landed[i] < 0.0f ? 1.0f : 1.0f - Easing.smoothstep(0.4f, 1.2f, fx.t - s.landed[i]);
            alpha = a * fade * end * (0.35f + 0.65f * (float)Math.abs(Math.sin(s.angle[i])));
            if (alpha <= 0.02f) continue;
            ShatterStyle.axisAngle(s.ax[i], s.ay[i], s.az[i], s.angle[i], this.m);
            sz = s.size[i];
            x0 = s.x[i];
            y0 = s.y[i];
            z0 = s.z[i];
            double ax = x0 + (this.m[0] * (double)s.shape[i * 6] + this.m[1] * (double)s.shape[i * 6 + 1]) * sz;
            double ay = y0 + (this.m[3] * (double)s.shape[i * 6] + this.m[4] * (double)s.shape[i * 6 + 1]) * sz;
            double az = z0 + (this.m[6] * (double)s.shape[i * 6] + this.m[7] * (double)s.shape[i * 6 + 1]) * sz;
            double bx = x0 + (this.m[0] * (double)s.shape[i * 6 + 2] + this.m[1] * (double)s.shape[i * 6 + 3]) * sz;
            double by = y0 + (this.m[3] * (double)s.shape[i * 6 + 2] + this.m[4] * (double)s.shape[i * 6 + 3]) * sz;
            double bz = z0 + (this.m[6] * (double)s.shape[i * 6 + 2] + this.m[7] * (double)s.shape[i * 6 + 3]) * sz;
            Vfx.line(Textures.LINE_CORE, f.rx(ax), f.ry(ay), f.rz(az), f.rx(bx), f.ry(by), f.rz(bz), 0.012 * (double)fx.size, ShatterStyle.alpha(-1, alpha), ShatterStyle.alpha(this.color.getColor(0.5f), alpha * 0.5f));
        }
    }

    private static void axisAngle(double x, double y, double z, double angle, double[] out) {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        double t = 1.0 - c;
        out[0] = t * x * x + c;
        out[1] = t * x * y - s * z;
        out[2] = t * x * z + s * y;
        out[3] = t * x * y + s * z;
        out[4] = t * y * y + c;
        out[5] = t * y * z - s * x;
        out[6] = t * x * z - s * y;
        out[7] = t * y * z + s * x;
        out[8] = t * z * z + c;
    }

    private static final class State {
        final SkinDust dust = new SkinDust(160);
        final double[] x = new double[160];
        final double[] y = new double[160];
        final double[] z = new double[160];
        final float[] vx = new float[160];
        final float[] vy = new float[160];
        final float[] vz = new float[160];
        final float[] ax = new float[160];
        final float[] ay = new float[160];
        final float[] az = new float[160];
        final float[] angle = new float[160];
        final float[] spin = new float[160];
        final float[] size = new float[160];
        final float[] shape = new float[960];
        final float[] landed = new float[160];
        int count;
        boolean burst;
        final double[] cx = new double[63];
        final double[] cy = new double[63];
        final double[] cz = new double[63];
        final float[] crackDelay = new float[9];

        private State() {
        }
    }
}

