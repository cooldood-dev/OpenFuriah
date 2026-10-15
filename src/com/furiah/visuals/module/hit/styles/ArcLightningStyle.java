/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.hit.styles;

import com.furiah.visuals.fx.Basis;
import com.furiah.visuals.fx.FxFrame;
import com.furiah.visuals.fx.Neon;
import com.furiah.visuals.fx.Rng;
import com.furiah.visuals.module.hit.HitEffectModule;
import com.furiah.visuals.module.hit.HitFx;
import com.furiah.visuals.module.hit.HitStyle;
import com.furiah.visuals.module.hit.HitStyleBase;
import com.furiah.visuals.render.Easing;
import com.furiah.visuals.render.Procedural;
import com.furiah.visuals.render.Textures;
import com.furiah.visuals.render.Vfx;
import com.furiah.visuals.setting.ColorSetting;
import com.furiah.visuals.setting.SliderSetting;

public final class ArcLightningStyle
extends HitStyleBase {
    private static final float FLICKER_SECONDS = 0.04f;
    private static final int CONTROLS = 5;
    private static final int MAX_TIPS = 16;
    public final SliderSetting arcs;
    public final SliderSetting branches;
    private final Rng rng = new Rng();
    private final double[] cx = new double[5];
    private final double[] cy = new double[5];
    private final double[] cz = new double[5];
    private final double[] tipX = new double[16];
    private final double[] tipY = new double[16];
    private final double[] tipZ = new double[16];
    private int tips;

    public ArcLightningStyle(HitEffectModule module) {
        super(module, HitStyle.ARC_LIGHTNING, 0.4f, new ColorSetting("lightning.color", "Color", "Glow of the arcs (gradient: along each arc).", -8738561));
        this.arcs = this.setting(new SliderSetting("lightning.arcs", "Arcs", "How many arcs crawl over the body.", 2.0, 4.0, 3.0, 1.0));
        this.branches = this.setting(new SliderSetting("lightning.branches", "Branches", "How much the arcs fork.", 0.0, 2.0, 1.0, 0.1).unit("x"));
    }

    @Override
    public void render(HitFx fx, FxFrame f) {
        int i;
        float p = fx.progress();
        float a = fx.alpha() * (1.0f - Easing.smoothstep(0.5f, 1.0f, p)) * Easing.smoothstep(0.0f, 0.03f, p);
        if (a <= 0.003f) {
            return;
        }
        Basis b = fx.basis;
        int bucket = (int)(fx.age / (0.04f * fx.timeScale));
        double bodyX = fx.cx();
        double bodyZ = fx.cz();
        double ix = fx.ix();
        double iy = fx.iy();
        double iz = fx.iz();
        double hugR = (double)fx.hit.width * 0.5 + 0.12;
        double startAngle = Math.atan2(iz - bodyZ, ix - bodyX);
        int n = this.arcs.getInt() + (fx.crit ? 1 : 0);
        float size = fx.size;
        float crawl = Easing.outCubic(Easing.clamp01(p / 0.3f));
        int c0 = this.color.getColor(0.0f);
        Vfx.sprite(Textures.GLOW, f.rx(ix), f.ry(iy), f.rz(iz), 0.8 * (double)size, 0.0f, ArcLightningStyle.alpha(c0, 0.45f * a));
        int offset = 0;
        this.tips = 0;
        for (int k = 0; k < n; ++k) {
            int count;
            this.rng.seed(fx.seed + k * 977, bucket);
            if (k == 0) {
                double exitDist = hugR * 1.1;
                this.cx[0] = ix;
                this.cy[0] = iy;
                this.cz[0] = iz;
                this.cx[1] = bodyX + b.fx * exitDist * 0.3;
                this.cy[1] = iy + b.fy * 0.2;
                this.cz[1] = bodyZ + b.fz * exitDist * 0.3;
                double out = exitDist + (0.7 + 0.5 * (double)fx.rand(3)) * (double)size * (double)crawl;
                this.cx[2] = bodyX + b.fx * out;
                this.cy[2] = iy + b.fy * out;
                this.cz[2] = bodyZ + b.fz * out;
                count = 3;
            } else {
                double side = (k % 2 == 0 ? 1 : -1) * fx.hit.side;
                double sweep = side * Math.toRadians(110.0f + 90.0f * fx.rand(k * 7 + 1)) * (double)crawl;
                double rise = (double)fx.srand(k * 7 + 2) * 0.8 * (double)fx.hit.height * 0.5 * (double)crawl;
                for (int i2 = 0; i2 < 5; ++i2) {
                    double t = (double)i2 / 4.0;
                    double ang = startAngle + sweep * t;
                    double r = hugR * (1.0 + 0.12 * Math.sin(t * Math.PI));
                    this.cx[i2] = bodyX + Math.cos(ang) * r;
                    this.cz[i2] = bodyZ + Math.sin(ang) * r;
                    this.cy[i2] = Math.max(fx.anchor.feetY() + 0.1, Math.min(fx.anchor.feetY() + (double)fx.hit.height, iy + rise * t));
                }
                this.cx[0] = ix;
                this.cy[0] = iy;
                this.cz[0] = iz;
                count = 5;
            }
            int points = Procedural.jagged(this.rng, offset, this.cx, this.cy, this.cz, count, 3, 0.22, false);
            float flicker = 0.75f + 0.25f * this.rng.next();
            int forks = Math.round(this.branches.getFloat() * (float)(1 + this.rng.nextInt(2)));
            int branchOffset = offset + points;
            for (int j = 0; j < forks && points > 4; ++j) {
                int from = offset + 2 + this.rng.nextInt(points - 3);
                double bx = Vfx.X[from];
                double by = Vfx.Y[from];
                double bz = Vfx.Z[from];
                double len = (0.2 + 0.25 * (double)this.rng.next()) * (double)size;
                double dx = this.rng.signed();
                double dy = (double)this.rng.signed() * 0.6;
                double dz = this.rng.signed();
                double dl = Math.max(1.0E-4, Math.sqrt(dx * dx + dy * dy + dz * dz));
                int bp = Procedural.bolt(this.rng, branchOffset, bx, by, bz, bx + dx / dl * len, by + dy / dl * len, bz + dz / dl * len, 2, 0.3);
                this.bolt(f, branchOffset, bp, 0.045 * (double)size, a * flicker * 0.8f, (float)(from - offset) / (float)points);
                if (this.tips < 16) {
                    int tip = branchOffset + bp - 1;
                    this.tipX[this.tips] = Vfx.X[tip];
                    this.tipY[this.tips] = Vfx.Y[tip];
                    this.tipZ[this.tips] = Vfx.Z[tip];
                    ++this.tips;
                }
                branchOffset += bp;
            }
            this.bolt(f, offset, points, 0.07 * (double)size, a * flicker, 0.0f);
            offset = branchOffset;
        }
        Neon.flush();
        int c = this.color.getColor(1.0f);
        for (i = 0; i < this.tips; ++i) {
            Vfx.sprite(Textures.GLOW, this.tipX[i], this.tipY[i], this.tipZ[i], 0.14 * (double)size, 0.0f, ArcLightningStyle.alpha(c, 0.55f * a));
        }
        for (i = 0; i < this.tips; ++i) {
            Vfx.sprite(Textures.SPARK, this.tipX[i], this.tipY[i], this.tipZ[i], 0.06 * (double)size, 0.0f, ArcLightningStyle.alpha(Neon.tint(c), a));
        }
    }

    private void bolt(FxFrame f, int offset, int n, double width, float a, float t0) {
        if (n < 2) {
            return;
        }
        for (int i = offset; i < offset + n; ++i) {
            float s = (float)(i - offset) / (float)(n - 1);
            Vfx.X[i] = f.rx(Vfx.X[i]);
            Vfx.Y[i] = f.ry(Vfx.Y[i]);
            Vfx.Z[i] = f.rz(Vfx.Z[i]);
            Vfx.W[i] = (float)(width * (double)(1.0f - 0.6f * s));
            Vfx.C[i] = ArcLightningStyle.alpha(this.color.getColor(t0 + (1.0f - t0) * s), a);
        }
        Neon.add(offset, n, false);
    }
}

