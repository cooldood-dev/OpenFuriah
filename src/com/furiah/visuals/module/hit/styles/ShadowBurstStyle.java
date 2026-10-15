/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.Breeze;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.kit.Smoke;
import com.furiah.visuals.fx.look.NearCamera;
import com.furiah.visuals.fx.pass.FxPass;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.ModeSetting;
import com.furiah.visuals.setting.SliderSetting;
import java.util.Locale;

public final class ShadowBurstStyle
extends HitStyleBase {
    private static final int MAX_PUFFS = 48;
    private static final int RING = 16;
    private static final int CRACKS = 4;
    private static final double STACK = 4.0;
    private static final float SMOKE_WIND = 0.4f;
    public final ColorSetting emberColor;
    public final ColorSetting edgeColor;
    public final SliderSetting density;
    public final SliderSetting puffs;
    public final SliderSetting spread;
    public final SliderSetting embers;
    public final ModeSetting<Smoke.EdgeLight> edgeLight;
    private final Smoke.Puffs cloud = new Smoke.Puffs(64);
    private final double[] flow = new double[3];
    private final float[] wind = new float[3];

    public ShadowBurstStyle(HitEffectModule module) {
        super(module, HitStyle.SHADOW_BURST, 0.7f, new ColorSetting("shadowburst.color", "Smoke", "The smoke's color (dark).", ColorSetting.Mode.STATIC, -15593964, -14019536, 1.0));
        this.signature(this.color, -15593964);
        this.emberColor = this.setting(new ColorSetting("shadowburst.embers", "Embers", "The embers and the cracks in the thickest smoke.", ColorSetting.Mode.STATIC, -45778, -19641, 1.0).secondary());
        this.signature(this.emberColor, -45778);
        this.edgeColor = this.setting(new ColorSetting("shadowburst.edge", "Edge Light", "The thin rim of light round the smoke.", ColorSetting.Mode.STATIC, -4124129, -45715, 1.0).secondary());
        this.signature(this.edgeColor, -4124129);
        this.density = this.look(this.setting(new SliderSetting("shadowburst.density", "Density", "How thick the smoke is.", 0.0, 100.0, 60.0, 5.0).unit("%")));
        this.puffs = this.look(this.setting(new SliderSetting("shadowburst.puffs", "Puffs", "How many puffs of smoke burst out.", 6.0, 24.0, 12.0, 1.0)));
        this.spread = this.setting(new SliderSetting("shadowburst.spread", "Spread", "How wide the cone of smoke opens.", 30.0, 120.0, 70.0, 5.0).unit("\u00b0"));
        this.embers = this.setting(new SliderSetting("shadowburst.emberAmount", "Embers", "How many embers drift out of the smoke.", 0.0, 100.0, 40.0, 5.0).unit("%"));
        this.edgeLight = this.setting(new ModeSetting<Smoke.EdgeLight>("shadowburst.edgeLight", "Edge Light", "A thin red rim round the smoke: on Auto when it is dark round the target.", Smoke.EdgeLight.class, Smoke.EdgeLight.AUTO));
    }

    @Override
    public int passes(HitFx fx) {
        return FxPass.TRANSLUCENT.bit() | FxPass.GLOW.bit();
    }

    private void layout(HitFx fx, FxFrame f, Camera cam) {
        double sa;
        double ca;
        Basis b = fx.basis;
        double s = ShadowBurstStyle.scale(fx);
        double t = fx.styleTime();
        float p = fx.progress();
        int n = Math.min(48, Math.round((float)this.puffs.getInt() * fx.density * 1.5f));
        double half = Math.toRadians(this.spread.getFloat()) * 0.5;
        float dens = this.density.getFloat() / 100.0f;
        float life = Easing.smoothstep(0.0f, 0.06f, p) * (1.0f - Easing.smoothstep(0.45f, 1.0f, p));
        double ground = fx.hit.groundY + 0.05;
        Breeze.at(fx.ix(), fx.iy(), fx.iz(), fx.preview, this.wind);
        double windX = (double)(this.wind[0] * 0.4f) * t;
        double windY = (double)(this.wind[1] * 0.4f) * t;
        double windZ = (double)(this.wind[2] * 0.4f) * t;
        int count = 0;
        for (int k = 0; k < n; ++k) {
            int id = fx.seed + k * 13;
            double cone = half * Math.sqrt(ShadowBurstStyle.hash(id, 1));
            double around = ShadowBurstStyle.hash(id, 2) * (Math.PI * 2);
            double sc = Math.sin(cone);
            double cc = Math.cos(cone);
            ca = Math.cos(around);
            sa = Math.sin(around);
            double dx = b.fx * cc + (b.rx * ca + b.ux * sa) * sc;
            double dy = b.fy * cc + (b.ry * ca + b.uy * sa) * sc;
            double dz = b.fz * cc + (b.rz * ca + b.uz * sa) * sc;
            double speed = (1.6 + 1.6 * ShadowBurstStyle.hash(id, 3)) * s;
            double travel = speed * (1.0 - Math.exp(-3.2 * t)) / 3.2;
            double spill = (1.4 + 1.0 * ShadowBurstStyle.hash(id, 9)) * s * (1.0 - Math.exp(-2.8 * t)) / 2.8;
            double lx = b.rx * ca + b.ux * sa;
            double ly = b.ry * ca + b.uy * sa;
            double lz = b.rz * ca + b.uz * sa;
            double x = fx.ix() + dx * travel + lx * spill;
            double y = fx.iy() + dy * travel + ly * spill;
            double z = fx.iz() + dz * travel + lz * spill;
            Smoke.curl(x, y, z, t + (double)k * 0.37, 2.2, this.flow);
            double curl = 0.22 * s * (double)Easing.clamp01((float)(t / 0.25));
            x += this.flow[0] * curl + windX;
            y += this.flow[1] * curl + 0.12 * t + windY;
            z += this.flow[2] * curl + windZ;
            double size = s * (0.3 + 0.55 * (double)Easing.outCubic(Easing.clamp01((float)(t / 0.45)))) * (0.75 + 0.5 * ShadowBurstStyle.hash(id, 4));
            double floor = ground + size * 0.3;
            if (y < floor) {
                double under = floor - y;
                double hx = dx;
                double hz = dz;
                double hl = Math.sqrt(hx * hx + hz * hz);
                if (hl < 0.001) {
                    hx = Math.cos(around);
                    hz = Math.sin(around);
                    hl = 1.0;
                }
                x += hx / hl * under;
                z += hz / hl * under;
                y = floor;
            }
            this.cloud.x[count] = f.rx(x);
            this.cloud.y[count] = f.ry(y);
            this.cloud.z[count] = f.rz(z);
            this.cloud.size[count] = (float)size;
            this.cloud.alpha[count] = life * (0.55f + 0.45f * dens) * (float)(0.8 + 0.2 * ShadowBurstStyle.hash(id, 5));
            this.cloud.turn[count] = (float)(ShadowBurstStyle.hash(id, 6) * (Math.PI * 2) + t * (ShadowBurstStyle.hash(id, 7) - 0.5) * 1.5);
            this.cloud.cell[count] = (int)(ShadowBurstStyle.hash(id, 8) * 4.0) % 4;
            ++count;
        }
        if (fx.crit) {
            double rt = Easing.outCubic(Easing.clamp01((float)(t / 0.55)));
            double dist = (0.2 + 1.6 * rt) * s;
            double radius = (0.25 + 0.75 * rt) * s;
            float ringLife = Easing.smoothstep(0.0f, 0.05f, p) * (1.0f - Easing.smoothstep(0.35f, 0.9f, p));
            for (int k = 0; k < 16; ++k) {
                double a = Math.PI * 2 * (double)k / 16.0 + t * 1.4;
                ca = Math.cos(a);
                sa = Math.sin(a);
                double x = fx.ix() + b.fx * dist + (b.rx * ca + b.ux * sa) * radius;
                double y = fx.iy() + b.fy * dist + (b.ry * ca + b.uy * sa) * radius;
                double z = fx.iz() + b.fz * dist + (b.rz * ca + b.uz * sa) * radius;
                this.cloud.x[count] = f.rx(x);
                this.cloud.y[count] = f.ry(y);
                this.cloud.z[count] = f.rz(z);
                this.cloud.size[count] = (float)(s * (0.3 + 0.2 * rt));
                this.cloud.alpha[count] = ringLife * (0.6f + 0.35f * dens);
                this.cloud.turn[count] = (float)(a * 2.0);
                this.cloud.cell[count] = k % 4;
                ++count;
            }
        }
        this.cloud.count = count;
        this.cloud.sort(cam);
    }

    @Override
    public void renderPass(HitFx fx, FxFrame f, FxPass pass) {
        float alpha = fx.alpha();
        if (alpha <= 0.003f) {
            return;
        }
        Camera cam = Vfx.camera();
        this.layout(fx, f, cam);
        if (pass == FxPass.TRANSLUCENT) {
            this.smoke(fx, f, cam, alpha);
        } else {
            this.light(fx, cam, alpha);
        }
    }

    private void smoke(HitFx fx, FxFrame f, Camera cam, float alpha) {
        int tex = Smoke.sheet();
        int col = this.color.getColor(0.5f);
        double bx = f.rx(fx.cx());
        double bz = f.rz(fx.cz());
        for (int i = 0; i < this.cloud.count; ++i) {
            int k = this.cloud.order(i);
            double x = this.cloud.x[k];
            double y = this.cloud.y[k];
            double z = this.cloud.z[k];
            double h = (double)this.cloud.size[k] * 0.5;
            float a = alpha * this.cloud.alpha[k];
            a = Smoke.readable(fx.keep, cam, bx, bz, x, y, z, h, a, 4.0);
            if ((a = NearCamera.dark(cam, x, y, z, a)) <= 0.004f) continue;
            float u0 = (float)this.cloud.cell[k] / 4.0f;
            float u1 = (float)(this.cloud.cell[k] + 1) / 4.0f;
            Vfx.sprite(tex, x, y, z, h, h, this.cloud.turn[k], u0, 0.0f, u1, 1.0f, Smoke.alphaOf(col, a));
        }
    }

    private void light(HitFx fx, Camera cam, float alpha) {
        float edge;
        int k;
        double s = ShadowBurstStyle.scale(fx);
        double t = fx.styleTime();
        float p = fx.progress();
        int ember = this.emberColor.getColor(0.5f);
        float amount = this.embers.getFloat() / 100.0f;
        if (amount > 0.0f && !fx.lod) {
            int n = Math.round(amount * 12.0f * fx.density);
            for (int i = 0; i < n && this.cloud.count > 0; ++i) {
                k = (i * 5 + 2) % this.cloud.count;
                double up = 0.25 * t + 0.08 * Math.sin(t * 6.0 + (double)i);
                double side = 0.1 * Math.sin(t * 3.0 + (double)i * 2.1);
                float flick = 0.5f + 0.5f * (float)Math.sin(t * 22.0 + (double)i * 1.7);
                float a = alpha * Easing.smoothstep(0.05f, 0.2f, p) * (1.0f - Easing.smoothstep(0.6f, 1.0f, p)) * (0.4f + 0.6f * flick);
                Smoke.ember(this.cloud.x[k] + cam.rightX * side, this.cloud.y[k] + up, this.cloud.z[k] + cam.rightZ * side, 0.12f * (float)s, 0.035f * (float)s, ember, a);
            }
            float ca = alpha * amount * (1.0f - Easing.smoothstep(0.3f, 0.7f, p)) * Easing.smoothstep(0.04f, 0.12f, p);
            for (int c = 0; c < 4 && c < this.cloud.count; ++c) {
                float flick = 0.35f + 0.65f * (float)Math.abs(Math.sin(t * 17.0 + (double)c * 2.9));
                double x = this.cloud.x[c];
                double y = this.cloud.y[c];
                double z = this.cloud.z[c];
                double len = (double)this.cloud.size[c] * 0.18;
                for (int seg = 0; seg < 3; ++seg) {
                    double a0 = (ShadowBurstStyle.hash(fx.seed + c * 7, seg) - 0.5) * 2.4 + (double)c;
                    double x1 = x + (cam.rightX * Math.cos(a0) + cam.upX * Math.sin(a0)) * len;
                    double y1 = y + (cam.rightY * Math.cos(a0) + cam.upY * Math.sin(a0)) * len;
                    double z1 = z + (cam.rightZ * Math.cos(a0) + cam.upZ * Math.sin(a0)) * len;
                    ShadowBurstStyle.crackSegment(cam, x, y, z, x1, y1, z1, 0.016 * s, Smoke.alphaOf(ember, ca * flick * (1.0f - (float)seg * 0.25f)));
                    x = x1;
                    y = y1;
                    z = z1;
                }
            }
        }
        switch (this.edgeLight.get()) {
            case ON: {
                edge = 1.0f;
                break;
            }
            case OFF: {
                edge = 0.0f;
                break;
            }
            default: {
                edge = fx.night;
            }
        }
        if (edge > 0.01f) {
            int col = this.edgeColor.getColor(0.5f);
            for (k = 0; k < this.cloud.count; k += 2) {
                float a = alpha * edge * 0.14f * this.cloud.alpha[k];
                if (!(a > 0.003f)) continue;
                Vfx.sprite(Textures.GLOW, this.cloud.x[k], this.cloud.y[k], this.cloud.z[k], this.cloud.size[k] * 1.3f, 0.0f, ShadowBurstStyle.alpha(col, a));
            }
        }
    }

    private static void crackSegment(Camera cam, double x0, double y0, double z0, double x1, double y1, double z1, double w, int col) {
        if (col >>> 24 == 0) {
            return;
        }
        double dz = z1 - z0;
        double dy = y1 - y0;
        double vx = (y0 - cam.posY) * dz - (z0 - cam.posZ) * dy;
        double dx = x1 - x0;
        double vy = (z0 - cam.posZ) * dx - (x0 - cam.posX) * dz;
        double vz = (x0 - cam.posX) * dy - (y0 - cam.posY) * dx;
        double vl = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (vl < 1.0E-9) {
            return;
        }
        Vfx.quadUV(Textures.LINE_GLOW, x0 - (vx *= w * 0.5 / vl), y0 - (vy *= w * 0.5 / vl), z0 - (vz *= w * 0.5 / vl), 0.0, 0.0, col, x1 - vx, y1 - vy, z1 - vz, 1.0, 0.0, col, x1 + vx, y1 + vy, z1 + vz, 1.0, 1.0, col, x0 + vx, y0 + vy, z0 + vz, 0.0, 1.0, col);
    }

    @Override
    public String stateForTest(HitFx fx) {
        return String.format(Locale.ROOT, "%d puffs%s, spread %.0f deg, edge light %s (night %.2f), light %.2f", this.cloud.count, fx.crit ? " (with the ring)" : "", this.spread.get(), this.edgeLight.get().displayName(), Float.valueOf(fx.night), Float.valueOf(fx.light));
    }

    private static double hash(int a, int b) {
        int h = a * 668265261 ^ (b + 374761393) * -1640531535;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (double)(h >>> 8 & 0xFFFFFF) / 1.6777216E7;
    }
}

