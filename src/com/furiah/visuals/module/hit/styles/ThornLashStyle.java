/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.core.FuriahsVisuals;
import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Chains;
import com.furiah.visuals.fx.kit.Vines;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.ambience.AmbienceModule;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.render.material.Finish;
import com.furiah.visuals.render.material.Material;
import com.furiah.visuals.render.material.MeshBatch;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.ArrayDeque;
import java.util.Locale;

public final class ThornLashStyle
extends HitStyleBase {
    private static final float WHIP = 0.13333334f;
    private static final float COIL = 0.35555556f;
    private static final float HOLD = 0.44444448f;
    private static final float SNAP = 0.5555556f;
    private static final int POINTS = 36;
    private static final int MAX_VINES = 4;
    private static final int MAX_PETALS = 60;
    private static final int MAX_SPLINTERS = 28;
    private static final int POOL = 8;
    private static final int NIGHT_RIM = -3549953;
    private static final double SPLINTER_GRAVITY = 12.0;
    private static final double PETAL_GRAVITY = 2.6;
    private static final double PETAL_DRAG = 1.4;
    public final ColorSetting tipColor;
    public final ColorSetting petalColor;
    public final SliderSetting vines;
    public final SliderSetting thornDensity;
    public final SliderSetting coilTurns;
    public final SliderSetting petals;
    public final SliderSetting drift;
    private final Vines kit = new Vines(144);
    private final Basis coil = new Basis();
    private final float[] wind = new float[3];
    private final double[] point = new double[3];
    private final ArrayDeque<State> pool = new ArrayDeque();

    public ThornLashStyle(HitEffectModule module) {
        super(module, HitStyle.THORN_LASH, 0.9f, new ColorSetting("thornlash.color", "Vines", "The bramble's bark.", ColorSetting.Mode.STATIC, -14734816, -12965348, 1.0));
        this.signature(this.color, -14734816);
        this.tipColor = this.setting(new ColorSetting("thornlash.tips", "Thorn Tips", "The thorns' pale tips.", ColorSetting.Mode.STATIC, -1452088, -2840, 1.0).secondary());
        this.signature(this.tipColor, -1452088);
        this.petalColor = this.setting(new ColorSetting("thornlash.petals", "Petals", "The rose petals (and a crit's rose).", ColorSetting.Mode.STATIC, -5041618, -10614246, 1.0).secondary());
        this.signature(this.petalColor, -5041618);
        this.vines = this.look(this.setting(new SliderSetting("thornlash.vines", "Vines", "How many vines lash out.", 1.0, 4.0, 3.0, 1.0)));
        this.thornDensity = this.setting(new SliderSetting("thornlash.thorns", "Thorn Density", "How thick with thorns the vines are.", 0.0, 100.0, 60.0, 5.0).unit("%"));
        this.coilTurns = this.setting(new SliderSetting("thornlash.turns", "Coil Turns", "How many times the vines wind round.", 0.5, 2.0, 1.0, 0.1).unit("x"));
        this.petals = this.look(this.setting(new SliderSetting("thornlash.petalCount", "Petals", "How many petals burst out as it snaps.", 0.0, 30.0, 14.0, 1.0)));
        this.drift = this.setting(new SliderSetting("thornlash.drift", "Petal Drift", "How much the petals drift on the wind (Ambience's, when it's on).", 0.0, 100.0, 40.0, 5.0).unit("%"));
    }

    @Override
    public void start(HitFx fx) {
        State s = this.pool.poll();
        if (s == null) {
            s = new State();
        }
        s.snapped = false;
        s.snapAt = 0.0f;
        s.splinters = 0;
        s.petals = 0;
        s.ground = fx.hit.groundY;
        fx.data = s;
    }

    @Override
    public void finish(HitFx fx) {
        if (fx.data instanceof State && this.pool.size() < 8) {
            this.pool.push((State)fx.data);
        }
        fx.data = null;
    }

    @Override
    public int passes(HitFx fx) {
        return FxPass.SOLID.bit();
    }

    private void frame(HitFx fx) {
        double d;
        double tl;
        Basis b = fx.basis;
        double tip = 0.28 + Math.max(0.0, -b.fy) * 0.6;
        double st = Math.sin(tip);
        double nx = b.fx * st;
        double ny = Math.cos(tip) + b.fy * st;
        double nz = b.fz * st;
        double nl = Math.sqrt(nx * nx + ny * ny + nz * nz);
        this.coil.fx = nx / nl;
        this.coil.fy = ny / nl;
        this.coil.fz = nz / nl;
        double tx = -b.fx;
        double ty = -b.fy;
        double tz = -b.fz;
        if ((tl = Math.sqrt((tx -= this.coil.fx * (d = tx * this.coil.fx + ty * this.coil.fy + tz * this.coil.fz)) * tx + (ty -= this.coil.fy * d) * ty + (tz -= this.coil.fz * d) * tz)) < 1.0E-6) {
            tx = -b.rx;
            ty = -b.ry;
            tz = -b.rz;
            tl = 1.0;
        }
        this.coil.rx = tx / tl;
        this.coil.ry = ty / tl;
        this.coil.rz = tz / tl;
        this.coil.ux = this.coil.fy * this.coil.rz - this.coil.fz * this.coil.ry;
        this.coil.uy = this.coil.fz * this.coil.rx - this.coil.fx * this.coil.rz;
        this.coil.uz = this.coil.fx * this.coil.ry - this.coil.fy * this.coil.rx;
    }

    private static double height(HitFx fx) {
        return Math.max((double)fx.hit.height * 0.38, Math.min((double)fx.hit.height * 0.72, fx.hit.offY));
    }

    private static double radius(HitFx fx) {
        return (double)fx.hit.width * 0.5 + 0.06;
    }

    private void vinePoint(HitFx fx, int k, int count, double u, double loose, double pull) {
        double turns = this.coilTurns.getFloat();
        double dir = (k & 1) == 0 ? 1.0 : -1.0;
        double a = ((double)k - (double)(count - 1) * 0.5) * 0.35 + dir * u * turns * (Math.PI * 2);
        double r = ThornLashStyle.radius(fx) * loose * (1.0 + 0.05 * Math.sin(u * 19.0 + (double)k * 2.3));
        double lift = (((double)k - (double)(count - 1) * 0.5) * 0.11 + dir * 0.09 * (u - 0.5)) * ThornLashStyle.scale(fx);
        double c = Math.cos(a);
        double s = Math.sin(a);
        double x = fx.cx() + (this.coil.rx * c + this.coil.ux * s) * r + this.coil.fx * lift;
        double y = fx.anchor.feetY() + ThornLashStyle.height(fx) + (this.coil.ry * c + this.coil.uy * s) * r + this.coil.fy * lift;
        double z = fx.cz() + (this.coil.rz * c + this.coil.uz * s) * r + this.coil.fz * lift;
        double w = pull * Math.max(0.0, 1.0 - u / 0.22);
        this.point[0] = x + (fx.ix() - x) * w;
        this.point[1] = y + (fx.iy() - y) * w;
        this.point[2] = z + (fx.iz() - z) * w;
    }

    @Override
    public void renderPass(HitFx fx, FxFrame f, FxPass pass) {
        float vineAlpha;
        State s = (State)fx.data;
        if (s == null) {
            return;
        }
        float p = fx.progress();
        float alpha = fx.alpha() * (1.0f - Easing.smoothstep(0.85f, 1.0f, p));
        if (alpha <= 0.003f) {
            return;
        }
        this.frame(fx);
        Camera cam = Vfx.camera();
        int count = Math.min(4, this.vines.getInt());
        if (p >= 0.5355556f && !s.snapped) {
            this.snap(fx, s, p, count);
        }
        double dt = f.dt / Math.max(0.25f, fx.timeScale);
        float rim = 0.1f + 0.55f * fx.night;
        MeshBatch.begin(Material.CUSTOM, Finish.MATTE, fx.light, rim, -3549953, true, true);
        float f2 = vineAlpha = p < 0.44444448f ? 1.0f : 1.0f - Easing.clamp01((p - 0.44444448f) / 0.111111104f);
        if (vineAlpha > 0.003f) {
            for (int k = 0; k < count; ++k) {
                this.vine(fx, f, cam, p, k, count, alpha * vineAlpha);
            }
        }
        if (s.snapped) {
            this.splinters(fx, f, s, p, alpha, dt);
        }
        MeshBatch.end();
        MeshBatch.begin(Material.CUSTOM, Finish.SATIN, fx.light, 0.1f + 0.25f * fx.night, -3549953, false, true);
        if (vineAlpha > 0.003f) {
            this.thorns(fx, p, count, alpha * vineAlpha);
        }
        if (fx.crit) {
            this.rose(fx, f, p, alpha);
        }
        if (s.snapped) {
            this.petals(fx, f, s, p, alpha, dt);
        }
        MeshBatch.end();
    }

    private static double grown(float p) {
        return Easing.outCubic(Easing.clamp01(p / 0.13333334f));
    }

    private static double looseness(float p) {
        if (p < 0.13333334f) {
            return 1.35;
        }
        if (p < 0.35555556f) {
            return 1.0 + 0.35 * (1.0 - (double)Easing.outBack(Easing.clamp01((p - 0.13333334f) / 0.22222222f), 2.6f));
        }
        if (p < 0.44444448f) {
            return 1.0;
        }
        return 1.0 + 0.3 * (double)Easing.outCubic(Easing.clamp01((p - 0.44444448f) / 0.111111104f));
    }

    private void vine(HitFx fx, FxFrame f, Camera cam, float p, int k, int count, float alpha) {
        double g = ThornLashStyle.grown(p);
        double loose = ThornLashStyle.looseness(p);
        double pull = p < 0.13333334f ? 1.0 - g : 0.0;
        double thick = 0.036 * ThornLashStyle.scale(fx);
        int at = k * 36;
        int bark = this.color.getColor((float)k / (float)Math.max(1, count - 1));
        for (int j = 0; j < 36; ++j) {
            double u = g * (double)j / 35.0;
            this.vinePoint(fx, k, count, u, loose, pull);
            int i = at + j;
            this.kit.px[i] = f.rx(this.point[0]);
            this.kit.py[i] = f.ry(this.point[1]);
            this.kit.pz[i] = f.rz(this.point[2]);
            double tip = Easing.clamp01((g - u) / 0.1 + (g >= 1.0 ? 0.35 : 0.0));
            double knots = Math.sin(u * 41.0 + (double)k * 3.1) * Math.sin(u * 17.0 + (double)k * 1.7);
            this.kit.rad[i] = thick * (1.0 - 0.35 * u) * (1.0 + 0.18 * knots) * Math.max(0.15, tip);
            int c = ColorUtil.shade(bark, (float)(0.88 + 0.16 * Math.sin(u * 29.0 + (double)k * 2.3)));
            this.kit.col[i] = 0xFF000000 | c & 0xFFFFFF;
            this.kit.keep[i] = fx.keep.cover(this.kit.px[i], this.kit.py[i], this.kit.pz[i]);
        }
        this.kit.frames(at, 36, false, f.rx(fx.cx()), f.rz(fx.cz()));
        this.kit.tube(at, 36, false, cam, alpha);
    }

    private void thorns(HitFx fx, float p, int count, float alpha) {
        float density = this.thornDensity.getFloat() / 100.0f;
        if (density <= 0.0f || p < 0.06666667f) {
            return;
        }
        double flare = p < 0.35555556f ? 0.35 + 0.65 * (double)Easing.outBack(Easing.clamp01((p - 0.13333334f) / 0.22222222f), 3.0f) : 1.0;
        int tip = this.tipColor.getColor(0.5f);
        double g = ThornLashStyle.grown(p);
        for (int k = 0; k < count; ++k) {
            int n = Math.round(density * 16.0f * this.coilTurns.getFloat());
            for (int q = 0; q < n; ++q) {
                double u = ((double)q + 0.5 + 0.6 * (ThornLashStyle.hash(k * 31 + q, 3) - 0.5)) / (double)n;
                if (u < 0.06 || u > g - 0.04) continue;
                double at = u / Math.max(1.0E-6, g) * 35.0;
                double len = 0.075 * ThornLashStyle.scale(fx) * flare * (0.8 + 0.4 * ThornLashStyle.hash(k * 17 + q, 23));
                this.kit.thorn(k * 36, 36, at, Math.PI * 2 * ThornLashStyle.hash(k * 13 + q, 7), len, tip, 0.0, alpha);
            }
        }
    }

    private void rose(HitFx fx, FxFrame f, float p, float alpha) {
        float open = Easing.outCubic(Easing.clamp01((p - 0.38444448f) / 0.1411111f));
        if (open <= 0.0f || p > 0.57555556f) {
            return;
        }
        Basis b = fx.basis;
        double x = f.rx(fx.ix() - b.fx * 0.08);
        double y = f.ry(fx.iy() - b.fy * 0.08);
        double z = f.rz(fx.iz() - b.fz * 0.08);
        double size = 0.11 * ThornLashStyle.scale(fx) * (0.4 + 0.6 * (double)open);
        float a = alpha * fx.keep.cover(x, y, z) * (1.0f - Easing.clamp01((p - 0.5555556f) / 0.02f));
        this.kit.rose(fx.seed & 7, x, y, z, -b.fx, -b.fy, -b.fz, size, open, this.petalColor.getColor(0.5f) | 0xFF000000, a);
    }

    private void snap(HitFx fx, State s, float p, int count) {
        int id;
        int i;
        s.snapped = true;
        s.snapAt = p;
        Basis b = fx.basis;
        s.splinters = fx.lod ? 0 : Math.min(28, 6 + 5 * count);
        for (i = 0; i < s.splinters; ++i) {
            id = fx.seed + i * 13;
            int k = i % count;
            this.vinePoint(fx, k, count, 0.08 + 0.9 * ThornLashStyle.hash(id, 1), 1.15, 0.0);
            s.sx[i] = this.point[0];
            s.sy[i] = this.point[1];
            s.sz[i] = this.point[2];
            double ox = this.point[0] - fx.cx();
            double oz = this.point[2] - fx.cz();
            double ol = Math.sqrt(ox * ox + oz * oz) + 1.0E-9;
            double out = 1.2 + 1.4 * ThornLashStyle.hash(id, 2);
            double along = 0.8 + 1.2 * ThornLashStyle.hash(id, 3);
            s.svx[i] = ox / ol * out + b.fx * along;
            s.svy[i] = 1.0 + 1.5 * ThornLashStyle.hash(id, 4) + b.fy * along;
            s.svz[i] = oz / ol * out + b.fz * along;
            s.slen[i] = (0.04 + 0.05 * ThornLashStyle.hash(id, 5)) * ThornLashStyle.scale(fx);
            s.sspin[i] = 10.0 + 14.0 * ThornLashStyle.hash(id, 6);
            double ax = ThornLashStyle.hash(id, 7) - 0.5;
            double ay = ThornLashStyle.hash(id, 8) - 0.5;
            double az = ThornLashStyle.hash(id, 9) - 0.5;
            double al = Math.sqrt(ax * ax + ay * ay + az * az) + 1.0E-9;
            s.saxis[i * 3] = ax / al;
            s.saxis[i * 3 + 1] = ay / al;
            s.saxis[i * 3 + 2] = az / al;
        }
        s.petals = Math.min(60, Math.round((float)this.petals.getInt() * fx.density * (fx.crit ? 2.0f : 1.0f)));
        for (i = 0; i < s.petals; ++i) {
            boolean fromRose;
            id = fx.seed + i * 29 + 7;
            boolean bl = fromRose = fx.crit && i < s.petals / 2;
            if (fromRose) {
                this.point[0] = fx.ix() - b.fx * 0.08;
                this.point[1] = fx.iy() - b.fy * 0.08;
                this.point[2] = fx.iz() - b.fz * 0.08;
            } else {
                this.vinePoint(fx, i % count, count, 0.1 + 0.85 * ThornLashStyle.hash(id, 1), 1.1, 0.0);
            }
            s.px[i] = this.point[0];
            s.py[i] = this.point[1];
            s.pz[i] = this.point[2];
            double out = 1.6 + 1.2 * ThornLashStyle.hash(id, 3);
            double along = 0.5 + 0.6 * ThornLashStyle.hash(id, 4);
            double up = 0.6 + 0.9 * ThornLashStyle.hash(id, 8);
            double cy = fx.anchor.feetY() + ThornLashStyle.height(fx);
            double sx = (this.point[0] - fx.cx()) * b.rx + (this.point[1] - cy) * b.ry + (this.point[2] - fx.cz()) * b.rz;
            double sy = (this.point[0] - fx.cx()) * b.ux + (this.point[1] - cy) * b.uy + (this.point[2] - fx.cz()) * b.uz;
            double sl = Math.sqrt(sx * sx + sy * sy);
            if (fromRose || sl < 0.12 * ThornLashStyle.radius(fx)) {
                double around = ThornLashStyle.hash(id, 2) * (Math.PI * 2);
                sx = Math.cos(around);
                sy = Math.sin(around);
                sl = 1.0;
            }
            s.pvx[i] = (b.rx * (sx /= sl) + b.ux * (sy /= sl)) * out + b.fx * along;
            s.pvy[i] = (b.ry * sx + b.uy * sy) * out + b.fy * along + up;
            s.pvz[i] = (b.rz * sx + b.uz * sy) * out + b.fz * along;
            s.pspin[i] = ThornLashStyle.hash(id, 5) * (Math.PI * 2);
            s.ptumble[i] = ThornLashStyle.hash(id, 6) * (Math.PI * 2);
            s.psize[i] = (0.05 + 0.03 * ThornLashStyle.hash(id, 7)) * ThornLashStyle.scale(fx);
            s.landed[i] = false;
        }
    }

    private void splinters(HitFx fx, FxFrame f, State s, float p, float alpha, double dt) {
        double t = (p - s.snapAt) * fx.life / Math.max(0.25f, fx.timeScale);
        float fade = 1.0f - Easing.smoothstep(0.12f, 0.3f, (float)t);
        if (fade <= 0.003f) {
            return;
        }
        int bark = ColorUtil.shade(this.color.getColor(0.5f), 0.8f);
        double w = 0.011 * ThornLashStyle.scale(fx);
        for (int i = 0; i < s.splinters; ++i) {
            int n = i;
            s.svy[n] = s.svy[n] - 12.0 * dt;
            int n2 = i;
            s.sx[n2] = s.sx[n2] + s.svx[i] * dt;
            int n3 = i;
            s.sy[n3] = s.sy[n3] + s.svy[i] * dt;
            int n4 = i;
            s.sz[n4] = s.sz[n4] + s.svz[i] * dt;
            if (s.sy[i] < s.ground + w) {
                s.sy[i] = s.ground + w;
                s.svy[i] = Math.abs(s.svy[i]) * 0.3;
                int n5 = i;
                s.svx[n5] = s.svx[n5] * 0.6;
                int n6 = i;
                s.svz[n6] = s.svz[n6] * 0.6;
            }
            double x = f.rx(s.sx[i]);
            double y = f.ry(s.sy[i]);
            double z = f.rz(s.sz[i]);
            double ang = s.sspin[i] * t;
            double kx = s.saxis[i * 3];
            double ky = s.saxis[i * 3 + 1];
            double kz = s.saxis[i * 3 + 2];
            double ex = Math.abs(ky) < 0.9 ? -kz : 0.0;
            double ey = Math.abs(ky) < 0.9 ? 0.0 : kz;
            double ez = Math.abs(ky) < 0.9 ? kx : -ky;
            double el = Math.sqrt(ex * ex + ey * ey + ez * ez) + 1.0E-9;
            double fx2 = ky * (ez /= el) - kz * (ey /= el);
            double fy2 = kz * (ex /= el) - kx * ez;
            double fz2 = kx * ey - ky * ex;
            double c = Math.cos(ang);
            double sn = Math.sin(ang);
            double ax = ex * c + fx2 * sn;
            double ay = ey * c + fy2 * sn;
            double az = ez * c + fz2 * sn;
            double qx = ky * az - kz * ay;
            double qy = kz * ax - kx * az;
            double qz = kx * ay - ky * ax;
            float a = alpha * fade * fx.keep.cover(x, y, z);
            int col = Math.round(255.0f * Easing.clamp01(a)) << 24 | bark & 0xFFFFFF;
            Chains.box(x, y, z, ax, ay, az, kx, ky, kz, qx, qy, qz, s.slen[i] * 0.5, w, w * 0.7, col, 0.0f);
        }
    }

    private void petals(HitFx fx, FxFrame f, State s, float p, float alpha, double dt) {
        AmbienceModule ambience;
        if (s.petals == 0) {
            return;
        }
        double t = (p - s.snapAt) * fx.life / Math.max(0.25f, fx.timeScale);
        double wx = fx.basis.fx * 0.6;
        double wz = fx.basis.fz * 0.6;
        AmbienceModule ambienceModule = ambience = fx.preview || FuriahsVisuals.instance == null ? null : FuriahsVisuals.instance.getAmbience();
        if (ambience != null && ambience.windAt(fx.cx(), fx.cy(), fx.cz(), this.wind)) {
            wx = this.wind[0];
            wz = this.wind[2];
        }
        double amount = (double)this.drift.getFloat() / 100.0;
        int petal = this.petalColor.getColor(0.5f) | 0xFF000000;
        for (int i = 0; i < s.petals; ++i) {
            if (!s.landed[i]) {
                double flutter = Math.sin(t * 9.0 + (double)i * 1.7) * 0.9;
                int n = i;
                s.pvx[n] = s.pvx[n] + ((wx * amount - s.pvx[i]) * 1.4 + flutter * Math.cos(s.pspin[i])) * dt;
                int n2 = i;
                s.pvz[n2] = s.pvz[n2] + ((wz * amount - s.pvz[i]) * 1.4 + flutter * Math.sin(s.pspin[i])) * dt;
                int n3 = i;
                s.pvy[n3] = s.pvy[n3] + (-2.6 - s.pvy[i] * 1.4 * 0.6) * dt;
                int n4 = i;
                s.px[n4] = s.px[n4] + s.pvx[i] * dt;
                int n5 = i;
                s.py[n5] = s.py[n5] + s.pvy[i] * dt;
                int n6 = i;
                s.pz[n6] = s.pz[n6] + s.pvz[i] * dt;
                int n7 = i;
                s.pspin[n7] = s.pspin[n7] + 3.0 * dt;
                int n8 = i;
                s.ptumble[n8] = s.ptumble[n8] + (5.0 + 3.0 * Math.sin((double)i * 2.1)) * dt;
                if (s.py[i] < s.ground + 0.01) {
                    s.py[i] = s.ground + 0.01;
                    s.landed[i] = true;
                    s.ptumble[i] = 0.0;
                }
            }
            double x = f.rx(s.px[i]);
            double y = f.ry(s.py[i]);
            double z = f.rz(s.pz[i]);
            float a = alpha * Easing.smoothstep(0.0f, 0.04f, (float)t) * fx.keep.cover(x, y, z);
            this.kit.tumblingPetal(x, y, z, s.pspin[i], s.landed[i] ? 1.5707963 : s.ptumble[i], s.psize[i], petal, a);
        }
    }

    @Override
    public String stateForTest(HitFx fx) {
        State s = (State)fx.data;
        if (s == null) {
            return null;
        }
        float p = fx.progress();
        String phase = p < 0.13333334f ? "whipping out" : (p < 0.35555556f ? "coiling" : (p < 0.44444448f ? "holding" : (p < 0.5555556f ? "snapping" : "petals")));
        int landed = 0;
        for (int i = 0; i < s.petals; ++i) {
            landed += s.landed[i] ? 1 : 0;
        }
        return String.format(Locale.ROOT, "%s: %d vine(s) %.1f turn(s), grown %.2f, coil x%.2f; %d splinters, %d petals (%d landed); light %.2f, night %.2f", phase, Math.min(4, this.vines.getInt()), Float.valueOf(this.coilTurns.getFloat()), ThornLashStyle.grown(p), ThornLashStyle.looseness(p), s.splinters, s.petals, landed, Float.valueOf(fx.light), Float.valueOf(fx.night));
    }

    private static double hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (double)(h >>> 8 & 0xFFFFFF) / 1.6777216E7;
    }

    private static final class State {
        boolean snapped;
        float snapAt;
        int splinters;
        int petals;
        final double[] sx = new double[28];
        final double[] sy = new double[28];
        final double[] sz = new double[28];
        final double[] svx = new double[28];
        final double[] svy = new double[28];
        final double[] svz = new double[28];
        final double[] slen = new double[28];
        final double[] sspin = new double[28];
        final double[] saxis = new double[84];
        final double[] px = new double[60];
        final double[] py = new double[60];
        final double[] pz = new double[60];
        final double[] pvx = new double[60];
        final double[] pvy = new double[60];
        final double[] pvz = new double[60];
        final double[] pspin = new double[60];
        final double[] ptumble = new double[60];
        final double[] psize = new double[60];
        final boolean[] landed = new boolean[60];
        double ground;

        private State() {
        }
    }
}

