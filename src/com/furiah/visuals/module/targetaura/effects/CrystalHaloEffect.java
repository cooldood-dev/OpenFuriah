/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.targetaura.effects;

import com.furiah.visuals.module.targetaura.AuraEffect;
import com.furiah.visuals.module.targetaura.EffectContext;
import com.furiah.visuals.module.targetaura.EffectType;
import com.furiah.visuals.module.targetaura.TargetAuraModule;
import com.furiah.visuals.render.Camera;
import com.furiah.visuals.render.ColorUtil;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class CrystalHaloEffect
extends AuraEffect {
    private static final int MAX_GEMS = 13;
    private static final double LX = 0.3578;
    private static final double LY = 0.8944;
    private static final double LZ = 0.2683;
    public final SliderSetting shards;
    public final SliderSetting motes;
    public final SliderSetting height;
    private final double[] gx = new double[78];
    private final double[] gy = new double[78];
    private final double[] gz = new double[78];
    private final double[] centerX = new double[13];
    private final double[] centerY = new double[13];
    private final double[] centerZ = new double[13];
    private final float[] gemAlpha = new float[13];
    private final int[] gemColor = new int[13];
    private final float[] gemEdge = new float[13];
    private int gemCount;

    public CrystalHaloEffect(TargetAuraModule module) {
        super(module, EffectType.CRYSTAL_HALO, "crystal", new ColorSetting("crystal.color", "Color", "Crystal color.", -12590849));
        this.shards = this.setting(new SliderSetting("crystal.shards", "Shards", "Diamond shards orbiting the body.", 0.0, 12.0, 8.0, 1.0));
        this.motes = this.setting(new SliderSetting("crystal.motes", "Motes", "Small glowing specks drifting around.", 0.0, 30.0, 14.0, 1.0));
        this.height = this.setting(new SliderSetting("crystal.height", "Height", "Crystal height above the head (clear of nametags).", 0.3, 1.5, 0.85, 0.05).unit(" blocks"));
    }

    @Override
    public void render(EffectContext c) {
        float sz = this.size(c);
        float inten = this.intensity(c);
        float spd = this.speed();
        this.gemCount = 0;
        float pop = Easing.outBack(Easing.clamp01(c.intro / 0.8f), 1.6f);
        double cx = c.x;
        double cz = c.z;
        double cy = c.y + (double)c.height + this.height.get() * (double)sz + 0.07 * (double)sz * Math.sin(c.time * 1.9 * (double)spd);
        int mainColor = this.color(c, 0.2f);
        if (pop > 0.001f) {
            double yaw = c.time * 0.9 * (double)spd;
            double wobble = 0.12 * Math.sin(c.time * 0.7);
            double cp = Math.cos(yaw);
            double sp = Math.sin(yaw);
            double cw = Math.cos(wobble);
            double sw = Math.sin(wobble);
            this.addGem(cx, cy, cz, cp, 0.0, -sp, sw * sp, cw, sw * cp, cw * sp, -sw, cw * cp, 0.24 * (double)sz * (double)pop, 0.3 * (double)sz * (double)pop, 0.13 * (double)sz * (double)pop, mainColor, inten, 0.014f * sz);
            Vfx.sprite(Textures.GLOW, cx, cy, cz, 1.7f * sz * pop, 0.0f, CrystalHaloEffect.alpha(mainColor, 0.55f * inten * (0.85f + 0.15f * (float)Math.sin(c.time * 3.0))));
        }
        int n = this.shards.getInt();
        float arrive = Easing.outCubic(Easing.clamp01(c.intro / 0.9f));
        float shardAlpha = inten * Easing.smoothstep(0.0f, 0.6f, c.intro) * 0.85f;
        for (int i = 0; i < n && this.gemCount < 13; ++i) {
            double dir = i % 2 == 0 ? 1.0 : -1.0;
            double orbit = ((double)c.width * 0.5 + 0.38 + 0.12 * (double)CrystalHaloEffect.hash(i, 1)) * (double)sz * (1.0 + 1.3 * (1.0 - (double)arrive));
            double baseY = c.y + (double)c.height * (0.15 + 0.7 * ((double)i * 0.618034 % 1.0));
            double w = (0.45 + 0.3 * (double)CrystalHaloEffect.hash(i, 2)) * (double)spd * dir;
            double phi = w * c.time + (double)i * (Math.PI * 2) / (double)n;
            double tilt = 0.12 + 0.18 * (double)CrystalHaloEffect.hash(i, 3);
            double px = cx + orbit * Math.cos(phi);
            double py = baseY + tilt * Math.sin(phi + (double)i);
            double pz = cz + orbit * Math.sin(phi);
            double tx = -Math.sin(phi) * dir;
            double tz = Math.cos(phi) * dir;
            double ax = tx * 0.6;
            double ay = 1.0;
            double az = tz * 0.6;
            double len = Math.sqrt(ax * ax + ay * ay + az * az);
            double rx = Math.cos(phi);
            double rz = Math.sin(phi);
            double xx = (ay /= len) * rz;
            double xy = (az /= len) * rx - (ax /= len) * rz;
            double xz = -ay * rx;
            len = Math.sqrt(xx * xx + xy * xy + xz * xz);
            double zx = (xy /= len) * az - (xz /= len) * ay;
            double zy = xz * ax - (xx /= len) * az;
            double zz = xx * ay - xy * ax;
            double spin = c.time * 2.2 * (double)spd + (double)i;
            double cs = Math.cos(spin);
            double ss = Math.sin(spin);
            double sxx = xx * cs + zx * ss;
            double sxy = xy * cs + zy * ss;
            double sxz = xz * cs + zz * ss;
            double szx = zx * cs - xx * ss;
            double szy = zy * cs - xy * ss;
            double szz = zz * cs - xz * ss;
            double scale = (0.8 + 0.4 * (double)CrystalHaloEffect.hash(i, 4)) * (double)sz;
            this.addGem(px, py, pz, sxx, sxy, sxz, ax, ay, az, szx, szy, szz, 0.11 * scale, 0.11 * scale, 0.032 * scale, this.color(c, (float)i / (float)Math.max(1, n - 1)), shardAlpha, 0.008f * sz);
        }
        this.drawGems(c.cam);
        if (pop > 0.001f) {
            Vfx.sprite(Textures.FLARE, this.gx[0], this.gy[0], this.gz[0], 0.42f * sz * pop, (float)(c.time * 0.8), CrystalHaloEffect.core(mainColor, 0.55f * inten * (0.5f + 0.5f * (float)Math.sin(c.time * 2.3))));
        }
        int m = this.motes.getInt();
        float appear = Easing.smoothstep(0.2f, 1.0f, c.intro) * inten;
        if (m > 0 && appear > 0.003f) {
            for (int pass = 0; pass < 2; ++pass) {
                for (int i = 0; i < m; ++i) {
                    double r = (0.35 + 0.55 * (double)CrystalHaloEffect.hash(i, 11)) * (double)sz;
                    double w = (0.25 + 0.5 * (double)CrystalHaloEffect.hash(i, 12)) * (double)(CrystalHaloEffect.hash(i, 13) > 0.5f ? 1 : -1) * (double)spd;
                    double ang = (double)CrystalHaloEffect.hash(i, 14) * (Math.PI * 2) + c.time * w;
                    double y = c.y + 0.1 + (double)CrystalHaloEffect.hash(i, 15) * ((double)c.height + 0.5) + 0.12 * Math.sin(c.time * (0.8 + (double)CrystalHaloEffect.hash(i, 16)) + (double)CrystalHaloEffect.hash(i, 17) * 6.28);
                    float flick = 0.55f + 0.45f * (float)Math.sin(c.time * (2.0 + 3.0 * (double)CrystalHaloEffect.hash(i, 18)) + (double)CrystalHaloEffect.hash(i, 19) * 6.28);
                    double x = cx + Math.cos(ang) * r;
                    double z = cz + Math.sin(ang) * r;
                    int col = this.color(c, CrystalHaloEffect.hash(i, 20));
                    if (pass == 0) {
                        Vfx.sprite(Textures.GLOW, x, y, z, 0.24f * sz, 0.0f, CrystalHaloEffect.alpha(col, 0.32f * appear * flick));
                        continue;
                    }
                    Vfx.sprite(Textures.SPARK, x, y, z, (0.06f + 0.035f * CrystalHaloEffect.hash(i, 21)) * sz, 0.0f, CrystalHaloEffect.core(col, appear * flick));
                }
            }
        }
    }

    private void addGem(double cx, double cy, double cz, double xx, double xy, double xz, double yx, double yy, double yz, double zx, double zy, double zz, double top, double bottom, double radius, int color, float alpha, float edge) {
        int g = this.gemCount++;
        int o = g * 6;
        this.gx[o] = cx + yx * top;
        this.gy[o] = cy + yy * top;
        this.gz[o] = cz + yz * top;
        this.gx[o + 1] = cx - yx * bottom;
        this.gy[o + 1] = cy - yy * bottom;
        this.gz[o + 1] = cz - yz * bottom;
        for (int k = 0; k < 4; ++k) {
            double a = (double)k * Math.PI / 2.0;
            double cos = Math.cos(a) * radius;
            double sin = Math.sin(a) * radius;
            this.gx[o + 2 + k] = cx + xx * cos + zx * sin;
            this.gy[o + 2 + k] = cy + xy * cos + zy * sin;
            this.gz[o + 2 + k] = cz + xz * cos + zz * sin;
        }
        this.centerX[g] = cx;
        this.centerY[g] = cy;
        this.centerZ[g] = cz;
        this.gemAlpha[g] = alpha;
        this.gemColor[g] = color;
        this.gemEdge[g] = edge;
    }

    private void drawGems(Camera cam) {
        for (int g = 0; g < this.gemCount; ++g) {
            int o = g * 6;
            for (int k = 0; k < 4; ++k) {
                int e1 = o + 2 + k;
                int e2 = o + 2 + (k + 1) % 4;
                this.face(cam, g, o, e1, e2);
                this.face(cam, g, o + 1, e2, e1);
            }
        }
        for (int pass = 0; pass < 2; ++pass) {
            for (int g = 0; g < this.gemCount; ++g) {
                int o = g * 6;
                float a = this.gemAlpha[g];
                int col = pass == 0 ? CrystalHaloEffect.alpha(this.gemColor[g], 0.28f * a) : CrystalHaloEffect.core(this.gemColor[g], 0.9f * a);
                double width = pass == 0 ? (double)this.gemEdge[g] * 4.0 : (double)this.gemEdge[g];
                int tex = pass == 0 ? Textures.LINE_GLOW : Textures.LINE_CORE;
                for (int k = 0; k < 4; ++k) {
                    int e1 = o + 2 + k;
                    int e2 = o + 2 + (k + 1) % 4;
                    Vfx.line(tex, this.gx[o], this.gy[o], this.gz[o], this.gx[e1], this.gy[e1], this.gz[e1], width, col, col);
                    Vfx.line(tex, this.gx[o + 1], this.gy[o + 1], this.gz[o + 1], this.gx[e1], this.gy[e1], this.gz[e1], width, col, col);
                    Vfx.line(tex, this.gx[e1], this.gy[e1], this.gz[e1], this.gx[e2], this.gy[e2], this.gz[e2], width, col, col);
                }
            }
        }
    }

    private void face(Camera cam, int g, int a, int b, int c) {
        double wz;
        double wy;
        double wx;
        double wl;
        double uy = this.gy[b] - this.gy[a];
        double vz = this.gz[c] - this.gz[a];
        double uz = this.gz[b] - this.gz[a];
        double vy = this.gy[c] - this.gy[a];
        double nx = uy * vz - uz * vy;
        double vx = this.gx[c] - this.gx[a];
        double ux = this.gx[b] - this.gx[a];
        double ny = uz * vx - ux * vz;
        double nz = ux * vy - uy * vx;
        double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-12) {
            return;
        }
        double fx = (this.gx[a] + this.gx[b] + this.gx[c]) / 3.0;
        double fy = (this.gy[a] + this.gy[b] + this.gy[c]) / 3.0;
        double fz = (this.gz[a] + this.gz[b] + this.gz[c]) / 3.0;
        if ((nx /= len) * (fx - this.centerX[g]) + (ny /= len) * (fy - this.centerY[g]) + (nz /= len) * (fz - this.centerZ[g]) < 0.0) {
            nx = -nx;
            ny = -ny;
            nz = -nz;
        }
        double facing = (wl = Math.sqrt((wx = cam.posX - fx) * wx + (wy = cam.posY - fy) * wy + (wz = cam.posZ - fz) * wz)) < 1.0E-9 ? 1.0 : Math.abs((nx * wx + ny * wy + nz * wz) / wl);
        double diffuse = Math.max(0.0, nx * 0.3578 + ny * 0.8944 + nz * 0.2683);
        double rim = (1.0 - facing) * (1.0 - facing);
        float light = (float)(0.3 + 0.45 * diffuse + 0.55 * rim);
        float alpha = this.gemAlpha[g];
        int base = this.gemColor[g];
        int apex = ColorUtil.mulAlpha(ColorUtil.lerp(base, ColorUtil.core(base), Math.min(1.0f, 0.55f + 0.35f * light)), alpha * (0.4f + 0.35f * light));
        int rimColor = ColorUtil.mulAlpha(base, alpha * (0.22f + 0.33f * light));
        Vfx.triangle(this.gx[a], this.gy[a], this.gz[a], this.gx[b], this.gy[b], this.gz[b], this.gx[c], this.gy[c], this.gz[c], apex, rimColor, rimColor);
    }
}

