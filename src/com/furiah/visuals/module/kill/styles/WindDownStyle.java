/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.kill.styles;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Chains;
import com.furiah.visuals.fx.kit.Clockwork;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.fx.physics.PhysicsClock;
import com.furiah.visuals.fx.physics.RigidBox;
import com.furiah.visuals.module.kill.KillEffectsModule;
import com.furiah.visuals.module.kill.KillFx;
import com.furiah.visuals.module.kill.KillStyle;
import com.furiah.visuals.module.kill.KillStyleBase;
import com.furiah.visuals.render.BodyProxy;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.PlayerModel;
import com.furiah.visuals.render.RenderState;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.look.BodyLook;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.BooleanSetting;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;

public final class WindDownStyle
extends KillStyleBase {
    private static final float SWEPT = 0.4f;
    private static final float APART = 0.5f;
    private static final float SETTLE = 0.4f;
    private static final int MAX = 40;
    private static final int PART = 0;
    private static final int GEAR = 1;
    private static final int PLATE = 2;
    private static final int SPRING = 3;
    private static final double GRAVITY = 24.0;
    private static final double DAMPING = 0.004;
    private static final float RIM = 0.2f;
    private static final float DUST_WIND = 0.4f;
    public final ModeSetting<Material> material;
    public final ModeSetting<Finish> finish;
    public final BooleanSetting gears;
    public final BooleanSetting key;
    public final SliderSetting pieces;
    public final SliderSetting scatter;
    public final SliderSetting windTime;
    private static final double[] ROT = new double[9];

    public WindDownStyle(KillEffectsModule module) {
        super(module, KillStyle.WIND_DOWN, new ColorSetting("winddown.color", "Glow", "The glints and the last spark.", ColorSetting.Mode.STATIC, -6237, -15253, 1.0));
        this.signature(this.color, -6237);
        this.material = this.materialSetting("winddown", Material.BRASS, "What the automaton is made of. Custom takes its Tint, with a finish.");
        this.finish = this.finishSetting("winddown", Finish.METALLIC, this.material);
        this.gears = this.setting(new BooleanSetting("winddown.gears", "Gears at Joints", "Small gears turn at the neck, the shoulders and the hips.", true));
        this.key = this.setting(new BooleanSetting("winddown.key", "Wind-Up Key", "A wind-up key turns on its back.", true));
        this.pieces = this.look(this.setting(new SliderSetting("winddown.pieces", "Pieces", "How many pieces it falls apart into (its six parts among them).", 10.0, 40.0, 24.0, 1.0)));
        this.scatter = this.look(this.setting(new SliderSetting("winddown.scatter", "Scatter", "How far the pieces fly.", 0.0, 100.0, 50.0, 5.0).unit("%")));
        this.windTime = this.look(this.setting(new SliderSetting("winddown.windTime", "Wind-Down Time", "How long it takes to wind down.", 0.4, 2.0, 0.9, 0.1).unit("s")));
    }

    private float wind() {
        return this.windTime.getFloat();
    }

    private float windEnd() {
        return 0.4f + this.wind();
    }

    @Override
    public float seconds(KillFx fx) {
        return this.windEnd() + 0.5f + 0.4f;
    }

    @Override
    public boolean leavesBody() {
        return true;
    }

    @Override
    public int passes(KillFx fx) {
        return FxPass.SOLID.bit() | FxPass.GLOW.bit();
    }

    @Override
    public void start(KillFx fx) {
        State s = new State();
        double ax = fx.ctx.dirX;
        double az = fx.ctx.dirZ;
        double l = Math.sqrt(ax * ax + az * az);
        if (l < 1.0E-4) {
            ax = 0.0;
            az = 1.0;
            l = 1.0;
        }
        s.awayX = ax / l;
        s.awayZ = az / l;
        int n = Math.min(40, Math.max(6, fx.lod ? this.pieces.getInt() / 2 : this.pieces.getInt()));
        for (int i = 0; i < n; ++i) {
            Piece p = s.pieces[i];
            if (i < 6) {
                p.kind = 0;
                p.part = i;
                continue;
            }
            double h = WindDownStyle.hash(fx.seed, i * 7 + 1);
            p.kind = h < 0.55 ? 1 : (h < 0.9 ? 2 : 3);
            p.part = (int)(WindDownStyle.hash(fx.seed, i * 7 + 2) * 6.0) % 6;
            p.size = (0.05 + 0.07 * WindDownStyle.hash(fx.seed, i * 7 + 3)) * (double)fx.size;
            p.teeth = 8 + (int)(WindDownStyle.hash(fx.seed, i * 7 + 4) * 9.0);
            p.hx = (0.07 + 0.08 * WindDownStyle.hash(fx.seed, i * 7 + 5)) * (double)fx.size;
            p.hy = (0.05 + 0.06 * WindDownStyle.hash(fx.seed, i * 7 + 6)) * (double)fx.size;
            p.hz = 0.012 * (double)fx.size;
        }
        s.count = n;
        fx.data = s;
    }

    private float winding(KillFx fx) {
        return fx.phase(0.4f, this.windEnd());
    }

    private static double speed(float k) {
        return Math.max(0.0, 1.0 - (double)k) * Math.max(0.0, 1.0 - (double)k);
    }

    private double ticked(KillFx fx, float k, double perSecond, double step) {
        double runs = (1.0 - Math.pow(1.0 - (double)k, 3.0)) / 3.0 * (double)this.wind();
        return Clockwork.ratchet(runs, 1.0 / perSecond, step, false);
    }

    private static double twitch(float k) {
        double[] at;
        double sum = 0.0;
        for (double a : at = new double[]{0.45, 0.68, 0.86}) {
            double d = (double)k - a;
            if (!(d >= 0.0) || !(d < 0.12)) continue;
            sum += Math.sin(d / 0.12 * Math.PI) * Math.exp(-d * 18.0);
        }
        return sum;
    }

    private static void rotateAbout(BodyProxy.Part q, double px, double py, double pz, double kx, double ky, double kz, double a) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        double t = 1.0 - c;
        WindDownStyle.ROT[0] = c + kx * kx * t;
        WindDownStyle.ROT[1] = kx * ky * t - kz * s;
        WindDownStyle.ROT[2] = kx * kz * t + ky * s;
        WindDownStyle.ROT[3] = ky * kx * t + kz * s;
        WindDownStyle.ROT[4] = c + ky * ky * t;
        WindDownStyle.ROT[5] = ky * kz * t - kx * s;
        WindDownStyle.ROT[6] = kz * kx * t - ky * s;
        WindDownStyle.ROT[7] = kz * ky * t + kx * s;
        WindDownStyle.ROT[8] = c + kz * kz * t;
        double ox = q.x - px;
        double oy = q.y - py;
        double oz = q.z - pz;
        q.x = px + ROT[0] * ox + ROT[1] * oy + ROT[2] * oz;
        q.y = py + ROT[3] * ox + ROT[4] * oy + ROT[5] * oz;
        q.z = pz + ROT[6] * ox + ROT[7] * oy + ROT[8] * oz;
        PlayerModel.mul9(ROT, q.r, q.r);
    }

    private void pose(KillFx fx, BodyProxy.Part[] parts) {
        for (int i = 0; i < 6; ++i) {
            parts[i].copy(fx.rest[i]);
        }
        float k = this.winding(fx);
        if (k <= 0.0f) {
            return;
        }
        double sag = Easing.inOutCubic(k);
        double jerk = WindDownStyle.twitch(k);
        BodyProxy.Part b = parts[1];
        double lx = b.r[0];
        double ly = b.r[3];
        double lz = b.r[6];
        double dx = b.r[1];
        double dy = b.r[4];
        double dz = b.r[7];
        double px = 0.05859375;
        BodyProxy.Part h = parts[0];
        double nx = h.x + h.r[1] * 4.0 * px;
        double ny = h.y + h.r[4] * 4.0 * px;
        double nz = h.z + h.r[7] * 4.0 * px;
        WindDownStyle.rotateAbout(h, nx, ny, nz, lx, ly, lz, Math.toRadians(24.0 * sag - 12.0 * jerk));
        for (int arm = 2; arm <= 3; ++arm) {
            BodyProxy.Part a = parts[arm];
            double sx = a.x - a.r[1] * 4.0 * px;
            double sy = a.y - a.r[4] * 4.0 * px;
            double sz = a.z - a.r[7] * 4.0 * px;
            double side = arm == 2 ? -1.0 : 1.0;
            WindDownStyle.rotateAbout(a, sx, sy, sz, dz * side, 0.0, -dx * side, Math.toRadians(10.0 * jerk));
            WindDownStyle.rotateAbout(a, sx, sy, sz, lx, ly, lz, Math.toRadians(8.0 * sag));
        }
        double hx = b.x + dx * 6.0 * px;
        double hy = b.y + dy * 6.0 * px;
        double hz = b.z + dz * 6.0 * px;
        for (int i = 0; i < 6; ++i) {
            if (i == 4 || i == 5) continue;
            WindDownStyle.rotateAbout(parts[i], hx, hy, hz, lx, ly, lz, Math.toRadians(9.0 * sag + 3.0 * jerk));
        }
        for (BodyProxy.Part p : parts) {
            p.y -= 0.07 * sag * (double)fx.size;
        }
    }

    @Override
    public void update(KillFx fx, float dt) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        if (!s.apart && fx.t >= this.windEnd()) {
            this.fallApart(fx, s);
        }
        if (!s.apart) {
            return;
        }
        int steps = s.clock.advance(dt);
        for (int i = 0; i < s.count; ++i) {
            Piece p = s.pieces[i];
            for (int k = 0; k < steps; ++k) {
                p.box.step(fx.collider(), 24.0, 0.004);
            }
        }
    }

    private void fallApart(KillFx fx, State s) {
        s.apart = true;
        BodyProxy.Part[] parts = s.drawn;
        this.pose(fx, parts);
        double force = 0.5 + (double)this.scatter.getFloat() / 100.0 * 2.5;
        for (int i = 0; i < s.count; ++i) {
            Piece p = s.pieces[i];
            BodyProxy.Part q = parts[p.part];
            if (p.kind == 0) {
                PlayerModel.Box b = PlayerModel.base(p.part, fx.ctx.body.slim);
                double k = 0.029296875;
                p.box.place(q.x, q.y, q.z, q.r, (double)b.w * k, (double)b.h * k, (double)b.d * k);
            } else {
                double hy;
                double hx;
                double ox = (WindDownStyle.hash(fx.seed, i * 11 + 1) - 0.5) * 0.25;
                double oy = (WindDownStyle.hash(fx.seed, i * 11 + 2) - 0.5) * 0.5;
                double oz = (WindDownStyle.hash(fx.seed, i * 11 + 3) - 0.5) * 0.15;
                double x = q.x + q.r[0] * ox + q.r[1] * oy + q.r[2] * oz;
                double y = q.y + q.r[3] * ox + q.r[4] * oy + q.r[5] * oz;
                double z = q.z + q.r[6] * ox + q.r[7] * oy + q.r[8] * oz;
                double d = p.kind == 1 ? p.size : (hx = p.kind == 3 ? p.size * 1.2 : p.hx);
                double d2 = p.kind == 1 ? p.size : (hy = p.kind == 3 ? p.size * 0.35 : p.hy);
                double hz = p.kind == 1 ? p.size * 0.18 : (p.kind == 3 ? p.size * 0.35 : p.hz);
                p.box.place(x, y, z, q.r, hx, hy, hz);
            }
            p.box.restitution = p.kind == 0 ? 0.25f : 0.4f;
            double spread = (WindDownStyle.hash(fx.seed, i * 11 + 4) - 0.5) * 2.2;
            double side = -s.awayZ * spread;
            double sideZ = s.awayX * spread;
            double out = force * (0.6 + 0.8 * WindDownStyle.hash(fx.seed, i * 11 + 5)) * (p.kind == 0 ? 0.6 : 1.0);
            p.vx = (s.awayX * out + side) * (double)fx.size;
            p.vy = (1.0 + 2.2 * WindDownStyle.hash(fx.seed, i * 11 + 6)) * (p.kind == 0 ? 0.6 : 1.0) * (double)fx.size;
            p.vz = (s.awayZ * out + sideZ) * (double)fx.size;
            double spin = p.kind == 0 ? 4.0 : 12.0;
            p.wx = (WindDownStyle.hash(fx.seed, i * 11 + 7) - 0.5) * spin;
            p.wy = (WindDownStyle.hash(fx.seed, i * 11 + 8) - 0.5) * spin;
            p.wz = (WindDownStyle.hash(fx.seed, i * 11 + 9) - 0.5) * spin;
            p.box.setVelocity(p.vx, p.vy, p.vz, p.wx, p.wy, p.wz, 0.008333333333333333);
        }
    }

    @Override
    public void renderPass(KillFx fx, FxFrame f, FxPass pass) {
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        if (pass == FxPass.SOLID) {
            this.solid(fx, f, s);
        } else {
            this.glow(fx, f, s);
        }
    }

    private float end(KillFx fx) {
        return fx.endPhase();
    }

    private void solid(KillFx fx, FxFrame f, State s) {
        float t = fx.t;
        float end = this.end(fx);
        BodyProxy.Look look = fx.look;
        look.material = this.material.get();
        look.finish = this.finish.get();
        look.materialTint = -2513855;
        look.glint = 0.1f;
        look.roundness = 0.9f;
        look.reflectTilt = 0.35f;
        look.worldLight = fx.light;
        look.detail = 1;
        look.dissolve = -1.0f;
        if (t < 0.4f) {
            look.kind = BodyLook.SKIN;
            look.sweepTo = BodyLook.MATERIAL;
            look.sweep = Easing.inOutCubic(t / 0.4f);
            look.sweepMode = 1;
            look.sweepOX = fx.ctx.feetX;
            look.sweepOY = fx.ctx.feetY;
            look.sweepOZ = fx.ctx.feetZ;
            look.sweepSpan = 1.95f;
            look.sweepEdgeColor = this.color.getColor(0.5f) | 0xFF000000;
        } else {
            look.kind = BodyLook.MATERIAL;
            look.sweepTo = null;
        }
        BodyProxy.Part[] parts = s.drawn;
        if (!s.apart) {
            this.pose(fx, parts);
        } else {
            double a = s.clock.alpha();
            for (int i = 0; i < s.count; ++i) {
                BodyProxy.Part[] p = s.pieces[i];
                if (p.kind != 0) continue;
                BodyProxy.Part d = parts[p.part];
                d.copy(fx.rest[p.part]);
                p.box.interpolate(a, s.c, s.r);
                d.x = s.c[0];
                d.y = s.c[1];
                d.z = s.c[2];
                System.arraycopy(s.r, 0, d.r, 0, 9);
            }
        }
        float alpha = 1.0f;
        double sink = 0.0;
        if (end > 0.0f) {
            switch (fx.bodyEnd) {
                case SINK: {
                    sink = (double)Easing.inCubic(end) * 0.6;
                    alpha = 1.0f - Easing.smoothstep(0.7f, 1.0f, end);
                    break;
                }
                case DUST: {
                    if (!s.dusted) {
                        s.dusted = true;
                        this.brassDust(fx, s);
                    }
                    alpha = 1.0f - Easing.smoothstep(0.0f, 0.6f, end);
                    break;
                }
                default: {
                    alpha = 1.0f - Easing.smoothstep(0.0f, 1.0f, end);
                }
            }
        }
        if (alpha <= 0.003f) {
            return;
        }
        if (sink > 0.0) {
            for (BodyProxy.Part p : parts) {
                p.y -= sink;
            }
        }
        float before = look.alpha;
        look.alpha = alpha * fx.alpha();
        look.lightmap = !fx.preview;
        look.now = f.now;
        BodyProxy.draw(fx.ctx.body, parts, look, f.viewX, f.viewY, f.viewZ);
        look.alpha = before;
        RenderState.translucent(true);
        Material m = this.material.get();
        int tint = m == Material.CUSTOM ? look.materialTint : -1;
        MeshBatch.begin(m, this.finish.get(), fx.light, 0.2f, -1, true, alpha >= 0.999f);
        int col = ColorUtil.mulAlpha(tint, alpha * fx.alpha());
        if (!s.apart) {
            this.joints(fx, f, parts, col);
        } else {
            this.loose(fx, f, s, col, sink);
        }
        MeshBatch.end();
        RenderState.translucent(true);
    }

    private void joints(KillFx fx, FxFrame f, BodyProxy.Part[] parts, int col) {
        double turn;
        float k = this.winding(fx);
        double px = 0.05859375;
        double sc = fx.size;
        BodyProxy.Part b = parts[1];
        if (this.gears.get()) {
            turn = this.ticked(fx, k, 6.0, 0.5235987755982988);
            WindDownStyle.gearAt(f, b, 0.0, -6.0 * px, -2.3 * px, b.r[2], b.r[5], b.r[8], 0.095 * sc, turn, 12, col);
            for (int side = -1; side <= 1; side += 2) {
                WindDownStyle.gearAt(f, b, (double)side * 4.5 * px, -4.0 * px, 0.0, b.r[0] * (double)side, b.r[3] * (double)side, b.r[6] * (double)side, 0.085 * sc, -turn * (double)side, 10, col);
                WindDownStyle.gearAt(f, b, (double)side * 2.0 * px, 6.0 * px, -2.3 * px, b.r[2], b.r[5], b.r[8], 0.07 * sc, turn * 1.3 * (double)side, 9, col);
            }
        }
        if (this.key.get()) {
            turn = this.ticked(fx, k, 3.0, 0.7853981633974483);
            if (fx.crit && k > 0.55f) {
                turn -= (double)Easing.outCubic(Easing.clamp01((k - 0.55f) / 0.2f)) * Math.PI * 3.0;
            }
            double pop = fx.crit ? (double)Easing.clamp01((k - 0.78f) / 0.22f) : 0.0;
            double bx = b.r[2];
            double by = b.r[5];
            double bz = b.r[8];
            double ox = b.x + bx * 2.2 * px - b.r[1] * 1.5 * px;
            double oy = b.y + by * 2.2 * px - b.r[4] * 1.5 * px;
            double oz = b.z + bz * 2.2 * px - b.r[7] * 1.5 * px;
            double fly = pop * 0.9 * sc;
            double kx = ox + bx * (0.12 * sc + fly);
            double ky = oy + by * (0.12 * sc + fly) + pop * pop * 0.4 * sc;
            double kz = oz + bz * (0.12 * sc + fly);
            if (pop > 0.0) {
                Clockwork.spring(f.rx(ox), f.ry(oy), f.rz(oz), f.rx(kx), f.ry(ky), f.rz(kz), 0.025 * sc, 0.005 * sc, 6, col, 0.2f);
            } else {
                Chains.box(f.rx(ox + bx * 0.06 * sc), f.ry(oy + by * 0.06 * sc), f.rz(oz + bz * 0.06 * sc), bx, by, bz, b.r[0], b.r[3], b.r[6], b.r[1], b.r[4], b.r[7], 0.06 * sc, 0.012 * sc, 0.012 * sc, col, 0.15f);
            }
            double c = Math.cos(turn);
            double s2 = Math.sin(turn);
            double ux = b.r[0] * c + b.r[1] * s2;
            double uy = b.r[3] * c + b.r[4] * s2;
            double uz = b.r[6] * c + b.r[7] * s2;
            double vx = by * uz - bz * uy;
            double vy = bz * ux - bx * uz;
            double vz = bx * uy - by * ux;
            for (int lobe = -1; lobe <= 1; lobe += 2) {
                double lx = kx + ux * 0.06 * sc * (double)lobe;
                double ly = ky + uy * 0.06 * sc * (double)lobe;
                double lz = kz + uz * 0.06 * sc * (double)lobe;
                Clockwork.ring(f.rx(lx), f.ry(ly), f.rz(lz), vx, vy, vz, bx, by, bz, ux, uy, uz, 0.018 * sc, 0.045 * sc, 0.014 * sc, 12, col, 0.2f);
            }
        }
    }

    private static void gearAt(FxFrame f, BodyProxy.Part b, double u, double v, double w, double ax, double ay, double az, double r, double turn, int teeth, int col) {
        double x = b.x + b.r[0] * u + b.r[1] * v + b.r[2] * w;
        double y = b.y + b.r[3] * u + b.r[4] * v + b.r[5] * w;
        double z = b.z + b.r[6] * u + b.r[7] * v + b.r[8] * w;
        Clockwork.gear(f.rx(x), f.ry(y), f.rz(z), ax, ay, az, r, r * 0.3, turn, teeth, teeth > 9 ? 4 : 0, col, 0.2f);
    }

    private void loose(KillFx fx, FxFrame f, State s, int col, double sink) {
        double a = s.clock.alpha();
        block4: for (int i = 0; i < s.count; ++i) {
            Piece p = s.pieces[i];
            if (p.kind == 0) continue;
            p.box.interpolate(a, s.c, s.r);
            double x = f.rx(s.c[0]);
            double y = f.ry(s.c[1] - sink);
            double z = f.rz(s.c[2]);
            double[] r = s.r;
            switch (p.kind) {
                case 1: {
                    Clockwork.gear(x, y, z, r[2], r[5], r[8], p.size, p.size * 0.3, 0.0, p.teeth, p.teeth > 12 ? 4 : 0, col, 0.2f);
                    continue block4;
                }
                case 2: {
                    Chains.box(x, y, z, r[0], r[3], r[6], r[1], r[4], r[7], r[2], r[5], r[8], p.hx, p.hy, p.hz, col, 0.15f);
                    continue block4;
                }
                default: {
                    double l = p.size * 1.1;
                    Clockwork.spring(x - r[0] * l, y - r[3] * l, z - r[6] * l, x + r[0] * l, y + r[3] * l, z + r[6] * l, p.size * 0.3, p.size * 0.06, 5, col, 0.2f);
                }
            }
        }
    }

    private void brassDust(KillFx fx, State s) {
        int each = Math.max(2, fx.count(6.0f, false));
        for (int i = 0; i < s.count; ++i) {
            Piece p = s.pieces[i];
            for (int k = 0; k < (p.kind == 0 ? each * 3 : each); ++k) {
                int col = ColorUtil.lerp(-4684242, -863622, fx.rng.next());
                fx.particles.spawn(12, p.box.cx + (double)fx.rng.signed() * 0.15, p.box.cy + (double)fx.rng.signed() * 0.1, p.box.cz + (double)fx.rng.signed() * 0.15, fx.rng.signed() * 0.25f, 0.5f + fx.rng.next() * 0.6f, fx.rng.signed() * 0.25f, 1.1f, 0.035f * fx.size).drag(0.8f).color(col).end(0.01f).delay(fx.rng.next() * 0.5f).wind(0.4f);
            }
        }
    }

    private void glow(KillFx fx, FxFrame f, State s) {
        float glint;
        if (s.apart || !this.key.get()) {
            return;
        }
        boolean calm = FuriahsVisuals.instance.isReduceFlashing();
        int col = this.color.getColor(0.5f);
        BodyProxy.Part b = fx.rest[1];
        double px = 0.05859375;
        double x = b.x + b.r[2] * (2.2 * px + 0.12 * (double)fx.size);
        double y = b.y + b.r[5] * (2.2 * px + 0.12 * (double)fx.size);
        double z = b.z + b.r[8] * (2.2 * px + 0.12 * (double)fx.size);
        float k = this.winding(fx);
        float last = 1.0f - Easing.clamp01(Math.abs(k - 0.97f) / 0.05f);
        if (last > 0.0f) {
            Vfx.sprite(Textures.SPARK, f.rx(x), f.ry(y), f.rz(z), 0.35 * (double)fx.size, 0.3f, WindDownStyle.core(col, (calm ? 0.4f : 0.9f) * last * fx.alpha()));
        }
        if ((glint = (float)(0.5 + 0.5 * Math.sin((double)fx.t * 9.0)) * (float)WindDownStyle.speed(k) * 0.35f) > 0.02f) {
            Vfx.sprite(Textures.GLOW, f.rx(x), f.ry(y), f.rz(z), 0.25 * (double)fx.size, 0.0f, WindDownStyle.alpha(col, glint * fx.alpha()));
        }
    }

    @Override
    public String stateForTest(KillFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float t = fx.t;
        String phase = t < 0.4f ? "turning to brass" : (t < this.windEnd() ? "winding down" : (t < this.windEnd() + 0.5f ? "falling apart" : (t < this.seconds(fx) ? "settling" : "the pile")));
        int asleep = 0;
        for (int i = 0; i < s.count; ++i) {
            asleep += s.pieces[i].box.sleeping ? 1 : 0;
        }
        return String.format(Locale.ROOT, "%s; %s, %d pieces (%d at rest), wind-down %.1f s, speed %.2f, gears %s, key %s%s", phase, this.material.get().displayName(), s.count, asleep, Float.valueOf(this.wind()), WindDownStyle.speed(this.winding(fx)), this.gears.get() ? "on" : "off", this.key.get() ? "on" : "off", fx.crit ? ", crit key" : "");
    }

    private static double hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (double)(h >>> 8 & 0xFFFFFF) / 1.6777216E7;
    }

    private static final class State {
        final PhysicsClock clock = new PhysicsClock();
        final Piece[] pieces = new Piece[40];
        int count;
        boolean apart;
        double awayX;
        double awayZ;
        double keyTurn;
        boolean sparked;
        boolean dusted;
        final BodyProxy.Part[] drawn = BodyProxy.newParts();
        final double[] c = new double[3];
        final double[] r = new double[9];

        State() {
            for (int i = 0; i < 40; ++i) {
                this.pieces[i] = new Piece();
            }
        }
    }

    private static final class Piece {
        int kind;
        int part;
        final RigidBox box = new RigidBox();
        double size;
        double hx;
        double hy;
        double hz;
        int teeth;
        double vx;
        double vy;
        double vz;
        double wx;
        double wy;
        double wz;

        private Piece() {
        }
    }
}

