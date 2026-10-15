/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.WarpShell;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Distortion;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class BlackHoleStyle
extends KillStyleBase {
    private static final float FORM = 0.35f;
    private static final float COLLAPSE = 0.22f;
    private static final int STREAKS = 14;
    private static final int STREAK_POINTS = 10;
    private final SliderSetting holeSize = this.setting(new SliderSetting("blackhole.size", "Size", "How big the hole grows.", 0.5, 2.0, 1.0, 0.05).unit("x"));
    private final SliderSetting pull = this.setting(new SliderSetting("blackhole.pull", "Pull Time", "How long it takes to swallow the body.", 0.6, 2.5, 1.3, 0.05).unit(" s"));
    private final ColorSetting ringColor = this.setting(new ColorSetting("blackhole.ring", "Ring Color", "Color of the accretion ring.", -26052).secondary());

    public BlackHoleStyle(KillEffectsModule module) {
        super(module, KillStyle.BLACK_HOLE, new ColorSetting("blackhole.color", "Glow", "Color of the light falling in and the flash.", -4948737));
    }

    private float pullTime(KillFx fx) {
        return this.pull.getFloat() * (fx.crit ? 0.85f : 1.0f);
    }

    @Override
    public float seconds(KillFx fx) {
        return 0.35f + this.pullTime(fx) + 0.22f + 0.9f;
    }

    private double radius(KillFx fx) {
        return 0.28 * (double)this.holeSize.getFloat() * (double)fx.size * (fx.crit ? 1.3 : 1.0);
    }

    @Override
    public void start(KillFx fx) {
        State s = new State();
        fx.data = s;
        s.hx = fx.ctx.feetX - fx.ctx.dirX * 0.1;
        s.hy = fx.ctx.feetY + 1.15;
        s.hz = fx.ctx.feetZ - fx.ctx.dirZ * 0.1;
        float[] order = new float[]{0.28f, 0.4f, 0.03f, 0.08f, 0.15f, 0.21f};
        for (int i = 0; i < 6; ++i) {
            s.start[i] = order[i] + fx.rng.next() * 0.04f;
            s.turn[i] = fx.rng.signed() * 5.0f;
        }
        for (int k = 0; k < 14; ++k) {
            s.streakAngle[k] = fx.rng.next() * 6.2832f;
            s.streakStart[k] = fx.rng.next() * 0.85f;
            s.streakRadius[k] = 1.6f + fx.rng.next() * 1.4f;
        }
    }

    private float pulling(KillFx fx) {
        return Easing.clamp01((fx.t - 0.35f) / this.pullTime(fx));
    }

    private double holeRadius(KillFx fx) {
        double r = this.radius(fx);
        float t = fx.t;
        float grow = Easing.outBack(Easing.clamp01(t / 0.35f));
        float end = 0.35f + this.pullTime(fx);
        float shrink = 1.0f - Easing.inCubic(Easing.clamp01((t - end) / 0.22f));
        return r * (double)grow * (double)shrink * (1.0 + 0.3 * (double)this.pulling(fx));
    }

    @Override
    public void update(KillFx fx, float dt) {
        State s = (State)fx.data;
        float end = 0.35f + this.pullTime(fx) + 0.22f;
        if (!s.flashed && fx.t >= end) {
            s.flashed = true;
            if (!fx.lod) {
                for (int i = 0; i < fx.count(34.0f, true); ++i) {
                    double a = (double)fx.rng.next() * 6.2832;
                    double e = (double)fx.rng.signed() * 1.2;
                    float sp = 3.0f + fx.rng.next() * 4.0f;
                    fx.particles.spawn(1, s.hx, s.hy, s.hz, (float)(Math.cos(a) * Math.cos(e)) * sp, (float)Math.sin(e) * sp, (float)(Math.sin(a) * Math.cos(e)) * sp, 0.45f + fx.rng.next() * 0.35f, 0.06f * fx.size).drag(2.5f).color(this.color, fx.rng.next()).alpha(fx.opacity).hot(0.8f);
                }
            }
        }
        if (!fx.lod && fx.t > 0.175f && fx.t < end && fx.rng.next() < dt * 30.0f) {
            double a = (double)fx.rng.next() * 6.2832;
            double e = (double)fx.rng.signed() * 0.8;
            double r = 1.5 + (double)fx.rng.next();
            double x = s.hx + Math.cos(a) * Math.cos(e) * r;
            double y = s.hy + Math.sin(e) * r;
            double z = s.hz + Math.sin(a) * Math.cos(e) * r;
            float life = 0.5f;
            fx.particles.spawn(3, x, y, z, (float)((s.hx - x) / (double)life), (float)((s.hy - y) / (double)life), (float)((s.hz - z) / (double)life), life, 0.05f * fx.size).end(0.005f).color(this.color, fx.rng.next()).alpha(fx.opacity).hot(0.6f);
        }
    }

    @Override
    public void render(KillFx fx, FxFrame f) {
        State s = (State)fx.data;
        float a = fx.alpha();
        float p = this.pulling(fx);
        double hr = this.holeRadius(fx);
        for (int i = 0; i < 6; ++i) {
            BodyProxy.Part part = fx.parts[i];
            BodyProxy.Part rest = fx.rest[i];
            part.copy(rest);
            float u = Easing.clamp01((p - s.start[i]) / 0.55f);
            if (u <= 0.0f) continue;
            float e = Easing.inCubic(u);
            double ox = rest.x - s.hx;
            double oy = rest.y - s.hy;
            double oz = rest.z - s.hz;
            double dist = Math.sqrt(ox * ox + oy * oy + oz * oz);
            double ang = (double)e * (2.4 + (double)s.turn[i] * 0.1);
            double c = Math.cos(ang);
            double sn = Math.sin(ang);
            double rx = ox * c - oz * sn;
            double rz = ox * sn + oz * c;
            double k = 1.0f - e;
            part.x = s.hx + rx * k;
            part.y = s.hy + oy * k;
            part.z = s.hz + rz * k;
            if (dist > 1.0E-4) {
                part.stretch = 1.0f + 2.5f * (float)Math.sin(Math.PI * (double)Math.min(1.0f, u * 1.2f));
                part.sx = s.hx - part.x;
                part.sy = s.hy - part.y;
                part.sz = s.hz - part.z;
                double l = Math.sqrt(part.sx * part.sx + part.sy * part.sy + part.sz * part.sz);
                if (l > 1.0E-4) {
                    part.sx /= l;
                    part.sy /= l;
                    part.sz /= l;
                    part.ox = part.x;
                    part.oy = part.y;
                    part.oz = part.z;
                } else {
                    part.stretch = 1.0f;
                }
            }
            part.scale = (float)Math.max(0.05, 1.0 - 0.9 * (double)e);
            part.alpha = 1.0f - Easing.smoothstep(0.75f, 1.0f, u);
            part.visible = u < 1.0f;
            double t = s.turn[i] * e;
            double ct = Math.cos(t);
            double st = Math.sin(t);
            for (int row = 0; row < 3; ++row) {
                double r0 = rest.r[row * 3];
                double r2 = rest.r[row * 3 + 2];
                part.r[row * 3] = r0 * ct - r2 * st;
                part.r[row * 3 + 2] = r0 * st + r2 * ct;
            }
        }
        fx.look.glow = this.color.getColor(0.5f);
        fx.look.glowAmount = 0.35f * Easing.smoothstep(0.0f, 0.3f, p);
        fx.drawBody(f);
        fx.look.glowAmount = 0.0f;
        RenderState.additive();
        double cx = f.rx(s.hx);
        double cy = f.ry(s.hy);
        double cz = f.rz(s.hz);
        float end = 0.35f + this.pullTime(fx);
        float warp = a * Easing.smoothstep(0.0f, 0.35f, fx.t) * (1.0f - Easing.smoothstep(end, end + 0.22f, fx.t));
        if (warp > 0.02f && !fx.lod && !f.preview && Distortion.refracts()) {
            WarpShell.draw(f, s.hx, s.hy, s.hz, hr * 2.4 + 0.1, 0.0, 1.0, 0.0, 1.0, 1.0, 0.0, 1.0, 0.0, 0.0, 1.0, false, -1.1f, -1, 0.0f, warp * 0.7f, true);
            RenderState.additive();
        }
        if (hr > 0.002) {
            this.drawRing(fx, f, s, hr, a);
            RenderState.translucent(false);
            Vfx.sprite(Textures.GLOW, cx, cy, cz, hr * 3.2, 0.0f, BlackHoleStyle.alpha(-16777216, 0.85f * a));
            Vfx.sprite(Textures.BUBBLE, cx, cy, cz, hr * 2.05, 0.0f, BlackHoleStyle.alpha(-16777216, a));
            Vfx.flush();
            RenderState.additive();
            BlackHoleStyle.circle(cx, cy, cz, hr * 1.05, 0.03 * (double)fx.size, BlackHoleStyle.alpha(ColorUtil.core(this.color.getColor(0.5f)), 0.8f * a));
        }
        this.drawStreaks(fx, f, s, a);
        float ft = (fx.t - (end + 0.132f)) / 0.6f;
        if (ft > 0.0f && ft < 1.0f) {
            float fl = 1.0f - ft;
            float g = Math.max(0.35f, fx.glow);
            Vfx.sprite(Textures.GLOW, cx, cy, cz, 4.5 * (double)fx.size, 0.0f, BlackHoleStyle.alpha(this.color.getColor(0.5f), 0.8f * a * fl * fl * g));
            Vfx.sprite(Textures.FLARE, cx, cy, cz, 3.0 * (double)fx.size, ft * 2.0f, BlackHoleStyle.core(this.color.getColor(0.5f), a * fl));
            double rr = (0.3 + 2.6 * (double)Easing.outCubic(ft)) * (double)fx.size;
            BlackHoleStyle.circle(cx, cy, cz, rr, 0.25 * (double)fx.size * (double)fl, BlackHoleStyle.alpha(this.color.getColor(0.3f), 0.7f * a * fl));
        }
    }

    private static void circle(double cx, double cy, double cz, double r, double w, int color) {
        int n = 48;
        double rx = Vfx.camera().rightX;
        double ry = Vfx.camera().rightY;
        double rz = Vfx.camera().rightZ;
        double ux = Vfx.camera().upX;
        double uy = Vfx.camera().upY;
        double uz = Vfx.camera().upZ;
        for (int i = 0; i < n; ++i) {
            double a = Math.PI * 2 * (double)i / (double)n;
            double c = Math.cos(a);
            double s = Math.sin(a);
            Vfx.X[i] = cx + (rx * c + ux * s) * r;
            Vfx.Y[i] = cy + (ry * c + uy * s) * r;
            Vfx.Z[i] = cz + (rz * c + uz * s) * r;
            Vfx.W[i] = (float)w;
            Vfx.C[i] = color;
        }
        Vfx.ribbon(Textures.LINE_GLOW, n, true);
    }

    private void drawRing(KillFx fx, FxFrame f, State s, double hr, float a) {
        double ez;
        double ey;
        double nl;
        double ex;
        double el;
        double hz;
        double tz;
        double hy;
        double ty;
        int n = 64;
        double spinA = (double)fx.t * 3.4;
        double hx = f.rx(s.hx);
        double tx = Vfx.camera().posX - hx;
        double tl = Math.sqrt(tx * tx + (ty = Vfx.camera().posY - (hy = f.ry(s.hy))) * ty + (tz = Vfx.camera().posZ - (hz = f.rz(s.hz))) * tz);
        if (tl < 1.0E-4) {
            tx = 0.0;
            ty = 0.0;
            tz = 1.0;
            tl = 1.0;
        }
        double nx = tx / tl * 0.8;
        double ny = ty / tl * 0.8 + 0.6;
        double nz = tz / tl * 0.8;
        if ((el = Math.sqrt((ex = (ny /= (nl = Math.sqrt(nx * nx + ny * ny + nz * nz))) * 0.0 - (nz /= nl) * 1.0) * ex + (ey = nz * 0.0 - (nx /= nl) * 0.0) * ey + (ez = nx * 1.0 - ny * 0.0) * ez)) < 1.0E-4) {
            ex = 1.0;
            ey = 0.0;
            ez = 0.0;
            el = 1.0;
        }
        double gx = ny * (ez /= el) - nz * (ey /= el);
        double gy = nz * (ex /= el) - nx * ez;
        double gz = nx * ey - ny * ex;
        for (int band = 0; band < 2; ++band) {
            double r = hr * (band == 0 ? 2.2 : 1.55);
            double w = hr * (band == 0 ? 1.1 : 0.5);
            for (int i = 0; i < n; ++i) {
                double ang = Math.PI * 2 * (double)i / (double)n;
                double c = Math.cos(ang) * r;
                double sn = Math.sin(ang) * r;
                Vfx.X[i] = hx + ex * c + gx * sn;
                Vfx.Y[i] = hy + ey * c + gy * sn;
                Vfx.Z[i] = hz + ez * c + gz * sn;
                Vfx.W[i] = (float)w;
                float along = (float)((ang + spinA) / (Math.PI * 2) % 1.0);
                float bright = 0.55f + 0.45f * (float)Math.sin(ang + spinA);
                Vfx.C[i] = BlackHoleStyle.alpha(band == 0 ? this.ringColor.getColor(along) : ColorUtil.core(this.ringColor.getColor(along)), a * bright * (band == 0 ? 0.7f : 0.9f));
            }
            Vfx.ribbon(Textures.LINE_GLOW, n, true);
        }
    }

    private void drawStreaks(KillFx fx, FxFrame f, State s, float a) {
        float p = this.pulling(fx);
        if (p <= 0.0f || p >= 1.0f || fx.lod) {
            return;
        }
        int offset = 0;
        for (int k = 0; k < 14; ++k) {
            float u = (p - s.streakStart[k] * 0.6f) / 0.4f;
            if (u <= 0.0f || u >= 1.0f) continue;
            for (int i = 0; i < 10; ++i) {
                float q = Easing.clamp01(u - (float)i * 0.035f);
                double r = (double)(s.streakRadius[k] * fx.size * (1.0f - Easing.inCubic(q))) + 0.05;
                double ang = (double)s.streakAngle[k] + (double)q * 4.5;
                Vfx.X[offset + i] = f.rx(s.hx + Math.cos(ang) * r);
                Vfx.Y[offset + i] = f.ry(s.hy + Math.sin(ang * 0.7 + (double)k) * r * 0.25);
                Vfx.Z[offset + i] = f.rz(s.hz + Math.sin(ang) * r);
                Vfx.W[offset + i] = (float)(0.05 * (double)fx.size * (double)(1.0f - (float)i / 10.0f));
                Vfx.C[offset + i] = BlackHoleStyle.alpha(this.color.getColor((float)k / 14.0f), a * (1.0f - (float)i / 10.0f) * (1.0f - u));
            }
            Vfx.ribbon(Textures.LINE_GLOW, offset, 10, false);
            offset += 10;
        }
    }

    private static final class State {
        double hx;
        double hy;
        double hz;
        final float[] start = new float[6];
        final float[] turn = new float[6];
        final float[] streakAngle = new float[14];
        final float[] streakStart = new float[14];
        final float[] streakRadius = new float[14];
        boolean flashed;

        private State() {
        }
    }
}

